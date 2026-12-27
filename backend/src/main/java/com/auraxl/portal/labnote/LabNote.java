package com.auraxl.portal.labnote;

import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "lab_note")
public class LabNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, updatable = false)
    private TestRequest request;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false, updatable = false)
    private AppUser author;

    @Enumerated(EnumType.STRING)
    @Column(name = "note_type", nullable = false, length = 10, updatable = false)
    private LabNoteType type;

    @Column(nullable = false, length = 2000, updatable = false)
    private String body;

    @Column(name = "customer_visible", nullable = false, updatable = false)
    private boolean customerVisible;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected LabNote() {
        // required by JPA
    }

    public LabNote(TestRequest request, AppUser author, LabNoteType type,
                   String body, boolean customerVisible) {
        this.request = request;
        this.author = author;
        this.type = type;
        this.body = body;
        this.customerVisible = customerVisible;
    }

    public Long getId() { return id; }
    public AppUser getAuthor() { return author; }
    public LabNoteType getType() { return type; }
    public String getBody() { return body; }
    public boolean isCustomerVisible() { return customerVisible; }
    public Instant getCreatedAt() { return createdAt; }
}