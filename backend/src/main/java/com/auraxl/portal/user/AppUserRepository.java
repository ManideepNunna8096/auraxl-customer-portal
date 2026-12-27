package com.auraxl.portal.user;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    boolean existsByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = "organization")
    Optional<AppUser> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = "organization")
    Optional<AppUser> findWithOrganizationById(Long id);

    @EntityGraph(attributePaths = "organization")
    List<AppUser> findAllByOrderByFullNameAsc();

    @EntityGraph(attributePaths = "organization")
    List<AppUser> findByRoleAndEnabledTrueAndApprovalStatusOrderByFullNameAsc(
            Role role, ApprovalStatus approvalStatus);
}