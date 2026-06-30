package dev.antonioqueiroz.comum.auth;

public record LoginResponse(String token, String userName, String email) {
}
