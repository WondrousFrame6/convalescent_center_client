package com.wondrousframe6.convalescent_center_client.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wondrousframe6.convalescent_center_client.util.AuthState;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class AuthService {

    private static final String BASE_URL = "http://localhost:8080/api/auth"; // Убедитесь в правильности URL
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // --- Ключ для проверки подписи JWT ---
    private static final String JWT_SECRET_STRING = "ThisIsAVeryLongSecretKeyForHS512AlgorithmAndMustBeAtLeast64BytesLongToMeetTheMinimumSecurityRequirementsForThisHashBasedMessageAuthenticationCode";
    private final SecretKey jwtSecret = Keys.hmacShaKeyFor(JWT_SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    public LoginResponse login(String login, String password) throws IOException, InterruptedException {
        String jsonBody = String.format("{\"login\":\"%s\",\"password\":\"%s\"}", login, password);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JsonNode rootNode = objectMapper.readTree(response.body());

            JsonNode tokenNode = rootNode.get("token");

            if (tokenNode != null && tokenNode.isTextual()) {
                String token = tokenNode.asText();

                // --- Извлечение роли из токена ---
                String role = extractRoleFromToken(token);

                // Сохраняем в AuthState
                AuthState.setToken(token);
                AuthState.setRole(role); // Может быть null

                return new LoginResponse(token, role);
            } else {
                System.err.println("Ошибка: Сервер вернул 200 OK, но не содержит 'token'. Тело: " + response.body());
                return null;
            }
        } else {
            System.err.println("Ошибка авторизации: " + response.statusCode() + " - " + response.body());
            return null;
        }
    }

    private String extractRoleFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(jwtSecret) // Используем наш ключ
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.get("role", String.class);
        } catch (Exception e) {
            System.err.println("Не удалось извлечь роль из токена: " + e.getMessage());
            return null;
        }
    }

    public static class LoginResponse {
        private final String token;
        private final String role;

        public LoginResponse(String token, String role) {
            this.token = token;
            this.role = role;
        }

        public String getRole() {
            return role;
        }
    }
}