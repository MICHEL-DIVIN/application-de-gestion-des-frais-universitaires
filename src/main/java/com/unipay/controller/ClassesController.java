package com.unipay.controller;

import com.unipay.dao.*;
import com.unipay.model.Class;
import com.unipay.model.AcademicYear;
import com.unipay.service.ClassService;
import com.unipay.service.AcademicYearService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;

public class ClassesController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> departmentFilter;
    @FXML private ComboBox<String> levelFilter;
    @FXML private ComboBox<String> yearFilter;
    @FXML private VBox classesGridContainer;
    @FXML private VBox tableViewContainer;
    @FXML private TableView<Class> classesTable;
    @FXML private Text totalClassesLabel;
    @FXML private Text totalStudentsLabel;
    @FXML private Text avgPaymentRateLabel;
    @FXML private Text totalUnpaidLabel;
    @FXML private Text userNameLabel;
    @FXML private Label avatarText;

    private ClassDAO classDAO;
    private StudentDAO studentDAO;
    private PaymentDAO paymentDAO;
    private ClassService classService;
    private ObservableList<Class> classesList;
    private AcademicYearService academicYearService;
    private AcademicYear currentYear;

    @FXML
    public void initialize() {
        classDAO = new ClassDAO();
        studentDAO = new StudentDAO();
        paymentDAO = new PaymentDAO();
        classService = new ClassService();
        classesList = FXCollections.observableArrayList();

        academicYearService = new AcademicYearService();
        loadCurrentAcademicYear();

        setupFilters();
        setupTableView();
        loadClasses();
        loadStatistics();
        updateUserProfile();
    }

    private void updateUserProfile() {
        if (!SessionManager.getInstance().isLoggedIn()) {
            return;
        }
        var user = SessionManager.getInstance().getCurrentUser();
        String name = user.getUsername();
        if (userNameLabel != null) {
            userNameLabel.setText(name != null ? name : "");
        }
        if (avatarText != null) {
            String initials = "";
            if (name != null && !name.isBlank()) {
                String[] parts = name.trim().split("\\s+");
                if (parts.length == 1) {
                    initials = parts[0].substring(0, 1).toUpperCase();
                } else {
                    initials = (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
                }
            }
            avatarText.setText(initials);
        }
    }

    private void loadCurrentAcademicYear() {
        try {
            currentYear = academicYearService.getCurrentAcademicYear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewClassDetails() {
        showAlert("Détails de la classe", "Vue détaillée des classes à implémenter");
    }

    private void setupFilters() {
        departmentFilter.setItems(FXCollections.observableArrayList(
                "Tous les départements", "Informatique", "Gestion", "Droit", "Sciences"
        ));

        levelFilter.setItems(FXCollections.observableArrayList(
                "Tous les niveaux", "L1", "L2", "L3", "M1", "M2"
        ));

        yearFilter.setItems(FXCollections.observableArrayList(
                "2024-2025", "2023-2024"
        ));
    }

    private void setupTableView() {
        classesTable.getColumns().clear();

        TableColumn<Class, String> nameCol = new TableColumn<>("Classe");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Class, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));

        TableColumn<Class, String> levelCol = new TableColumn<>("Niveau");
        levelCol.setCellValueFactory(new PropertyValueFactory<>("level"));

        TableColumn<Class, Double> feeCol = new TableColumn<>("Frais Annuels");
        feeCol.setCellValueFactory(new PropertyValueFactory<>("annualFee"));

        classesTable.getColumns().addAll(nameCol, codeCol, levelCol, feeCol);
    }

    private void loadClasses() {
        try {
            classesList.clear();
            if (currentYear != null) {
                classesList.addAll(classDAO.findByAcademicYear(currentYear.getId()));
            } else {
                classesList.addAll(classDAO.findAll());
            }
            classesTable.setItems(classesList);
            updateClassesGrid();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les classes");
        }
    }

    private void updateClassesGrid() {
        classesGridContainer.getChildren().clear();
        // Les cartes seront ajoutées dynamiquement ici
        // Pour l'instant, on utilise simplement la liste
        for (Class clazz : classesList) {
            VBox classCard = createClassCard(clazz);
            classesGridContainer.getChildren().add(classCard);
        }
    }

    private VBox createClassCard(Class clazz) {
        VBox card = new VBox(10);
        card.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-padding: 15;");

        try {
            int studentCount = classDAO.getStudentCount(clazz.getId());
            Label nameLabel = new Label(clazz.getName());
            nameLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
            Label codeLabel = new Label(clazz.getCode());
            codeLabel.setStyle("-fx-text-fill: #666;");
            Label studentsLabel = new Label("Étudiants: " + studentCount);
            Label feeLabel = new Label("Frais: " + String.format("%.2f FCFA", clazz.getAnnualFee()));

            card.getChildren().addAll(nameLabel, codeLabel, studentsLabel, feeLabel);

            VBox buttonsBox = new VBox(5);
            Button editBtn = new Button("Éditer");
            editBtn.setOnAction(e -> handleEditClass(clazz));

            Button studentsBtn = new Button("Étudiants");
            studentsBtn.setOnAction(e -> handleViewStudents(clazz));

            Button statsBtn = new Button("Statistiques");
            statsBtn.setOnAction(e -> handleViewStats(clazz));

            // Bouton pour configurer les frais de la classe
            Button feeConfigBtn = new Button("Configurer frais");
            feeConfigBtn.setOnAction(e -> handleConfigureFees(clazz));

            Button deleteBtn = new Button("Archiver");
            deleteBtn.setOnAction(e -> handleArchiveClass(clazz));

            buttonsBox.getChildren().addAll(editBtn, studentsBtn, statsBtn, feeConfigBtn, deleteBtn);
            card.getChildren().add(buttonsBox);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return card;
    }

    private void loadStatistics() {
        try {
            java.util.List<Class> classes;
            if (currentYear != null) {
                classes = classDAO.findByAcademicYear(currentYear.getId());
            } else {
                classes = classDAO.findAll();
            }

            int totalClasses = classes.size();
            int totalStudents;
            if (currentYear != null) {
                totalStudents = studentDAO.findByAcademicYear(currentYear.getId()).size();
            } else {
                totalStudents = studentDAO.findAll().size();
            }

            totalClassesLabel.setText(String.valueOf(totalClasses));
            totalStudentsLabel.setText(String.valueOf(totalStudents));

            double totalPaymentRate = 0;
            int classCount = 0;
            for (Class clazz : classes) {
                totalPaymentRate += classDAO.getPaymentRate(clazz.getId());
                classCount++;
            }
            double avgRate = classCount > 0 ? totalPaymentRate / classCount : 0;
            avgPaymentRateLabel.setText(String.format("%.1f%%", avgRate));

            double totalUnpaid = 0;
            for (Class clazz : classes) {
                totalUnpaid += classDAO.getTotalStudentBalance(clazz.getId());
            }
            totalUnpaidLabel.setText(String.format("%.2f FCFA", totalUnpaid));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleApplyFilters() {
        loadClasses();
    }

    @FXML
    private void handleResetFilters() {
        departmentFilter.setValue(null);
        levelFilter.setValue(null);
        yearFilter.setValue(null);
        loadClasses();
    }

    @FXML
    private void handleNewClass() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edit_class.fxml"));
            Parent root = loader.load();

            EditClassDialogController controller = loader.getController();
            controller.initNewClass();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Nouvelle Classe");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root, 500, 500));
            controller.setDialogStage(dialogStage);
            controller.setOnSaveCallback(() -> {
                loadClasses();
                loadStatistics();
            });

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture du dialogue: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditClass(Class clazz) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edit_class.fxml"));
            Parent root = loader.load();

            EditClassDialogController controller = loader.getController();
            controller.initEditClass(clazz);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Éditer la Classe");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root, 500, 500));
            controller.setDialogStage(dialogStage);
            controller.setOnSaveCallback(() -> {
                loadClasses();
                loadStatistics();
            });

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture du dialogue: " + e.getMessage());
        }
    }

    @FXML
    private void handleArchiveClass(Class clazz) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation");
        confirmAlert.setHeaderText("Archiver la classe");
        confirmAlert.setContentText("Êtes-vous sûr de vouloir archiver la classe \"" +
                clazz.getName() + "\"?");

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            try {
                classService.archiveClass(clazz.getId());
                showInfo("Classe archivée avec succès");
                loadClasses();
                loadStatistics();
            } catch (Exception e) {
                showError("Erreur lors de l'archivage: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleViewStudents(Class clazz) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/class_students.fxml"));
            Parent root = loader.load();

            ClassStudentsController controller = loader.getController();
            controller.initStudents(clazz);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Étudiants de " + clazz.getName());
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root, 800, 600));
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur: " + e.getMessage());
        }
    }

    /**
     * Ouvre la fenêtre de configuration des frais pour une classe donnée.
     */
    private void handleConfigureFees(Class clazz) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fee_configuration_dialog.fxml"));
            Parent root = loader.load();

            FeeConfigurationController controller = loader.getController();

            Stage owner = (Stage) searchField.getScene().getWindow();
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Configuration des frais - " + clazz.getName());
            dialogStage.initOwner(owner);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));

            controller.setDialogStage(dialogStage);
            // Initialiser le contrôleur avec la classe sélectionnée
            controller.initForClass(clazz);

            dialogStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture de la configuration des frais: " + e.getMessage());
        }
    }

    @FXML
    private void handleViewStats(Class clazz) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/class_statistics.fxml"));
            Parent root = loader.load();

            ClassStatisticsController controller = loader.getController();
            controller.initStatistics(clazz);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Statistiques - " + clazz.getName());
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root, 1000, 700));
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur: " + e.getMessage());
        }
    }

    @FXML
    private void handleExportClasses() {
        showAlert("Export", "Fonctionnalité à implémenter");
    }

    @FXML
    private void handleGridView() {
        tableViewContainer.setVisible(false);
        tableViewContainer.setManaged(false);
        classesGridContainer.setVisible(true);
        classesGridContainer.setManaged(true);
    }

    @FXML
    private void handleTableView() {
        classesGridContainer.setVisible(false);
        classesGridContainer.setManaged(false);
        tableViewContainer.setVisible(true);
        tableViewContainer.setManaged(true);
    }

    @FXML
    private void handleManageStudents() {
        handleStudents();
    }

    @FXML
    private void handleDashboard() {
        loadView("/dasbord.fxml", "Tableau de bord");
    }

    @FXML
    private void handleStudents() {
        loadView("/etudiant.fxml", "Gestion des étudiants");
    }

    @FXML
    private void handlePayments() {
        loadView("/paiement.fxml", "Gestion des paiements");
    }

    @FXML
    private void handleClasses() {
        // Déjà sur la page classes
    }

    @FXML
    private void handleReports() {
        loadView("/rapport.fxml", "Rapports");
    }

    @FXML
    private void handleAcademicYears() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/academic_year.fxml"));
            Parent root = loader.load();

            Stage owner = (Stage) searchField.getScene().getWindow();
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Gestion des années académiques");
            dialogStage.initOwner(owner);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            dialogStage.setScene(scene);
            dialogStage.setResizable(true);
            dialogStage.setMinWidth(750);
            dialogStage.setMinHeight(500);
            dialogStage.sizeToScene();
            dialogStage.centerOnScreen();

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la gestion des années académiques.");
        }
    }

    @FXML
    private void handleConfiguration() {
        showAlert("Configuration", "Fonctionnalité à implémenter");
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        loadView("/Login.fxml", "Connexion");
    }

    // ========== UTILITIES ==========

    /**
     * ✅ CORRECTION: Méthode loadView uniformisée pour préserver les dimensions
     */
    private void loadView(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) searchField.getScene().getWindow();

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
            showAlert("Erreur", "Impossible de charger la vue: " + fxmlPath);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText("Opération réussie");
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
}
