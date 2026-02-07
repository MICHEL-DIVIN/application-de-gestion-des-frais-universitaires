/* ════════════════════════════════════════════════════════════════════════════
   UNIPAY GESTION - CSS LOADING HELPER
   Fichier helper pour charger les styles CSS dans les contrôleurs JavaFX
   ════════════════════════════════════════════════════════════════════════════ */

/**
 * CLASSE UTILITAIRE: StyleLoader.java
 * 
 * Utilité: Charger les CSS et appliquer les styles aux scenes
 * Localisation: src/main/java/com/unipay/utils/StyleLoader.java
 */

package com.unipay.utils;

import javafx.scene.Scene;
import java.util.Objects;

public class StyleLoader {
    
    /**
     * Applique les styles de base à une scène
     * @param scene La scène JavaFX
     */
    public static void applyBasicStyles(Scene scene) {
        String[] stylesheets = {
            "style-modern.css",
            "unipay_dashboard_css.css"
        };
        applyStylesheets(scene, stylesheets);
    }
    
    /**
     * Applique les styles de login
     * @param scene La scène JavaFX
     */
    public static void applyLoginStyles(Scene scene) {
        String[] stylesheets = {
            "style-modern.css",
            "unipay_login_css.css"
        };
        applyStylesheets(scene, stylesheets);
    }
    
    /**
     * Applique les styles de dashboard
     * @param scene La scène JavaFX
     */
    public static void applyDashboardStyles(Scene scene) {
        String[] stylesheets = {
            "style-modern.css",
            "unipay_dashboard_css.css"
        };
        applyStylesheets(scene, stylesheets);
    }
    
    /**
     * Applique les styles de dialogue
     * @param scene La scène JavaFX
     */
    public static void applyDialogStyles(Scene scene) {
        String[] stylesheets = {
            "style-modern.css",
            "dialog-styles.css"
        };
        applyStylesheets(scene, stylesheets);
    }
    
    /**
     * Applique les styles des pages additionnelles
     * @param scene La scène JavaFX
     */
    public static void applyPageStyles(Scene scene) {
        String[] stylesheets = {
            "style-modern.css",
            "pages-styles.css"
        };
        applyStylesheets(scene, stylesheets);
    }
    
    /**
     * Applique un ensemble personnalisé de feuilles de style
     * @param scene La scène JavaFX
     * @param stylesheets Noms des fichiers CSS
     */
    public static void applyStylesheets(Scene scene, String[] stylesheets) {
        if (scene == null) {
            System.err.println("Erreur: Scene est null");
            return;
        }
        
        for (String stylesheet : stylesheets) {
            try {
                String cssResource = StyleLoader.class
                    .getResource("/".concat(stylesheet))
                    .toExternalForm();
                scene.getStylesheets().add(cssResource);
            } catch (NullPointerException e) {
                System.err.println("Attention: CSS non trouvé - " + stylesheet);
            }
        }
    }
}

/* ════════════════════════════════════════════════════════════════════════════
   EXEMPLES D'UTILISATION
   ════════════════════════════════════════════════════════════════════════════ */

/**
 * EXEMPLE 1: LoginController.java
 */

// Dans la méthode initialize() ou dans Main.start()
import com.unipay.utils.StyleLoader;

public class LoginController implements Initializable {
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Appliquer les styles de login
        StyleLoader.applyLoginStyles(getScene());
    }
    
    private Scene getScene() {
        // Récupérer la scène du contrôle principal
        return ((Pane) root).getScene();
    }
}

/**
 * EXEMPLE 2: DashboardController.java
 */

public class DashboardController implements Initializable {
    
    @FXML
    private BorderPane root;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Appliquer les styles du dashboard
        StyleLoader.applyDashboardStyles(root.getScene());
    }
}

/**
 * EXEMPLE 3: Main.java
 */

import com.unipay.utils.StyleLoader;

public class Main extends Application {
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/Login.fxml")
        );
        Parent root = loader.load();
        
        Scene scene = new Scene(root, 1200, 700);
        
        // Appliquer les styles de login
        StyleLoader.applyLoginStyles(scene);
        
        primaryStage.setScene(scene);
        primaryStage.setTitle("UniPay Gestion");
        primaryStage.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

/**
 * EXEMPLE 4: Changer de scene avec styles
 */

public class NavigationManager {
    
    private Stage primaryStage;
    
    public void switchToLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/Login.fxml")
        );
        Parent root = loader.load();
        Scene scene = new Scene(root);
        
        StyleLoader.applyLoginStyles(scene);
        primaryStage.setScene(scene);
    }
    
    public void switchToDashboard() throws IOException {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/dasbord.fxml")
        );
        Parent root = loader.load();
        Scene scene = new Scene(root);
        
        StyleLoader.applyDashboardStyles(scene);
        primaryStage.setScene(scene);
    }
    
    public void showPaymentDialog(Parent owner) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/new_payment.fxml")
        );
        Parent root = loader.load();
        
        Stage dialog = new Stage();
        Scene scene = new Scene(root);
        
        StyleLoader.applyDialogStyles(scene);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
}

