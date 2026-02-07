package com.unipay.controller;

import com.unipay.dao.ClassDAO;
import com.unipay.dao.StudentDAO;
import com.unipay.dao.ClassDAO.ClassStatistics;
import com.unipay.model.AcademicYear;
import com.unipay.service.AcademicYearService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Contrôleur professionnel pour la page Rapports & Analyses
 * 
 * Fonctionnalités principales :
 * - Affichage des statistiques consolidées des classes
 * - Filtrage par département, niveau et année académique
 * - Calcul du total encaissé par période
 * - Export des données en CSV
 * - Navigation vers les détails (stats et étudiants) de chaque classe
 * - Navigation fluide avec préservation des dimensions de fenêtre
 * - Gestion robuste des erreurs
 * 
 * @author UniPay Development Team
 * @version 2.1
 */
public class ReportsController {

    // ========== COMPOSANTS FXML ==========
    @FXML private TextField searchField;
    @FXML private GridPane classesGrid;
    @FXML private VBox tableViewContainer;
    @FXML private TableView<ClassStatistics> classesTable;

    // Filtres
    @FXML private ComboBox<String> departmentFilter;
    @FXML private ComboBox<String> levelFilter;
    @FXML private ComboBox<String> yearFilter;
    
    // DatePickers pour la période
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;

    // Labels de synthèse
    @FXML private Text totalClassesLabel;
    @FXML private Text totalStudentsLabel;
    @FXML private Text avgPaymentRateLabel;
    @FXML private Text totalUnpaidLabel;
    @FXML private Text periodTotalLabel;
    @FXML private Text userNameLabel;
    @FXML private Label avatarText;

    // ========== SERVICES ET DAO ==========
    private ClassDAO classDAO;
    private StudentDAO studentDAO;
    private AcademicYearService academicYearService;

    // ========== DONNÉES ==========
    private ObservableList<ClassStatistics> classStatsList;
    private AcademicYear currentYear;
    private final Map<String, Integer> yearNameToId = new HashMap<>();

    // ========== CONSTANTES ==========
    private static final int MAX_GRID_COLUMNS = 3;
    private static final String ALL_DEPARTMENTS = "Tous les départements";
    private static final String ALL_LEVELS = "Tous les niveaux";
    private static final String CURRENT_YEAR = "Année courante";
    private static final String CSV_HEADER = "Classe,Étudiants,Frais Annuels,Collecté,Attendu,Impayés,Taux de Paiement (%)";
    private static final String DATE_PATTERN = "dd/MM/yyyy";
    private static final String FILE_DATE_PATTERN = "yyyy-MM-dd";

    /**
     * Initialisation du contrôleur
     * Cette méthode est appelée automatiquement après le chargement du FXML
     */
    @FXML
    public void initialize() {
        initializeServices();
        initializeData();
        loadCurrentAcademicYear();
        setupDatePickers();
        setupFilters();
        setupClassesTable();
        updateUserProfile();
        handleTableView();
        reloadReports();
    }

    // ========== INITIALISATION ==========

    /**
     * Initialise les services et DAO nécessaires
     */
    private void initializeServices() {
        try {
            classDAO = new ClassDAO();
            studentDAO = new StudentDAO();
            academicYearService = new AcademicYearService();
        } catch (Exception e) {
            logError("Erreur lors de l'initialisation des services", e);
            showError("Erreur d'initialisation", "Impossible d'initialiser les services de l'application");
        }
    }

    /**
     * Initialise les structures de données
     */
    private void initializeData() {
        classStatsList = FXCollections.observableArrayList();
        yearNameToId.clear();
    }

    /**
     * Charge l'année académique courante
     */
    private void loadCurrentAcademicYear() {
        try {
            currentYear = academicYearService.getCurrentAcademicYear();
            if (currentYear == null) {
                logWarning("Aucune année académique courante définie");
            }
        } catch (Exception e) {
            logError("Erreur lors du chargement de l'année académique courante", e);
            currentYear = null;
        }
    }

    // ========== CONFIGURATION DES COMPOSANTS ==========

    /**
     * Configure les DatePickers pour le filtrage par période
     */
    private void setupDatePickers() {
        if (startDatePicker == null || endDatePicker == null) {
            logWarning("DatePickers non disponibles dans le FXML");
            return;
        }
        
        // Définir des dates par défaut (premier jour du mois au jour actuel)
        LocalDate today = LocalDate.now();
        endDatePicker.setValue(today);
        startDatePicker.setValue(today.withDayOfMonth(1));
        
        // Calculer le total initial
        calculatePeriodTotal();
        
        // Écouter les changements de dates
        startDatePicker.setOnAction(e -> calculatePeriodTotal());
        endDatePicker.setOnAction(e -> calculatePeriodTotal());
    }

