package com.unipay.controller;

import com.unipay.dao.PaymentDAO;
import com.unipay.dao.StudentDAO;
import com.unipay.model.Payment;
import com.unipay.model.Student;
import com.unipay.service.PaymentService;
import com.unipay.service.ReceiptService;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import com.unipay.controller.SessionManager;

import java.awt.Desktop;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Contrôleur pour la création d'un nouveau paiement
 * Formulaire complet avec validation
 *
 * VERSION CORRIGÉE - Sans FileChooser pour éviter le crash 0xC0000005
 */
public class NewPaymentDialogController {
    @FXML private ComboBox<com.unipay.model.Class> classCombo;
    @FXML private ComboBox<Student> studentCombo;
    @FXML private TextField amountField;
    @FXML private ComboBox<String> paymentMethodCombo;
    @FXML private ComboBox<String> periodCombo;
    @FXML private DatePicker paymentDatePicker;
    @FXML private TextArea notesArea;
    @FXML private Label errorLabel;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    // Informations du paiement
    @FXML private Label studentNameLabel;
    @FXML private Label studentMatriculeLabel;
    @FXML private Label studentBalanceLabel;
    @FXML private Label studentStatusLabel;

    private StudentDAO studentDAO;
    private PaymentDAO paymentDAO;
    private com.unipay.dao.ClassDAO classDAO;
    private PaymentService paymentService;
    private ReceiptService receiptService;

    private Payment createdPayment;
    private com.unipay.model.AcademicYear currentYear;

    @FXML
    public void initialize() {
        studentDAO = new StudentDAO();
        paymentDAO = new PaymentDAO();
        classDAO = new com.unipay.dao.ClassDAO();
        paymentService = new PaymentService();
        receiptService = new ReceiptService();

        createdPayment = null;

        setupPaymentMethods();
        setupDatePicker();
        setupPeriods();
        loadClasses();
        loadStudents(null);
        setupClassSelection();
        setupStudentSelection();
    }

    /**
     * Définit l'année académique courante pour filtrer classes et étudiants.
     * Appelée par PaymentController après le chargement du FXML.
     */
    public void setAcademicYear(com.unipay.model.AcademicYear year) {
        this.currentYear = year;
        // Recharger les listes en fonction de l'année
        loadClasses();
        loadStudents(null);
    }

    private void setupPaymentMethods() {
        paymentMethodCombo.setItems(FXCollections.observableArrayList(
                "ESPECES",
                "VIREMENT",
                "MOBILE_MONEY",
                "CARTE"
        ));
        paymentMethodCombo.getSelectionModel().selectFirst();
    }

    private void setupDatePicker() {
        paymentDatePicker.setValue(LocalDate.now());
    }

    private void setupPeriods() {
        if (periodCombo == null) return;

        // Liste simple des 9 mois de scolarité typiques
        periodCombo.setItems(FXCollections.observableArrayList(
                "Septembre", "Octobre", "Novembre", "Décembre",
                "Janvier", "Février", "Mars", "Avril", "Mai"
        ));
    }

    private void loadClasses() {
        try {
            java.util.List<com.unipay.model.Class> classes;
            if (currentYear != null) {
                classes = classDAO.findByAcademicYear(currentYear.getId());
            } else {
                classes = classDAO.findAll();
            }
            classCombo.setItems(FXCollections.observableArrayList(classes));
        } catch (SQLException e) {
            showError("Erreur lors du chargement des classes");
            e.printStackTrace();
        }
    }

    private void loadStudents(Integer classId) {
        try {
            java.util.List<Student> students;
            if (classId != null) {
                // Étudiants d'une classe précise (déjà rattachée à une année)
                students = studentDAO.findByClass(classId);
            } else if (currentYear != null) {
                // Tous les étudiants de l'année courante
                students = studentDAO.findByAcademicYear(currentYear.getId());
            } else {
                // Repli : tous les étudiants
                students = studentDAO.findAll();
            }
            studentCombo.setItems(FXCollections.observableArrayList(students));
        } catch (SQLException e) {
            showError("Erreur lors du chargement des étudiants");
            e.printStackTrace();
        }
    }

