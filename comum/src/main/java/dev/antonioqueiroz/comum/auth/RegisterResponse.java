package dev.antonioqueiroz.comum.auth;

public record RegisterResponse(String token, String userName, String email) {
}
