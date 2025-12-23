package com.wondrousframe6.convalescent_center_client.controller;

import com.wondrousframe6.convalescent_center_client.dto.PatientDto;
import com.wondrousframe6.convalescent_center_client.service.PatientService;
import com.wondrousframe6.convalescent_center_client.service.StatisticsService;
import com.wondrousframe6.convalescent_center_client.util.AuthState;
import com.wondrousframe6.convalescent_center_client.view.LoginApp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

public class MainViewController {

    @FXML private TableView<PatientDto> patientTable;
    @FXML private TableColumn<PatientDto, Long> idColumn;
    @FXML private TableColumn<PatientDto, String> firstNameColumn;
    @FXML private TableColumn<PatientDto, String> lastNameColumn;
    @FXML private TableColumn<PatientDto, String> middleNameColumn;
    @FXML private TableColumn<PatientDto, LocalDate> dateOfBirthColumn;
    @FXML private TableColumn<PatientDto, String> genderColumn;
    @FXML private TableColumn<PatientDto, String> SnilsColumn;
    @FXML private TableColumn<PatientDto, String> PhoneColumn;
    @FXML private TableColumn<PatientDto, String> EmailColumn;
    // --- Поля фильтрации ---
    @FXML private TextField searchSecondNameField;
    @FXML private ChoiceBox<String> searchGenderChoiceBox;
    @FXML private DatePicker searchDateOfBirthFromPicker;
    @FXML private DatePicker searchDateOfBirthToPicker;

    // --- Поля сортировки ---
    @FXML private ChoiceBox<String> sortByChoiceBox;
    @FXML private ChoiceBox<String> sortOrderChoiceBox;

    // --- Кнопка удаления ---
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private final PatientService patientService = new PatientService();
    private final ObservableList<PatientDto> patientList = FXCollections.observableArrayList();
    private final StatisticsService statisticsService = new StatisticsService(); // Новый сервис
    // --- Карта сопоставления русского названия столбца и английского имени поля DTO ---
    private final java.util.Map<String, String> sortColumnMap = new java.util.HashMap<>();

    @FXML
    public void initialize() {
        // Привязка колонок к полям DTO
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("secondName"));
        middleNameColumn.setCellValueFactory(new PropertyValueFactory<>("middleName"));
        dateOfBirthColumn.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        SnilsColumn.setCellValueFactory(new PropertyValueFactory<>("snils"));
        PhoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        EmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        patientTable.setItems(patientList);

        // Заполняем ChoiceBox для фильтра пола
        searchGenderChoiceBox.getItems().addAll("", "М", "Ж");

        // Заполняем карту сопоставления
        sortColumnMap.put("ID", "id");
        sortColumnMap.put("Имя", "firstName");
        sortColumnMap.put("Фамилия", "secondName");
        sortColumnMap.put("Отчество", "middleName");
        sortColumnMap.put("Дата рождения", "dateOfBirth");
        sortColumnMap.put("Пол", "gender");
        sortColumnMap.put("СНИЛС", "snils");
        sortColumnMap.put("Телефон", "phone");
        sortColumnMap.put("Email", "email");


        // Заполняем ChoiceBox для сортировки русскими названиями
        sortByChoiceBox.getItems().addAll(sortColumnMap.keySet());

        // Заполняем ChoiceBox для направления сортировки
        sortOrderChoiceBox.getItems().addAll("По возрастанию", "По убыванию");

        // Устанавливаем значения по умолчанию
        sortByChoiceBox.getSelectionModel().select("ID");
        sortOrderChoiceBox.getSelectionModel().select("По возрастанию");

        // --- Проверка роли и скрытие кнопки ---
        if (!(AuthState.hasRole("администратор") | AuthState.hasRole("врач"))) {
            deleteButton.setVisible(false);
        }
        if (!(AuthState.hasRole("администратор") | AuthState.hasRole("врач") | AuthState.hasRole("регистратор") )) {
            editButton.setVisible(false);
            addButton.setVisible(false);
        }

