package com.unipay.controller;

import com.unipay.dao.ClassDAO;
import com.unipay.dao.StudentDAO;
import com.unipay.model.Class;
import com.unipay.model.Student;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class EditStudentDialogController {

    @FXML private Label titleLabel;
    @FXML private TextField matriculeField;
    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private ComboBox<Class> classCombo;
    @FXML private TextField totalAmountField;
    @FXML private Label errorLabel;

    private final StudentDAO studentDAO = new StudentDAO();
    private final ClassDAO classDAO = new ClassDAO();

    private Student student; // null = création, non null = édition
    private StudentController parentController;

    /* ===================== INIT ===================== */

    @FXML
    private void initialize() {
        try {
            classCombo.setItems(FXCollections.observableArrayList(classDAO.findAll()));

            classCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    totalAmountField.setText(String.valueOf(newVal.getAnnualFee()));
                } else {
                    totalAmountField.setText("");
                }
            });

        } catch (SQLException e) {
            showError("Impossible de charger les classes");
        }
    }

    /* ===================== CREATE ===================== */

    public void initForCreate(StudentController parent) {
        this.parentController = parent;
        this.student = null;
        titleLabel.setText("Nouvel étudiant");

        // ✅ Matricule géré en base
        matriculeField.setText("Généré automatiquement");
        matriculeField.setDisable(true);
    }

    /* ===================== EDIT ===================== */

    public void initForEdit(Student student, StudentController parent) {
        this.parentController = parent;
        this.student = student;
        titleLabel.setText("Modifier l'étudiant");

        matriculeField.setText(student.getMatricule());
        matriculeField.setDisable(true);

        lastNameField.setText(student.getLastName());
        firstNameField.setText(student.getFirstName());
        phoneField.setText(student.getPhone());
        emailField.setText(student.getEmail());
        addressField.setText(student.getAddress());

        try {
            for (Class clazz : classDAO.findAll()) {
                if (clazz.getId() == student.getClassId()) {
                    classCombo.getSelectionModel().select(clazz);
                    break;
                }
            }
        } catch (SQLException ignored) {}
    }

    /* ===================== SAVE ===================== */

    @FXML
    private void handleSave() {

        if (!validate()) return;

        try {
            if (student == null) {
                student = new Student();
            }

            // ❌ PLUS DE student.setMatricule(...)
            student.setLastName(lastNameField.getText().trim());
            student.setFirstName(firstNameField.getText().trim());
            student.setPhone(phoneField.getText().trim());
            student.setEmail(emailField.getText().trim());
            student.setAddress(addressField.getText().trim());

            Class selectedClass = classCombo.getSelectionModel().getSelectedItem();
            if (selectedClass != null) {
                student.setClassId(selectedClass.getId());
                student.setTotalAmount(selectedClass.getAnnualFee());
                student.setBalance(selectedClass.getAnnualFee());
                student.setPaidAmount(0);
                student.setStatus("IMPAYE");
            }

            if (student.getId() == 0) {
                studentDAO.create(student); // 🔐 matricule généré dans le DAO
            } else {
                studentDAO.update(student);
            }

            if (parentController != null) {
                parentController.refreshStudentsAndStats();
            }

            close();

        } catch (SQLException e) {
            showError("Erreur lors de l'enregistrement : " + e.getMessage());
        }
    }

    /* ===================== CANCEL ===================== */

    @FXML
    private void handleCancel() {
        close();
    }

    /* ===================== VALIDATION ===================== */

    private boolean validate() {
        errorLabel.setText("");

        if (lastNameField.getText().trim().isEmpty()
                || firstNameField.getText().trim().isEmpty()) {
            showError("Le nom et le prénom sont obligatoires");
            return false;
        }

        if (classCombo.getSelectionModel().getSelectedItem() == null) {
            showError("Veuillez sélectionner une classe");
            return false;
        }

        return true;
    }

    /* ===================== UTILS ===================== */

    private void close() {
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}