    /**
     * Calcule et affiche le total encaissé sur la période sélectionnée
     */
    private void calculatePeriodTotal() {
        if (periodTotalLabel == null || startDatePicker == null || endDatePicker == null) {
            return;
        }
        
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        
        // Validation des dates
        if (startDate == null || endDate == null) {
            periodTotalLabel.setText("Total encaissé sur la période : -");
            periodTotalLabel.setStyle("-fx-fill: #64748b;");
            return;
        }
        
        if (startDate.isAfter(endDate)) {
            periodTotalLabel.setText("Total encaissé sur la période : Dates invalides");
            periodTotalLabel.setStyle("-fx-fill: #ef4444; -fx-font-weight: bold;");
            return;
        }
        
        // Calcul du total
        try {
            double total = classDAO.getTotalPaymentsByPeriod(startDate, endDate);
            periodTotalLabel.setText(String.format("Total encaissé sur la période : %.0f FCFA", total));
            periodTotalLabel.setStyle("-fx-fill: #10b981; -fx-font-weight: bold; -fx-font-size: 14px;");
        } catch (SQLException e) {
            logError("Erreur lors du calcul du total de la période", e);
            periodTotalLabel.setText("Total encaissé sur la période : Erreur de calcul");
            periodTotalLabel.setStyle("-fx-fill: #ef4444;");
        }
    }

    /**
     * Configure tous les filtres de la page
     */
    private void setupFilters() {
        try {
            List<com.unipay.model.Class> classes = loadClassesForCurrentYear();
            setupDepartmentFilter(classes);
            setupLevelFilter(classes);
            setupYearFilter();
            setupSearchField();
        } catch (SQLException e) {
            logError("Erreur lors de l'initialisation des filtres", e);
            showError("Erreur", "Impossible d'initialiser les filtres des rapports");
        }
    }

    /**
     * Configure le filtre de département
     */
    private void setupDepartmentFilter(List<com.unipay.model.Class> classes) {
        if (departmentFilter == null) return;

        Set<String> departments = extractDepartments(classes);
        
        ObservableList<String> items = FXCollections.observableArrayList();
        items.add(ALL_DEPARTMENTS);
        items.addAll(departments);

        departmentFilter.setItems(items);
        departmentFilter.getSelectionModel().selectFirst();
        departmentFilter.setOnAction(e -> reloadReports());
    }

    /**
     * Extrait la liste unique des départements
     */
    private Set<String> extractDepartments(List<com.unipay.model.Class> classes) {
        Set<String> departments = new TreeSet<>(); // TreeSet pour tri alphabétique
        for (com.unipay.model.Class clazz : classes) {
            if (clazz.getDepartment() != null && !clazz.getDepartment().isBlank()) {
                departments.add(clazz.getDepartment().trim());
            }
        }
        return departments;
    }

    /**
     * Configure le filtre de niveau
     */
    private void setupLevelFilter(List<com.unipay.model.Class> classes) {
        if (levelFilter == null) return;

        Set<String> levels = extractLevels(classes);
        
        ObservableList<String> items = FXCollections.observableArrayList();
        items.add(ALL_LEVELS);
        items.addAll(levels);

        levelFilter.setItems(items);
        levelFilter.getSelectionModel().selectFirst();
        levelFilter.setOnAction(e -> reloadReports());
    }

    /**
     * Extrait la liste unique des niveaux
     */
    private Set<String> extractLevels(List<com.unipay.model.Class> classes) {
        Set<String> levels = new TreeSet<>(); // TreeSet pour tri alphabétique
        for (com.unipay.model.Class clazz : classes) {
            if (clazz.getLevel() != null && !clazz.getLevel().isBlank()) {
                levels.add(clazz.getLevel().trim());
            }
        }
        return levels;
    }

    /**
     * Configure le filtre d'année académique
     */
    private void setupYearFilter() {
        if (yearFilter == null) return;

        ObservableList<String> items = FXCollections.observableArrayList();
        items.add(CURRENT_YEAR);

        try {
            List<AcademicYear> years = academicYearService.getAllAcademicYears();
            for (AcademicYear year : years) {
                if (year.getName() != null && !year.getName().isBlank()) {
                    items.add(year.getName());
                    yearNameToId.put(year.getName(), year.getId());
                }
            }
        } catch (Exception e) {
            logError("Erreur lors du chargement des années académiques", e);
        }

        yearFilter.setItems(items);
        yearFilter.getSelectionModel().selectFirst();
        yearFilter.setOnAction(e -> reloadReports());
    }

