package com.auraxl.portal.attachment;

import com.auraxl.portal.request.RequestAccess;
import com.auraxl.portal.request.RequestStatus;
import com.auraxl.portal.request.RequestWorkflow;
import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.security.CurrentUser;
import com.auraxl.portal.user.AppUserRepository;
import com.auraxl.portal.user.Role;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AttachmentService {

    private static final Set<AttachmentCategory> CUSTOMER_UPLOAD = EnumSet.of(
            AttachmentCategory.SPEC_SHEET, AttachmentCategory.DRAWING,
            AttachmentCategory.TEST_PLAN, AttachmentCategory.OTHER);

    private static final Set<RequestStatus> REPORT_VISIBLE = EnumSet.of(
            RequestStatus.REPORT_DELIVERED, RequestStatus.CLOSED);

    public record Download(String fileName, String contentType, long size, Resource resource) {
    }

    private final AttachmentRepository attachments;
    private final RequestAccess access;
    private final AppUserRepository users;
    private final FileStorage storage;

    public AttachmentService(AttachmentRepository attachments, RequestAccess access,
                             AppUserRepository users, FileStorage storage) {
        this.attachments = attachments;
        this.access = access;
        this.users = users;
        this.storage = storage;
    }

    @Transactional
    public AttachmentResponse upload(Long requestId, AttachmentCategory category,
                                     MultipartFile file, CurrentUser current) {
        TestRequest request = access.loadVisible(requestId, current);

        if (RequestWorkflow.isTerminal(request.getStatus())) {
            throw conflict("Files cannot be added to a " + request.getStatus() + " request");
        }
        if (current.role() == Role.CUSTOMER) {
            if (!CUSTOMER_UPLOAD.contains(category)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Customers cannot upload files in the " + category + " category");
            }
        } else if (!access.canAct(request, current)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the assigned engineer or an admin can upload files");
        }
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The file is empty");
        }

        String fileName = sanitize(file.getOriginalFilename());
        String contentType = FileTypes.detect(fileName, readHeader(file));

        StoredFile stored;
        try (InputStream in = file.getInputStream()) {
            stored = storage.save(requestId, in);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the uploaded file");
        }

        Attachment attachment = new Attachment(request, category, fileName, contentType,
                stored.size(), stored.key(), stored.sha256(), users.getReferenceById(current.id()));
        return AttachmentResponse.from(attachments.save(attachment));
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponse> list(Long requestId, CurrentUser current) {
        TestRequest request = access.loadVisible(requestId, current);
        return attachments.findByRequestIdAndRemovedFalseOrderByCreatedAtDescIdDesc(requestId).stream()
                .filter(a -> isVisible(a, request, current))
                .map(AttachmentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Download download(Long requestId, Long attachmentId, CurrentUser current) {
        TestRequest request = access.loadVisible(requestId, current);
        Attachment attachment = findVisible(attachmentId, request, current);
        return new Download(attachment.getOriginalName(), attachment.getContentType(),
                attachment.getSizeBytes(), storage.load(attachment.getStorageKey()));
    }

    @Transactional
    public AttachmentResponse remove(Long requestId, Long attachmentId, CurrentUser current) {
        TestRequest request = access.loadVisible(requestId, current);
        if (RequestWorkflow.isTerminal(request.getStatus())) {
            throw conflict("Files cannot be removed from a " + request.getStatus() + " request");
        }
        Attachment attachment = findVisible(attachmentId, request, current);

        boolean owner = attachment.getUploadedBy().getId().equals(current.id());
        if (current.role() != Role.ADMIN && !owner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the uploader or an admin can remove this file");
        }
        attachment.markRemoved();
        return AttachmentResponse.from(attachments.saveAndFlush(attachment));
    }

    private Attachment findVisible(Long attachmentId, TestRequest request, CurrentUser current) {
        return attachments.findByIdAndRequestIdAndRemovedFalse(attachmentId, request.getId())
                .filter(a -> isVisible(a, request, current))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found"));
    }

    private boolean isVisible(Attachment attachment, TestRequest request, CurrentUser current) {
        if (current.role() != Role.CUSTOMER) {
            return true;
        }
        return switch (attachment.getCategory()) {
            case RAW_DATA -> false;
            case REPORT -> REPORT_VISIBLE.contains(request.getStatus());
            default -> true;
        };
    }

    private static byte[] readHeader(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return in.readNBytes(8);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the uploaded file");
        }
    }

    /** Keeps only the last path segment and removes control characters. Used for display only. */
    private static String sanitize(String original) {
        String name = original == null ? "" : original.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("\\p{Cntrl}", "").trim();
        if (name.length() > 200) {
            name = name.substring(name.length() - 200);
        }
        if (name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File name is missing");
        }
        return name;
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}