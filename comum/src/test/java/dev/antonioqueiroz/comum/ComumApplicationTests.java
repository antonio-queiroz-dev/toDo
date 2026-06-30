package dev.antonioqueiroz.comum;

import org.junit.jupiter.api.Test;

/**
 * Smoke test: sobe o contexto inteiro do Spring (todos os beans, segurança,
 * JPA, Flyway) contra um PostgreSQL real via Testcontainers.
 *
 * Se algum bean estiver mal configurado — faltando @Component, construtor com
 * parâmetro que não é bean, referência circular — este teste falha aqui, antes
 * de você descobrir rodando a aplicação na mão. "Compila" não garante "sobe";
 * é este teste que garante "sobe".
 */
class ComumApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
        // vazio de propósito: o sucesso é o contexto subir sem explodir.
    }

}
