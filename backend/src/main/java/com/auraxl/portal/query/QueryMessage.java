package com.auraxl.portal.query;

import com.auraxl.portal.attachment.Attachment;
import com.auraxl.portal.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "query_message")
public class QueryMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "thread_id", nullable = false, updatable = false)
    private QueryThread thread;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false, updatable = false)
    private AppUser author;

    @Column(nullable = false, length = 2000, updatable = false)
    private String body;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attachment_id", updatable = false)
    private Attachment attachment;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected QueryMessage() {
        // required by JPA
    }

    public QueryMessage(QueryThread thread, AppUser author, String body, Attachment attachment) {
        this.thread = thread;
        this.author = author;
        this.body = body;
        this.attachment = attachment;
    }

    public Long getId() { return id; }
    public QueryThread getThread() { return thread; }
    public AppUser getAuthor() { return author; }
    public String getBody() { return body; }
    public Attachment getAttachment() { return attachment; }
    public Instant getCreatedAt() { return createdAt; }
}