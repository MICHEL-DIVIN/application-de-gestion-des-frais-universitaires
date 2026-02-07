package com.unipay.controller;

import com.unipay.service.AcademicYearService;
import com.unipay.model.AcademicYear;
import com.unipay.model.PaymentPeriod;
import com.unipay.model.Holiday;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des années académiques
 * Gère l'affichage et l'interaction CRUD avec les années académiques
 */
public class AcademicYearController {
    
    private final AcademicYearService academicYearService = new AcademicYearService();
    
    // Contrôles pour la liste des années
    @FXML private TableView<AcademicYear> yearsTable;
    @FXML private TableColumn<AcademicYear, String> nameColumn;
    @FXML private TableColumn<AcademicYear, LocalDate> startDateColumn;
    @FXML private TableColumn<AcademicYear, LocalDate> endDateColumn;
    @FXML private TableColumn<AcademicYear, String> statusColumn;
    @FXML private TableColumn<AcademicYear, Void> actionsColumn;
    
    // Boutons d'action
    @FXML private Button newYearButton;
    @FXML private Button editYearButton;
    @FXML private Button deleteYearButton;
    @FXML private Button closeYearButton;
    @FXML private Button initNextYearButton;
    @FXML private Button viewDetailsButton;
    
    // Détails de l'année sélectionnée
    @FXML private Label selectedYearLabel;
    @FXML private Label statusLabel;
    @FXML private Label totalFeesLabel;
    @FXML private Label periodCountLabel;
    @FXML private Label holidayCountLabel;
    @FXML private Label statusInfoLabel;
    
    // Tabs
    @FXML private TabPane detailsTabPane;
    @FXML private Tab periodsTab;
    @FXML private Tab holidaysTab;
    @FXML private Tab calendarTab;
    
    // Tableau des périodes de paiement
    @FXML private TableView<PaymentPeriod> periodsTable;
    @FXML private TableColumn<PaymentPeriod, String> periodNameColumn;
    @FXML private TableColumn<PaymentPeriod, LocalDate> periodStartColumn;
    @FXML private TableColumn<PaymentPeriod, LocalDate> periodEndColumn;
    @FXML private TableColumn<PaymentPeriod, Double> periodFeeColumn;
    @FXML private TableColumn<PaymentPeriod, LocalDate> periodDueColumn;
    @FXML private Button addPeriodButton;
    @FXML private Button editPeriodButton;
    @FXML private Button deletePeriodButton;
    
    // Tableau des congés
    @FXML private TableView<Holiday> holidaysTable;
    @FXML private TableColumn<Holiday, String> holidayNameColumn;
    @FXML private TableColumn<Holiday, LocalDate> holidayStartColumn;
    @FXML private TableColumn<Holiday, LocalDate> holidayEndColumn;
    @FXML private TableColumn<Holiday, String> holidayTypeColumn;
    @FXML private Button addHolidayButton;
    @FXML private Button editHolidayButton;
    @FXML private Button deleteHolidayButton;
    
    private ObservableList<AcademicYear> yearsData = FXCollections.observableArrayList();
    private ObservableList<PaymentPeriod> periodsData = FXCollections.observableArrayList();
    private ObservableList<Holiday> holidaysData = FXCollections.observableArrayList();
    
    private AcademicYear selectedYear;

