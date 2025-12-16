package com.service.securetask.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.service.securetask.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserName(String username);
    boolean existsByUserName(String username);
}

