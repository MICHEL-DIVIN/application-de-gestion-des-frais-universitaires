package com.unipay.controller;

import com.unipay.dao.ClassDAO;
import com.unipay.dao.StudentDAO;
import com.unipay.model.*;
import com.unipay.service.ReportService;
import com.unipay.service.PDFExporter;
import com.unipay.service.ExcelExporter;
import com.unipay.service.AcademicYearService;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

/**
 * ✅ Contrôleur CORRIGÉ pour l'interface des rapports avancés
 * - Retour vers la page Rapports principale lors de la fermeture
 * - Navigation uniformisée qui préserve les dimensions
 */
public class ReportController implements Initializable {
    private final ReportService reportService = new ReportService();
    private final StudentDAO studentDAO = new StudentDAO();
    private final ClassDAO classDAO = new ClassDAO();
    private final AcademicYearService academicYearService = new AcademicYearService();
    private ReportData currentReport;

    private AcademicYear currentYear;

    @FXML private TextField searchField;
    @FXML private Text userNameLabel;
    @FXML private Label avatarText;
    @FXML private ComboBox<AcademicYear> academicYearCombo;

    @FXML private BorderPane mainBorderPane;
    @FXML private TabPane reportTabPane;

    // Tab: Paiements par date
    @FXML private TabPane dateTabPane;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Button generatePaymentByDateBtn;
    @FXML private TableView<PaymentReportRecord> paymentByDateTable;
    @FXML private TableColumn<PaymentReportRecord, LocalDate> dateColumn;
    @FXML private TableColumn<PaymentReportRecord, String> studentColumn;
    @FXML private TableColumn<PaymentReportRecord, String> classColumn;
    @FXML private TableColumn<PaymentReportRecord, Double> amountColumn;
    @FXML private TableColumn<PaymentReportRecord, String> methodColumn;

    // Tab: Paiements par étudiant
    @FXML private ComboBox<String> studentComboBox;
    @FXML private Button generatePaymentByStudentBtn;
    @FXML private TableView<PaymentReportRecord> paymentByStudentTable;
    @FXML private TableColumn<PaymentReportRecord, LocalDate> studentDateColumn;
    @FXML private TableColumn<PaymentReportRecord, Double> studentAmountColumn;
    @FXML private TableColumn<PaymentReportRecord, String> studentMethodColumn;
    @FXML private TableColumn<PaymentReportRecord, String> studentReceiptColumn;

    // Tab: Paiements par classe
    @FXML private ComboBox<String> classComboBox;
    @FXML private Button generatePaymentByClassBtn;
    @FXML private TableView<PaymentReportRecord> paymentByClassTable;
    @FXML private TableColumn<PaymentReportRecord, LocalDate> classDateColumn;
    @FXML private TableColumn<PaymentReportRecord, String> classStudentColumn;
    @FXML private TableColumn<PaymentReportRecord, Double> classAmountColumn;
    @FXML private TableColumn<PaymentReportRecord, String> classMethodColumn;

    // Tab: Paiements par méthode
    @FXML private Button generatePaymentByMethodBtn;
    @FXML private PieChart paymentMethodChart;

    // Tab: Étudiants en retard
    @FXML private Button generateOverdueBtn;
    @FXML private TableView<StudentOverdueRecord> overdueTable;
    @FXML private TableColumn<StudentOverdueRecord, String> overdueStudentColumn;
    @FXML private TableColumn<StudentOverdueRecord, String> overdueClassColumn;
    @FXML private TableColumn<StudentOverdueRecord, Double> overdueDueColumn;
    @FXML private TableColumn<StudentOverdueRecord, Double> overduePaidColumn;
    @FXML private TableColumn<StudentOverdueRecord, Double> overdueBalanceColumn;

    // Tab: Taux de paiement
    @FXML private Button generateRateBtn;
    @FXML private TableView<PaymentStatistic> rateTable;
    @FXML private TableColumn<PaymentStatistic, String> rateLabelColumn;
    @FXML private TableColumn<PaymentStatistic, Double> rateColumn;

    // Tab: Impayés
    @FXML private Button generateUnpaidBtn;
    @FXML private TableView<PaymentReportRecord> unpaidTable;
    @FXML private TableColumn<PaymentReportRecord, String> unpaidStudentColumn;
    @FXML private TableColumn<PaymentReportRecord, String> unpaidClassColumn;
    @FXML private TableColumn<PaymentReportRecord, Double> unpaidAmountColumn;
    @FXML private TableColumn<PaymentReportRecord, String> unpaidStatusColumn;