    @FXML
    public void initialize() {
        initializeYearsTable();
        initializePeriodsTable();
        initializeHolidaysTable();
        loadYears();
        
        // Listener pour la sélection d'année
        yearsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedYear = newVal;
            if (selectedYear != null) {
                loadYearDetails();
            }
        });
    }

    /**
     * Initialise le tableau des années académiques
     */
    private void initializeYearsTable() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        startDateColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        endDateColumn.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Colonne Actions
        actionsColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(5);
                    Button editBtn = new Button("Éditer");
                    editBtn.setOnAction(e -> editSelectedYear());
                    hbox.getChildren().add(editBtn);
                    setGraphic(hbox);
                }
            }
        });
        
        yearsTable.setItems(yearsData);
    }

    /**
     * Initialise le tableau des périodes de paiement
     */
    private void initializePeriodsTable() {
        periodNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        periodStartColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        periodEndColumn.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        periodFeeColumn.setCellValueFactory(new PropertyValueFactory<>("feeAmount"));
        periodDueColumn.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        
        periodsTable.setItems(periodsData);
    }

    /**
     * Initialise le tableau des congés
     */
    private void initializeHolidaysTable() {
        holidayNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        holidayStartColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        holidayEndColumn.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        holidayTypeColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().isMandatory() ? "Obligatoire" : "Optionnel"
            )
        );
        
        holidaysTable.setItems(holidaysData);
    }

    /**
     * Charge la liste des années académiques
     */
    private void loadYears() {
        try {
            List<AcademicYear> years = academicYearService.getAllAcademicYears();
            yearsData.setAll(years);
        } catch (SQLException e) {
            showError("Erreur lors du chargement des années académiques", e.getMessage());
        }
    }

    /**
     * Charge les détails de l'année sélectionnée
     */
    private void loadYearDetails() {
        try {
            if (selectedYear != null) {
                selectedYearLabel.setText(selectedYear.getName());
                statusLabel.setText(selectedYear.getStatus());
                totalFeesLabel.setText(String.format("%.2f", selectedYear.getTotalFeeAmount()));
                
                // Charger les périodes et congés
                List<PaymentPeriod> periods = academicYearService.getPaymentPeriods(selectedYear.getId());
                List<Holiday> holidays = academicYearService.getHolidays(selectedYear.getId());
                
                periodsData.setAll(periods);
                holidaysData.setAll(holidays);
                
                periodCountLabel.setText(String.valueOf(periods.size()));
                holidayCountLabel.setText(String.valueOf(holidays.size()));
                
                // Mettre à jour l'état des boutons
                editYearButton.setDisable(false);
                deleteYearButton.setDisable(selectedYear.isCurrent());
                closeYearButton.setDisable(selectedYear.isClosed());
            }
        } catch (SQLException e) {
            showError("Erreur lors du chargement des détails", e.getMessage());
        }
    }

    /**
     * Crée une nouvelle année académique
     */
    @FXML
    private void createNewYear() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EditAcademicYearDialog.fxml"));
            Parent parent = loader.load();
            EditAcademicYearDialogController controller = loader.getController();
            controller.initForCreation(this);
            
            Stage stage = new Stage();
            stage.setTitle("Nouvelle Année Académique");
            stage.setScene(new Scene(parent));
            stage.setResizable(false);
            stage.showAndWait();
            
            loadYears();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture du formulaire", e.getMessage());
        }
    }

    /**
     * Édite l'année académique sélectionnée
     */
    @FXML
    private void editSelectedYear() {
        if (selectedYear == null) {
            showInfo("Veuillez sélectionner une année académique");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EditAcademicYearDialog.fxml"));
            Parent parent = loader.load();
            EditAcademicYearDialogController controller = loader.getController();
            controller.initForEdit(selectedYear, this);
            
            Stage stage = new Stage();
            stage.setTitle("Éditer Année Académique");
            stage.setScene(new Scene(parent));
            stage.setResizable(false);
            stage.showAndWait();
            
            loadYears();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture du formulaire", e.getMessage());
        }
    }

    /**
     * Supprime l'année académique sélectionnée
     */
    @FXML
    private void deleteSelectedYear() {
        if (selectedYear == null) {
            showInfo("Veuillez sélectionner une année académique");
            return;
        }
        
        if (selectedYear.isCurrent()) {
            showWarning("Impossible de supprimer l'année académique courante");
            return;
        }
        
        Optional<ButtonType> result = showConfirmation(
            "Supprimer l'année académique",
            "Êtes-vous sûr de vouloir supprimer '" + selectedYear.getName() + "'?"
        );
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                academicYearService.deleteAcademicYear(selectedYear.getId());
                showSuccess("Année académique supprimée avec succès");
                loadYears();
            } catch (SQLException | IllegalStateException e) {
                showError("Erreur lors de la suppression", e.getMessage());
            }
        }
    }

    /**
     * Clôt l'année académique sélectionnée
     */
    @FXML
    private void closeSelectedYear() {
        if (selectedYear == null) {
            showInfo("Veuillez sélectionner une année académique");
            return;
        }
        
        if (selectedYear.isClosed()) {
            showInfo("L'année académique est déjà fermée");
            return;
        }
        
        Optional<ButtonType> result = showConfirmation(
            "Clôturer l'année académique",
            "Êtes-vous sûr de vouloir clôturer '" + selectedYear.getName() + "'?\n\nCette action est irréversible."
        );
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                academicYearService.closeAcademicYear(selectedYear.getId());
                showSuccess("Année académique clôturée avec succès");
                loadYears();
            } catch (SQLException | IllegalStateException e) {
                showError("Erreur lors de la clôture", e.getMessage());
            }
        }
    }

    /**
     * Initialise la prochaine année académique
     */
    @FXML
    private void initializeNextYear() {
        if (selectedYear == null) {
            showInfo("Veuillez sélectionner une année académique");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/InitNextYearDialog.fxml"));
            Parent parent = loader.load();
            InitNextYearDialogController controller = loader.getController();
            controller.init(selectedYear, this);
            
            Stage stage = new Stage();
            stage.setTitle("Initialiser Année Suivante");
            stage.setScene(new Scene(parent));
            stage.setResizable(false);
            stage.showAndWait();
            
            loadYears();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture du formulaire", e.getMessage());
        }
    }

    /**
     * Ajoute une période de paiement
     */
    @FXML
    private void addPaymentPeriod() {
        if (selectedYear == null) {
            showInfo("Veuillez sélectionner une année académique");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EditPaymentPeriodDialog.fxml"));
            Parent parent = loader.load();
            EditPaymentPeriodDialogController controller = loader.getController();
            controller.initForCreation(selectedYear, this);
            
            Stage stage = new Stage();
            stage.setTitle("Nouvelle Période de Paiement");
            stage.setScene(new Scene(parent));
            stage.setResizable(false);
            stage.showAndWait();
            
            loadYearDetails();
        } catch (IOException e) {
            showError("Erreur", e.getMessage());
        }
    }

    /**
     * Édite la période de paiement sélectionnée
     */
    @FXML
    private void editPaymentPeriod() {
        PaymentPeriod period = periodsTable.getSelectionModel().getSelectedItem();
        if (period == null) {
            showInfo("Veuillez sélectionner une période");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EditPaymentPeriodDialog.fxml"));
            Parent parent = loader.load();
            EditPaymentPeriodDialogController controller = loader.getController();
            controller.initForEdit(period, this);
            
            Stage stage = new Stage();
            stage.setTitle("Éditer Période de Paiement");
            stage.setScene(new Scene(parent));
            stage.setResizable(false);
            stage.showAndWait();
            
            loadYearDetails();
        } catch (IOException e) {
            showError("Erreur", e.getMessage());
        }
    }

    /**
     * Supprime la période de paiement sélectionnée
     */
    @FXML
    private void deletePaymentPeriod() {
        PaymentPeriod period = periodsTable.getSelectionModel().getSelectedItem();
        if (period == null) {
            showInfo("Veuillez sélectionner une période");
            return;
        }
        
        try {
            academicYearService.deletePaymentPeriod(period.getId());
            loadYearDetails();
            showSuccess("Période supprimée");
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    /**
     * Ajoute un congé
     */
    @FXML
    private void addHoliday() {
        if (selectedYear == null) {
            showInfo("Veuillez sélectionner une année académique");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EditHolidayDialog.fxml"));
            Parent parent = loader.load();
            EditHolidayDialogController controller = loader.getController();
            controller.initForCreation(selectedYear, this);
            
            Stage stage = new Stage();
            stage.setTitle("Nouveau Congé");
            stage.setScene(new Scene(parent));
            stage.setResizable(false);
            stage.showAndWait();
            
            loadYearDetails();
        } catch (IOException e) {
            showError("Erreur", e.getMessage());
        }
    }

    /**
     * Édite le congé sélectionné
     */
    @FXML
    private void editHoliday() {
        Holiday holiday = holidaysTable.getSelectionModel().getSelectedItem();
        if (holiday == null) {
            showInfo("Veuillez sélectionner un congé");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EditHolidayDialog.fxml"));
            Parent parent = loader.load();
            EditHolidayDialogController controller = loader.getController();
            controller.initForEdit(holiday, this);
            
            Stage stage = new Stage();
            stage.setTitle("Éditer Congé");
            stage.setScene(new Scene(parent));
            stage.setResizable(false);
            stage.showAndWait();
            
            loadYearDetails();
        } catch (IOException e) {
            showError("Erreur", e.getMessage());
        }
    }

    /**
     * Supprime le congé sélectionné
     */
    @FXML
    private void deleteHoliday() {
        Holiday holiday = holidaysTable.getSelectionModel().getSelectedItem();
        if (holiday == null) {
            showInfo("Veuillez sélectionner un congé");
            return;
        }
        
        try {
            academicYearService.deleteHoliday(holiday.getId());
            loadYearDetails();
            showSuccess("Congé supprimé");
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    // Méthodes utilitaires pour les dialogues
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Avertissement");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Optional<ButtonType> showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        return alert.showAndWait();
    }

    public void refreshData() {
        loadYears();
    }
}
