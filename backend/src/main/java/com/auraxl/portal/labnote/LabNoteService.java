package com.auraxl.portal.labnote;

import com.auraxl.portal.request.RequestAccess;
import com.auraxl.portal.request.RequestWorkflow;
import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.security.CurrentUser;
import com.auraxl.portal.user.AppUserRepository;
import com.auraxl.portal.user.Role;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LabNoteService {

    private final LabNoteRepository notes;
    private final RequestAccess access;
    private final AppUserRepository users;

    public LabNoteService(LabNoteRepository notes, RequestAccess access, AppUserRepository users) {
        this.notes = notes;
        this.access = access;
        this.users = users;
    }

    @Transactional
    public LabNoteResponse add(Long requestId, AddLabNoteRequest in, CurrentUser current) {
        TestRequest request = access.loadActionable(requestId, current);
        if (RequestWorkflow.isTerminal(request.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Notes cannot be added to a " + request.getStatus() + " request");
        }
        LabNote note = new LabNote(request, users.getReferenceById(current.id()),
                in.type(), in.body().trim(), in.customerVisible());
        return LabNoteResponse.from(notes.save(note));
    }

    @Transactional(readOnly = true)
    public List<LabNoteResponse> list(Long requestId, CurrentUser current) {
        access.loadVisible(requestId, current);
        List<LabNote> result = current.role() == Role.CUSTOMER
                ? notes.findByRequestIdAndCustomerVisibleTrueOrderByCreatedAtDescIdDesc(requestId)
                : notes.findByRequestIdOrderByCreatedAtDescIdDesc(requestId);
        return result.stream().map(LabNoteResponse::from).toList();
    }
}