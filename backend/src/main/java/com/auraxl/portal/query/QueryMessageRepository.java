package com.auraxl.portal.query;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QueryMessageRepository extends JpaRepository<QueryMessage, Long> {

    @EntityGraph(attributePaths = {"author", "attachment"})
    List<QueryMessage> findByThreadIdOrderByCreatedAtAscIdAsc(Long threadId);
}