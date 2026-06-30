package dev.antonioqueiroz.comum.auth;

import dev.antonioqueiroz.comum.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração do fluxo de autenticação ponta a ponta:
 * requisição HTTP -> controller -> service -> repository -> PostgreSQL real (Testcontainers).
 *
 * Cada teste usa um e-mail diferente para não colidir com o anterior — o banco
 * é compartilhado por todos os testes que sobem o mesmo contexto.
 */
class AuthControllerIT extends AbstractIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void register_dadosValidos_retorna201ComToken() throws Exception {
        String body = """
                {"username":"Ana","email":"ana@x.com","password":"senha1234"}
                """;

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("ana@x.com"));
    }

    @Test
    void register_emailDuplicado_retorna409() throws Exception {
        String body = """
                {"username":"Bia","email":"bia@x.com","password":"senha1234"}
                """;

        // primeiro cadastro: ok
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        // segundo cadastro com o mesmo e-mail: conflito
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void register_dadosInvalidos_retorna400ComErrosDeValidacao() throws Exception {
        // senha com menos de 8 caracteres e e-mail malformado
        String body = """
                {"username":"Cris","email":"nao-eh-email","password":"123"}
                """;

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").isNotEmpty())
                .andExpect(jsonPath("$.errors.password").isNotEmpty());
    }

    @Test
    void login_aposRegistrar_retorna200ComToken() throws Exception {
        String register = """
                {"username":"Duda","email":"duda@x.com","password":"senha1234"}
                """;
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register))
                .andExpect(status().isCreated());

        String login = """
                {"email":"duda@x.com","password":"senha1234"}
                """;
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void login_senhaErrada_retorna401() throws Exception {
        String register = """
                {"username":"Eva","email":"eva@x.com","password":"senha1234"}
                """;
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register))
                .andExpect(status().isCreated());

        String login = """
                {"email":"eva@x.com","password":"senha-errada"}
                """;
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_usuarioInexistente_retorna401() throws Exception {
        String login = """
                {"email":"ninguem@x.com","password":"senha1234"}
                """;
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login))
                .andExpect(status().isUnauthorized());
    }
}