/**
 * EXEMPLE 5: Utilisation dans PaymentController.java
 */

public class PaymentController implements Initializable {
    
    @FXML
    private BorderPane root;
    
    @FXML
    private void showPaymentDialog() throws IOException {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/new_payment.fxml")
        );
        Parent dialogContent = loader.load();
        
        Stage dialog = new Stage();
        Scene scene = new Scene(dialogContent, 700, 700);
        
        // Appliquer les styles de dialogue
        StyleLoader.applyDialogStyles(scene);
        
        dialog.setTitle("Nouveau Paiement");
        dialog.setScene(scene);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(root.getScene().getWindow());
        dialog.showAndWait();
    }
}

/* ════════════════════════════════════════════════════════════════════════════
   CHARGEMENT DIRECT DANS FXML (Alternative)
   ════════════════════════════════════════════════════════════════════════════ */

/**
 * OPTION 2: Charger les CSS directement dans les fichiers FXML
 * 
 * Ajouter au root element:
 */

<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>

<BorderPane 
    xmlns:fx="http://javafx.com/fxml/1"
    fx:controller="com.unipay.controller.DashboardController"
    stylesheets="@../style-modern.css, @../unipay_dashboard_css.css">
    
    <!-- Contenu -->
    
</BorderPane>

/* ════════════════════════════════════════════════════════════════════════════
   RÉFÉRENCE COMPLÈTE DES FXMLS ET LEURS CSS
   ════════════════════════════════════════════════════════════════════════════ */

/**
 * 1. Login.fxml
 * CSS: style-modern.css + unipay_login_css.css
 */

StyleLoader.applyLoginStyles(scene);

/**
 * 2. dasbord.fxml (Dashboard principal)
 * CSS: style-modern.css + unipay_dashboard_css.css
 */

StyleLoader.applyDashboardStyles(scene);

/**
 * 3. etudiant.fxml (Gestion des étudiants)
 * CSS: style-modern.css + unipay_dashboard_css.css
 */

StyleLoader.applyDashboardStyles(scene);

/**
 * 4. paiement.fxml (Gestion des paiements)
 * CSS: style-modern.css + unipay_dashboard_css.css
 */

StyleLoader.applyDashboardStyles(scene);

/**
 * 5. Classe.fxml (Gestion des classes)
 * CSS: style-modern.css + pages-styles.css
 */

StyleLoader.applyPageStyles(scene);

/**
 * 6. rapport.fxml (Rapports)
 * CSS: style-modern.css + pages-styles.css
 */

StyleLoader.applyPageStyles(scene);

/**
 * 7. register.fxml (Inscription)
 * CSS: style-modern.css + pages-styles.css
 */

StyleLoader.applyPageStyles(scene);

/**
 * 8. new_payment.fxml (Nouveau paiement - Dialog)
 * CSS: style-modern.css + dialog-styles.css
 */

StyleLoader.applyDialogStyles(scene);

/**
 * 9. student_details.fxml (Détails étudiant - Dialog)
 * CSS: style-modern.css + dialog-styles.css
 */

StyleLoader.applyDialogStyles(scene);

/* ════════════════════════════════════════════════════════════════════════════
   TESTER LES STYLES - SNIPPET CODE
   ════════════════════════════════════════════════════════════════════════════ */

/**
 * Test simple des styles
 */

public class StyleTest {
    
    public static void main(String[] args) {
        Application.launch(TestApp.class, args);
    }
}

class TestApp extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        // Créer une simple interface de test
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setSpacing(20);
        
        // Bouton primaire
        Button btnPrimary = new Button("Bouton Principal");
        btnPrimary.getStyleClass().add("btn-primary");
        
        // Bouton outline
        Button btnOutline = new Button("Bouton Outline");
        btnOutline.getStyleClass().addAll("btn-outline");
        
        // Carte
        VBox card = new VBox(10);
        card.getStyleClass().add("stat-card");
        Label cardTitle = new Label("Titre Carte");
        cardTitle.getStyleClass().add("stat-label");
        Label cardValue = new Label("€2,450.00");
        cardValue.getStyleClass().add("stat-value");
        card.getChildren().addAll(cardTitle, cardValue);
        
        // Input
        TextField input = new TextField();
        input.getStyleClass().add("form-input");
        input.setPromptText("Entrez quelque chose...");
        
        // Badge
        Label badge = new Label("Succès");
        badge.getStyleClass().addAll("badge", "badge-success");
        
        root.getChildren().addAll(btnPrimary, btnOutline, card, input, badge);
        
        Scene scene = new Scene(root, 600, 400);
        StyleLoader.applyBasicStyles(scene);
        
        stage.setScene(scene);
        stage.setTitle("Test Styles CSS");
        stage.show();
    }
}
