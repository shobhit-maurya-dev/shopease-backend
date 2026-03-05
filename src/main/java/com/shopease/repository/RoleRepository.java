package com.shopease.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopease.model.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
}