package com.unipay.controller;

import com.unipay.model.Class;
import com.unipay.model.Student;
import com.unipay.service.ClassService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleObjectProperty;

import java.io.IOException;
import java.util.List;

/**
 * Contrôleur pour la gestion des étudiants d'une classe
 */
public class ClassStudentsController {

    @FXML private Label classNameLabel;
    @FXML private Label totalStudentsLabel;
    @FXML private Label activeStudentsLabel;
    @FXML private Label unpaidStudentsLabel;

    @FXML private TableView<Student> studentsTable;
    @FXML private TableColumn<Student, String> nameColumn;
    @FXML private TableColumn<Student, String> registrationColumn;
    @FXML private TableColumn<Student, Double> balanceColumn;
    @FXML private TableColumn<Student, String> statusColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private Button refreshButton;
    @FXML private Button removeStudentButton;
    @FXML private Button closeButton;

    private ClassService classService;
    private Class currentClass;
    private Stage dialogStage;
    private ObservableList<Student> studentsList;

    @FXML
    public void initialize() {
        classService = new ClassService();
        setupTableColumns();
        setupStatusFilter();
    }

    private void setupTableColumns() {
        nameColumn.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createStringBinding(() ->
                        cellData.getValue().getFirstName() + " " + cellData.getValue().getLastName()
                )
        );

        registrationColumn.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createStringBinding(() ->
                        cellData.getValue().getMatricule()
                )
        );

        balanceColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getBalance())
        );

        statusColumn.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createStringBinding(() -> {
                    double balance = cellData.getValue().getBalance();
                    return balance <= 0 ? "Payé" : "En attente";
                })
        );
    }

    private void setupStatusFilter() {
        statusFilterCombo.getItems().addAll(
                "Tous",
                "Payés",
                "En attente"
        );
        statusFilterCombo.setValue("Tous");
    }

    /**
     * Initialise l'affichage des étudiants pour une classe
     */
    public void initStudents(Class clazz) throws Exception {
        currentClass = clazz;
        loadStudents();
    }

    private void loadStudents() throws Exception {
        if (currentClass == null) return;

        // Charger les informations de la classe
        classNameLabel.setText(currentClass.getName());

        // Obtenir les étudiants
        List<Student> students = classService.getStudentsInClass(currentClass.getId());

        // Calculer les statistiques
        int total = students.size();
        long active = students.stream().filter(Student::isActive).count();
        long unpaid = students.stream().filter(s -> s.getBalance() > 0).count();

        totalStudentsLabel.setText(String.valueOf(total));
        activeStudentsLabel.setText(String.valueOf(active));
        unpaidStudentsLabel.setText(String.valueOf(unpaid));

        // Afficher les étudiants
        studentsList = FXCollections.observableArrayList(students);
        studentsTable.setItems(studentsList);
    }

    @FXML
    private void handleSearch() {
        if (studentsList == null) return;

        String searchText = searchField.getText().toLowerCase().trim();
        String statusFilter = statusFilterCombo.getValue();

        if (searchText.isEmpty() && "Tous".equals(statusFilter)) {
            studentsTable.setItems(studentsList);
            return;
        }

        ObservableList<Student> filteredList = FXCollections.observableArrayList();
        for (Student student : studentsList) {
            boolean matchesSearch = searchText.isEmpty() ||
                    student.getFirstName().toLowerCase().contains(searchText) ||
                    student.getLastName().toLowerCase().contains(searchText) ||
                    student.getMatricule().toLowerCase().contains(searchText);

            boolean matchesStatus = "Tous".equals(statusFilter) ||
                    ("Payés".equals(statusFilter) && student.getBalance() <= 0) ||
                    ("En attente".equals(statusFilter) && student.getBalance() > 0);

            if (matchesSearch && matchesStatus) {
                filteredList.add(student);
            }
        }

        studentsTable.setItems(filteredList);
    }

    @FXML
    private void handleRemoveStudent() {
        Student selectedStudent = studentsTable.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            showWarning("Veuillez sélectionner un étudiant");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation");
        confirmAlert.setHeaderText("Retirer l'étudiant de la classe");
        confirmAlert.setContentText("Êtes-vous sûr de vouloir retirer " +
                selectedStudent.getFirstName() + " " + selectedStudent.getLastName() +
                " de cette classe?");

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            try {
                classService.removeStudentFromClass(selectedStudent.getId());
                studentsList.remove(selectedStudent);
                showInfo("Étudiant retiré avec succès");
            } catch (Exception e) {
                showError("Erreur lors du retrait: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh() {
        try {
            loadStudents();
            showInfo("Données rafraîchies");
        } catch (Exception e) {
            showError("Erreur lors du rafraîchissement: " + e.getMessage());
        }
    }

    @FXML
    private void handleClose() {
        closeDialog();
    }

    /**
     * ✅ CORRECTION: Méthode loadView uniformisée pour préserver les dimensions
     */
    private void loadView(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            // Obtenir la fenêtre actuelle depuis n'importe quel composant FXML
            Stage stage = null;
            if (studentsTable != null && studentsTable.getScene() != null) {
                stage = (Stage) studentsTable.getScene().getWindow();
            } else if (dialogStage != null) {
                stage = dialogStage;
            }

            if (stage == null) {
                // Si on ne peut pas obtenir la fenêtre, créer une nouvelle
                stage = new Stage();
                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.setTitle(title);
                stage.setMaximized(true);
                stage.show();
                return;
            }

            // ✅ Préserver les dimensions actuelles de la fenêtre
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();
            boolean wasMaximized = stage.isMaximized();

            // ✅ Créer la nouvelle scène avec les dimensions actuelles
            Scene newScene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(newScene);
            stage.setTitle(title);

            // ✅ Restaurer l'état maximisé si nécessaire
            if (wasMaximized) {
                stage.setMaximized(true);
            }

        } catch (IOException e) {
            e.printStackTrace();
            showError("Impossible de charger la vue: " + fxmlPath);
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText("Succès");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText("Attention");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Une erreur s'est produite");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeDialog() {
        if (dialogStage != null) {
            dialogStage.close();
        }
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }
}