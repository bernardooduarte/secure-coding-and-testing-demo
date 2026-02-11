package com.bernardo_duarte.secure_coding_and_testing_demo.controller;

import com.bernardo_duarte.secure_coding_and_testing_demo.dto.UserRequestDTO;
import com.bernardo_duarte.secure_coding_and_testing_demo.model.User;
import com.bernardo_duarte.secure_coding_and_testing_demo.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public User registrar(@Valid @RequestBody UserRequestDTO dto) {
        return authService.registrar(dto);
    }
}