package com.wondrousframe6.convalescent_center_client.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.wondrousframe6.convalescent_center_client.dto.PatientDto;
import com.wondrousframe6.convalescent_center_client.util.AuthState;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

public class PatientService {

    private static final String BASE_URL = "http://localhost:8080/api/patients";
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper; // Используем Jackson для десериализации

    public PatientService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
     }

    private HttpRequest.Builder addAuthHeader(HttpRequest.Builder builder) {
        String token = AuthState.getToken();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }

    public PatientDto createPatient(PatientDto patient) throws IOException, InterruptedException {
        String jsonBody = objectMapper.writeValueAsString(patient);
        HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL)))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), PatientDto.class);
        } else {
            System.err.println("Ошибка создания пациента: " + response.statusCode() + " - " + response.body());
            throw new RuntimeException("Ошибка создания пациента: " + response.statusCode());
        }
    }

    public PatientDto updatePatient(Long id, PatientDto patient) throws IOException, InterruptedException {
        String jsonBody = objectMapper.writeValueAsString(patient);
        HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id)))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), PatientDto.class);
        } else {
            System.err.println("Ошибка обновления пациента: " + response.statusCode() + " - " + response.body());
            throw new RuntimeException("Ошибка обновления пациента: " + response.statusCode());
        }
    }

    public void deletePatient(Long id) throws IOException, InterruptedException {
        HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id)))
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.err.println("Ошибка удаления пациента: " + response.statusCode() + " - " + response.body());
            throw new RuntimeException("Ошибка удаления пациента: " + response.statusCode());
        }
    }

    // Метод для получения с сортировкой
    public List<PatientDto> getAllPatientsWithSort(String sortBy, String sortOrder) throws IOException, InterruptedException {
        String url = BASE_URL + "?sort=" + URLEncoder.encode(sortBy, StandardCharsets.UTF_8) + "&order=" + URLEncoder.encode(sortOrder, StandardCharsets.UTF_8);
        HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                .uri(URI.create(url)))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), new TypeReference<List<PatientDto>>() {});
        } else {
            System.err.println("Ошибка получения пациентов с сортировкой: " + response.statusCode() + " - " + response.body());
            throw new RuntimeException("Ошибка получения пациентов с сортировкой: " + response.statusCode());
        }
    }

    public List<PatientDto> searchPatientsWithSort(String nameFragment, String gender, LocalDate dateOfBirthFrom, LocalDate dateOfBirthTo, String sortBy, String sortOrder) throws IOException, InterruptedException {
        StringBuilder urlBuilder = new StringBuilder(BASE_URL).append("/search");

        // Добавляем параметры фильтрации
        if (nameFragment != null && !nameFragment.trim().isEmpty()) {
            urlBuilder.append(urlBuilder.indexOf("?") == -1 ? "?" : "&")
                    .append("nameFragment=").append(URLEncoder.encode(nameFragment, StandardCharsets.UTF_8));
        }
        if (gender != null && !gender.isEmpty()) {
            urlBuilder.append(urlBuilder.indexOf("?") == -1 ? "?" : "&")
                    .append("gender=").append(URLEncoder.encode(gender, StandardCharsets.UTF_8));
        }
        if (dateOfBirthFrom != null) {
            urlBuilder.append(urlBuilder.indexOf("?") == -1 ? "?" : "&")
                    .append("dateOfBirthFrom=").append(dateOfBirthFrom.toString());
        }
        if (dateOfBirthTo != null) {
            urlBuilder.append(urlBuilder.indexOf("?") == -1 ? "?" : "&")
                    .append("dateOfBirthTo=").append(dateOfBirthTo.toString());
        }

        // Добавляем параметры сортировки
        urlBuilder.append(urlBuilder.indexOf("?") == -1 ? "?" : "&")
                .append("sort=").append(URLEncoder.encode(sortBy, StandardCharsets.UTF_8)) // sortBy например, "secondName"
                .append("&order=").append(URLEncoder.encode(sortOrder, StandardCharsets.UTF_8)); // sortOrder например, "desc"


        HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                .uri(URI.create(urlBuilder.toString())))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), new TypeReference<List<PatientDto>>() {});
        } else {
            System.err.println("Ошибка поиска пациентов с сортировкой: " + response.statusCode() + " - " + response.body());
            throw new RuntimeException("Ошибка поиска пациентов с сортировкой: " + response.statusCode());
        }
    }
}