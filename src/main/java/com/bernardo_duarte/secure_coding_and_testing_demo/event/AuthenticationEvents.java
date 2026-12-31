package com.bernardo_duarte.secure_coding_and_testing_demo.event;

import com.bernardo_duarte.secure_coding_and_testing_demo.model.User;
import com.bernardo_duarte.secure_coding_and_testing_demo.repository.UserRepository;
import com.bernardo_duarte.secure_coding_and_testing_demo.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.mail.MailException;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationEvents {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Value("${app.security.alert-recipient}")
    private String destinatarioAlerta;

    private static final Logger logger = LoggerFactory.getLogger("SECURITY_AUDIT");

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent failure) {
        String username = failure.getAuthentication().getName();
        WebAuthenticationDetails details = (WebAuthenticationDetails) failure.getAuthentication().getDetails();
        String remoteAddress = details.getRemoteAddress();

        MDC.put("ip_origem", remoteAddress);
        MDC.put("usuario_tentativa", username);

        logger.warn("FALHA_LOGIN");

        userRepository.findByUsername(username).ifPresent(user -> {
            if (user.getRole() == User.Role.ROLE_ADMIN) {
                logger.error("ALERTA CRÍTICO: Tentativa em conta ADMIN!");
                enviarAlerta(username, remoteAddress);
            }
        });
        MDC.clear();
    }

    private void enviarAlerta(String username, String ip) {
        if (destinatarioAlerta.isBlank()) {
            return;
        }
        // Falha no e-mail não pode mudar a resposta do login.
        try {
            emailService.enviarAlertaSeguranca(destinatarioAlerta, username, ip);
        } catch (MailException e) {
            logger.error("FALHA_ENVIO_ALERTA", e);
        }
    }
}