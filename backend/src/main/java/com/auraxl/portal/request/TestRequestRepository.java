package com.auraxl.portal.request;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface TestRequestRepository
        extends JpaRepository<TestRequest, Long>, JpaSpecificationExecutor<TestRequest> {

    @Query(value = "select nextval('request_no_seq')", nativeQuery = true)
    long nextRequestSequence();

    @Override
    @EntityGraph(attributePaths = {"organization", "engineer"})
    Page<TestRequest> findAll(Specification<TestRequest> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"organization", "createdBy", "engineer"})
    Optional<TestRequest> findDetailedById(Long id);
}