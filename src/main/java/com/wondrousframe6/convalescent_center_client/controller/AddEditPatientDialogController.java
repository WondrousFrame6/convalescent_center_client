package com.wondrousframe6.convalescent_center_client.controller;

import com.wondrousframe6.convalescent_center_client.dto.PatientDto;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextFormatter.Change;
import java.util.function.UnaryOperator;

public class AddEditPatientDialogController {

    @FXML private TextField firstNameField;
    @FXML private TextField secondNameField;
    @FXML private TextField middleNameField;
    @FXML private DatePicker dateOfBirthPicker;
    @FXML private ChoiceBox<String> genderChoiceBox;
    @FXML private TextField snilsField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;

    private Stage dialogStage;
    private PatientDto patient;
    private boolean okClicked = false;

    @FXML
    private void initialize() {
        // Заполняем ChoiceBox вариантами
        genderChoiceBox.getItems().addAll("М", "Ж");

        // Применяем маски ввода
        snilsField.setTextFormatter(createSnilsFormatter());
        phoneField.setTextFormatter(createPhoneFormatter());

        // Устанавливаем ограничения на количество символов и маски
        snilsField.setPromptText("000-000-000 00"); // Подсказка
        snilsField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.length() > 14) { // 11 цифр + 2 дефиса + 1 пробел
                snilsField.setText(oldValue);
            }
        });

        phoneField.setPromptText("+7 (XXX) XXX-XX-XX"); // Подсказка
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.length() > 20) { // Пример ограничения
                phoneField.setText(oldValue);
            }
        });
    }

    /**
     * Создаёт TextFormatter для СНИЛСа.
     * Ограничивает в количестве символов, позволяет вводить только цифры, ставит пробелы и тире где нужно
     */
    private TextFormatter<String> createSnilsFormatter() {
        UnaryOperator<Change> filter = change -> {
            String text = change.getControlNewText();

            // Оставляем только цифры
            String digitsOnly = text.replaceAll("[^\\d]", "");

            // Максимум 11 цифр
            if (digitsOnly.length() > 11) {
                return null; // Отклоняем изменение
            }

            // Форматируем
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < digitsOnly.length(); i++) {
                if (i == 3 || i == 6) {
                    sb.append('-');
                } else if (i == 9) {
                    sb.append(' ');
                }
                sb.append(digitsOnly.charAt(i));
            }

            // Применяем форматированный текст
            change.setText(sb.toString());
            change.setRange(0, change.getControlText().length()); // Заменяем весь текст
            change.setCaretPosition(sb.length());
            change.setAnchor(sb.length());
            return change;
        };
        return new TextFormatter<>(filter);
    }

    /**
     * Создаёт TextFormatter для телефона.
     * Позволяет вводить только цифры и начинать номер телефона только с +7.
     */
    private TextFormatter<String> createPhoneFormatter() {
        UnaryOperator<Change> filter = change -> {
            String text = change.getControlNewText();

            // Если текст пустой, разрешаем
            if (text.isEmpty()) {
                return change;
            }

            // Проверяем, начинается ли текст с "+7"
            if (!text.startsWith("+7")) {
                // Если строка не начиналась с "+7", и пользователь вводит не "+7", отклоняем
                // Но если пользователь вводит "+", позволяем
                if (text.equals("+")) {
                    return change; // Позволяем вводить "+"
                }
                // Если пользователь вводит "+7", позволяем
                if (text.equals("+7")) {
                    return change; // Позволяем вводить "+7"
                }
                // Если строка уже содержала "+7", но пользователь вставляет текст не в конец или удаляет,
                // обрабатываем это отдельно
                if (change.getControlText().startsWith("+7")) {
                    // Если пользователь удаляет "+7", не позволяем
                    if (text.length() < 2) {
                        return null;
                    }
                    // Извлекаем только цифры после "+7" из нового текста
                    String newTextAfterPlus7 = text.length() > 2 ? text.substring(2) : "";
                    // Проверяем, что после "+7" идут только цифры
                    if (!newTextAfterPlus7.matches("\\d*")) {
                        return null; // Не цифры после "+7"
                    }
                    // Проверяем длину
                    if (newTextAfterPlus7.length() > 10) {
                        return null; // Слишком много цифр
                    }
                    // Формируем итоговую строку
                    String formatted = "+7" + newTextAfterPlus7;
                    change.setText(formatted);
                    change.setRange(0, change.getControlText().length());
                    change.setCaretPosition(formatted.length());
                    change.setAnchor(formatted.length());
                    return change;
                }
                // Если строка не начиналась с "+7" и не вводится "+7", отклоняем
                return null;
            }

            // Если текст начинается с "+7", извлекаем цифры после него
            String digitsAfterPlus7 = text.length() > 2 ? text.substring(2).replaceAll("[^\\d]", "") : "";

            // Максимум 10 цифр после "+7"
            if (digitsAfterPlus7.length() > 10) {
                return null; // Отклоняем изменение
            }

            // Формируем итоговую строку
            String formatted = "+7" + digitsAfterPlus7;

            // Применяем форматирование
            change.setText(formatted);
            change.setRange(0, change.getControlText().length());
            change.setCaretPosition(formatted.length());
            change.setAnchor(formatted.length());
            return change;
        };
        return new TextFormatter<>(filter);
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    /**
     * Устанавливает пациента для редактирования. Если null, значит форма для добавления.
     */
    public void setPatient(PatientDto patient) {
        this.patient = patient;
        if (patient.getId() != null) {
            firstNameField.setText(patient.getFirstName());
            secondNameField.setText(patient.getSecondName());
            middleNameField.setText(patient.getMiddleName());
            dateOfBirthPicker.setValue(patient.getDateOfBirth());
            genderChoiceBox.setValue(patient.getGender());
            snilsField.setText(patient.getSnils());
            phoneField.setText(patient.getPhone());
            emailField.setText(patient.getEmail());
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    /**
     * Возвращает пациента с обновлёнными данными из формы.
     */
    public PatientDto getPatient() {
        if (patient == null) {
            patient = new PatientDto();
        }
        patient.setFirstName(firstNameField.getText());
        patient.setSecondName(secondNameField.getText());
        patient.setMiddleName(middleNameField.getText());
        patient.setDateOfBirth(dateOfBirthPicker.getValue());
        patient.setGender(genderChoiceBox.getValue());
        patient.setSnils(snilsField.getText());
        patient.setPhone(phoneField.getText());
        patient.setEmail(emailField.getText());
        return patient;
    }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (firstNameField.getText() == null || firstNameField.getText().trim().isEmpty()) {
            errorMessage += "Не указано имя!\n";
        }
        if (secondNameField.getText() == null || secondNameField.getText().trim().isEmpty()) {
            errorMessage += "Не указана фамилия!\n";
        }
        if (middleNameField.getText() == null || middleNameField.getText().trim().isEmpty()) {
            errorMessage += "Не указано отчество!\n";
        }
        if (dateOfBirthPicker.getValue() == null) {
            errorMessage += "Не указана дата рождения!\n";
        }
        if (genderChoiceBox.getValue() == null) { // Проверка ChoiceBox
            errorMessage += "Не указан пол!\n";
        }

        // Проверка СНИЛС: если поле не пустое, проверить формат (11 цифр)
        String snilsText = snilsField.getText();
        if (snilsText != null && !snilsText.trim().isEmpty()) {
            String rawSnils = snilsText.replaceAll("[^\\d]", "");
            if (rawSnils.length() != 11) {
                errorMessage += "СНИЛС должен содержать 11 цифр!\n";
            }
        }

        // Проверка телефона: если поле не пустое, проверить формат (11 цифр, включая '7')
        String phoneText = phoneField.getText();
        if (phoneText != null && !phoneText.trim().isEmpty()) {
            // Извлекаем только цифры
            String rawPhone = phoneText.replaceAll("[^\\d]", "");
            // Ожидаем 11 цифр: "7" + 10 цифр номера
            if (rawPhone.length() != 11 || !rawPhone.startsWith("7")) {
                errorMessage += "Телефон должен начинаться с '7' и содержать 11 цифр (включая код страны)!\n";
            }
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Некорректные данные");
            alert.setHeaderText("Пожалуйста, исправьте ошибки ввода");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
}