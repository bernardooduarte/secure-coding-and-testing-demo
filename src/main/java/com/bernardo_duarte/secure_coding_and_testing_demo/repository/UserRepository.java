package com.bernardo_duarte.secure_coding_and_testing_demo.repository;

import com.bernardo_duarte.secure_coding_and_testing_demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    public Optional<User> findByUsername(String username);
}
