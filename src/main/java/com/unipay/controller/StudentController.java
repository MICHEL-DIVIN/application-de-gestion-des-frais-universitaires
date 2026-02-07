package com.unipay.controller;

import com.unipay.dao.*;
import com.unipay.model.Student;
import com.unipay.model.Class;
import com.unipay.model.AcademicYear;
import com.unipay.service.AcademicYearService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StudentController {
    @FXML private TextField searchField;
    @FXML private TextField advancedSearchField;
    @FXML private ComboBox<String> classFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<String> yearFilter;
    @FXML private ComboBox<String> optionFilter; // filtre par option / département
    @FXML private TableView<Student> studentsTable;
    @FXML private Text totalStudentsLabel;
    @FXML private Text upToDateLabel;
    @FXML private Text latePaymentsLabel;
    @FXML private Text totalDebtLabel;
    @FXML private Text studentCountLabel;
    @FXML private Text userNameLabel;
    @FXML private Label avatarText;

    private StudentDAO studentDAO;
    private ClassDAO classDAO;
    private ObservableList<Student> studentsList;
    private AcademicYearService academicYearService;
    private AcademicYear currentYear;

    // Maps pour les filtres
    private final Map<String, Integer> classNameToId = new HashMap<>();
    private final Map<Integer, String> classIdToDepartment = new HashMap<>();

    @FXML
    public void initialize() {
        studentDAO = new StudentDAO();
        classDAO = new ClassDAO();
        studentsList = FXCollections.observableArrayList();

        academicYearService = new AcademicYearService();
        loadCurrentAcademicYear();

        setupFilters();
        setupTable();
        loadStudents();
        loadStatistics();
        updateUserProfile();

        // Branche la barre de recherche sur la logique de recherche
        if (searchField != null) {
            // Touche Entrée dans la barre de recherche
            searchField.setOnAction(e -> handleSearch());

            // Recherche "live" : si on efface le texte, on recharge la liste complète
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal == null || newVal.trim().isEmpty()) {
                    loadStudents();
                }
            });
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

    private void loadCurrentAcademicYear() {
        try {
            currentYear = academicYearService.getCurrentAcademicYear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupFilters() {
        try {
            // Charger les classes et remplir les maps pour les filtres
            List<Class> allClasses = classDAO.findAll();

            if (classFilter != null) {
                ObservableList<String> classes = FXCollections.observableArrayList();
                classes.add("Toutes les classes");
                classNameToId.clear();
                for (Class clazz : allClasses) {
                    classes.add(clazz.getName());
                    classNameToId.put(clazz.getName(), clazz.getId());
                    classIdToDepartment.put(clazz.getId(), clazz.getDepartment());
                }
                classFilter.setItems(classes);
                classFilter.getSelectionModel().selectFirst();
                classFilter.setOnAction(e -> {
                    loadStudents();
                    loadStatistics();
                });
            } else {
                // Remplir quand même les maps pour le filtrage par option
                classNameToId.clear();
                classIdToDepartment.clear();
                for (Class clazz : allClasses) {
                    classNameToId.put(clazz.getName(), clazz.getId());
                    classIdToDepartment.put(clazz.getId(), clazz.getDepartment());
                }
            }

            // Options / départements
            if (optionFilter != null) {
                Set<String> departments = new HashSet<>();
                for (Class clazz : allClasses) {
                    if (clazz.getDepartment() != null && !clazz.getDepartment().isBlank()) {
                        departments.add(clazz.getDepartment());
                    }
                }
                ObservableList<String> options = FXCollections.observableArrayList();
                options.add("Toutes les options");
                options.addAll(departments);
                optionFilter.setItems(options);
                optionFilter.getSelectionModel().selectFirst();
                optionFilter.setOnAction(e -> {
                    loadStudents();
                    loadStatistics();
                });
            }

            // Statuts
            if (statusFilter != null) {
                statusFilter.setItems(FXCollections.observableArrayList(
                        "Tous les statuts", "A_JOUR", "EN_RETARD", "IMPAYE"
                ));
                statusFilter.getSelectionModel().selectFirst();
                statusFilter.setOnAction(e -> {
                    loadStudents();
                    loadStatistics();
                });
            }

            // Années académiques (si le contrôle existe) - on s'appuie sur le nom
            if (yearFilter != null) {
                ObservableList<String> years = FXCollections.observableArrayList();
                years.add("Année courante");
                // On pourrait ici charger toutes les années via AcademicYearService
                yearFilter.setItems(years);
                yearFilter.getSelectionModel().selectFirst();
                yearFilter.setOnAction(e -> {
                    loadStudents();
                    loadStatistics();
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupTable() {
        // On remplace les colonnes définies dans le FXML par des colonnes typées avec cellValueFactory
        studentsTable.getColumns().clear();

        // Configuration des colonnes
        TableColumn<Student, String> matriculeCol = new TableColumn<>("Matricule");
        matriculeCol.setCellValueFactory(new PropertyValueFactory<>("matricule"));

        TableColumn<Student, String> nameCol = new TableColumn<>("Nom complet");
        nameCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFullName()));

        TableColumn<Student, String> phoneCol = new TableColumn<>("Téléphone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Student, Double> totalCol = new TableColumn<>("Montant dû");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        TableColumn<Student, Double> paidCol = new TableColumn<>("Montant payé");
        paidCol.setCellValueFactory(new PropertyValueFactory<>("paidAmount"));

        TableColumn<Student, Double> balanceCol = new TableColumn<>("Solde");
        balanceCol.setCellValueFactory(new PropertyValueFactory<>("balance"));

        TableColumn<Student, String> statusCol = new TableColumn<>("Statut");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        studentsTable.getColumns().addAll(matriculeCol, nameCol, phoneCol,
                totalCol, paidCol, balanceCol, statusCol);

        // Placeholder explicite pour faciliter le debug
        studentsTable.setPlaceholder(new Label("Aucun étudiant à afficher"));

        // Double-clic pour voir les détails
        studentsTable.setRowFactory(tv -> {
            TableRow<Student> row = new TableRow<Student>() {
                @Override
                protected void updateItem(Student item, boolean empty) {
                    super.updateItem(item, empty);
                }
            };
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    showStudentDetailsDialog(row.getItem());
                }
            });
            return row;
        });
    }

    private void loadStudents() {
        try {
            List<Student> all;
            if (currentYear != null) {
                all = studentDAO.findByAcademicYear(currentYear.getId());
            } else {
                all = studentDAO.findAll();
            }

            // Filtrage en mémoire selon les sélections
            String selectedClass = (classFilter != null && classFilter.getValue() != null)
                    ? classFilter.getValue()
                    : null;
            String selectedOption = (optionFilter != null && optionFilter.getValue() != null)
                    ? optionFilter.getValue()
                    : null;
            String selectedStatus = (statusFilter != null && statusFilter.getValue() != null)
                    ? statusFilter.getValue()
                    : null;

            List<Student> filtered = all.stream()
                    .filter(s -> {
                        // Filtre par classe
                        if (selectedClass != null && !selectedClass.isBlank()
                                && !"Toutes les classes".equals(selectedClass)) {
                            Integer classId = classNameToId.get(selectedClass);
                            if (classId == null || s.getClassId() != classId) {
                                return false;
                            }
                        }

                        // Filtre par option / département
                        if (selectedOption != null && !selectedOption.isBlank()
                                && !"Toutes les options".equals(selectedOption)) {
                            String dept = classIdToDepartment.get(s.getClassId());
                            if (dept == null || !selectedOption.equals(dept)) {
                                return false;
                            }
                        }

                        // Filtre par statut
                        if (selectedStatus != null && !selectedStatus.isBlank()
                                && !"Tous les statuts".equals(selectedStatus)) {
                            if (!selectedStatus.equals(s.getStatus())) {
                                return false;
                            }
                        }

                        return true;
                    })
                    .toList();

            studentsList.setAll(filtered);
            studentsTable.setItems(studentsList);
            updateStudentCount();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les étudiants");
        }
    }

    /**
     * Utilisé par les dialogues pour rafraîchir la liste et les statistiques
     */
    public void refreshStudentsAndStats() {
        loadStudents();
        loadStatistics();
    }

    private void loadStatistics() {
        try {
            java.util.List<Student> all;
            if (currentYear != null) {
                all = studentDAO.findByAcademicYear(currentYear.getId());
            } else {
                all = studentDAO.findAll();
            }

            int total = all.size();
            long upToDate = all.stream()
                    .filter(s -> "A_JOUR".equals(s.getStatus()))
                    .count();
            long late = all.stream()
                    .filter(s -> "EN_RETARD".equals(s.getStatus()))
                    .count();
            long classCount = all.stream()
                    .map(Student::getClassId)
                    .filter(id -> id != null && id > 0)
                    .distinct()
                    .count();

            if (totalStudentsLabel != null) {
                totalStudentsLabel.setText(String.valueOf(total));
            }
            if (upToDateLabel != null) {
                upToDateLabel.setText(String.valueOf(upToDate));
            }
            if (latePaymentsLabel != null) {
                latePaymentsLabel.setText(String.valueOf(late));
            }
            if (totalDebtLabel != null) {
                totalDebtLabel.setText(String.valueOf(classCount));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearch() {
        String term = "";
        if (advancedSearchField != null) {
            term = advancedSearchField.getText() != null ? advancedSearchField.getText().trim() : "";
        } else if (searchField != null) {
            term = searchField.getText() != null ? searchField.getText().trim() : "";
        }

        String searchTerm = term;
        if (searchTerm.isEmpty()) {
            loadStudents();
            return;
        }

        try {
            studentsList.clear();
            studentsList.addAll(studentDAO.search(searchTerm));
            studentsTable.setItems(studentsList);
            updateStudentCount();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleResetFilters() {
        if (advancedSearchField != null) {
            advancedSearchField.clear();
        }
        if (searchField != null) {
            searchField.clear();
        }

        // Revenir aux valeurs par défaut des ComboBox si disponibles
        if (classFilter != null && classFilter.getItems() != null && !classFilter.getItems().isEmpty()) {
            classFilter.getSelectionModel().selectFirst();
        }
        if (statusFilter != null && statusFilter.getItems() != null && !statusFilter.getItems().isEmpty()) {
            statusFilter.getSelectionModel().selectFirst();
        }
        if (optionFilter != null && optionFilter.getItems() != null && !optionFilter.getItems().isEmpty()) {
            optionFilter.getSelectionModel().selectFirst();
        }
        if (yearFilter != null && yearFilter.getItems() != null && !yearFilter.getItems().isEmpty()) {
            yearFilter.getSelectionModel().selectFirst();
        }

        loadStudents();
        loadStatistics();
    }

    @FXML
    private void handleNewStudent() {
        showStudentDialog(null);
    }

    @FXML
    private void handleImportStudents() {
        showAlert("Import", "Fonctionnalité d'import à implémenter");
    }

    @FXML
    private void handleExportStudents() {
        showAlert("Export", "Fonctionnalité d'export à implémenter");
    }

    @FXML
    private void handlePrintList() {
        showAlert("Impression", "Fonctionnalité d'impression à implémenter");
    }

    @FXML
    private void handleBulkAction() {
        showAlert("Actions groupées", "Fonctionnalité à implémenter");
    }

    @FXML
    private void handleDashboard() {
        loadView("/dasbord.fxml", "Tableau de bord");
    }

    @FXML
    private void handleStudents() {
        // Déjà sur la page étudiants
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
            dialogStage.setScene(new Scene(root));
            dialogStage.setMaximized(true);

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la gestion des années académiques");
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

    private void showStudentDialog(Student student) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edit_student.fxml"));
            Parent root = loader.load();

            EditStudentDialogController controller = loader.getController();
            if (student == null) {
                controller.initForCreate(this);
            } else {
                controller.initForEdit(student, this);
            }

            Stage dialog = new Stage();
            dialog.setTitle(student == null ? "Nouvel étudiant" : "Modifier l'étudiant");
            // Fenêtre plus grande et redimensionnable pour faciliter la saisie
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

    private void showStudentDetailsDialog(Student student) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/student_details.fxml"));
            Parent root = loader.load();
            StudentDetailsDialogController controller = loader.getController();
            controller.setStudent(student);

            Stage dialog = new Stage();
            dialog.setTitle("Détails de l'étudiant - " + student.getFullName());
            // Taille par défaut plus raisonnable pour les petits écrans,
            // le contenu supplémentaire reste accessible via le ScrollPane.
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

    private void updateStudentCount() {
        if (studentCountLabel != null) {
            studentCountLabel.setText(studentsList.size() + " étudiants trouvés");
        }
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
}
