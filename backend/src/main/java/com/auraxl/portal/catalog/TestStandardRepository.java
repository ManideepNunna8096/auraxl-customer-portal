package com.auraxl.portal.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestStandardRepository extends JpaRepository<TestStandard, Long> {

    List<TestStandard> findByActiveTrueOrderByCodeAscTitleAsc();
}