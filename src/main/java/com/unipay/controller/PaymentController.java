package com.unipay.controller;

import com.unipay.dao.*;
import com.unipay.model.Payment;
import com.unipay.model.Student;
import com.unipay.model.AcademicYear;
import com.unipay.service.PaymentService;
import com.unipay.service.ReceiptService;
import com.unipay.service.AcademicYearService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

public class PaymentController {
    @FXML private TextField searchField;
    @FXML private TextField advancedSearchField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<String> methodFilter;
    @FXML private TableView<Payment> paymentsTable;
    @FXML private Text todayCollectedLabel;
    @FXML private Text monthTotalLabel;
    @FXML private Text pendingValidationLabel;
    @FXML private Text collectionRateLabel;
    @FXML private Text transactionCountLabel;
    @FXML private Text cashAmountLabel;
    @FXML private Text transferAmountLabel;
    @FXML private Text mobileMoneyAmountLabel;
    @FXML private Text cardAmountLabel;
    @FXML private ProgressBar cashProgressBar;
    @FXML private ProgressBar transferProgressBar;
    @FXML private ProgressBar mobileMoneyProgressBar;
    @FXML private ProgressBar cardProgressBar;
    @FXML private Text todayTransactionsLabel;
    @FXML private Text todayValidatedLabel;
    @FXML private Text todayPendingLabel;
    @FXML private Text todayTotalLabel;
    @FXML private Text userNameLabel;
    @FXML private Label avatarText;

    private PaymentDAO paymentDAO;
    private StudentDAO studentDAO;
    private ClassDAO classDAO;
    private PaymentService paymentService;
    private ReceiptService receiptService;
    private ObservableList<Payment> paymentsList;
    private Map<Integer, String> studentNameCache;
    private Map<Integer, String> classNameCache;
    private AcademicYearService academicYearService;
    private AcademicYear currentYear;

