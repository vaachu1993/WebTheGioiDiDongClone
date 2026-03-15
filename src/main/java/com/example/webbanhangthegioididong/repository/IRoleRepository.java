package com.example.webbanhangthegioididong.repository;

import com.example.webbanhangthegioididong.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRoleRepository extends JpaRepository<Role, Long>{
    Role findRoleById(Long id);
    Role findByName(String name);
}