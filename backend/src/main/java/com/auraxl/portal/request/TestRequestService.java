package com.auraxl.portal.request;

import com.auraxl.portal.catalog.TestStandard;
import com.auraxl.portal.catalog.TestStandardRepository;
import com.auraxl.portal.common.PageResponse;
import com.auraxl.portal.security.CurrentUser;
import com.auraxl.portal.user.AppUser;
import com.auraxl.portal.user.AppUserRepository;
import java.time.Year;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TestRequestService {

    private final TestRequestRepository requests;
    private final TestStandardRepository standards;
    private final AppUserRepository users;
    private final StatusHistoryRepository history;
    private final RequestAccess access;

    public TestRequestService(TestRequestRepository requests, TestStandardRepository standards,
                              AppUserRepository users, StatusHistoryRepository history,
                              RequestAccess access) {
        this.requests = requests;
        this.standards = standards;
        this.users = users;
        this.history = history;
        this.access = access;
    }

    @Transactional
    public TestRequestResponse create(CreateTestRequest in, CurrentUser current) {
        AppUser creator = users.findWithOrganizationById(current.id())
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Account not available"));

        String requestNo = "AXL-%d-%04d".formatted(
                Year.now().getValue(), requests.nextRequestSequence());

        TestRequest request = new TestRequest(
                requestNo, creator.getOrganization(), creator,
                in.title().trim(), in.eutName().trim(), in.eutDescription().trim(),
                in.voltageClasses(), orEmpty(in.interfaces()),
                resolveStandards(in.standardIds()),
                in.priority() == null ? Priority.NORMAL : in.priority(),
                in.targetReportDate());

        TestRequest saved = requests.save(request);
        history.save(new StatusHistory(
                saved, null, RequestStatus.SUBMITTED, creator, "Request submitted"));
        return TestRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<TestRequestSummary> list(CurrentUser current, RequestFilter filter,
                                                 int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<TestRequest> result = requests.findAll(
                TestRequestSpecifications.build(filter, current), pageable);

        return PageResponse.from(result.map(TestRequestSummary::from));
    }

    @Transactional(readOnly = true)
    public TestRequestResponse get(Long id, CurrentUser current) {
        return TestRequestResponse.from(access.loadVisible(id, current));
    }

    @Transactional
    public TestRequestResponse update(Long id, UpdateTestRequest in, CurrentUser current) {
        TestRequest request = access.loadVisible(id, current);

        if (request.getStatus() != RequestStatus.SUBMITTED
                && request.getStatus() != RequestStatus.NEEDS_INFO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Request can no longer be edited in status " + request.getStatus());
        }
        if (!request.getVersion().equals(in.version())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The request was modified by someone else. Reload and try again.");
        }

        request.updateDetails(
                in.title().trim(), in.eutName().trim(), in.eutDescription().trim(),
                in.voltageClasses(), orEmpty(in.interfaces()),
                resolveStandards(in.standardIds()),
                in.priority() == null ? Priority.NORMAL : in.priority(),
                in.targetReportDate());

        return TestRequestResponse.from(requests.saveAndFlush(request));
    }

    private Set<TestStandard> resolveStandards(Set<Long> ids) {
        List<TestStandard> found = standards.findAllById(ids);
        boolean valid = found.size() == ids.size() && found.stream().allMatch(TestStandard::isActive);
        if (!valid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "One or more standards are unknown or inactive");
        }
        return new LinkedHashSet<>(found);
    }

    private static <T> Set<T> orEmpty(Set<T> values) {
        return values == null ? Set.of() : values;
    }
}