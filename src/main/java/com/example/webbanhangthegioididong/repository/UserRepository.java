package com.example.webbanhangthegioididong.repository;

import com.example.webbanhangthegioididong.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
}
