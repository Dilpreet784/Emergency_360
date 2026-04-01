package com.emergency360.repository;

import com.emergency360.entity.User;
import com.emergency360.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Find user by email (used for login). */
    Optional<User> findByEmail(String email);

    /** Check duplicate email on registration. */
    boolean existsByEmail(String email);

    /** List all users with a given role. */
    List<User> findByRole(Role role);
}
