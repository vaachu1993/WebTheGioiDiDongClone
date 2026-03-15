package com.example.webbanhangthegioididong.config;

import com.example.webbanhangthegioididong.model.Role;
import com.example.webbanhangthegioididong.repository.IRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class RoleInitializer {

    private final IRoleRepository roleRepository;

    @Bean
    public CommandLineRunner initRoles() {
        return args -> {
            createRoleIfNotFound("ADMIN", "Administrator with full access");
            createRoleIfNotFound("USER", "Regular user");
            createRoleIfNotFound("MANAGER", "Manager with product management access");
        };
    }

    private void createRoleIfNotFound(String name, String description) {
        Role role = roleRepository.findByName(name);
        if (role == null) {
            role = new Role();
            role.setName(name);
            role.setDescription(description);
            roleRepository.save(role);
        }
    }
}

