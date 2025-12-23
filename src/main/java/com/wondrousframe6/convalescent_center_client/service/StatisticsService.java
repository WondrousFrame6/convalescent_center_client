package com.wondrousframe6.convalescent_center_client.service;

import com.wondrousframe6.convalescent_center_client.util.AuthState;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class StatisticsService {

    private static final String BASE_URL = "http://localhost:8080/api";
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper(); // Используем тот же ObjectMapper, что и в PatientService

    private HttpRequest.Builder addAuthHeader(HttpRequest.Builder builder) {
        String token = AuthState.getToken();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }

    // --- Метод для получения распределения пациентов по полу ---
    public Map<String, Long> getPatientGenderDistribution() throws IOException, InterruptedException {
        HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/patients/stats/gender-distribution")))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), new TypeReference<Map<String, Long>>() {});
        } else {
            System.err.println("Ошибка получения статистики по полу пациентов: " + response.statusCode() + " - " + response.body());
            throw new RuntimeException("Ошибка получения статистики по полу пациентов: " + response.statusCode());
        }
    }

    // --- Метод для получения средней длительности курса лечения ---
    public Map<String, Double> getAverageCourseDuration() throws IOException, InterruptedException {
        HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/case-reports/stats/average-duration")))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {

            return objectMapper.readValue(response.body(), new TypeReference<Map<String, Double>>() {});
        } else {
            System.err.println("Ошибка получения средней длительности курса: " + response.statusCode() + " - " + response.body());
            throw new RuntimeException("Ошибка получения средней длительности курса: " + response.statusCode());
        }
    }

}