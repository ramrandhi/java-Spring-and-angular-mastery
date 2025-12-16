package com.service.securetask.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.service.securetask.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long>{

	Optional<Role> findByName(String string);

}
