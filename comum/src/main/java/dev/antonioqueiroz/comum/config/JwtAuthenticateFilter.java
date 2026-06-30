package dev.antonioqueiroz.comum.config;

import dev.antonioqueiroz.comum.user.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Header;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticateFilter extends OncePerRequestFilter {


    private final JwtService jwtService;

    public JwtAuthenticateFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    private static final String BEARER_PREFIX = "Bearer ";


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String header = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (header != null && header.startsWith(BEARER_PREFIX)) {
                authenticate(header.substring(BEARER_PREFIX.length()));
            }
            filterChain.doFilter(request,response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void authenticate(String token) {
        try {
            Claims claims = jwtService.parseToken(token);
            UUID userId = jwtService.extractUserId(claims);
            Role role = jwtService.extractRole(claims);

            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
            var auth = new UsernamePasswordAuthenticationToken(userId, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);


        } catch (JwtException jwtException) {
            // Token inválido/expirado: segue sem autenticação. Spring Security responde 401 nos endpoints protegidos.
        }
    }
}
