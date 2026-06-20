package com.cts.safetydesk.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cts.safetydesk.entity.User;
import com.cts.safetydesk.enums.Role;

/**
 * Data access for User. Extending JpaRepository gives us
 * save, findById, findAll, deleteById, etc. for free.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring derives the query from the method name.
    // Used to enforce the unique-email rule before saving.
    Optional<User> findByEmail(String email);
    
    List<User> findByRole(Role role);

    List<User> findByRoleAndSiteId(Role role, Long siteId);

    boolean existsByEmail(String email);
}
