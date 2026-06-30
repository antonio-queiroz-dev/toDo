package dev.antonioqueiroz.comum.config;

import dev.antonioqueiroz.comum.user.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class JwtServiceTest {

    private final JwtProperties properties =
            new JwtProperties("uma-chave-de-teste-bem-longa-com-mais-de-32-bytes",60);
    private final JwtService jwt = new JwtService(properties);

    @Test
    void gerarEParsear_roundtrip_preservarUserIdERole() {
        UUID id = UUID.randomUUID();

        String token = jwt.generateToken(id, Role.ADMIN);
        Claims claims = jwt.parseToken(token);

        assertThat(jwt.extractUserId(claims)).isEqualTo(id);
        assertThat(jwt.extractRole(claims)).isEqualTo(Role.ADMIN);
    }

    @Test
    void parsear_tokenExpirado_lancaJwtException() {
        JwtService expirado = new JwtService(new JwtProperties(properties.secret(), -1));
        String token = expirado.generateToken(UUID.randomUUID(), Role.USER);

        assertThatThrownBy(() -> expirado.parseToken(token))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void parsear_tokenAdulterado_lancaJwtExcpetion() {
        String token = jwt.generateToken(UUID.randomUUID(), Role.USER);
        String adulterado = token.substring(0, token.length() - 2) + "xx";

        assertThatThrownBy(() -> jwt.parseToken(adulterado))
                .isInstanceOf(JwtException.class);
    }
}
