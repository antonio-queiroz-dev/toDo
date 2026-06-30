package dev.antonioqueiroz.comum.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;


public class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void email_duplicado_mapeiaPara409() {
        var res = handler.handleEmailAlreadyExists(
                new EmailAlreadyExistsException("já existe"));

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(res.getBody().message()).isEqualTo("já existe");
    }


    @Test
    void credenciaisInvalidas_mapeiaPara401() {
        var res = handler.handleInvalidCredentials(new InvalidCredentialsException());
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void excecaoGenerica_mapeiaPara500() {
        var res = handler.handleGeneric(new RuntimeException("boom"));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
