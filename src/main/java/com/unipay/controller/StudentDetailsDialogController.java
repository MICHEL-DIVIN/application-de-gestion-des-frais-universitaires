package com.unipay.controller;

import com.unipay.dao.PaymentDAO;
import com.unipay.dao.StudentDAO;
import com.unipay.model.Payment;
import com.unipay.model.Student;
import com.unipay.service.ReceiptService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Contrôleur pour afficher les détails complets d'un étudiant
 *
 * ✅ VERSION AVANCÉE - Impression avec prévisualisation
 * - Prévisualisation du reçu avant impression
 * - Impression directe via PrinterJob
 * - Interface conviviale
 */
public class StudentDetailsDialogController {
    // Informations générales
    @FXML private Label studentNameLabel;
    @FXML private Label matriculeLabel;
    @FXML private Label phoneLabel;
    @FXML private Label emailLabel;
    @FXML private Label classLabel;
    @FXML private Label enrollmentDateLabel;
    @FXML private Label addressLabel;

    // Situation financière
    @FXML private Label totalAmountLabel;
    @FXML private Label paidAmountLabel;
    @FXML private Label balanceLabel;
    @FXML private Label statusLabel;
    @FXML private ProgressBar paymentProgressBar;
    @FXML private Label paymentPercentageLabel;

    // Historique des paiements
    @FXML private TableView<Payment> paymentsTable;
    @FXML private Label noPaymentsLabel;

    @FXML private Button closeButton;

    private StudentDAO studentDAO;
    private PaymentDAO paymentDAO;
    private ReceiptService receiptService;
    private Student student;
    private ObservableList<Payment> paymentsList;

    public void initialize() {
        studentDAO = new StudentDAO();
        paymentDAO = new PaymentDAO();
        receiptService = new ReceiptService();
        paymentsList = FXCollections.observableArrayList();
        setupPaymentsTable();
    }

    public void setStudent(Student student) {
        this.student = student;
        displayStudentInfo();
        loadPaymentHistory();
    }

    private void displayStudentInfo() {
        studentNameLabel.setText(student.getFullName());
        matriculeLabel.setText(student.getMatricule());
        phoneLabel.setText(student.getPhone() != null ? student.getPhone() : "N/A");
        emailLabel.setText(student.getEmail() != null ? student.getEmail() : "N/A");
        enrollmentDateLabel.setText(student.getEnrollmentDate() != null ? student.getEnrollmentDate().toString() : "N/A");
        addressLabel.setText(student.getAddress() != null ? student.getAddress() : "N/A");

        try {
            var classDAO = new com.unipay.dao.ClassDAO();
            var clazz = classDAO.findById(student.getClassId());
            classLabel.setText(clazz != null ? clazz.getName() : "N/A");
        } catch (SQLException e) {
            classLabel.setText("Erreur");
        }

        totalAmountLabel.setText(String.format("%.2f FCFA", student.getTotalAmount()));
        paidAmountLabel.setText(String.format("%.2f FCFA", student.getPaidAmount()));
        balanceLabel.setText(String.format("%.2f FCFA", student.getBalance()));

        statusLabel.setText(student.getStatus());
        String styleClass = switch (student.getStatus()) {
            case "A_JOUR" -> "status-uptodate";
            case "EN_RETARD" -> "status-late";
            default -> "status-unpaid";
        };
        statusLabel.getStyleClass().setAll(styleClass);

        if (student.getTotalAmount() > 0) {
            double percentage = (student.getPaidAmount() / student.getTotalAmount()) * 100;
            paymentProgressBar.setProgress(percentage / 100.0);
            paymentPercentageLabel.setText(String.format("%.1f%%", percentage));
        } else {
            paymentProgressBar.setProgress(0);
            paymentPercentageLabel.setText("0%");
        }
    }

