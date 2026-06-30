package dev.antonioqueiroz.comum.auth;

import dev.antonioqueiroz.comum.config.JwtService;
import dev.antonioqueiroz.comum.exception.EmailAlreadyExistsException;
import dev.antonioqueiroz.comum.exception.InvalidCredentialsException;
import dev.antonioqueiroz.comum.user.Role;
import dev.antonioqueiroz.comum.user.User;
import dev.antonioqueiroz.comum.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("E-mail já cadastrado: " + request.email());
        }

        User user = new User(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password()),
                Role.USER
        );

        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getId(),user.getRole());
        return new RegisterResponse(token, user.getName(), user.getEmail());
    }


    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user.getId(), user.getRole());
        return new LoginResponse(token, user.getName(), user.getEmail());
    }
}
