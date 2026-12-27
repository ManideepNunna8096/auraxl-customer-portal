package com.auraxl.portal.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    Optional<Organization> findByName(String name);

    Optional<Organization> findByNameIgnoreCase(String name);

    Optional<Organization> findFirstByTypeOrderByIdAsc(OrganizationType type);
}