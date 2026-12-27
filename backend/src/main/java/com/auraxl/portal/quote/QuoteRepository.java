package com.auraxl.portal.quote;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    @EntityGraph(attributePaths = "createdBy")
    List<Quote> findByRequestIdOrderByIdDesc(Long requestId);

    List<Quote> findByRequestIdAndStatus(Long requestId, QuoteStatus status);

    Optional<Quote> findFirstByRequestIdAndStatusOrderByIdDesc(Long requestId, QuoteStatus status);
}