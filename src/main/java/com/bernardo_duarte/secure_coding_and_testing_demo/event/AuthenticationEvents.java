package com.bernardo_duarte.secure_coding_and_testing_demo.event;

import com.bernardo_duarte.secure_coding_and_testing_demo.model.User;
import com.bernardo_duarte.secure_coding_and_testing_demo.repository.UserRepository;
import com.bernardo_duarte.secure_coding_and_testing_demo.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationEvents {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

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
            }
        });
        MDC.clear();
    }
}