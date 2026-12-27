package com.auraxl.portal.request;

import com.auraxl.portal.security.CurrentUser;
import com.auraxl.portal.user.AppUser;
import com.auraxl.portal.user.AppUserRepository;
import com.auraxl.portal.user.ApprovalStatus;
import com.auraxl.portal.user.Role;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RequestWorkflowService {

    private final TestRequestRepository requests;
    private final StatusHistoryRepository historyRepository;
    private final AppUserRepository users;
    private final RequestAccess access;
    private final List<TransitionGuard> guards;

    public RequestWorkflowService(TestRequestRepository requests,
                                  StatusHistoryRepository historyRepository,
                                  AppUserRepository users, RequestAccess access,
                                  List<TransitionGuard> guards) {
        this.requests = requests;
        this.historyRepository = historyRepository;
        this.users = users;
        this.access = access;
        this.guards = guards;
    }

    @Transactional(readOnly = true)
    public Set<RequestStatus> allowedTransitions(Long id, CurrentUser current) {
        TestRequest request = access.loadVisible(id, current);
        return access.canAct(request, current)
                ? RequestWorkflow.allowedTargets(request.getStatus(), current.role())
                : Set.of();
    }

    @Transactional
    public TestRequestResponse transition(Long id, TransitionRequest in, CurrentUser current) {
        TestRequest request = access.loadVisible(id, current);

        if (!access.canAct(request, current)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the assigned engineer or an admin can change this request");
        }

        RequestStatus from = request.getStatus();
        RequestStatus to = in.targetStatus();
        if (!RequestWorkflow.isAllowed(from, to, current.role())) {
            HttpStatus status = RequestWorkflow.existsForAnyRole(from, to)
                    ? HttpStatus.FORBIDDEN
                    : HttpStatus.CONFLICT;
            throw new ResponseStatusException(status,
                    "Transition %s to %s is not allowed for role %s"
                            .formatted(from, to, current.role()));
        }

        String remark = (in.remark() == null || in.remark().isBlank()) ? null : in.remark().trim();
        if (RequestWorkflow.remarkRequired(to) && remark == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A remark is required when moving to " + to);
        }

        guards.forEach(g -> g.beforeTransition(request, from, to));

        request.changeStatus(to);
        historyRepository.save(new StatusHistory(
                request, from, to, users.getReferenceById(current.id()), remark));

        guards.forEach(g -> g.afterTransition(request, from, to));
        return TestRequestResponse.from(requests.saveAndFlush(request));
    }

    @Transactional(readOnly = true)
    public List<StatusHistoryResponse> history(Long id, CurrentUser current) {
        access.loadVisible(id, current);
        return historyRepository.findByRequestIdOrderByChangedAtAscIdAsc(id).stream()
                .map(StatusHistoryResponse::from)
                .toList();
    }

    @Transactional
    public TestRequestResponse assign(Long id, AssignEngineerRequest in, CurrentUser current) {
        TestRequest request = access.loadVisible(id, current);
        if (RequestWorkflow.isTerminal(request.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot assign an engineer to a " + request.getStatus() + " request");
        }
        AppUser engineer = users.findWithOrganizationById(in.engineerId())
                .filter(AppUser::isEnabled)
                .filter(u -> u.getApprovalStatus() == ApprovalStatus.APPROVED)
                .filter(u -> u.getRole() == Role.ENGINEER)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Engineer not found"));

        request.assignEngineer(engineer);
        return TestRequestResponse.from(requests.saveAndFlush(request));
    }
}