    /**
     * Configure le champ de recherche
     */
    private void setupSearchField() {
        if (searchField == null) return;

        searchField.setOnAction(e -> reloadReports());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                reloadReports();
            }
        });
    }

    /**
     * Configure la table des statistiques des classes
     */
    private void setupClassesTable() {
        if (classesTable == null) return;

        classesTable.getColumns().clear();

        // Création des colonnes
        TableColumn<ClassStatistics, String> nameCol = createColumn("Classe", "className");
        TableColumn<ClassStatistics, Integer> studentCountCol = createColumn("Étudiants", "studentCount");
        TableColumn<ClassStatistics, Double> feeCol = createColumn("Frais Annuels", "totalExpected");
        TableColumn<ClassStatistics, Double> collectedCol = createColumn("Collecté", "totalCollected");
        TableColumn<ClassStatistics, Double> expectedCol = createColumn("Attendu", "totalExpected");
        TableColumn<ClassStatistics, Double> balanceCol = createColumn("Impayés", "totalBalance");
        TableColumn<ClassStatistics, Double> rateCol = createColumn("Taux %", "paymentRate");

        classesTable.getColumns().addAll(
                nameCol, studentCountCol, feeCol, collectedCol, expectedCol, balanceCol, rateCol
        );

        classesTable.setItems(classStatsList);
    }

    /**
     * Crée une colonne de table générique
     */
    private <S, T> TableColumn<S, T> createColumn(String title, String property) {
        TableColumn<S, T> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }

    // ========== CHARGEMENT DES DONNÉES ==========

    /**
     * Charge les classes pour l'année courante ou toutes les classes
     */
    private List<com.unipay.model.Class> loadClassesForCurrentYear() throws SQLException {
        if (currentYear != null) {
            return classDAO.findByAcademicYear(currentYear.getId());
        } else {
            return classDAO.findAll();
        }
    }

    /**
     * Recharge tous les rapports et statistiques
     */
    private void reloadReports() {
        loadSummaryStats();
        loadClassDetails();
        calculatePeriodTotal();
    }

    /**
     * Charge les statistiques de synthèse
     */
    private void loadSummaryStats() {
        try {
            List<com.unipay.model.Class> classes = loadClassesForCurrentYear();
            int totalClasses = classes.size();
            int totalStudents = loadTotalStudents();
            SummaryStatistics stats = calculateSummaryStatistics(classes);
            updateSummaryLabels(totalClasses, totalStudents, stats);
        } catch (SQLException e) {
            logError("Erreur lors du chargement des statistiques", e);
            showError("Erreur", "Impossible de charger les statistiques des rapports");
        }
    }

    /**
     * Charge le nombre total d'étudiants
     */
    private int loadTotalStudents() throws SQLException {
        if (currentYear != null) {
            return studentDAO.findByAcademicYear(currentYear.getId()).size();
        } else {
            return studentDAO.findAll().size();
        }
    }

    /**
     * Calcule les statistiques de synthèse
     */
    private SummaryStatistics calculateSummaryStatistics(List<com.unipay.model.Class> classes) throws SQLException {
        double totalRate = 0.0;
        int rateCount = 0;
        double totalUnpaid = 0.0;

        for (com.unipay.model.Class clazz : classes) {
            ClassStatistics stats = classDAO.getStatistics(clazz.getId());
            if (stats != null) {
                totalRate += stats.paymentRate;
                rateCount++;
                totalUnpaid += stats.totalBalance;
            }
        }

        double avgRate = (rateCount > 0) ? (totalRate / rateCount) : 0.0;
        return new SummaryStatistics(avgRate, totalUnpaid);
    }

    /**
     * Met à jour les labels de synthèse
     */
    private void updateSummaryLabels(int totalClasses, int totalStudents, SummaryStatistics stats) {
        if (totalClassesLabel != null) {
            totalClassesLabel.setText(String.valueOf(totalClasses));
        }
        if (totalStudentsLabel != null) {
            totalStudentsLabel.setText(String.valueOf(totalStudents));
        }
        if (avgPaymentRateLabel != null) {
            avgPaymentRateLabel.setText(String.format("%.0f%%", stats.avgRate));
        }
        if (totalUnpaidLabel != null) {
            totalUnpaidLabel.setText(String.format("%.0f FCFA", stats.totalUnpaid));
        }
    }

    /**
     * Charge les détails de toutes les classes
     */
    private void loadClassDetails() {
        if (classesTable == null) return;

        classStatsList.clear();

        try {
            List<com.unipay.model.Class> classes = loadClassesForCurrentYear();

            for (com.unipay.model.Class clazz : classes) {
                ClassStatistics stats = classDAO.getStatistics(clazz.getId());
                if (stats != null) {
                    classStatsList.add(stats);
                }
            }

            populateClassGrid();

        } catch (SQLException e) {
            logError("Erreur lors du chargement des détails", e);
            showError("Erreur", "Impossible de charger les détails des classes");
        }
    }

    /**
     * Peuple la grille des cartes de classes
     */
    private void populateClassGrid() {
        if (classesGrid == null) return;

        classesGrid.getChildren().clear();

        int col = 0;
        int row = 0;

        for (ClassStatistics stats : classStatsList) {
            VBox card = createClassCard(stats);
            classesGrid.add(card, col, row);

            col++;
            if (col >= MAX_GRID_COLUMNS) {
                col = 0;
                row++;
            }
        }
    }

    // ========== CRÉATION DES CARTES DE CLASSES ==========

    /**
     * Crée une carte visuelle pour une classe
     */
    private VBox createClassCard(ClassStatistics stats) {
        VBox card = new VBox(16);
        card.getStyleClass().add("class-card");

        HBox header = createCardHeader(stats);
        Separator sepTop = createSeparator();
        VBox statsBox = createStatsSection(stats);
        Separator sepMid = createSeparator();
        VBox financialBox = createFinancialSection(stats);
        Separator sepBottom = createSeparator();
        HBox actionsRow = createActionsSection(stats);

        card.getChildren().addAll(
                header, sepTop, statsBox, sepMid, financialBox, sepBottom, actionsRow
        );

        return card;
    }

    /**
     * Crée l'en-tête de la carte
     */
    private HBox createCardHeader(ClassStatistics stats) {
        VBox headerTextBox = new VBox(4);
        Text classNameText = new Text(stats.className);
        classNameText.getStyleClass().add("class-name");
        headerTextBox.getChildren().add(classNameText);

        HBox header = new HBox();
        header.setAlignment(javafx.geometry.Pos.CENTER);
        header.getChildren().add(headerTextBox);

        return header;
    }

    /**
     * Crée un séparateur visuel
     */
    private Separator createSeparator() {
        Separator separator = new Separator();
        separator.getStyleClass().add("card-divider");
        return separator;
    }

    /**
     * Crée la section des statistiques
     */
    private VBox createStatsSection(ClassStatistics stats) {
        VBox statsBox = new VBox(12);

        HBox studentRow = createStatRow("Étudiants", 
            String.valueOf(stats.studentCount), 
            "class-stat-label", "class-stat-value");

        double feePerStudent = stats.studentCount > 0 ? 
            (stats.totalExpected / stats.studentCount) : 0.0;
        HBox feeRow = createStatRow("Frais annuels", 
            String.format("%.0f FCFA", feePerStudent), 
            "class-stat-label", "class-stat-value", "amount-cell");

        VBox rateBox = createPaymentRateSection(stats);

        statsBox.getChildren().addAll(studentRow, feeRow, rateBox);
        return statsBox;
    }

    /**
     * Crée une ligne de statistique
     */
    private HBox createStatRow(String label, String value, String... valueStyles) {
        HBox row = new HBox();
        row.setAlignment(javafx.geometry.Pos.CENTER);

        Text labelText = new Text(label);
        labelText.getStyleClass().add(valueStyles[0]);
        HBox.setHgrow(labelText, javafx.scene.layout.Priority.ALWAYS);

        Text valueText = new Text(value);
        for (int i = 1; i < valueStyles.length; i++) {
            valueText.getStyleClass().add(valueStyles[i]);
        }

        row.getChildren().addAll(labelText, valueText);
        return row;
    }

    /**
     * Crée la section du taux de paiement avec barre de progression
     */
    private VBox createPaymentRateSection(ClassStatistics stats) {
        VBox rateBox = new VBox(8);

        HBox rateRow = new HBox();
        rateRow.setAlignment(javafx.geometry.Pos.CENTER);

        Text rateLabel = new Text("Taux de paiement");
        rateLabel.getStyleClass().add("class-stat-label");
        HBox.setHgrow(rateLabel, javafx.scene.layout.Priority.ALWAYS);

        Text rateValue = new Text(String.format("%.0f%%", stats.paymentRate));
        rateValue.getStyleClass().add("class-stat-value");

        // Couleur selon le taux
        if (stats.paymentRate >= 80) {
            rateValue.getStyleClass().add("text-success");
        } else if (stats.paymentRate >= 50) {
            rateValue.getStyleClass().add("text-warning");
        } else {
            rateValue.getStyleClass().add("text-error");
        }

        rateRow.getChildren().addAll(rateLabel, rateValue);

        // Barre de progression
        ProgressBar rateBar = new ProgressBar();
        rateBar.setMaxWidth(Double.MAX_VALUE);
        rateBar.setProgress(Math.max(0, Math.min(1, stats.paymentRate / 100.0)));
        rateBar.getStyleClass().add("class-progress-bar");

        rateBox.getChildren().addAll(rateRow, rateBar);
        return rateBox;
    }

    /**
     * Crée la section financière
     */
    private VBox createFinancialSection(ClassStatistics stats) {
        VBox financialBox = new VBox(10);

        HBox collectedRow = createFinancialRow("Collecté", stats.totalCollected, "amount-success");
        HBox expectedRow = createFinancialRow("Attendu", stats.totalExpected, "amount-warning");
        HBox unpaidRow = createFinancialRow("Impayés", stats.totalBalance, "amount-error");

        financialBox.getChildren().addAll(collectedRow, expectedRow, unpaidRow);
        return financialBox;
    }

    /**
     * Crée une ligne financière
     */
    private HBox createFinancialRow(String label, double amount, String amountStyle) {
        HBox row = new HBox();
        row.setAlignment(javafx.geometry.Pos.CENTER);

        Text labelText = new Text(label);
        labelText.getStyleClass().add("class-financial-label");
        HBox.setHgrow(labelText, javafx.scene.layout.Priority.ALWAYS);

        Text valueText = new Text(String.format("%.0f FCFA", amount));
        valueText.getStyleClass().addAll("class-financial-value", amountStyle);

        row.getChildren().addAll(labelText, valueText);
        return row;
    }

    /**
     * Crée la section des actions
     */
    private HBox createActionsSection(ClassStatistics stats) {
        HBox actionsRow = new HBox(8);

        Button detailsBtn = new Button("Détails");
        detailsBtn.getStyleClass().add("class-action-btn");
        detailsBtn.setOnAction(e -> handleViewClassStats(stats));

        Button studentsBtn = new Button("Étudiants");
        studentsBtn.getStyleClass().add("class-action-btn-secondary");
        studentsBtn.setOnAction(e -> handleViewClassStudents(stats));

        HBox.setHgrow(detailsBtn, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(studentsBtn, javafx.scene.layout.Priority.ALWAYS);
        detailsBtn.setMaxWidth(Double.MAX_VALUE);
        studentsBtn.setMaxWidth(Double.MAX_VALUE);

        actionsRow.getChildren().addAll(detailsBtn, studentsBtn);
        return actionsRow;
    }

    /**
     * Affiche les statistiques détaillées d'une classe spécifique
     */
    private void handleViewClassStats(ClassStatistics stats) {
        try {
            // Récupérer l'objet Class complet à partir du classId
            com.unipay.model.Class clazz = classDAO.findById(stats.classId);
            
            if (clazz == null) {
                showError("Erreur", "Impossible de trouver la classe");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/class_statistics.fxml"));
            Parent root = loader.load();

            ClassStatisticsController controller = loader.getController();
            controller.initStatistics(clazz);

            Stage owner = getStage();
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Statistiques - " + clazz.getName());
            if (owner != null) {
                dialogStage.initOwner(owner);
            }
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root, 1000, 700));
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();
        } catch (SQLException e) {
            logError("Erreur lors de la récupération de la classe", e);
            showError("Erreur", "Impossible de charger la classe : " + e.getMessage());
        } catch (Exception e) {
            logError("Erreur lors de l'affichage des statistiques", e);
            showError("Erreur", "Impossible d'afficher les statistiques : " + e.getMessage());
        }
    }

    /**
     * Affiche la liste des étudiants d'une classe spécifique
     */
    private void handleViewClassStudents(ClassStatistics stats) {
        try {
            // Récupérer l'objet Class complet à partir du classId
            com.unipay.model.Class clazz = classDAO.findById(stats.classId);
            
            if (clazz == null) {
                showError("Erreur", "Impossible de trouver la classe");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/class_students.fxml"));
            Parent root = loader.load();

            ClassStudentsController controller = loader.getController();
            controller.initStudents(clazz);

            Stage owner = getStage();
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Étudiants de " + clazz.getName());
            if (owner != null) {
                dialogStage.initOwner(owner);
            }
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root, 800, 600));
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();
        } catch (SQLException e) {
            logError("Erreur lors de la récupération de la classe", e);
            showError("Erreur", "Impossible de charger la classe : " + e.getMessage());
        } catch (Exception e) {
            logError("Erreur lors de l'affichage des étudiants", e);
            showError("Erreur", "Impossible d'afficher les étudiants : " + e.getMessage());
        }
    }

    // ========== PROFIL UTILISATEUR ==========

    /**
     * Met à jour le profil utilisateur affiché
     */
    private void updateUserProfile() {
        if (!SessionManager.getInstance().isLoggedIn()) {
            logWarning("Aucun utilisateur connecté");
            return;
        }

        var user = SessionManager.getInstance().getCurrentUser();
        String name = user.getUsername();

        updateUserNameLabel(name);
        updateAvatarText(name);
    }

    /**
     * Met à jour le label du nom d'utilisateur
     */
    private void updateUserNameLabel(String name) {
        if (userNameLabel != null) {
            userNameLabel.setText(name != null ? name : "");
        }
    }

    /**
     * Met à jour le texte de l'avatar avec les initiales
     */
    private void updateAvatarText(String name) {
        if (avatarText == null) return;

        String initials = extractInitials(name);
        avatarText.setText(initials);
    }

    /**
     * Extrait les initiales d'un nom
     */
    private String extractInitials(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }

        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(1, parts[0].length())).toUpperCase();
        } else {
            return (parts[0].substring(0, 1) + 
                    parts[parts.length - 1].substring(0, 1)).toUpperCase();
        }
    }

    // ========== GESTIONNAIRES DE NAVIGATION ==========

    @FXML
    private void handleDashboard() {
        navigateToView("/dasbord.fxml", "Tableau de bord");
    }

    @FXML
    private void handleStudents() {
        navigateToView("/etudiant.fxml", "Gestion des étudiants");
    }

    @FXML
    private void handlePayments() {
        navigateToView("/paiement.fxml", "Gestion des paiements");
    }

    @FXML
    private void handleClasses() {
        navigateToView("/Classe.fxml", "Gestion des classes");
    }

    @FXML
    private void handleReports() {
        // Déjà sur la page rapports - ne rien faire
    }

    @FXML
    private void handleAdvancedPaymentReports() {
        navigateToView("/reports.fxml", "Rapports avancés - Paiements");
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        navigateToView("/Login.fxml", "Connexion - UniPayGestion");
    }

    // ========== GESTIONNAIRES D'ACTIONS ==========

    @FXML
    private void handleNewClass() {
    	 try {
             FXMLLoader loader = new FXMLLoader(getClass().getResource("/edit_class.fxml"));
             Parent root = loader.load();

             EditClassDialogController controller = loader.getController();
             controller.initNewClass();

             Stage owner = getStage();
             Stage dialogStage = new Stage();
             dialogStage.setTitle("Nouvelle Classe");
             if (owner != null) {
                 dialogStage.initOwner(owner);
             }
             dialogStage.initModality(Modality.APPLICATION_MODAL);
             Scene scene = new Scene(root);
             dialogStage.setScene(scene);
             dialogStage.setResizable(true);
             dialogStage.setMinWidth(600);
             dialogStage.setMinHeight(450);
             dialogStage.centerOnScreen();
             dialogStage.showAndWait();
         } catch (Exception e) {
             logError("Erreur lors de l'ouverture du dialogue de classe", (e instanceof RuntimeException) ? (RuntimeException) e : new RuntimeException(e));
             showError("Erreur", "Impossible d'ouvrir le formulaire de classe");
         }
    }

    /**
     * Gestionnaire d'export des données vers CSV
     */
    @FXML
    private void handleExportClasses() {
        if (classStatsList.isEmpty()) {
            showWarning("Export impossible", 
                       "Aucune donnée à exporter. Veuillez d'abord charger des classes.");
            return;
        }

        try {
            FileChooser fileChooser = createCsvFileChooser();
            Stage stage = getStage();
            
            if (stage == null) {
                showError("Erreur", "Impossible d'ouvrir le sélecteur de fichiers");
                return;
            }
            
            File file = fileChooser.showSaveDialog(stage);
            if (file != null) {
                exportToCSV(file);
                showInfo("Export réussi", 
                        "Les données ont été exportées avec succès vers :\n" + file.getName());
            }
            
        } catch (Exception e) {
            logError("Erreur lors de l'export", e);
            showError("Erreur d'export", 
                     "Impossible d'exporter les données : " + e.getMessage());
        }
    }

    /**
     * Crée un FileChooser configuré pour l'export CSV
     */
    private FileChooser createCsvFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter les données des classes");
        
        String fileName = "rapport_classes_" + 
            LocalDate.now().format(DateTimeFormatter.ofPattern(FILE_DATE_PATTERN)) + ".csv";
        fileChooser.setInitialFileName(fileName);
        
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
        );
        
        return fileChooser;
    }

    /**
     * Exporte les données vers un fichier CSV
     */
    private void exportToCSV(File file) throws Exception {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writeCSVHeader(writer);
            writeCSVData(writer);
            writeCSVSummary(writer);
            writeCSVMetadata(writer);
        }
    }

    /**
     * Écrit l'en-tête du CSV
     */
    private void writeCSVHeader(PrintWriter writer) {
        writer.println(CSV_HEADER);
    }

    /**
     * Écrit les données dans le CSV
     */
    private void writeCSVData(PrintWriter writer) {
        for (ClassStatistics stats : classStatsList) {
            writer.printf("%s,%d,%.2f,%.2f,%.2f,%.2f,%.2f%n",
                escapeCsv(stats.className),
                stats.studentCount,
                stats.totalExpected,
                stats.totalCollected,
                stats.totalExpected,
                stats.totalBalance,
                stats.paymentRate
            );
        }
    }

    /**
     * Écrit le résumé dans le CSV
     */
    private void writeCSVSummary(PrintWriter writer) {
        writer.println();
        writer.println("TOTAUX");
        
        int totalStudents = classStatsList.stream()
            .mapToInt(s -> s.studentCount)
            .sum();
        
        double totalCollected = classStatsList.stream()
            .mapToDouble(s -> s.totalCollected)
            .sum();
        
        double totalExpected = classStatsList.stream()
            .mapToDouble(s -> s.totalExpected)
            .sum();
        
        double totalBalance = classStatsList.stream()
            .mapToDouble(s -> s.totalBalance)
            .sum();
        
        double avgRate = classStatsList.stream()
            .mapToDouble(s -> s.paymentRate)
            .average()
            .orElse(0.0);
        
        writer.printf("Total,%d,%.2f,%.2f,%.2f,%.2f,%.2f%n",
            totalStudents,
            totalExpected,
            totalCollected,
            totalExpected,
            totalBalance,
            avgRate
        );
    }

    /**
     * Écrit les métadonnées dans le CSV
     */
    private void writeCSVMetadata(PrintWriter writer) {
        // Période sélectionnée
        if (startDatePicker != null && endDatePicker != null) {
            LocalDate start = startDatePicker.getValue();
            LocalDate end = endDatePicker.getValue();
            
            if (start != null && end != null) {
                writer.println();
                writer.printf("Période,Du %s au %s%n", 
                    start.format(DateTimeFormatter.ofPattern(DATE_PATTERN)),
                    end.format(DateTimeFormatter.ofPattern(DATE_PATTERN))
                );
            }
        }
        
        // Date d'export
        writer.println();
        writer.printf("Date d'export,%s%n", 
            LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_PATTERN))
        );
        
        // Utilisateur
        if (SessionManager.getInstance().isLoggedIn()) {
            writer.printf("Exporté par,%s%n", 
                SessionManager.getInstance().getCurrentUser().getUsername()
            );
        }
    }

    /**
     * Échappe les caractères spéciaux pour CSV
     */
    private String escapeCsv(String value) {
        if (value == null) return "";
        
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        
        return value;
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

            Stage dialogStage = createModalDialog(root, owner, "Gestion des années académiques");
            dialogStage.showAndWait();

            // Recharger les données après fermeture
            reloadReports();

        } catch (IOException e) {
            logError("Erreur lors de l'ouverture de la gestion des années", e);
            showError("Erreur", "Impossible de charger la gestion des années académiques");
        }
    }

    /**
     * Crée une fenêtre modale
     */
    private Stage createModalDialog(Parent root, Stage owner, String title) {
        Stage dialogStage = new Stage();
        dialogStage.setTitle(title);
        dialogStage.initOwner(owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);

        Scene scene = new Scene(root);
        dialogStage.setScene(scene);
        dialogStage.setResizable(true);
        dialogStage.setMinWidth(900);
        dialogStage.setMinHeight(600);
        dialogStage.sizeToScene();
        dialogStage.centerOnScreen();

        return dialogStage;
    }

    @FXML
    private void handleConfiguration() {
        showInfo("Configuration", "Configuration des rapports à implémenter");
    }

    @FXML
    private void handleSettings() {
        handleConfiguration();
    }

    @FXML
    private void handleProfile() {
        
    }

    @FXML
    private void handleApplyFilters() {
        reloadReports();
    }

    @FXML
    private void handleResetFilters() {
        resetAllFilters();
        reloadReports();
    }

    /**
     * Réinitialise tous les filtres à leurs valeurs par défaut
     */
    private void resetAllFilters() {
        resetComboBoxFilter(departmentFilter);
        resetComboBoxFilter(levelFilter);
        resetComboBoxFilter(yearFilter);
        resetSearchField();
        resetDatePickers();
    }

    /**
     * Réinitialise un ComboBox à sa première valeur
     */
    private void resetComboBoxFilter(ComboBox<String> comboBox) {
        if (comboBox != null && comboBox.getItems() != null && !comboBox.getItems().isEmpty()) {
            comboBox.getSelectionModel().selectFirst();
        }
    }

    /**
     * Réinitialise le champ de recherche
     */
    private void resetSearchField() {
        if (searchField != null) {
            searchField.clear();
        }
    }

    /**
     * Réinitialise les DatePickers à leurs valeurs par défaut
     */
    private void resetDatePickers() {
        if (startDatePicker != null && endDatePicker != null) {
            LocalDate today = LocalDate.now();
            endDatePicker.setValue(today);
            startDatePicker.setValue(today.withDayOfMonth(1));
        }
    }

    @FXML
    private void handleGridView() {
        if (tableViewContainer != null && classesGrid != null) {
            tableViewContainer.setVisible(false);
            tableViewContainer.setManaged(false);
            classesGrid.setVisible(true);
            classesGrid.setManaged(true);
        }
    }

    @FXML
    private void handleTableView() {
        if (tableViewContainer != null && classesGrid != null) {
            classesGrid.setVisible(false);
            classesGrid.setManaged(false);
            tableViewContainer.setVisible(true);
            tableViewContainer.setManaged(true);
        }
    }

    @FXML
    private void handleViewClassDetails() {
        // Pour l'instant, on redirige vers l'écran de gestion des classes
        // où l'utilisateur peut voir et modifier les détails de la classe
        navigateToView("/Classe.fxml", "Gestion des classes");
    }

    @FXML
    private void handleManageStudents() {
        // Rediriger vers l'écran de gestion des étudiants
        navigateToView("/etudiant.fxml", "Gestion des étudiants");
    }

    // ========== NAVIGATION ==========

    /**
     * Navigue vers une nouvelle vue en préservant les dimensions de la fenêtre
     * ✅ CORRECTION PROFESSIONNELLE : Suppression propre des gestionnaires d'événements
     */
    private void navigateToView(String fxmlPath, String title) {
        try {
            Stage stage = getStage();
            if (stage == null) {
                showError("Erreur de navigation", 
                         "Impossible de récupérer la fenêtre actuelle");
                return;
            }

            // Charger la nouvelle vue
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            // Sauvegarder les dimensions actuelles
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();
            boolean wasMaximized = stage.isMaximized();

            // ✅ CORRECTION CRITIQUE : Nettoyer tous les gestionnaires d'événements
            cleanupStageHandlers(stage);

            // Créer et appliquer la nouvelle scène
            Scene newScene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(newScene);
            stage.setTitle(title);

            // Restaurer l'état de la fenêtre
            if (wasMaximized) {
                Platform.runLater(() -> stage.setMaximized(true));
            }

        } catch (IOException e) {
            logError("Erreur lors du chargement de la vue " + fxmlPath, e);
            showError("Erreur de navigation", 
                     "Impossible de charger la vue : " + fxmlPath);
        } catch (Exception e) {
            logError("Erreur inattendue lors de la navigation", e);
            showError("Erreur", "Une erreur inattendue s'est produite");
        }
    }

    /**
     * ✅ Nettoie tous les gestionnaires d'événements d'une fenêtre
     * Cette méthode permet une fermeture normale de l'application
     */
    private void cleanupStageHandlers(Stage stage) {
        // Supprimer tous les gestionnaires de fermeture personnalisés
        stage.setOnCloseRequest(null);
        
        // Définir un gestionnaire de fermeture par défaut propre
        stage.setOnCloseRequest(event -> {
            Platform.exit();
            System.exit(0);
        });
    }

    /**
     * Récupère le Stage actuel
     */
    private Stage getStage() {
        if (searchField == null || searchField.getScene() == null) {
            return null;
        }
        return (Stage) searchField.getScene().getWindow();
    }

    // ========== AFFICHAGE DES MESSAGES ==========

    /**
     * Affiche un message d'information
     */
    private void showInfo(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Affiche un message d'avertissement
     */
    private void showWarning(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Affiche un message d'erreur
     */
    private void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    // ========== LOGGING ==========

    /**
     * Enregistre un message d'erreur dans la console
     */
    private void logError(String message, Exception e) {
        System.err.println("❌ ERREUR : " + message);
        if (e != null) {
            System.err.println("   └─ " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Enregistre un avertissement dans la console
     */
    private void logWarning(String message) {
        System.out.println("⚠️  AVERTISSEMENT : " + message);
    }

    /**
     * Enregistre une information dans la console
     */
    private void logInfo(String message) {
        System.out.println("ℹ️  INFO : " + message);
    }

    // ========== CLASSE INTERNE ==========

    /**
     * Classe interne pour encapsuler les statistiques de synthèse
     */
    private static class SummaryStatistics {
        final double avgRate;
        final double totalUnpaid;

        SummaryStatistics(double avgRate, double totalUnpaid) {
            this.avgRate = avgRate;
            this.totalUnpaid = totalUnpaid;
        }
    }
}