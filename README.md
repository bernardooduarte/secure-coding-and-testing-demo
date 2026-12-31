# 🛡️ Secure Coding and Testing Demo

Este projeto é uma demonstração de práticas recomendadas de **Segurança Ativa**, **Auditoria de Eventos** e **Observabilidade** em uma aplicação Java com Spring Boot 4. O foco principal é o monitoramento de tentativas de acesso indevido e a resposta automática a incidentes.

## 🚀 Tecnologias Utilizadas

* **Java 17** ou superior e **Spring Boot 4**
* **Spring Security**: Autenticação e Autorização.
* **Spring Data JPA**: Persistência com **PostgreSQL**.
* **Logback + Logstash Encoder**: Geração de logs estruturados em JSON.
* **Spring Mail**: Alertas em tempo real.

---

## 🔒 Funcionalidades de Segurança

### 1. Auditoria Estruturada (JSON Logs) 🤖

Diferente de logs comuns em texto, este projeto utiliza o `Logstash Encoder` para gerar logs em formato **JSON**. Isso permite que ferramentas como **ELK Stack (Elasticsearch, Logstash, Kibana)** ou **Splunk** indexem os dados para criar dashboards de segurança.

**Exemplo de log gerado:**

```json
{
  "@timestamp": "2026-02-11T19:49:41.333Z",
  "level": "WARN",
  "logger_name": "SECURITY_AUDIT",
  "message": "FALHA_LOGIN",
  "usuario_tentativa": "bernardo",
  "ip_origem": "0:0:0:0:0:0:0:1"
}
```

### 2. Contexto de Diagnóstico Mapeado (MDC) 🗺️

Utilizamos o **MDC (Mapped Diagnostic Context)** para rastrear o IP de origem e o nome de usuário em cada evento de falha, garantindo que essas informações sejam propagadas corretamente nos logs sem "sujar" a mensagem principal.

### 3. Alertas Críticos para Contas ADMIN 📧

Implementamos um sistema de vigilância que:

1. Detecta falhas de login.
2. Consulta o banco de dados para verificar se o alvo é um **ADMIN**.
3. Dispara um e-mail de alerta imediato com os detalhes da tentativa (IP e Horário) protegido por um bloco `try-catch` para garantir a resiliência do sistema.

---

## 🛠️ Como Executar

1. **Clone o repositório:**
```bash
git clone https://github.com/bernardooduarte/secure-coding-and-testing-demo.git
```
2. **Configure o Banco de Dados:** Crie o banco no PostgreSQL e defina `DB_PASSWORD`. As demais variáveis estão em `.env.example`.
3. **Configure o E-mail:** Defina `MAIL_USERNAME`, `MAIL_PASSWORD` e `ALERT_RECIPIENT`. Sem destinatário, o alerta fica só no log. Nunca grave credenciais no repositório.
4. **Execute a aplicação:**
```bash
mvn spring-boot:run
```

## 🧪 Testes

```bash
mvn test
```

Usam banco H2 em memória e e-mail simulado; não precisam de PostgreSQL nem de SMTP.

## 📈 Próximos Passos

* [ ] Implementar **Rate Limiting** para bloquear IPs após 5 tentativas falhas.
* [ ] Adicionar suporte a **MFA (Multi-Factor Authentication)**.
* [ ] Integrar com um dashboard real no Kibana.

---

**Desenvolvido por Bernardo Duarte** 👨‍💻

---
