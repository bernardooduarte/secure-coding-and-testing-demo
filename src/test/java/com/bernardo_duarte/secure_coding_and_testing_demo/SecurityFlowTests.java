package com.bernardo_duarte.secure_coding_and_testing_demo;

import com.bernardo_duarte.secure_coding_and_testing_demo.model.User;
import com.bernardo_duarte.secure_coding_and_testing_demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityFlowTests {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder encoder;
    @MockitoBean
    private JavaMailSender mailSender;

    @BeforeEach
    void setUp() {
        users.deleteAll();
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(encoder.encode("senha-admin"));
        admin.setRole(User.Role.ROLE_ADMIN);
        users.save(admin);
    }

    private ResultActions registrar(String json) throws Exception {
        return mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void cadastroNaoDevolveSenhaNemAceitaPapelEnviadoPeloCliente() throws Exception {
        registrar("{\"username\":\"ana\",\"password\":\"segredo1\",\"role\":\"ROLE_ADMIN\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.role").value("ROLE_USER"));

        assertThat(users.findByUsername("ana").orElseThrow().getPassword()).startsWith("$2");
        mvc.perform(get("/admin").with(httpBasic("ana", "segredo1"))).andExpect(status().isForbidden());
    }

    @Test
    void nomeDoAdminNaoPodeSerCadastradoDeNovo() throws Exception {
        registrar("{\"username\":\"admin\",\"password\":\"segredo1\"}").andExpect(status().isConflict());

        mvc.perform(get("/admin").with(httpBasic("admin", "senha-admin"))).andExpect(status().isOk());
    }

    @Test
    void senhaCurtaERecusada() throws Exception {
        registrar("{\"username\":\"ana\",\"password\":\"123\"}").andExpect(status().isBadRequest());
    }

    @Test
    void falhaDeLoginDoAdminEnviaAlerta() throws Exception {
        mvc.perform(get("/admin").with(httpBasic("admin", "errada"))).andExpect(status().isUnauthorized());

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void falhaDeLoginDeUsuarioInexistenteNaoEnviaAlerta() throws Exception {
        mvc.perform(get("/admin").with(httpBasic("ninguem", "errada"))).andExpect(status().isUnauthorized());

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void erroNoEmailNaoMudaARespostaDoLogin() throws Exception {
        doThrow(new MailSendException("fora do ar")).when(mailSender).send(any(SimpleMailMessage.class));

        mvc.perform(get("/admin").with(httpBasic("admin", "errada"))).andExpect(status().isUnauthorized());
    }
}
