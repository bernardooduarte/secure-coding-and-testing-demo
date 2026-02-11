package com.bernardo_duarte.secure_coding_and_testing_demo.service;

import com.bernardo_duarte.secure_coding_and_testing_demo.dto.UserRequestDTO;
import com.bernardo_duarte.secure_coding_and_testing_demo.model.User;
import com.bernardo_duarte.secure_coding_and_testing_demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registrar(UserRequestDTO dto) {
        User novoUsuario = new User();
        novoUsuario.setUsername(dto.getUsername());
        novoUsuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        novoUsuario.setRole(User.Role.ROLE_USER);
        return userRepository.save(novoUsuario);
    }
}
