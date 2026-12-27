package com.auraxl.portal.attachment;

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
@Table(name = "attachment")
public class Attachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, updatable = false)
    private TestRequest request;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12, updatable = false)
    private AttachmentCategory category;

    @Column(name = "original_name", nullable = false, length = 255, updatable = false)
    private String originalName;

    @Column(name = "content_type", nullable = false, length = 100, updatable = false)
    private String contentType;

    @Column(name = "size_bytes", nullable = false, updatable = false)
    private long sizeBytes;

    @Column(name = "storage_key", nullable = false, length = 80, updatable = false, unique = true)
    private String storageKey;

    @Column(nullable = false, length = 64, updatable = false)
    private String sha256;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false, updatable = false)
    private AppUser uploadedBy;

    @Column(nullable = false)
    private boolean removed;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Attachment() {
        // required by JPA
    }

    public Attachment(TestRequest request, AttachmentCategory category, String originalName,
                      String contentType, long sizeBytes, String storageKey, String sha256,
                      AppUser uploadedBy) {
        this.request = request;
        this.category = category;
        this.originalName = originalName;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.storageKey = storageKey;
        this.sha256 = sha256;
        this.uploadedBy = uploadedBy;
    }

    public void markRemoved() { this.removed = true; }

    public Long getId() { return id; }
    public TestRequest getRequest() { return request; }
    public AttachmentCategory getCategory() { return category; }
    public String getOriginalName() { return originalName; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getStorageKey() { return storageKey; }
    public String getSha256() { return sha256; }
    public AppUser getUploadedBy() { return uploadedBy; }
    public boolean isRemoved() { return removed; }
    public Instant getCreatedAt() { return createdAt; }
}
