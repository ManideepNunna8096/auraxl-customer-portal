package com.auraxl.portal.query;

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
@Table(name = "query_thread")
public class QueryThread {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, updatable = false)
    private TestRequest request;

    @Column(nullable = false, length = 150, updatable = false)
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private QueryStatus status = QueryStatus.OPEN;

    @Column(nullable = false)
    private boolean escalated;

    @Column(name = "escalated_at")
    private Instant escalatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private AppUser createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "last_activity_at", nullable = false)
    private Instant lastActivityAt = Instant.now();

    @Column(name = "message_count", nullable = false)
    private int messageCount;

    protected QueryThread() {
        // required by JPA
    }

    public QueryThread(TestRequest request, String subject, AppUser createdBy) {
        this.request = request;
        this.subject = subject;
        this.createdBy = createdBy;
    }

    /** A customer message puts the ball in the staff's court. */
    public void customerReplied(Instant now) {
        this.status = QueryStatus.OPEN;
        this.lastActivityAt = now;
        this.messageCount++;
    }

    /** A staff message waits for the customer; an admin reply also clears the escalation. */
    public void staffReplied(Instant now, boolean byAdmin) {
        this.status = QueryStatus.ANSWERED;
        this.lastActivityAt = now;
        this.messageCount++;
        if (byAdmin) {
            this.escalated = false;
        }
    }

    public void resolve(Instant now) {
        this.status = QueryStatus.RESOLVED;
        this.lastActivityAt = now;
    }

    public void escalate(Instant now) {
        this.escalated = true;
        this.escalatedAt = now;
    }

    public Long getId() { return id; }
    public TestRequest getRequest() { return request; }
    public String getSubject() { return subject; }
    public QueryStatus getStatus() { return status; }
    public boolean isEscalated() { return escalated; }
    public Instant getEscalatedAt() { return escalatedAt; }
    public AppUser getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastActivityAt() { return lastActivityAt; }
    public int getMessageCount() { return messageCount; }
}