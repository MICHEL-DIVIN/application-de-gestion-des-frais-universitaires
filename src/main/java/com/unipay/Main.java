package com.unipay;

import com.unipay.dao.DatabaseManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Classe principale de l'application UniPayGestion
 * Application de gestion des paiements de frais de scolarité universitaire
 */
public class Main extends Application {

    @Override
    public void init() throws Exception {
        super.init();

        // ✅ Configurer le gestionnaire d'exceptions non capturées
        // Cela capturera TOUTES les exceptions qui ferment l'application
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            System.err.println("╔══════════════════════════════════════════════════════════╗");
            System.err.println("║  EXCEPTION NON GÉRÉE - L'APPLICATION VA SE FERMER       ║");
            System.err.println("╚══════════════════════════════════════════════════════════╝");
            System.err.println("Thread: " + thread.getName());
            System.err.println("Exception: " + throwable.getClass().getName());
            System.err.println("Message: " + throwable.getMessage());
            System.err.println("Stack trace:");
            throwable.printStackTrace();
            System.err.println("═══════════════════════════════════════════════════════════");

            // Afficher une alerte à l'utilisateur (sur le thread JavaFX)
            Platform.runLater(() -> {
                showExceptionDialog(throwable);
            });
        });

        // Capturer aussi les exceptions sur le thread JavaFX
        Thread.currentThread().setUncaughtExceptionHandler((thread, throwable) -> {
            System.err.println("╔══════════════════════════════════════════════════════════╗");
            System.err.println("║  EXCEPTION JAVAFX - Thread principal                     ║");
            System.err.println("╚══════════════════════════════════════════════════════════╝");
            throwable.printStackTrace();
            showExceptionDialog(throwable);
        });

        System.out.println("✓ Gestionnaire d'exceptions globales configuré");
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialiser la base de données
            System.out.println("=== Démarrage de UniPayGestion ===");
            System.out.println("Initialisation de la base de données...");
            DatabaseManager.getInstance();
            System.out.println("✓ Base de données initialisée");

            // Charger l'écran de connexion
            System.out.println("Chargement de l'interface de connexion...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent root = loader.load();
            System.out.println("✓ Interface chargée");

            Scene scene = new Scene(root);

            // Charger le CSS si disponible
            try {
                String cssPath = getClass().getResource("/unipay_login_css.css").toExternalForm();
                scene.getStylesheets().add(cssPath);
                System.out.println("✓ CSS chargé: " + cssPath);
            } catch (Exception e) {
                System.out.println("⚠️  CSS non trouvé, continuation sans style");
            }

            primaryStage.setTitle("UniPayGestion - Connexion");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(550);
            primaryStage.centerOnScreen();

            // ✅ Capturer les exceptions lors de la fermeture de la fenêtre
            primaryStage.setOnCloseRequest(event -> {
                System.out.println("Fermeture de l'application...");
            });

            primaryStage.show();
            System.out.println("✓ Application démarrée avec succès");
            System.out.println("═══════════════════════════════════════════════════════════");

        } catch (Exception e) {
            System.err.println("❌ ERREUR CRITIQUE lors du démarrage");
            e.printStackTrace();
            showExceptionDialog(e);
            System.exit(1);
        }
    }

    @Override
    public void stop() {
        try {
            System.out.println("Arrêt de l'application...");
            // Fermer la connexion à la base de données
            DatabaseManager.getInstance().closeConnection();
            System.out.println("✓ Connexion BD fermée");
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'arrêt: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Affiche une boîte de dialogue détaillée avec l'exception
     */
    private static void showExceptionDialog(Throwable ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur critique");
        alert.setHeaderText("Une erreur inattendue s'est produite");
        alert.setContentText(ex.getMessage() != null ? ex.getMessage() : ex.getClass().getName());

        // Créer un TextArea avec la stack trace complète
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        ex.printStackTrace(pw);
        String exceptionText = sw.toString();

        Label label = new Label("Stack Trace complète:");

        TextArea textArea = new TextArea(exceptionText);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);
        GridPane.setVgrow(textArea, Priority.ALWAYS);
        GridPane.setHgrow(textArea, Priority.ALWAYS);

        GridPane expContent = new GridPane();
        expContent.setMaxWidth(Double.MAX_VALUE);
        expContent.add(label, 0, 0);
        expContent.add(textArea, 0, 1);

        alert.getDialogPane().setExpandableContent(expContent);
        alert.getDialogPane().setExpanded(true);

        // Ajuster la taille de la fenêtre
        alert.getDialogPane().setMinWidth(600);
        alert.getDialogPane().setMinHeight(400);

        alert.showAndWait();
    }

    public static void main(String[] args) {
        // Vérifier que SQLite est disponible
        try {
            Class.forName("org.sqlite.JDBC");
            System.out.println("✓ SQLite JDBC Driver trouvé");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ SQLite JDBC Driver non trouvé. Veuillez l'ajouter au classpath.");
            System.err.println("   Ajoutez sqlite-jdbc-x.x.x.jar à votre projet");
            System.exit(1);
        }

        // Afficher les informations système
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("Informations système:");
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("JavaFX Version: " + System.getProperty("javafx.version"));
        System.out.println("OS: " + System.getProperty("os.name"));
        System.out.println("User: " + System.getProperty("user.name"));
        System.out.println("Working Directory: " + System.getProperty("user.dir"));
        System.out.println("═══════════════════════════════════════════════════════════");

        launch(args);
    }
}