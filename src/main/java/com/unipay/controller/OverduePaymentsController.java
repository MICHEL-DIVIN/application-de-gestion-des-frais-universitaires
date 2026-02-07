package com.unipay.controller;

import com.unipay.dao.StudentDAO;
import com.unipay.model.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Gère les alertes pour les paiements en retard
 */
public class OverduePaymentsController {
    @FXML private TableView<Student> overdueTable;
    @FXML private Label countLabel;
    @FXML private Label totalAmountLabel;
    @FXML private DatePicker beforeDatePicker;
    @FXML private Button refreshButton;

    private StudentDAO studentDAO;
    private ObservableList<Student> overdueStudents;

    @FXML
    public void initialize() {
        studentDAO = new StudentDAO();
        overdueStudents = FXCollections.observableArrayList();
        
        setupTable();
        beforeDatePicker.setValue(LocalDate.now());
        loadOverduePayments();
    }

    private void setupTable() {
        TableColumn<Student, String> nameCol = new TableColumn<>("Nom");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<Student, String> matriculeCol = new TableColumn<>("Matricule");
        matriculeCol.setCellValueFactory(new PropertyValueFactory<>("matricule"));

        TableColumn<Student, String> classCol = new TableColumn<>("Classe");
        classCol.setCellValueFactory(new PropertyValueFactory<>("classId"));

        TableColumn<Student, Double> balanceCol = new TableColumn<>("Solde dû");
        balanceCol.setCellValueFactory(new PropertyValueFactory<>("balance"));

        overdueTable.getColumns().addAll(nameCol, matriculeCol, classCol, balanceCol);
    }

    @FXML
    private void handleRefresh() {
        loadOverduePayments();
    }

    @FXML
    private void handleSendReminder() {
        Student selected = overdueTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection", "Veuillez sélectionner un étudiant");
            return;
        }
        
        // TODO: Implémenter l'envoi de rappel par email/SMS
        showAlert("Rappel", "Rappel de paiement envoyé à " + selected.getFirstName() + 
                           " " + selected.getLastName());
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) refreshButton.getScene().getWindow();
        stage.close();
    }

    private void loadOverduePayments() {
        try {
            overdueStudents.clear();
            LocalDate beforeDate = beforeDatePicker.getValue();
            
            // Récupérer les étudiants avec paiements en retard
            List<Student> students = studentDAO.findOverdueStudents(beforeDate);
            overdueStudents.addAll(students);
            overdueTable.setItems(overdueStudents);
            
            // Mettre à jour les statistiques
            countLabel.setText("Total: " + overdueStudents.size() + " étudiants");
            double totalAmount = overdueStudents.stream()
                .mapToDouble(Student::getBalance)
                .sum();
            totalAmountLabel.setText(String.format("Montant total dû: %.2f FCFA", totalAmount));
        } catch (SQLException e) {
            showError("Erreur BD", "Impossible de charger les paiements en retard");
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
