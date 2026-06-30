package dev.antonioqueiroz.comum.auth;

import dev.antonioqueiroz.comum.config.JwtService;
import dev.antonioqueiroz.comum.exception.EmailAlreadyExistsException;
import dev.antonioqueiroz.comum.exception.InvalidCredentialsException;
import dev.antonioqueiroz.comum.user.Role;
import dev.antonioqueiroz.comum.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import dev.antonioqueiroz.comum.user.User;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    JwtService jwtService;

    @InjectMocks
    AuthService authService;


    @Test
    void register_emailNovo_salvaERetornaToken() {
        when(userRepository.existsByEmail("ana@x.com")).thenReturn(false);
        when(passwordEncoder.encode("senha124")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken(any(), any())).thenReturn("fake.jwt.token");

        RegisterResponse res = authService.register(
                new RegisterRequest("Ana", "ana@x.com", "senha1234"));

        assertThat(res.token()).isEqualTo("fake.jwt.token");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_emailDuplicado_lancaEmailAlreadyExists() {
        when(userRepository.existsByEmail("ja@existe.com")).thenReturn(true);
        // quando chamar userRepository.existsByEmail("ja@existe.com") retorna true

        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("Ana", "ja@existe.com", "senha1234")))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_credenciaisOk_retornaToken() {
        User user = new User("ana", "ana@x.com", "HASH", Role.USER);

        when(userRepository.findByEmail("ana@x.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senha1234", "HASH")).thenReturn(true);
        when(jwtService.generateToken(any(), any())).thenReturn("fake.jwt.token");

        LoginResponse loginResponse = authService.login(new LoginRequest("ana@x.com", "senha1234"));

        assertThat(loginResponse.token()).isEqualTo("fake.jwt.token");
    }

    @Test
    void login_usuarioInexistente_lancaInvalidCredentials() {
        when(userRepository.findByEmail("nao@existe.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(
                new LoginRequest("nao@existe.com", "x")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_senhaErrada_lancaInvalidCredentials() {
        User user = new User("Ana", "ana@x.com", "HASH", Role.USER);
        when(userRepository.findByEmail("ana@x.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("errada", "HASH")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(
                new LoginRequest("ana@x.com", "errada")))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
