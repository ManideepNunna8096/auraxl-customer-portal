package com.auraxl.portal.labnote;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LabNoteRepository extends JpaRepository<LabNote, Long> {

    @EntityGraph(attributePaths = "author")
    List<LabNote> findByRequestIdOrderByCreatedAtDescIdDesc(Long requestId);

    @EntityGraph(attributePaths = "author")
    List<LabNote> findByRequestIdAndCustomerVisibleTrueOrderByCreatedAtDescIdDesc(Long requestId);
}