    private void setupStudentSelection() {
        studentCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateStudentInfo(newVal);
            }
        });
    }

    private void setupClassSelection() {
        classCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadStudents(newVal.getId());
            } else {
                loadStudents(null);
            }
            studentCombo.getSelectionModel().clearSelection();
            studentNameLabel.setText("-");
            studentMatriculeLabel.setText("-");
            studentBalanceLabel.setText("0.00 FCFA");
            studentStatusLabel.setText("N/A");
        });
    }

    private void updateStudentInfo(Student student) {
        studentNameLabel.setText(student.getFullName());
        studentMatriculeLabel.setText(student.getMatricule());
        studentBalanceLabel.setText(String.format("%.2f FCFA", student.getBalance()));
        studentStatusLabel.setText(student.getStatus());

        // Appliquer le style selon le statut
        String styleClass = switch (student.getStatus()) {
            case "A_JOUR" -> "status-uptodate";
            case "EN_RETARD" -> "status-late";
            default -> "status-unpaid";
        };
        studentStatusLabel.getStyleClass().setAll(styleClass);
    }

    @FXML
    private void handleSave() {
        if (!validateForm()) {
            return;
        }

        System.out.println("=== Début handleSave (Nouveau paiement) ===");

        try {
            Student student = studentCombo.getValue();
            double amount = Double.parseDouble(amountField.getText().trim());
            String method = paymentMethodCombo.getValue();
            LocalDate paymentDate = paymentDatePicker.getValue();
            String notes = notesArea.getText().trim();

            System.out.println("→ Étudiant: " + student.getFullName());
            System.out.println("→ Montant: " + amount + " FCFA");

            // Créer le paiement directement validé
            Payment payment = new Payment();
            payment.setStudentId(student.getId());
            payment.setAmount(amount);
            payment.setPaymentMethod(method);
            payment.setPaymentDate(paymentDate);

            // Déterminer la période payée
            String period = null;
            if (periodCombo != null && periodCombo.getValue() != null && !periodCombo.getValue().isBlank()) {
                // Ajouter l'année de la date de paiement pour plus de clarté
                period = periodCombo.getValue() + " " + paymentDate.getYear();
            } else if (paymentDate != null) {
                // Repli : mois de la date de paiement
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH);
                period = paymentDate.format(fmt);
            }
            payment.setPeriod(period);
            payment.setNotes(notes.isEmpty() ? null : notes);
            payment.setStatus("VALIDE");

            // Renseigner les informations de validation
            if (SessionManager.getInstance().getCurrentUser() != null) {
                payment.setValidatedBy(SessionManager.getInstance().getCurrentUser().getUsername());
            }
            payment.setValidatedAt(LocalDateTime.now());

            // Enregistrer en base de données via le service (avec validations métier)
            paymentService.createPayment(payment);
            System.out.println("✓ Paiement créé: " + payment.getReceiptNumber());

            // Mettre à jour le montant payé de l'étudiant
            studentDAO.updatePaymentAmount(student.getId(), amount);
            System.out.println("✓ Solde étudiant mis à jour");

            createdPayment = payment;

            // ✅ SAUVEGARDE DIRECTE SANS FileChooser (évite le crash)
            Platform.runLater(() -> {
                saveReceiptAndNotify(payment);
            });

        } catch (PaymentService.ValidationException e) {
            // Erreur métier (par ex. dépassement des frais annuels)
            System.err.println("❌ Erreur de validation du paiement: " + e.getMessage());
            showError(e.getMessage());
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de l'enregistrement du paiement");
            e.printStackTrace();
            showError("Erreur lors de l'enregistrement du paiement: " + e.getMessage());
        }

        System.out.println("=== Fin handleSave ===");
    }

    /**
     * ✅ Sauvegarde le reçu sans FileChooser et affiche une notification
     */
    private void saveReceiptAndNotify(Payment payment) {
        try {
            // Créer le dossier UniPay_Recus dans Documents
            String userHome = System.getProperty("user.home");
            String documentsPath = userHome + File.separator + "Documents" + File.separator + "UniPay_Recus";

            File dir = new File(documentsPath);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (created) {
                    System.out.println("✓ Dossier créé: " + documentsPath);
                }
            }

            // Nom de fichier sécurisé
            String receiptNum = payment.getReceiptNumber();
            String safeName = (receiptNum != null && !receiptNum.isBlank())
                    ? "Recu_" + receiptNum.replaceAll("[^a-zA-Z0-9-_]", "_")
                    : "Recu_" + payment.getId();

            String fullPath = documentsPath + File.separator + safeName + ".html";
            System.out.println("→ Chemin du reçu: " + fullPath);

            // Sauvegarder le fichier
            String savedPath = receiptService.exportReceiptToHTMLAtPath(payment, fullPath);
            System.out.println("✓ Reçu sauvegardé: " + savedPath);

            // Afficher la notification de succès
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Paiement enregistré avec succès");
            alert.setHeaderText("✓ Paiement validé et reçu généré");
            alert.setContentText(
                    "N° Reçu: " + payment.getReceiptNumber() + "\n" +
                            "Montant: " + String.format("%.2f FCFA", payment.getAmount()) + "\n" +
                            "\nReçu enregistré dans:\n" + savedPath +
                            "\n\nVoulez-vous ouvrir le reçu maintenant ?"
            );

            // Boutons d'action
            ButtonType openButton = new ButtonType("Ouvrir le reçu", ButtonBar.ButtonData.OK_DONE);
            ButtonType openFolderButton = new ButtonType("Ouvrir le dossier");
            ButtonType closeBtn = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(openButton, openFolderButton, closeBtn);

            alert.showAndWait().ifPresent(response -> {
                try {
                    if (response == openButton) {
                        // Ouvrir le fichier HTML dans le navigateur
                        if (Desktop.isDesktopSupported()) {
                            Desktop.getDesktop().open(new File(savedPath));
                            System.out.println("✓ Reçu ouvert dans le navigateur");
                        }
                    } else if (response == openFolderButton) {
                        // Ouvrir le dossier contenant les reçus
                        if (Desktop.isDesktopSupported()) {
                            Desktop.getDesktop().open(dir);
                            System.out.println("✓ Dossier ouvert dans l'explorateur");
                        }
                    }
                } catch (Exception e) {
                    System.err.println("❌ Impossible d'ouvrir le fichier/dossier: " + e.getMessage());
                    e.printStackTrace();
                }
            });

            // Fermer le dialogue après la notification
            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la génération du reçu");
            e.printStackTrace();

            // Même en cas d'erreur de reçu, le paiement est enregistré
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Paiement enregistré");
            alert.setHeaderText("Paiement validé avec succès");
            alert.setContentText(
                    "N° Reçu: " + payment.getReceiptNumber() + "\n" +
                            "Montant: " + String.format("%.2f FCFA", payment.getAmount()) + "\n" +
                            "\n⚠️ Erreur lors de la génération du reçu:\n" + e.getMessage() +
                            "\n\nVous pourrez le générer plus tard depuis l'historique."
            );
            alert.showAndWait();

            // Fermer le dialogue
            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.close();
        }
    }

    private boolean validateForm() {
        errorLabel.setVisible(false);

        // Vérifier sélection d'étudiant
        if (studentCombo.getValue() == null) {
            showError("Veuillez sélectionner un étudiant");
            return false;
        }

        // Vérifier le montant
        String amountStr = amountField.getText().trim();
        if (amountStr.isEmpty()) {
            showError("Veuillez entrer un montant");
            return false;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                showError("Le montant doit être supérieur à 0");
                return false;
            }
            if (amount > 9999999) {
                showError("Le montant ne peut pas dépasser 9 999 999 FCFA");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Montant invalide. Format: 0.00");
            return false;
        }

        // Vérifier la méthode de paiement
        if (paymentMethodCombo.getValue() == null) {
            showError("Veuillez sélectionner une méthode de paiement");
            return false;
        }

        // Vérifier la date
        if (paymentDatePicker.getValue() == null) {
            showError("Veuillez sélectionner une date");
            return false;
        }

        if (paymentDatePicker.getValue().isAfter(LocalDate.now())) {
            showError("La date ne peut pas être dans le futur");
            return false;
        }

        return true;
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");
    }

    private void showInfo(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setStyle("-fx-text-fill: #27ae60;");
    }

    public Payment getCreatedPayment() {
        return createdPayment;
    }
}