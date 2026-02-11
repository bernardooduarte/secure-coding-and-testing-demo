package com.bernardo_duarte.secure_coding_and_testing_demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void enviarAlertaSeguranca(String para, String usuario, String ip) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(para);
        message.setSubject("⚠️ ALERTA CRÍTICO: Tentativa de Acesso ADMIN");
        message.setText("Uma tentativa de login falhou para a conta ADMIN: " + usuario +
                "\nOrigem (IP): " + ip +
                "\n\nSe não foi você, verifique os logs imediatamente.");

        mailSender.send(message);
    }
}