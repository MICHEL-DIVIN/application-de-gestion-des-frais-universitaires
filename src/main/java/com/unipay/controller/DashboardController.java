package com.unipay.controller;

import com.unipay.dao.ClassDAO;
import com.unipay.dao.PaymentDAO;
import com.unipay.dao.StudentDAO;
import com.unipay.model.Class;
import com.unipay.model.Payment;
import com.unipay.model.Student;
import com.unipay.model.AcademicYear;
import com.unipay.service.AcademicYearService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.text.Text;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class DashboardController {
    @FXML private TextField searchField;
    @FXML private ComboBox<AcademicYear> academicYearCombo;

    // Tuiles de statistiques principales
    @FXML private Text totalStudentsText;
    @FXML private Text monthlyPaymentsText;
    @FXML private Text pendingPaymentsText;
    @FXML private Text overdueAmountText;

    // Statistiques rapides
    @FXML private Text paymentRateText;
    @FXML private ProgressBar paymentRateProgress;
    @FXML private Text newStudentsText;
    @FXML private ProgressBar newStudentsProgress;
    @FXML private Text validatedPaymentsText;
    @FXML private ProgressBar validatedPaymentsProgress;

    @FXML private TableView<Payment> recentPaymentsTable;
    @FXML private TableColumn<Payment, String> studentColumn;
    @FXML private TableColumn<Payment, String> classColumn;
    @FXML private TableColumn<Payment, Double> amountColumn;
    @FXML private TableColumn<Payment, LocalDate> dateColumn;
    @FXML private TableColumn<Payment, String> statusColumn;

    @FXML private Text userNameLabel;
    @FXML private Label avatarText;

    private StudentDAO studentDAO;
    private PaymentDAO paymentDAO;
    private ClassDAO classDAO;
    private AcademicYearService academicYearService;
    private AcademicYear currentYear;

    @FXML
    public void initialize() {
        studentDAO = new StudentDAO();
        paymentDAO = new PaymentDAO();
        classDAO = new ClassDAO();
        academicYearService = new AcademicYearService();

        initializeAcademicYearSelector();
        setupTable();
        loadStatistics();
        loadRecentPayments();
        updateUserProfile();
    }

    private String formatCompactAmount(double amount) {
        double abs = Math.abs(amount);

        if (abs < 1_000) {
            return String.format("%.0f FCFA", amount);
        } else if (abs < 1_000_000) {
            return String.format("%.1fK FCFA", amount / 1_000);
        } else if (abs < 1_000_000_000) {
            return String.format("%.1fM FCFA", amount / 1_000_000);
        } else {
            return String.format("%.1fB FCFA", amount / 1_000_000_000);
        }
    }

    private void initializeAcademicYearSelector() {
        if (academicYearCombo == null) {
            return;
        }
        try {
            var years = academicYearService.getAllAcademicYears();
            academicYearCombo.setItems(FXCollections.observableArrayList(years));

            AcademicYear current = academicYearService.getCurrentAcademicYear();
            if (current != null) {
                currentYear = current;
                // Sélectionner l'année courante si elle existe
                for (AcademicYear y : years) {
                    if (y.getId() == current.getId()) {
                        academicYearCombo.getSelectionModel().select(y);
                        break;
                    }
                }
            }

            academicYearCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldYear, newYear) -> {
                if (newYear != null) {
                    try {
                        academicYearService.setCurrentAcademicYear(newYear.getId());
                        currentYear = newYear;
                        // Rafraîchir les statistiques du tableau de bord pour la nouvelle année
                        loadStatistics();
                        loadRecentPayments();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewAllPayments() {
        handlePayments();
    }

    private void setupTable() {
        studentColumn.setCellValueFactory(cellData -> {
            Payment payment = cellData.getValue();
            if (payment == null) return new SimpleStringProperty("");
            try {
                Student student = studentDAO.findById(payment.getStudentId());
                return new SimpleStringProperty(student != null ? student.getFullName() : "");
            } catch (SQLException e) {
                return new SimpleStringProperty("");
            }
        });

        classColumn.setCellValueFactory(cellData -> {
            Payment payment = cellData.getValue();
            if (payment == null) return new SimpleStringProperty("");
            try {
                Student student = studentDAO.findById(payment.getStudentId());
                if (student == null) {
                    return new SimpleStringProperty("");
                }
                Class clazz = classDAO.findById(student.getClassId());
                return new SimpleStringProperty(clazz != null ? clazz.getName() : "");
            } catch (SQLException e) {
                return new SimpleStringProperty("");
            }
        });
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Double-clic sur une ligne de paiement récent pour ouvrir la fiche détaillée de l'étudiant
        recentPaymentsTable.setRowFactory(tv -> {
            TableRow<Payment> row = new TableRow<Payment>() {
                @Override
                protected void updateItem(Payment item, boolean empty) {
                    super.updateItem(item, empty);
                }
            };
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Payment payment = row.getItem();
                    try {
                        Student student = studentDAO.findById(payment.getStudentId());
                        if (student != null) {
                            showStudentDetailsDialog(student);
                        }
                    } catch (SQLException e) {
                        showAlert("Erreur", "Impossible de charger les détails de l'étudiant");
                    }
                }
            });
            return row;
        });
    }

    private java.util.List<Student> getStudentsForCurrentYear() throws java.sql.SQLException {
        if (currentYear == null) {
            return studentDAO.findAll();
        }
        return studentDAO.findByAcademicYear(currentYear.getId());
    }

    private java.util.List<Payment> getPaymentsForCurrentYear() throws java.sql.SQLException {
        var all = paymentDAO.findAll();
        if (currentYear == null) {
            return all;
        }
        int yearId = currentYear.getId();
        java.util.List<Payment> filtered = new java.util.ArrayList<>();
        for (Payment p : all) {
            Student s = studentDAO.findById(p.getStudentId());
            if (s != null && s.getAcademicYearId() == yearId) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    private void loadStatistics() {
        try {
            var students = getStudentsForCurrentYear();
            var payments = getPaymentsForCurrentYear();

            int totalStudents = students.size();
            totalStudentsText.setText(String.valueOf(totalStudents));

            // Total paiements du mois courant
            LocalDate now = LocalDate.now();
            double monthlyTotal = payments.stream()
                    .filter(p -> p.getPaymentDate() != null
                            && p.getPaymentDate().getYear() == now.getYear()
                            && p.getPaymentDate().getMonthValue() == now.getMonthValue())
                    .mapToDouble(Payment::getAmount)
                    .sum();
            monthlyPaymentsText.setText(formatCompactAmount(monthlyTotal));

            // Nombre de paiements en attente et montant impayé total côté étudiants
            long pendingCount = payments.stream()
                    .filter(p -> !"VALIDE".equalsIgnoreCase(p.getStatus()))
                    .count();
            pendingPaymentsText.setText(String.valueOf(pendingCount));

            double overdueTotal = students.stream()
                    .mapToDouble(Student::getBalance)
                    .filter(b -> b > 0)
                    .sum();
            overdueAmountText.setText(formatCompactAmount(overdueTotal));

            // Taux de paiement global basé sur montants étudiants
            double totalFees = students.stream().mapToDouble(Student::getTotalAmount).sum();
            double totalPaid = students.stream().mapToDouble(Student::getPaidAmount).sum();
            double rate = 0.0;
            if (totalFees > 0) {
                rate = (totalPaid / totalFees);
            }
            paymentRateProgress.setProgress(rate);
            paymentRateText.setText(String.format("%.1f%%", rate * 100));

            // Nouveaux étudiants du mois courant (basé sur enrollmentDate)
            long newStudents = students.stream()
                    .filter(s -> s.getEnrollmentDate() != null
                            && s.getEnrollmentDate().getYear() == now.getYear()
                            && s.getEnrollmentDate().getMonthValue() == now.getMonthValue())
                    .count();
            newStudentsText.setText(String.valueOf(newStudents));
            double newStudentsRatio = totalStudents > 0 ? (double) newStudents / totalStudents : 0.0;
            newStudentsProgress.setProgress(newStudentsRatio);

            // Nombre de paiements validés ce mois-ci
            long validatedCount = payments.stream()
                    .filter(p -> "VALIDE".equalsIgnoreCase(p.getStatus())
                            && p.getPaymentDate() != null
                            && p.getPaymentDate().getYear() == now.getYear()
                            && p.getPaymentDate().getMonthValue() == now.getMonthValue())
                    .count();
            validatedPaymentsText.setText(String.valueOf(validatedCount));
            double validatedRatio = payments.isEmpty() ? 0.0 : (double) validatedCount / payments.size();
            validatedPaymentsProgress.setProgress(validatedRatio);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRecentPayments() {
        try {
            var allPayments = getPaymentsForCurrentYear();
            int end = Math.min(10, allPayments.size());
            ObservableList<Payment> payments = FXCollections.observableArrayList(
                    allPayments.subList(0, end)
            );
            recentPaymentsTable.setItems(payments);
        } catch (SQLException e) {
            e.printStackTrace();
        }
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

    @FXML
    private void handleDashboard() {
        // Déjà sur le dashboard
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
        loadView("/Classe.fxml", "Gestion des classes");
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
            // Taille réduite mais toujours confortable, le contenu est scrollable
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
        // Écran de configuration des frais désactivé temporairement
        showAlert("Configuration", "L'écran de configuration des frais n'est pas encore disponible.");
    }

    @FXML
    private void handleNewStudent() {
        // Ouvrir directement le formulaire de création d'étudiant
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edit_student.fxml"));
            Parent root = loader.load();

            EditStudentDialogController controller = loader.getController();
            // Mode création sans parent (le rafraîchissement de la liste sera géré côté écran étudiants)
            controller.initForCreate(null);

            Stage owner = (Stage) searchField.getScene().getWindow();
            Stage dialog = new Stage();
            dialog.setTitle("Nouvel étudiant");
            dialog.initOwner(owner);
            dialog.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root, 600, 500);
            dialog.setScene(scene);
            dialog.setResizable(true);
            dialog.setMinWidth(500);
            dialog.setMinHeight(400);
            dialog.centerOnScreen();
            dialog.showAndWait();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir le formulaire étudiant");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleNewPayment() {
        // Ouvrir directement le dialogue de nouveau paiement
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/new_payment.fxml"));
            Parent root = loader.load();

            NewPaymentDialogController controller = loader.getController();
            // Transmettre l'année académique courante si disponible
            if (currentYear != null) {
                controller.setAcademicYear(currentYear);
            }

            Stage owner = (Stage) searchField.getScene().getWindow();
            Stage dialog = new Stage();
            dialog.setTitle("Enregistrer un nouveau paiement");
            dialog.initOwner(owner);
            dialog.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root, 650, 480);
            dialog.setScene(scene);
            dialog.setResizable(true);
            dialog.setMinWidth(650);
            dialog.setMinHeight(480);
            dialog.centerOnScreen();
            dialog.showAndWait();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir le dialogue de paiement");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleGenerateReport() {
        showAlert("Génération de rapport", "Fonctionnalité à implémenter");
    }

    @FXML
    private void handleExportData() {
        showAlert("Export de données", "Fonctionnalité à implémenter");
    }

    @FXML
    private void handleSettings() {
        handleConfiguration();
    }

    @FXML
    private void handleProfile() {
        showAlert("Profil utilisateur", "Fonctionnalité à implémenter");
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        loadView("/Login.fxml", "Connexion - UniPayGestion");
    }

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

    private void showStudentDetailsDialog(Student student) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/student_details.fxml"));
            Parent root = loader.load();
            StudentDetailsDialogController controller = loader.getController();
            controller.setStudent(student);

            Stage dialog = new Stage();
            dialog.setTitle("Détails de l'étudiant - " + student.getFullName());
            Scene scene = new Scene(root, 900, 600);
            dialog.setScene(scene);
            dialog.setResizable(true);
            dialog.setMinWidth(800);
            dialog.setMinHeight(500);
            dialog.centerOnScreen();
            dialog.showAndWait();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir les détails de l'étudiant");
            e.printStackTrace();
        }
    }
}
