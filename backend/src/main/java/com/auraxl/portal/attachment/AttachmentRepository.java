package com.auraxl.portal.attachment;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    @EntityGraph(attributePaths = "uploadedBy")
    List<Attachment> findByRequestIdAndRemovedFalseOrderByCreatedAtDescIdDesc(Long requestId);

    @EntityGraph(attributePaths = "uploadedBy")
    Optional<Attachment> findByIdAndRequestIdAndRemovedFalse(Long id, Long requestId);

    boolean existsByRequestIdAndCategoryAndRemovedFalse(Long requestId, AttachmentCategory category);
}