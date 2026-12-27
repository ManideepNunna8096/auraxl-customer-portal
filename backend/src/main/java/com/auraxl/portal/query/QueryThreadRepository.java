package com.auraxl.portal.query;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface QueryThreadRepository
        extends JpaRepository<QueryThread, Long>, JpaSpecificationExecutor<QueryThread> {

    @EntityGraph(attributePaths = {"request", "createdBy"})
    List<QueryThread> findByRequestIdOrderByLastActivityAtDesc(Long requestId);

    @EntityGraph(attributePaths = {"request", "createdBy"})
    Optional<QueryThread> findByIdAndRequestId(Long id, Long requestId);

    @Override
    @EntityGraph(attributePaths = {"request", "createdBy"})
    Page<QueryThread> findAll(Specification<QueryThread> spec, Pageable pageable);
}