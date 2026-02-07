package com.unipay.controller;

import com.unipay.dao.PaymentDAO;
import com.unipay.dao.StudentDAO;
import com.unipay.model.Payment;
import com.unipay.model.Student;
import com.unipay.service.PaymentService;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * Contrôleur pour éditer un paiement existant
 * Version simplifiée et robuste
 *
 * @version 2.0
 */
public class EditPaymentDialogController {

    @FXML private TextField receiptNumberField;
    @FXML private TextField studentNameField;
    @FXML private TextField studentMatriculField;
    @FXML private TextArea notesArea;
    @FXML private TextField amountField;
    @FXML private DatePicker paymentDatePicker;
    @FXML private ComboBox<String> paymentMethodCombo;
    @FXML private ComboBox<String> statusCombo;
    @FXML private Label balanceLabel;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private PaymentDAO paymentDAO;
    private StudentDAO studentDAO;
    private PaymentService paymentService;

    private Payment payment;
    private boolean saved = false;

    @FXML
    public void initialize() {
        try {
            log("Initialisation du contrôleur EditPayment");

            paymentDAO = new PaymentDAO();
            studentDAO = new StudentDAO();
            paymentService = new PaymentService();

            // Configuration des combos
            paymentMethodCombo.setItems(FXCollections.observableArrayList(
                    "ESPECES", "VIREMENT", "MOBILE_MONEY", "CARTE"
            ));

            statusCombo.setItems(FXCollections.observableArrayList(
                    "EN_ATTENTE", "VALIDE", "ANNULE"
            ));

            log("✓ Contrôleur initialisé avec succès");

        } catch (Exception e) {
            logError("Erreur lors de l'initialisation: " + e.getMessage());
            e.printStackTrace();
            showError("Erreur d'initialisation",
                    "Impossible d'initialiser le dialogue: " + e.getMessage());
        }
    }

    /**
     * Initialise le dialogue avec les données du paiement
     */
    public void setPayment(Payment payment) {
        log("═══════════════════════════════════════════════════════════");
        log("setPayment() - Payment ID: " + (payment != null ? payment.getId() : "null"));

        try {
            if (payment == null) {
                throw new IllegalArgumentException("Le paiement ne peut pas être null");
            }

            this.payment = payment;

            // Charger les informations de l'étudiant de manière sûre
            loadStudentInfo(payment.getStudentId());

            // Remplir les champs avec les données du paiement
            fillPaymentFields();

            // Configurer l'édition selon le statut
            configureEditability();

            log("✓ Données du paiement chargées");
            log("═══════════════════════════════════════════════════════════");

        } catch (Exception e) {
            logError("ERREUR lors du chargement des données: " + e.getMessage());
            e.printStackTrace();
            showError("Erreur", "Impossible de charger les données du paiement");
        }
    }

    /**
     * Charge les informations de l'étudiant de manière sécurisée
     */
    private void loadStudentInfo(int studentId) {
        try {
            log("Chargement des infos de l'étudiant ID: " + studentId);

            Student student = studentDAO.findById(studentId);

            if (student != null) {
                String fullName = student.getFirstName() + " " + student.getLastName();
                String matricule = student.getMatricule() != null ?
                        student.getMatricule() : "N/A";
                double balance = student.getBalance();

                // Mise à jour de l'interface de manière sûre
                javafx.application.Platform.runLater(() -> {
                    studentNameField.setText(fullName);
                    studentMatriculField.setText(matricule);
                    balanceLabel.setText(String.format("Solde: %.2f FCFA", balance));
                });

                log("✓ Infos étudiant chargées: " + fullName);
            } else {
                logError("Étudiant non trouvé: " + studentId);
                javafx.application.Platform.runLater(() -> {
                    studentNameField.setText("Étudiant inconnu");
                    studentMatriculField.setText("N/A");
                    balanceLabel.setText("Solde: N/A");
                });
            }

        } catch (SQLException e) {
            logError("Erreur SQL lors du chargement de l'étudiant: " + e.getMessage());
            javafx.application.Platform.runLater(() -> {
                studentNameField.setText("Erreur de chargement");
                studentMatriculField.setText("N/A");
                balanceLabel.setText("Solde: N/A");
            });
        }
    }

    /**
     * Remplit les champs avec les données du paiement
     */
    private void fillPaymentFields() {
        log("Remplissage des champs du formulaire");

        javafx.application.Platform.runLater(() -> {
            receiptNumberField.setText(
                    payment.getReceiptNumber() != null ? payment.getReceiptNumber() : "N/A"
            );
            receiptNumberField.setDisable(true);

            amountField.setText(String.valueOf(payment.getAmount()));

            if (payment.getPaymentDate() != null) {
                paymentDatePicker.setValue(payment.getPaymentDate());
            }

            if (payment.getPaymentMethod() != null) {
                paymentMethodCombo.setValue(payment.getPaymentMethod());
            }

            if (payment.getStatus() != null) {
                statusCombo.setValue(payment.getStatus());
            }

            notesArea.setText(
                    payment.getNotes() != null ? payment.getNotes() : ""
            );
        });

        log("✓ Champs remplis");
    }

