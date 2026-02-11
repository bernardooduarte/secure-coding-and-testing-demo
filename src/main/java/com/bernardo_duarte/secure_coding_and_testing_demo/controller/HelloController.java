package com.bernardo_duarte.secure_coding_and_testing_demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/public")
    public String olaPublico() {
        return "Olá, público!";
    }

    @GetMapping("/admin")
    public String olaAdmin(Authentication authentication){
        return "Olá admin! As suas permissões são: " + authentication.getAuthorities();
    }
}
