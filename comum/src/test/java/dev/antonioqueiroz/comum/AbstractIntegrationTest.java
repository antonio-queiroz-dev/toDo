package dev.antonioqueiroz.comum;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

/**
 * Classe base para testes de integração.
 *
 * Estenda esta classe e escreva seus @Test — ela já sobe o contexto completo,
 * um PostgreSQL via Testcontainers (Flyway roda as migrations) e configura o
 * MockMvc para chamar os endpoints.
 *
 * Exemplo:
 * <pre>
 * class AuthIT extends AbstractIntegrationTest {
 *     {@code @Autowired} MockMvc mockMvc;
 *
 *     {@code @Test}
 *     void registra() throws Exception {
 *         mockMvc.perform(post("/auth/register")...).andExpect(status().isCreated());
 *     }
 * }
 * </pre>
 *
 * Convenção: nomeie os testes de integração com sufixo *IT (rodam no `mvn verify`
 * via failsafe). Use *Test para testes unitários puros (rodam no `mvn test`).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class AbstractIntegrationTest {
}