    /**
     * Configure l'éditabilité selon le statut du paiement
     */
    private void configureEditability() {
        boolean canEdit = "EN_ATTENTE".equals(payment.getStatus());

        log("Configuration de l'éditabilité: " + (canEdit ? "Modifiable" : "Lecture seule"));

        javafx.application.Platform.runLater(() -> {
            amountField.setDisable(!canEdit);
            paymentDatePicker.setDisable(!canEdit);
            paymentMethodCombo.setDisable(!canEdit);
            statusCombo.setDisable(!canEdit);
            notesArea.setDisable(!canEdit);

            if (!canEdit) {
                saveButton.setDisable(true);
                saveButton.setText("Non modifiable (Validé)");
            }
        });
    }

    @FXML
    private void handleSave() {
        log("═══════════════════════════════════════════════════════════");
        log("handleSave() - DÉBUT");

        try {
            // Validation des champs
            if (!validateFields()) {
                log("Validation des champs échouée");
                return;
            }

            log("Validation OK - Mise à jour du paiement");

            // Mettre à jour le paiement
            updatePaymentFromFields();

            // Sauvegarder dans la base de données via le service (avec validations métier)
            log("Sauvegarde en BD via PaymentService...");
            paymentService.editPayment(payment);

            saved = true;
            log("✓ Paiement sauvegardé avec succès");

            showInfo("Succès", "Paiement modifié avec succès");

            log("handleSave() - FIN");
            log("═══════════════════════════════════════════════════════════");

            closeDialog();

        } catch (PaymentService.ValidationException e) {
            // Erreur métier (par ex. dépassement des frais annuels)
            logError("Erreur de validation du paiement: " + e.getMessage());
            showError("Validation", e.getMessage());
        } catch (Exception e) {
            logError("ERREUR lors de la sauvegarde: " + e.getMessage());
            e.printStackTrace();
            showError("Erreur", "Impossible de sauvegarder le paiement: " + e.getMessage());
        }
    }

    /**
     * Valide les champs du formulaire
     */
    private boolean validateFields() {
        try {
            String amountText = amountField.getText();

            if (amountText == null || amountText.trim().isEmpty()) {
                showError("Montant invalide", "Le montant ne peut pas être vide");
                return false;
            }

            double amount = Double.parseDouble(amountText.trim());

            if (amount <= 0) {
                showError("Montant invalide", "Le montant doit être positif");
                return false;
            }

            if (paymentDatePicker.getValue() == null) {
                showError("Date invalide", "Veuillez sélectionner une date");
                return false;
            }

            if (paymentMethodCombo.getValue() == null) {
                showError("Méthode invalide", "Veuillez sélectionner une méthode de paiement");
                return false;
            }

            if (statusCombo.getValue() == null) {
                showError("Statut invalide", "Veuillez sélectionner un statut");
                return false;
            }

            return true;

        } catch (NumberFormatException e) {
            showError("Montant invalide", "Le montant doit être un nombre valide");
            return false;
        }
    }

    /**
     * Met à jour l'objet Payment avec les valeurs des champs
     */
    private void updatePaymentFromFields() {
        payment.setAmount(Double.parseDouble(amountField.getText().trim()));
        payment.setPaymentDate(paymentDatePicker.getValue());
        payment.setPaymentMethod(paymentMethodCombo.getValue());
        payment.setStatus(statusCombo.getValue());

        String notes = notesArea.getText();
        payment.setNotes(notes != null && !notes.trim().isEmpty() ? notes.trim() : null);

        log("Payment mis à jour avec les nouvelles valeurs");
    }

    @FXML
    private void handleCancel() {
        log("Annulation - Fermeture du dialogue");
        closeDialog();
    }

    private void closeDialog() {
        try {
            Stage stage = (Stage) cancelButton.getScene().getWindow();
            stage.close();
            log("✓ Dialogue fermé");
        } catch (Exception e) {
            logError("Erreur lors de la fermeture: " + e.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }

    /**
     * Affiche une boîte de dialogue d'erreur de manière sûre
     */
    private void showError(String title, String message) {
        javafx.application.Platform.runLater(() -> {
            try {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle(title);
                alert.setHeaderText(null);
                alert.setContentText(message);
                alert.showAndWait();
            } catch (Exception e) {
                logError("Erreur lors de l'affichage du dialogue: " + e.getMessage());
            }
        });
    }

    /**
     * Affiche une boîte de dialogue d'information de manière sûre
     */
    private void showInfo(String title, String message) {
        javafx.application.Platform.runLater(() -> {
            try {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle(title);
                alert.setHeaderText(null);
                alert.setContentText(message);
                alert.showAndWait();
            } catch (Exception e) {
                logError("Erreur lors de l'affichage du dialogue: " + e.getMessage());
            }
        });
    }

    private void log(String message) {
        System.out.println("[EditPaymentController] " + message);
    }

    private void logError(String message) {
        System.err.println("[EditPaymentController] ERREUR: " + message);
    }
}