    // Mapping noms -> IDs pour les filtres
    private final Map<String, Integer> studentNameToId = new HashMap<>();
    private final Map<String, Integer> classNameToId = new HashMap<>();

    // Tab: Paiements par période
    @FXML private ComboBox<String> periodComboBox;
    @FXML private Button generatePeriodBtn;
    @FXML private BarChart<String, Number> periodChart;
    @FXML private CategoryAxis periodCategoryAxis;
    @FXML private NumberAxis periodNumberAxis;

    // Barre d'outils
    @FXML private HBox toolbarBox;
    @FXML private Button exportPdfBtn;
    @FXML private Button exportExcelBtn;
    @FXML private Button refreshBtn;
    @FXML private Label reportStatusLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadCurrentAcademicYear();

        setupDatePickers();
        setupComboBoxes();
        initializeAcademicYearSelector();
        setupTableColumns();
        setupEventHandlers();
        loadInitialData();

        updateUserProfile();
        setupWindowCloseHandler();
    }

    /**
     * Charge l'année académique courante définie globalement (tableau de bord).
     */
    private void loadCurrentAcademicYear() {
        try {
            currentYear = academicYearService.getCurrentAcademicYear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Initialise le sélecteur d'année académique dans l'écran de rapports avancés.
     * Utilise la même logique que le tableau de bord.
     */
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
                        // Rafraîchir les données filtrées par année
                        setupComboBoxes();
                        refreshAllData();
                    } catch (Exception e) {
                        e.printStackTrace();
                        showError("Erreur", "Impossible de charger les données pour l'année sélectionnée");
                    }
                }
            });
            
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    
    
    /**
     * ✅ Configure le gestionnaire de fermeture de fenêtre
     * Retourne à la page des rapports au lieu de fermer l'application
     */
    private void setupWindowCloseHandler() {
        Platform.runLater(() -> {
            Stage stage = getStage();

            if (stage != null) {
                stage.setOnCloseRequest(event -> {
                    // Empêcher la fermeture par défaut
                    event.consume();
                    
                    // Retourner à la page des rapports principale
                    loadView("/rapport.fxml", "Rapports");
                });
            }
        });
    }

    /**
     * ✅ Méthode utilitaire pour récupérer le stage
     */
    private Stage getStage() {
        if (searchField != null && searchField.getScene() != null) {
            return (Stage) searchField.getScene().getWindow();
        } else if (mainBorderPane != null && mainBorderPane.getScene() != null) {
            return (Stage) mainBorderPane.getScene().getWindow();
        } else if (reportTabPane != null && reportTabPane.getScene() != null) {
            return (Stage) reportTabPane.getScene().getWindow();
        }
        return null;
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

    private void setupDatePickers() {
        LocalDate today = LocalDate.now();
        endDatePicker.setValue(today);
        startDatePicker.setValue(today.minusMonths(1));
    }

    private void setupComboBoxes() {
        periodComboBox.setItems(FXCollections.observableArrayList("Jour", "Semaine", "Mois"));
        periodComboBox.setValue("Mois");

        // Charger les étudiants de l'année courante (ou tous si aucune année définie)
        try {
            studentComboBox.getItems().clear();
            studentNameToId.clear();
            java.util.List<Student> students;
            if (currentYear != null) {
                students = studentDAO.findByAcademicYear(currentYear.getId());
            } else {
                students = studentDAO.findAll();
            }

            for (Student s : students) {
                String fullName = s.getFullName();
                studentComboBox.getItems().add(fullName);
                studentNameToId.put(fullName, s.getId());
            }
        } catch (Exception e) {
            // on ne bloque pas l'initialisation pour une erreur ici
        }

        // Charger les classes de l'année courante (ou toutes si aucune année définie)
        try {
            classComboBox.getItems().clear();
            classNameToId.clear();
            java.util.List<com.unipay.model.Class> classes;
            if (currentYear != null) {
                classes = classDAO.findByAcademicYear(currentYear.getId());
            } else {
                classes = classDAO.findAll();
            }

            for (com.unipay.model.Class c : classes) {
                String name = c.getName();
                classComboBox.getItems().add(name);
                classNameToId.put(name, c.getId());
            }
        } catch (Exception e) {
            // idem
        }
    }

    private void setupTableColumns() {
        // Paiements par date
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        studentColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        classColumn.setCellValueFactory(new PropertyValueFactory<>("className"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        methodColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        // Paiements par étudiant
        if (studentDateColumn != null) {
            studentDateColumn.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        }
        if (studentAmountColumn != null) {
            studentAmountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        }
        if (studentMethodColumn != null) {
            studentMethodColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        }
        if (studentReceiptColumn != null) {
            studentReceiptColumn.setCellValueFactory(new PropertyValueFactory<>("receiptNumber"));
        }

        // Paiements par classe
        if (classDateColumn != null) {
            classDateColumn.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        }
        if (classStudentColumn != null) {
            classStudentColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        }
        if (classAmountColumn != null) {
            classAmountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        }
        if (classMethodColumn != null) {
            classMethodColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        }

        // Étudiants en retard
        overdueStudentColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        overdueClassColumn.setCellValueFactory(new PropertyValueFactory<>("className"));
        overdueDueColumn.setCellValueFactory(new PropertyValueFactory<>("dueAmount"));
        overduePaidColumn.setCellValueFactory(new PropertyValueFactory<>("paidAmount"));
        overdueBalanceColumn.setCellValueFactory(new PropertyValueFactory<>("pendingAmount"));

        // Taux de paiement
        rateLabelColumn.setCellValueFactory(new PropertyValueFactory<>("label"));
        rateColumn.setCellValueFactory(new PropertyValueFactory<>("paymentRate"));

        // Impayés
        if (unpaidStudentColumn != null) {
            unpaidStudentColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        }
        if (unpaidClassColumn != null) {
            unpaidClassColumn.setCellValueFactory(new PropertyValueFactory<>("className"));
        }
        if (unpaidAmountColumn != null) {
            unpaidAmountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        }
        if (unpaidStatusColumn != null) {
            unpaidStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        }
    }

    private void setupEventHandlers() {
        generatePaymentByDateBtn.setOnAction(e -> generatePaymentByDate());
        generatePaymentByStudentBtn.setOnAction(e -> generatePaymentByStudent());
        generatePaymentByClassBtn.setOnAction(e -> generatePaymentByClass());
        generatePaymentByMethodBtn.setOnAction(e -> generatePaymentByMethod());
        generateOverdueBtn.setOnAction(e -> generateOverdueReport());
        generateRateBtn.setOnAction(e -> generatePaymentRateReport());
        generateUnpaidBtn.setOnAction(e -> generateUnpaidReport());
        generatePeriodBtn.setOnAction(e -> generatePaymentByPeriod());

        exportPdfBtn.setOnAction(e -> exportPDF());
        exportExcelBtn.setOnAction(e -> exportExcel());
        refreshBtn.setOnAction(e -> refreshAllData());
    }

    private void loadInitialData() {
        try {
            generatePaymentByDate();
        } catch (Exception e) {
            showError("Erreur lors du chargement des données", e.getMessage());
        }
    }

    @FXML
    private void generatePaymentByDate() {
        try {
            showLoading("Génération du rapport de paiements par date...");
            currentReport = reportService.generatePaymentReportByDate(
                    startDatePicker.getValue(),
                    endDatePicker.getValue()
            );

            ObservableList<PaymentReportRecord> items = FXCollections.observableArrayList();
            for (Object obj : currentReport.getData()) {
                if (obj instanceof PaymentReportRecord) {
                    items.add((PaymentReportRecord) obj);
                }
            }
            paymentByDateTable.setItems(items);
            updateStatusLabel("Paiements par date: " + currentReport.getTotalRecords() + " enregistrements");
        } catch (SQLException e) {
            showError("Erreur de base de données", e.getMessage());
        }
    }

    @FXML
    private void generatePaymentByStudent() {
        try {
            showLoading("Génération du rapport de paiements par étudiant...");
            String selectedStudent = studentComboBox.getValue();
            if (selectedStudent == null) {
                showError("Erreur", "Veuillez sélectionner un étudiant");
                return;
            }
            Integer studentId = studentNameToId.get(selectedStudent);
            if (studentId == null) {
                showError("Erreur", "Étudiant introuvable");
                return;
            }

            currentReport = reportService.generatePaymentReportByStudent(
                    studentId,
                    startDatePicker.getValue(),
                    endDatePicker.getValue()
            );

            ObservableList<PaymentReportRecord> items = FXCollections.observableArrayList();
            for (Object obj : currentReport.getData()) {
                if (obj instanceof PaymentReportRecord) {
                    items.add((PaymentReportRecord) obj);
                }
            }
            paymentByStudentTable.setItems(items);
            updateStatusLabel("Paiements pour " + selectedStudent + " : " + currentReport.getTotalRecords() + " enregistrements");
        } catch (Exception e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    private void generatePaymentByClass() {
        try {
            showLoading("Génération du rapport de paiements par classe...");
            String selectedClass = classComboBox.getValue();
            if (selectedClass == null) {
                showError("Erreur", "Veuillez sélectionner une classe");
                return;
            }
            Integer classId = classNameToId.get(selectedClass);
            if (classId == null) {
                showError("Erreur", "Classe introuvable");
                return;
            }

            currentReport = reportService.generatePaymentReportByClass(
                    classId,
                    startDatePicker.getValue(),
                    endDatePicker.getValue()
            );

            ObservableList<PaymentReportRecord> items = FXCollections.observableArrayList();
            for (Object obj : currentReport.getData()) {
                if (obj instanceof PaymentReportRecord) {
                    items.add((PaymentReportRecord) obj);
                }
            }
            paymentByClassTable.setItems(items);
            updateStatusLabel("Paiements pour la classe " + selectedClass + " : " + currentReport.getTotalRecords() + " enregistrements");
        } catch (Exception e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    private void generatePaymentByMethod() {
        try {
            showLoading("Génération du rapport de paiements par méthode...");
            currentReport = reportService.generatePaymentReportByMethod(
                    startDatePicker.getValue(),
                    endDatePicker.getValue()
            );

            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            for (Object obj : currentReport.getData()) {
                if (obj instanceof PaymentStatistic) {
                    PaymentStatistic stat = (PaymentStatistic) obj;
                    pieData.add(new PieChart.Data(stat.getLabel(), stat.getTotalPaid()));
                }
            }
            paymentMethodChart.setData(pieData);
            updateStatusLabel("Rapport par méthode généré");
        } catch (SQLException e) {
            showError("Erreur de base de données", e.getMessage());
        }
    }

    @FXML
    private void generateOverdueReport() {
        try {
            showLoading("Génération du rapport des étudiants en retard...");
            currentReport = reportService.generateOverdueStudentReport();

            ObservableList<StudentOverdueRecord> items = FXCollections.observableArrayList();
            for (Object obj : currentReport.getData()) {
                if (obj instanceof StudentOverdueRecord) {
                    items.add((StudentOverdueRecord) obj);
                }
            }
            overdueTable.setItems(items);
            updateStatusLabel("Étudiants en retard: " + currentReport.getTotalRecords() + " enregistrements");
        } catch (SQLException e) {
            showError("Erreur de base de données", e.getMessage());
        }
    }

    @FXML
    private void generatePaymentRateReport() {
        try {
            showLoading("Génération du rapport du taux de paiement...");
            currentReport = reportService.generatePaymentRateReport();

            ObservableList<PaymentStatistic> items = FXCollections.observableArrayList();
            for (Object obj : currentReport.getData()) {
                if (obj instanceof PaymentStatistic) {
                    items.add((PaymentStatistic) obj);
                }
            }
            rateTable.setItems(items);
            updateStatusLabel("Taux de paiement: " + currentReport.getTotalRecords() + " classes");
        } catch (SQLException e) {
            showError("Erreur de base de données", e.getMessage());
        }
    }

    @FXML
    private void generateUnpaidReport() {
        try {
            showLoading("Génération du rapport des impayés...");
            currentReport = reportService.generateUnpaidReport();

            ObservableList<PaymentReportRecord> items = FXCollections.observableArrayList();
            for (Object obj : currentReport.getData()) {
                if (obj instanceof PaymentReportRecord) {
                    items.add((PaymentReportRecord) obj);
                }
            }
            unpaidTable.setItems(items);
            updateStatusLabel("Impayés: " + currentReport.getTotalRecords() + " enregistrements");
        } catch (SQLException e) {
            showError("Erreur de base de données", e.getMessage());
        }
    }

    @FXML
    private void generatePaymentByPeriod() {
        try {
            showLoading("Génération du rapport par période...");
            String periodLabel = periodComboBox.getValue();
            String period = periodLabel.equals("Jour") ? "DAY" : periodLabel.equals("Semaine") ? "WEEK" : "MONTH";

            currentReport = reportService.generatePaymentReportByPeriod(
                    period,
                    startDatePicker.getValue(),
                    endDatePicker.getValue()
            );

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Paiements");

            for (Object obj : currentReport.getData()) {
                if (obj instanceof PaymentStatistic) {
                    PaymentStatistic stat = (PaymentStatistic) obj;
                    series.getData().add(new XYChart.Data<>(stat.getLabel(), stat.getTotalPaid()));
                }
            }
            periodChart.getData().clear();
            periodChart.getData().add(series);
            updateStatusLabel("Rapport par période généré");
        } catch (SQLException e) {
            showError("Erreur de base de données", e.getMessage());
        }
    }

    @FXML
    private void exportPDF() {
        if (currentReport == null) {
            showError("Erreur", "Veuillez d'abord générer un rapport");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter en PDF");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF files (*.pdf)", "*.pdf")
        );
        File file = fileChooser.showSaveDialog(getStage());

        if (file != null) {
            try {
                PDFExporter exporter = new PDFExporter();
                exporter.exportReport(currentReport, file.getAbsolutePath());
                showInfo("Succès", "Rapport exporté en PDF avec succès");
            } catch (Exception e) {
                showError("Erreur d'exportation", e.getMessage());
            }
        }
    }

    @FXML
    private void exportExcel() {
        if (currentReport == null) {
            showError("Erreur", "Veuillez d'abord générer un rapport");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter en Excel");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel files (*.xlsx)", "*.xlsx")
        );
        File file = fileChooser.showSaveDialog(getStage());

        if (file != null) {
            try {
                ExcelExporter exporter = new ExcelExporter();
                exporter.exportReport(currentReport, file.getAbsolutePath());
                showInfo("Succès", "Rapport exporté en Excel avec succès");
            } catch (Exception e) {
                showError("Erreur d'exportation", e.getMessage());
            }
        }
    }
    @FXML
    private void refreshAllData() {
        try {
            // Rafraîchir chaque onglet avec les données de l'année courante
            generatePaymentByDate();
            generatePaymentByMethod();
            generateOverdueReport();
            generatePaymentRateReport();
            generateUnpaidReport();
            generatePaymentByPeriod();
            
            showInfo("Succès", "Tous les rapports ont été actualisés pour l'année " + currentYear.getName());
        } catch (Exception e) {
            showError("Erreur", "Impossible de rafraîchir tous les rapports : " + e.getMessage());
        }
    }
    // ========================================
    // NAVIGATION HANDLERS
    // ========================================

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
        loadView("/Classe.fxml", "Gestion des classes");
    }

    @FXML
    private void handleReports() {
        // Retourner à la page des rapports principale
        loadView("/rapport.fxml", "Rapports");
    }

    @FXML
    private void handleAcademicYears() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/academic_year.fxml"));
            Parent root = loader.load();

            Stage owner = getStage();
            if (owner == null) {
                showError("Erreur", "Impossible d'ouvrir la fenêtre");
                return;
            }

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Gestion des années académiques");
            dialogStage.initOwner(owner);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            dialogStage.setScene(scene);            dialogStage.setResizable(true);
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
        showInfo("Configuration", "Fonctionnalité à implémenter");
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        loadView("/Login.fxml", "Connexion");
    }

    // ========================================
    // UTILITIES
    // ========================================

    /**
     * ✅ Méthode loadView uniformisée pour préserver les dimensions
     */
    private void loadView(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = getStage();
            if (stage == null) {
                showError("Erreur", "Impossible de trouver la fenêtre principale");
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
            showError("Erreur", "Impossible de charger la vue: " + fxmlPath);
        }
    }

    private void updateStatusLabel(String message) {
        Platform.runLater(() -> reportStatusLabel.setText(message));
    }

    private void showLoading(String message) {
        Platform.runLater(() -> {
            reportStatusLabel.setText(message);
            reportStatusLabel.setStyle("-fx-text-fill: #1976D2;");
        });
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        updateStatusLabel("Erreur: " + message);
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        updateStatusLabel(message);
    }
}