    private void setupPaymentsTable() {
        TableColumn<Payment, String> receiptCol = new TableColumn<>("N° Reçu");
        receiptCol.setCellValueFactory(new PropertyValueFactory<>("receiptNumber"));
        receiptCol.setPrefWidth(120);

        TableColumn<Payment, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        dateCol.setPrefWidth(100);

        TableColumn<Payment, String> periodCol = new TableColumn<>("Période");
        periodCol.setCellValueFactory(new PropertyValueFactory<>("period"));
        periodCol.setPrefWidth(120);

        TableColumn<Payment, Double> amountCol = new TableColumn<>("Montant");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(100);

        TableColumn<Payment, String> methodCol = new TableColumn<>("Méthode");
        methodCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        methodCol.setPrefWidth(120);

        TableColumn<Payment, String> statusCol = new TableColumn<>("Statut");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        TableColumn<Payment, String> notesCol = new TableColumn<>("Notes");
        notesCol.setCellValueFactory(new PropertyValueFactory<>("notes"));
        notesCol.setPrefWidth(150);

        paymentsTable.getColumns().addAll(receiptCol, dateCol, periodCol, amountCol, methodCol, statusCol, notesCol);
        paymentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadPaymentHistory() {
        try {
            var payments = paymentDAO.findByStudentId(student.getId());
            paymentsList.clear();
            paymentsList.addAll(payments);
            paymentsTable.setItems(paymentsList);

            if (payments.isEmpty()) {
                noPaymentsLabel.setVisible(true);
                paymentsTable.setVisible(false);
            } else {
                noPaymentsLabel.setVisible(false);
                paymentsTable.setVisible(true);
            }
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de charger l'historique des paiements");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    /**
     * ✅ IMPRESSION AVEC PRÉVISUALISATION
     *
     * Ouvre une fenêtre de prévisualisation du reçu
     * avec options d'impression ou d'annulation
     */
    @FXML
    private void handlePrintReceipt() {
        System.out.println("=== Début handlePrintReceipt (Avec prévisualisation) ===");

        // Vérifier la sélection
        if (paymentsTable == null) {
            System.err.println("❌ paymentsTable est null");
            showAlert("Erreur", "La table des paiements n'est pas initialisée");
            return;
        }

        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            System.out.println("ℹ️  Aucun paiement sélectionné");
            showInfo("Sélection requise",
                    "Veuillez sélectionner un paiement dans la liste pour imprimer le reçu.");
            return;
        }

        System.out.println("✓ Paiement sélectionné: " + selected.getReceiptNumber());

        // Générer le HTML
        String htmlContent;
        try {
            System.out.println("→ Génération du HTML...");
            htmlContent = receiptService.generateReceiptHTML(selected);
            System.out.println("✓ HTML généré avec succès");
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la génération du HTML");
            e.printStackTrace();
            showAlert("Erreur", "Impossible de générer le reçu: " + e.getMessage());
            return;
        }

        // Afficher la prévisualisation
        Platform.runLater(() -> showPrintPreview(htmlContent, selected));
    }

    /**
     * Affiche une fenêtre de prévisualisation avec le reçu
     */
    private void showPrintPreview(String htmlContent, Payment payment) {
        System.out.println("→ Ouverture de la prévisualisation...");

        // Créer la fenêtre modale
        Stage previewStage = new Stage();
        previewStage.initModality(Modality.APPLICATION_MODAL);
        previewStage.setTitle("Prévisualisation du reçu - " + payment.getReceiptNumber());

        // Créer le WebView pour afficher le reçu
        WebView webView = new WebView();
        webView.getEngine().loadContent(htmlContent);

        // Boutons d'action
        Button printButton = new Button("🖨️ Imprimer");
        printButton.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        printButton.setOnAction(e -> {
            printReceipt(webView, previewStage);
        });

        Button cancelButton = new Button("❌ Annuler");
        cancelButton.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        cancelButton.setOnAction(e -> {
            System.out.println("ℹ️  Impression annulée par l'utilisateur");
            previewStage.close();
        });

        // Barre de boutons
        HBox buttonBar = new HBox(15);
        buttonBar.setPadding(new Insets(10));
        buttonBar.setStyle("-fx-alignment: center; -fx-background-color: #f0f0f0;");
        buttonBar.getChildren().addAll(printButton, cancelButton);

        // Layout principal
        BorderPane root = new BorderPane();
        root.setCenter(webView);
        root.setBottom(buttonBar);

        // Scène et affichage
        Scene scene = new Scene(root, 800, 600);
        previewStage.setScene(scene);

        System.out.println("✓ Fenêtre de prévisualisation créée");
        previewStage.showAndWait();
    }

    /**
     * Lance l'impression du reçu
     */
    private void printReceipt(WebView webView, Stage previewStage) {
        System.out.println("→ Lancement de l'impression...");

        try {
            // Créer le job d'impression
            PrinterJob printerJob = PrinterJob.createPrinterJob();

            if (printerJob != null) {
                System.out.println("✓ PrinterJob créé");

                // Afficher le dialogue d'impression
                boolean proceed = printerJob.showPrintDialog(previewStage);

                if (proceed) {
                    System.out.println("→ Utilisateur a confirmé l'impression");

                    // Imprimer le WebView
                    boolean printed = printerJob.printPage(webView);

                    if (printed) {
                        // Finaliser l'impression
                        boolean finalized = printerJob.endJob();

                        if (finalized) {
                            System.out.println("✓ Impression réussie");

                            Platform.runLater(() -> {
                                previewStage.close();
                                showInfo("Impression réussie",
                                        "Le reçu a été envoyé à l'imprimante.");
                            });
                        } else {
                            System.err.println("❌ Erreur lors de la finalisation");
                            showAlert("Erreur", "L'impression n'a pas pu être finalisée.");
                        }
                    } else {
                        System.err.println("❌ Erreur lors de l'impression de la page");
                        showAlert("Erreur", "Impossible d'imprimer la page.");
                    }
                } else {
                    System.out.println("ℹ️  Impression annulée via dialogue");
                }
            } else {
                System.err.println("❌ Impossible de créer le PrinterJob");
                showAlert("Erreur",
                        "Aucune imprimante disponible.\n" +
                                "Vérifiez qu'une imprimante est installée sur votre système.");
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'impression");
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'imprimer le reçu: " + e.getMessage());
        }
    }

    /**
     * Affiche une alerte d'erreur
     */
    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Affiche une information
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
}