        // Загрузка данных при запуске
        loadPatients();
    }

    private void loadPatients() {
        try {
            String defaultSortField = sortColumnMap.get("ID");
            String defaultSortOrder = "asc";
            patientList.setAll(patientService.getAllPatientsWithSort(defaultSortField, defaultSortOrder));
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось загрузить данные: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleAddPatient() {
        PatientDto tempPatient = new PatientDto(); // Новый пустой объект
        PatientDto patientToAdd = showPatientEditDialog(tempPatient, true); // true - режим добавления
        if (patientToAdd != null) { // Если пользователь нажал OK и данные получены
            try {
                // Вызов сервиса с полученными данными
                PatientDto savedPatient = patientService.createPatient(patientToAdd);
                patientList.add(savedPatient); // Добавляем в таблицу
            } catch (IOException | InterruptedException e) {
                showAlert("Ошибка", "Не удалось добавить пациента: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleEditPatient() {
        PatientDto selectedPatient = patientTable.getSelectionModel().getSelectedItem();
        if (selectedPatient == null) {
            showAlert("Ошибка", "Выберите пациента для редактирования.");
            return;
        }

        // Создаём копию
        PatientDto tempPatient = new PatientDto(
                selectedPatient.getId(),
                selectedPatient.getFirstName(),
                selectedPatient.getSecondName(),
                selectedPatient.getMiddleName(),
                selectedPatient.getDateOfBirth(),
                selectedPatient.getGender(),
                selectedPatient.getSnils(),
                selectedPatient.getPhone(),
                selectedPatient.getEmail()
        );

        PatientDto patientToEdit = showPatientEditDialog(tempPatient, false);
        if (patientToEdit != null) {
            try {
                PatientDto updatedPatient = patientService.updatePatient(selectedPatient.getId(), patientToEdit);
                int selectedIndex = patientList.indexOf(selectedPatient);
                if (selectedIndex >= 0) {
                    patientList.set(selectedIndex, updatedPatient);
                }
            } catch (IOException | InterruptedException e) {
                showAlert("Ошибка", "Не удалось обновить пациента: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeletePatient() {
        PatientDto selectedPatient = patientTable.getSelectionModel().getSelectedItem();
        if (selectedPatient == null) {
            showAlert("Ошибка", "Выберите пациента для удаления.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Вы уверены, что хотите удалить пациента?");
        confirmation.setContentText("Имя: " + selectedPatient.getFirstName() + " " + selectedPatient.getSecondName());

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                patientService.deletePatient(selectedPatient.getId());
                patientList.remove(selectedPatient);
            } catch (IOException | InterruptedException e) {
                showAlert("Ошибка", "Не удалось удалить пациента: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSearch() {
        String secondName = searchSecondNameField.getText();
        String gender = searchGenderChoiceBox.getValue(); // Может быть ""
        LocalDate dateOfBirthFrom = searchDateOfBirthFromPicker.getValue();
        LocalDate dateOfBirthTo = searchDateOfBirthToPicker.getValue();

        if (dateOfBirthFrom != null && dateOfBirthTo != null && dateOfBirthFrom.isAfter(dateOfBirthTo)) {
            showAlert("Ошибка", "Дата 'от' не может быть позже даты 'до'.");
            return;
        }

        try {
            String sortBy = sortColumnMap.get(sortByChoiceBox.getValue());
            String sortOrder = sortOrderChoiceBox.getValue().equals("По возрастанию") ? "asc" : "desc";
            patientList.setAll(patientService.searchPatientsWithSort(secondName, gender, dateOfBirthFrom, dateOfBirthTo, sortBy, sortOrder));
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось выполнить поиск: " + e.getMessage());
        }
    }


    @FXML
    private void handleSort() {
        String sortBy = sortColumnMap.get(sortByChoiceBox.getValue());
        String sortOrder = sortOrderChoiceBox.getValue().equals("По возрастанию") ? "asc" : "desc";

        boolean isFilterActive =
                (searchSecondNameField.getText() != null && !searchSecondNameField.getText().trim().isEmpty()) ||
                        (searchGenderChoiceBox.getValue() != null && !searchGenderChoiceBox.getValue().isEmpty()) ||
                        searchDateOfBirthFromPicker.getValue() != null ||
                        searchDateOfBirthToPicker.getValue() != null;

        try {
            if (isFilterActive) {
                String secondName = searchSecondNameField.getText();
                String gender = searchGenderChoiceBox.getValue();
                LocalDate dateOfBirthFrom = searchDateOfBirthFromPicker.getValue();
                LocalDate dateOfBirthTo = searchDateOfBirthToPicker.getValue();
                patientList.setAll(patientService.searchPatientsWithSort(secondName, gender, dateOfBirthFrom, dateOfBirthTo, sortBy, sortOrder));
            } else {
                patientList.setAll(patientService.getAllPatientsWithSort(sortBy, sortOrder));
            }
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось выполнить сортировку: " + e.getMessage());
        }
    }

    @FXML
    private void handleReset() {
        searchSecondNameField.clear();
        searchGenderChoiceBox.getSelectionModel().clearSelection();
        searchDateOfBirthFromPicker.setValue(null);
        searchDateOfBirthToPicker.setValue(null);

        sortByChoiceBox.getSelectionModel().select("ID");
        sortOrderChoiceBox.getSelectionModel().select("По возрастанию");

        loadPatients();
    }

    // --- Вспомогательный метод для открытия диалога ---
    private PatientDto showPatientEditDialog(PatientDto patient, boolean isAddOperation) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/fxml/add-edit-patient-dialog.fxml"));
            javafx.scene.layout.BorderPane page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(isAddOperation ? "Добавить пациента" : "Редактировать пациента");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(patientTable.getScene().getWindow()); // Привязка к главному окну
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

           AddEditPatientDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setPatient(patient);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                return controller.getPatient();
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить форму: " + e.getMessage());
        }
        return null; // Если отмена или ошибка
    }

    @FXML
    private void handleShowGenderDistribution() {
        if (!(AuthState.hasRole("администратор") | AuthState.hasRole("врач"))) {
            showAlert("Доступ запрещён", "Статистика доступна только администратору или врачу.");
            return;
        }
        try {
            // Вызов метода из StatisticsService
            Map<String, Long> distribution = statisticsService.getPatientGenderDistribution();
            // Отображение результата
            StringBuilder message = new StringBuilder("Распределение пациентов по полу:\n");
            for (Map.Entry<String, Long> entry : distribution.entrySet()) {
                message.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
            showAlert("Статистика: Пол пациентов", message.toString());
        } catch (IOException | InterruptedException e) {
            showAlert("Ошибка", "Не удалось получить статистику по полу: " + e.getMessage());
        }
    }

    @FXML
    private void handleShowAverageDuration() {
        if (!(AuthState.hasRole("администратор")|(AuthState.hasRole("врач")))) {
            showAlert("Доступ запрещён", "Статистика доступна только администратору.");
            return;
        }

        try {
            Map<String, Double> avgDuration = statisticsService.getAverageCourseDuration();
            Double average = avgDuration.get("averageDurationDays"); // Извлекаем значение
            String message = "Средняя длительность курса лечения: " + (average != null ? average : "N/A") + " дней";
            showAlert("Статистика: Средняя длительность", message);
        } catch (IOException | InterruptedException e) {
            showAlert("Ошибка", "Не удалось получить среднюю длительность курса: " + e.getMessage());
        }
    }

    // --- Об авторе ---
    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Об авторе");
        alert.setHeaderText("Курсовой проект по предмету Современные технологии программирования");
        alert.setContentText("Разработчик: студент группы ДПИ23-1С Ивушкин А.В. \nТема: Информационно-справочная система реабилитационного центра");
        alert.showAndWait();
    }

    @FXML
    private void handleLogout() {
       AuthState.clearAuthState();
        Node node = patientTable;
        Stage currentStage = (Stage) node.getScene().getWindow();
        currentStage.close();
        LoginApp.primaryStage.setTitle("Реабилитационный центр - Вход"); // Устанавливаем заголовок
        LoginApp.showLoginView();

    }
}