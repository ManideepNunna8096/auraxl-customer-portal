package com.auraxl.portal.query;

import com.auraxl.portal.attachment.Attachment;
import com.auraxl.portal.attachment.AttachmentCategory;
import com.auraxl.portal.attachment.AttachmentRepository;
import com.auraxl.portal.common.PageResponse;
import com.auraxl.portal.request.RequestAccess;
import com.auraxl.portal.request.RequestWorkflow;
import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.security.CurrentUser;
import com.auraxl.portal.user.AppUser;
import com.auraxl.portal.user.AppUserRepository;
import com.auraxl.portal.user.Role;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QueryService {

    private static final Duration OVERDUE_AFTER = Duration.ofHours(24);

    private static final Set<AttachmentCategory> REFERENCEABLE = EnumSet.of(
            AttachmentCategory.SPEC_SHEET, AttachmentCategory.DRAWING,
            AttachmentCategory.TEST_PLAN, AttachmentCategory.OTHER);

    private final QueryThreadRepository threads;
    private final QueryMessageRepository messages;
    private final AttachmentRepository attachments;
    private final RequestAccess access;
    private final AppUserRepository users;

    public QueryService(QueryThreadRepository threads, QueryMessageRepository messages,
                        AttachmentRepository attachments, RequestAccess access,
                        AppUserRepository users) {
        this.threads = threads;
        this.messages = messages;
        this.attachments = attachments;
        this.access = access;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<QueryThreadSummary> list(Long requestId, CurrentUser current) {
        access.loadVisible(requestId, current);
        Instant now = Instant.now();
        return threads.findByRequestIdOrderByLastActivityAtDesc(requestId).stream()
                .map(t -> QueryThreadSummary.from(t, isOverdue(t, now)))
                .toList();
    }

    @Transactional(readOnly = true)
    public QueryThreadDetail get(Long requestId, Long threadId, CurrentUser current) {
        access.loadVisible(requestId, current);
        return detail(findThread(requestId, threadId));
    }

    @Transactional
    public QueryThreadDetail start(Long requestId, StartQueryRequest in, CurrentUser current) {
        TestRequest request = loadForPosting(requestId, current);
        AppUser author = users.getReferenceById(current.id());
        Attachment attachment = resolveAttachment(requestId, in.attachmentId());

        QueryThread thread = threads.save(new QueryThread(request, in.subject().trim(), author));
        addMessage(thread, author, current, in.body(), attachment);
        return detail(thread);
    }

    @Transactional
    public QueryThreadDetail reply(Long requestId, Long threadId, PostMessageRequest in,
                                   CurrentUser current) {
        loadForPosting(requestId, current);
        QueryThread thread = findThread(requestId, threadId);
        Attachment attachment = resolveAttachment(requestId, in.attachmentId());

        addMessage(thread, users.getReferenceById(current.id()), current, in.body(), attachment);
        return detail(thread);
    }

    @Transactional
    public QueryThreadDetail resolve(Long requestId, Long threadId, CurrentUser current) {
        loadForPosting(requestId, current);
        QueryThread thread = findThread(requestId, threadId);
        if (thread.getStatus() == QueryStatus.RESOLVED) {
            throw conflict("This thread is already resolved");
        }
        thread.resolve(Instant.now());
        return detail(thread);
    }

    @Transactional
    public QueryThreadDetail escalate(Long requestId, Long threadId, CurrentUser current) {
        loadForPosting(requestId, current);
        QueryThread thread = findThread(requestId, threadId);
        if (thread.getStatus() != QueryStatus.OPEN) {
            throw conflict("Only a thread that is waiting for a reply can be escalated");
        }
        if (thread.isEscalated()) {
            throw conflict("This thread is already escalated");
        }
        thread.escalate(Instant.now());
        return detail(thread);
    }

    @Transactional(readOnly = true)
    public PageResponse<QueryThreadSummary> inbox(CurrentUser current, QueryStatus status,
                                                  Boolean escalated, int page, int size) {
        Specification<QueryThread> spec = (root, query, cb) -> cb.conjunction();

        if (current.role() == Role.ENGINEER) {
            Long engineerId = current.id();
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("request").get("engineer").get("id"), engineerId));
        }
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (Boolean.TRUE.equals(escalated)) {
            spec = spec.and((root, query, cb) -> cb.and(
                    cb.isTrue(root.get("escalated")),
                    cb.notEqual(root.get("status"), QueryStatus.RESOLVED)));
        }

        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.ASC, "lastActivityAt"));
        Page<QueryThread> result = threads.findAll(spec, pageable);

        Instant now = Instant.now();
        return PageResponse.from(result.map(t -> QueryThreadSummary.from(t, isOverdue(t, now))));
    }

    /** Customers of the company, the assigned engineer and admins may post; other engineers may only read. */
    private TestRequest loadForPosting(Long requestId, CurrentUser current) {
        TestRequest request = access.loadVisible(requestId, current);
        if (RequestWorkflow.isTerminal(request.getStatus())) {
            throw conflict("Queries are read-only on a " + request.getStatus() + " request");
        }
        if (current.role() != Role.CUSTOMER && !access.canAct(request, current)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the assigned engineer or an admin can post queries");
        }
        return request;
    }

    private void addMessage(QueryThread thread, AppUser author, CurrentUser current,
                            String body, Attachment attachment) {
        Instant now = Instant.now();
        messages.save(new QueryMessage(thread, author, body.trim(), attachment));
        if (current.role() == Role.CUSTOMER) {
            thread.customerReplied(now);
        } else {
            thread.staffReplied(now, current.role() == Role.ADMIN);
        }
    }

    private Attachment resolveAttachment(Long requestId, Long attachmentId) {
        if (attachmentId == null) {
            return null;
        }
        return attachments.findByIdAndRequestIdAndRemovedFalse(attachmentId, requestId)
                .filter(a -> REFERENCEABLE.contains(a.getCategory()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "The referenced file was not found on this request or cannot be referenced"));
    }

    private QueryThread findThread(Long requestId, Long threadId) {
        return threads.findByIdAndRequestId(threadId, requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Thread not found"));
    }

    private QueryThreadDetail detail(QueryThread thread) {
        List<QueryMessageResponse> items = messages
                .findByThreadIdOrderByCreatedAtAscIdAsc(thread.getId()).stream()
                .map(QueryMessageResponse::from)
                .toList();
        return new QueryThreadDetail(
                QueryThreadSummary.from(thread, isOverdue(thread, Instant.now())), items);
    }

    private static boolean isOverdue(QueryThread thread, Instant now) {
        return thread.getStatus() == QueryStatus.OPEN
                && thread.getLastActivityAt().isBefore(now.minus(OVERDUE_AFTER));
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}