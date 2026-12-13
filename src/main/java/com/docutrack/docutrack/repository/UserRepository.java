package com.docutrack.docutrack.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docutrack.docutrack.model.Role;
import com.docutrack.docutrack.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRoleInOrderByFullNameAsc(List<Role> roles);
}