package com.auraxl.portal.attachment;

import com.auraxl.portal.request.RequestStatus;
import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.request.TransitionGuard;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AttachmentTransitionGuard implements TransitionGuard {

    private final AttachmentRepository attachments;

    public AttachmentTransitionGuard(AttachmentRepository attachments) {
        this.attachments = attachments;
    }

    @Override
    public void beforeTransition(TestRequest request, RequestStatus from, RequestStatus to) {
        if (to == RequestStatus.REPORT_DELIVERED && !attachments
                .existsByRequestIdAndCategoryAndRemovedFalse(request.getId(), AttachmentCategory.REPORT)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Upload the test report before marking it as delivered");
        }
    }
}