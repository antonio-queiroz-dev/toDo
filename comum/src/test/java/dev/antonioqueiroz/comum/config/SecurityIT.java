package dev.antonioqueiroz.comum.config;

import dev.antonioqueiroz.comum.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração da camada de segurança.
 *
 * Verifica que rotas que NÃO estão na lista de permitAll exigem autenticação.
 * O SecurityFilterChain roda antes do controller, então uma rota protegida é
 * barrada mesmo que o endpoint nem exista — a barreira é da segurança, não do MVC.
 *
 * Quando você criar um endpoint protegido de verdade (ex.: GET /me), adicione
 * aqui um teste do caminho feliz: gerar um token válido e confirmar 200.
 */
class SecurityIT extends AbstractIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void rotaProtegida_semToken_retorna403() throws Exception {
        mockMvc.perform(get("/qualquer-rota-protegida"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rotaProtegida_tokenInvalido_retorna403() throws Exception {
        // o filtro tenta validar, falha (JwtException), segue sem autenticação;
        // a segurança então barra a requisição anônima.
        mockMvc.perform(get("/qualquer-rota-protegida")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token.totalmente.invalido"))
                .andExpect(status().isForbidden());
    }
}