    @FXML
    public void initialize() {
        paymentDAO = new PaymentDAO();
        studentDAO = new StudentDAO();
        classDAO = new ClassDAO();
        paymentService = new PaymentService();
        receiptService = new ReceiptService();
        paymentsList = FXCollections.observableArrayList();
        studentNameCache = new HashMap<>();
        classNameCache = new HashMap<>();

        academicYearService = new AcademicYearService();
        loadCurrentAcademicYear();

        setupFilters();
        setupTable();
        loadPayments();
        loadStatistics();
        loadTodaySummary();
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

    private java.util.List<Payment> getPaymentsForCurrentYear() throws SQLException {
        java.util.List<Payment> all = paymentDAO.findAll();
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

    private void setupFilters() {
        statusFilter.setItems(FXCollections.observableArrayList(
                "Tous les statuts", "EN_ATTENTE", "VALIDE", "ANNULE"
        ));

        methodFilter.setItems(FXCollections.observableArrayList(
                "Toutes les méthodes", "ESPECES", "VIREMENT", "MOBILE_MONEY", "CARTE"
        ));
    }

    private void setupTable() {
        paymentsTable.getColumns().clear();

        TableColumn<Payment, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        dateCol.setPrefWidth(100);

        TableColumn<Payment, String> studentCol = new TableColumn<>("Étudiant");
        studentCol.setCellValueFactory(cellData -> {
            Payment p = cellData.getValue();
            if (p == null || p.getStudentId() == 0) {
                return new SimpleStringProperty("");
            }
            int studentId = p.getStudentId();
            String cached = studentNameCache.get(studentId);
            if (cached != null) {
                return new SimpleStringProperty(cached);
            }
            try {
                Student s = studentDAO.findById(studentId);
                if (s != null) {
                    String fullName = s.getFullName();
                    studentNameCache.put(studentId, fullName);
                    return new SimpleStringProperty(fullName);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return new SimpleStringProperty("");
        });
        studentCol.setPrefWidth(150);

        TableColumn<Payment, String> classCol = new TableColumn<>("Classe");
        classCol.setCellValueFactory(cellData -> {
            Payment p = cellData.getValue();
            if (p == null || p.getStudentId() == 0) {
                return new SimpleStringProperty("");
            }
            int studentId = p.getStudentId();
            try {
                Student s = studentDAO.findById(studentId);
                if (s == null || s.getClassId() == 0) {
                    return new SimpleStringProperty("");
                }
                int classId = s.getClassId();
                String cached = classNameCache.get(classId);
                if (cached != null) {
                    return new SimpleStringProperty(cached);
                }
                com.unipay.model.Class clazz = classDAO.findById(classId);
                if (clazz != null) {
                    String name = clazz.getName();
                    classNameCache.put(classId, name);
                    return new SimpleStringProperty(name);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return new SimpleStringProperty("");
        });
        classCol.setPrefWidth(120);

        TableColumn<Payment, String> periodCol = new TableColumn<>("Période");
        periodCol.setCellValueFactory(new PropertyValueFactory<>("period"));
        periodCol.setPrefWidth(100);

        TableColumn<Payment, Double> amountCol = new TableColumn<>("Montant");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(120);
        amountCol.setCellFactory(column -> new TableCell<Payment, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("%.0f FCFA", amount));
                }
            }
        });

        paymentsTable.getColumns().addAll(
                dateCol,
                studentCol,
                classCol,
                periodCol,
                amountCol
        );

        paymentsTable.setRowFactory(tv -> {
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

    private void loadPayments() {
        try {
            paymentsList.clear();
            paymentsList.addAll(getPaymentsForCurrentYear());
            paymentsTable.setItems(paymentsList);
            updateTransactionCount();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les paiements");
        }
    }

    private void loadStatistics() {
        try {
            LocalDate today = LocalDate.now();
            double todayTotal = getPaymentsForCurrentYear().stream()
                    .filter(p -> p.getPaymentDate().equals(today) && "VALIDE".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();

            todayCollectedLabel.setText(formatCompactAmount(todayTotal));

            int currentMonth = LocalDate.now().getMonthValue();
            int currentYear = LocalDate.now().getYear();
            double monthTotal = getPaymentsForCurrentYear().stream()
                    .filter(p -> p.getPaymentDate() != null
                            && p.getPaymentDate().getYear() == currentYear
                            && p.getPaymentDate().getMonthValue() == currentMonth
                            && "VALIDE".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();
            monthTotalLabel.setText(formatCompactAmount(monthTotal));

            double pendingTotal = getPaymentsForCurrentYear().stream()
                    .filter(p -> "EN_ATTENTE".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();
            pendingValidationLabel.setText(formatCompactAmount(pendingTotal));

            double pendingMonthTotal = getPaymentsForCurrentYear().stream()
                    .filter(p -> "EN_ATTENTE".equals(p.getStatus()))
                    .filter(p -> p.getPaymentDate().getYear() == currentYear
                            && p.getPaymentDate().getMonthValue() == currentMonth)
                    .mapToDouble(Payment::getAmount)
                    .sum();

            double expectedMonthTotal = monthTotal + pendingMonthTotal;
            double collectionRate = 0.0;
            if (expectedMonthTotal > 0) {
                collectionRate = (monthTotal / expectedMonthTotal) * 100.0;
            }
            collectionRateLabel.setText(String.format("%.0f%%", collectionRate));

            updatePaymentMethodsStats();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updatePaymentMethodsStats() {
        try {
            double total = getPaymentsForCurrentYear().stream()
                    .filter(p -> "VALIDE".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();

            double cash = getPaymentsForCurrentYear().stream()
                    .filter(p -> "ESPECES".equals(p.getPaymentMethod()) && "VALIDE".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();

            double transfer = getPaymentsForCurrentYear().stream()
                    .filter(p -> "VIREMENT".equals(p.getPaymentMethod()) && "VALIDE".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();

            double mobile = getPaymentsForCurrentYear().stream()
                    .filter(p -> "MOBILE_MONEY".equals(p.getPaymentMethod()) && "VALIDE".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();

            double card = getPaymentsForCurrentYear().stream()
                    .filter(p -> "CARTE".equals(p.getPaymentMethod()) && "VALIDE".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();

            cashAmountLabel.setText(formatCompactAmount(cash));
            transferAmountLabel.setText(formatCompactAmount(transfer));
            mobileMoneyAmountLabel.setText(formatCompactAmount(mobile));
            cardAmountLabel.setText(formatCompactAmount(card));

            if (total > 0) {
                cashProgressBar.setProgress(cash / total);
                transferProgressBar.setProgress(transfer / total);
                mobileMoneyProgressBar.setProgress(mobile / total);
                cardProgressBar.setProgress(card / total);
            } else {
                cashProgressBar.setProgress(0);
                transferProgressBar.setProgress(0);
                mobileMoneyProgressBar.setProgress(0);
                cardProgressBar.setProgress(0);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadTodaySummary() {
        try {
            LocalDate today = LocalDate.now();
            java.util.List<Payment> todayPayments = getPaymentsForCurrentYear().stream()
                    .filter(p -> p.getPaymentDate().equals(today))
                    .toList();
            long todayCount = todayPayments.size();
            long validated = todayPayments.stream()
                    .filter(p -> "VALIDE".equals(p.getStatus()))
                    .count();
            long pending = todayPayments.stream()
                    .filter(p -> "EN_ATTENTE".equals(p.getStatus()))
                    .count();
            double total = todayPayments.stream()
                    .filter(p -> "VALIDE".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();

            todayTransactionsLabel.setText(String.valueOf(todayCount));
            todayValidatedLabel.setText(String.valueOf(validated));
            todayPendingLabel.setText(String.valueOf(pending));
            todayTotalLabel.setText(formatCompactAmount(total));
        } catch (SQLException e) {
            e.printStackTrace();
        }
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

    @FXML
    private void handleResetFilters() {
        advancedSearchField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        statusFilter.setValue(null);
        methodFilter.setValue(null);
        loadPayments();
    }

    @FXML
    private void handleNewPayment() {
        showPaymentDialog(null);
    }

    @FXML
    private void handleApplyFilters() {
        try {
            String searchTerm = advancedSearchField.getText();
            String status = statusFilter.getValue();
            String method = methodFilter.getValue();
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();

            java.util.List<Payment> results = paymentService.advancedSearch(
                    searchTerm, status, method, startDate, endDate
            );

            paymentsList.clear();
            paymentsList.addAll(results);
            paymentsTable.setItems(paymentsList);
        } catch (SQLException e) {
            showError("Erreur BD", "Impossible de rechercher");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBulkImport() {
        showAlert("Import groupé", "Fonctionnalité à implémenter");
    }

    @FXML
    private void handleExportPayments() {
        showAlert("Export", "Fonctionnalité à implémenter");
    }

    /**
     * ✅ CORRECTION MAJEURE: Utiliser PaymentService au lieu de PaymentDAO
     * pour bénéficier de TOUTES les validations métier
     */
    @FXML
    private void handleValidateSelected() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Aucune sélection", "Veuillez sélectionner un paiement à valider.");
            return;
        }

        // Vérifier que le paiement est bien en attente
        if (!"EN_ATTENTE".equals(selected.getStatus())) {
            showWarning("Statut invalide", 
                "Ce paiement ne peut pas être validé.\nStatut actuel : " + selected.getStatus());
            return;
        }

        // Afficher un dialogue de confirmation avec les détails
        try {
            Student student = studentDAO.findById(selected.getStudentId());
            if (student == null) {
                showError("Erreur", "Étudiant introuvable.");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmer la validation");
            confirm.setHeaderText("Validation du paiement");
            confirm.setContentText(String.format(
                "Étudiant : %s\n" +
                "Montant : %.0f FCFA\n" +
                "Méthode : %s\n" +
                "Date : %s\n\n" +
                "Voulez-vous valider ce paiement ?",
                student.getFullName(),
                selected.getAmount(),
                selected.getPaymentMethod(),
                selected.getPaymentDate()
            ));

            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // ✅ Utiliser PaymentService pour bénéficier des validations
                String username = SessionManager.getInstance().getCurrentUser().getUsername();
                
                try {
                    paymentService.validatePayment(selected.getId(), username);
                    
                    loadPayments();
                    loadStatistics();
                    loadTodaySummary();
                    
                    showSuccess("Validation réussie", 
                        String.format("Le paiement de %.0f FCFA a été validé avec succès.", 
                        selected.getAmount()));
                        
                } catch (PaymentService.ValidationException e) {
                    // ✅ Afficher l'erreur métier de manière claire
                    showError("Validation impossible", e.getMessage());
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Erreur technique", 
                "Une erreur est survenue lors de la validation du paiement.\n" +
                "Veuillez contacter l'administrateur.");
        }
    }

    @FXML
    private void handlePrintReceipts() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection", "Veuillez sélectionner un paiement");
            return;
        }

        try {
            String html = receiptService.generateReceiptHTML(selected);
            showInfo("Reçu", "Le reçu a été généré au format HTML.\n" +
                    "Numéro: " + selected.getReceiptNumber());
        } catch (Exception e) {
            showError("Erreur", "Impossible de générer le reçu: " + e.getMessage());
        }
    }

    @FXML
    private void handleDailyReport() {
        try {
            LocalDate today = LocalDate.now();
            java.util.List<Payment> todayPayments = paymentDAO.findByDateRange(today, today);
            String html = receiptService.generateDailyReportHTML(todayPayments, today);
            showInfo("Rapport", "Rapport journalier généré avec " + todayPayments.size() + " transactions");
        } catch (SQLException e) {
            showError("Erreur BD", "Impossible de générer le rapport");
        }
    }

    @FXML
    private void handleReconciliation() {
        showDialog("/reconciliation.fxml", "Réconciliation Bancaire");
    }

    @FXML
    private void handlePendingPayments() {
        try {
            paymentsList.clear();
            for (Payment p : getPaymentsForCurrentYear()) {
                if ("EN_ATTENTE".equals(p.getStatus())) {
                    paymentsList.add(p);
                }
            }
            paymentsTable.setItems(paymentsList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCashRegister() {
        showDialog("/payment_statistics.fxml", "Statistiques des Paiements");
    }

    @FXML
    private void handleGenerateReceipts() {
        showDialog("/overdue_payments.fxml", "Alertes - Paiements en Retard");
    }

    @FXML
    private void handleEditPayment() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection", "Veuillez sélectionner un paiement");
            return;
        }

        showEditPaymentDialog(selected);
    }

    @FXML
    private void handleCancelPayment() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection", "Veuillez sélectionner un paiement");
            return;
        }

        if ("VALIDE".equals(selected.getStatus())) {
            showError("Opération impossible", 
                "Ce paiement est déjà validé.\n" +
                "Utilisez la fonction 'Reversal' pour annuler un paiement validé.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Annuler le Paiement");
        dialog.setHeaderText("Annulation du paiement");
        dialog.setContentText("Motif de l'annulation :");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            try {
                paymentService.cancelPayment(selected.getId(), result.get());
                loadPayments();
                loadStatistics();
                loadTodaySummary();
                showSuccess("Annulation réussie", "Le paiement a été annulé.");
            } catch (SQLException e) {
                showError("Erreur BD", "Impossible d'annuler le paiement.");
                e.printStackTrace();
            } catch (PaymentService.ValidationException e) {
                showError("Validation", e.getMessage());
            }
        }
    }

    @FXML
    private void handleReversalPayment() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection", "Veuillez sélectionner un paiement");
            return;
        }

        if (!"VALIDE".equals(selected.getStatus())) {
            showError("Opération impossible", 
                "Seuls les paiements validés peuvent être inversés (reversal).\n" +
                "Statut actuel : " + selected.getStatus());
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.WARNING);
        confirm.setTitle("Confirmer le Reversal");
        confirm.setHeaderText("⚠️ Inversion de paiement");
        confirm.setContentText(String.format(
            "Vous êtes sur le point d'inverser le paiement n° %s\n" +
            "Montant : %.0f FCFA\n\n" +
            "Cette action créera un paiement négatif et remboursera l'étudiant.\n\n" +
            "⚠️ Cette opération est irréversible.\n\n" +
            "Confirmer l'inversion ?",
            selected.getReceiptNumber(),
            selected.getAmount()
        ));

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Motif du Reversal");
            dialog.setHeaderText("Inversion de paiement");
            dialog.setContentText("Motif de l'inversion :");

            Optional<String> reason = dialog.showAndWait();
            if (reason.isPresent() && !reason.get().trim().isEmpty()) {
                try {
                    String username = SessionManager.getInstance().getCurrentUser().getUsername();
                    paymentService.reversalPayment(selected.getId(), reason.get(), username);
                    loadPayments();
                    loadStatistics();
                    loadTodaySummary();
                    showSuccess("Reversal effectué", 
                        "Le paiement a été inversé et l'étudiant a été remboursé.");
                } catch (SQLException e) {
                    showError("Erreur technique", 
                        "Impossible d'effectuer le reversal.\n" + e.getMessage());
                    e.printStackTrace();
                } catch (PaymentService.ValidationException e) {
                    showError("Validation", e.getMessage());
                }
            }
        }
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
        // Déjà sur la page paiements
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
            dialogStage.setMinWidth(750);
            dialogStage.setMinHeight(500);
            dialogStage.sizeToScene();
            dialogStage.centerOnScreen();

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger la gestion des années académiques");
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

    private void showPaymentDialog(Payment payment) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/new_payment.fxml"));
            Parent root = loader.load();
            NewPaymentDialogController controller = loader.getController();

            if (currentYear != null) {
                controller.setAcademicYear(currentYear);
            }

            Stage owner = (Stage) paymentsTable.getScene().getWindow();
            Stage dialog = new Stage();
            dialog.setTitle("Enregistrer un nouveau paiement");
            dialog.initOwner(owner);
            dialog.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            dialog.setScene(scene);
            dialog.setResizable(true);
            dialog.setMinWidth(650);
            dialog.setMinHeight(480);
            dialog.sizeToScene();
            dialog.centerOnScreen();
            dialog.setOnHidden(e -> {
                if (controller.getCreatedPayment() != null) {
                    loadPayments();
                    loadStatistics();
                    loadTodaySummary();
                }
            });
            dialog.showAndWait();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir le dialogue de paiement");
            e.printStackTrace();
        }
    }

    private void showEditPaymentDialog(Payment payment) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edit_payment.fxml"));
            Parent root = loader.load();
            EditPaymentDialogController controller = loader.getController();
            controller.setPayment(payment);

            Stage dialog = new Stage();
            dialog.setTitle("Éditer le paiement");
            dialog.setScene(new Scene(root));
            dialog.setResizable(false);
            dialog.setOnHidden(e -> {
                if (controller.isSaved()) {
                    loadPayments();
                    loadStatistics();
                    loadTodaySummary();
                }
            });
            dialog.showAndWait();
        } catch (IOException e) {
            showError("Erreur", "Impossible d'ouvrir le dialogue d'édition");
            e.printStackTrace();
        }
    }

    private void showDialog(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage dialog = new Stage();
            dialog.setTitle(title);
            dialog.setScene(new Scene(root));
            dialog.setOnHidden(e -> {
                try {
                    loadPayments();
                    loadStatistics();
                    loadTodaySummary();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            dialog.showAndWait();
        } catch (IOException e) {
            showError("Erreur", "Impossible d'ouvrir le dialogue");
            e.printStackTrace();
        }
    }

    private void updateTransactionCount() {
        try {
            LocalDate now = LocalDate.now();
            LocalDate startOfMonth = now.withDayOfMonth(1);
            LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());

            int count = (int) getPaymentsForCurrentYear().stream()
                    .filter(p -> !p.getPaymentDate().isBefore(startOfMonth)
                            && !p.getPaymentDate().isAfter(endOfMonth))
                    .count();
            transactionCountLabel.setText(count + " transactions ce mois");
        } catch (SQLException e) {
            transactionCountLabel.setText("0 transactions ce mois");
        }
    }

    private void loadView(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) searchField.getScene().getWindow();
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();
            boolean wasMaximized = stage.isMaximized();

            Scene newScene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(newScene);
            stage.setTitle(title);

            if (wasMaximized) {
                stage.setMaximized(true);
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la vue: " + fxmlPath);
        }
    }

    /**
     * ✅ Méthodes d'affichage d'alertes cohérentes et professionnelles
     */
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
        alert.setHeaderText("❌ Erreur");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText("⚠️ Attention");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText("✅ Succès");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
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