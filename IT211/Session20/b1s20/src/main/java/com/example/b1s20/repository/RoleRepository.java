package com.example.b1s20.repository;

import com.example.b1s20.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    // optionally add findByName if needed
}