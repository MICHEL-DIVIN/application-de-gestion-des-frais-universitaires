package com.unipay.util;

import javafx.scene.Scene;
import javafx.scene.Parent;
import java.net.URL;
import java.util.Objects;

/**
 * Gestionnaire centralisé pour charger et appliquer les feuilles de style CSS
 */
public class StyleLoader {
    
    private static final String CSS_RESOURCE_PATH = "/css/";
    
    /**
     * Applique le style principal à une scène
     */
    public static void applyMainStyle(Scene scene) {
        String stylesheet = getResourcePath("main-style.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet);
        }
    }
    
    /**
     * Applique le style de login
     */
    public static void applyLoginStyle(Scene scene) {
        addStylesheet(scene, "main-style.css");
        addStylesheet(scene, "unipay_login_css.css");
    }
    
    /**
     * Applique le style du dashboard
     */
    public static void applyDashboardStyle(Scene scene) {
        addStylesheet(scene, "main-style.css");
        addStylesheet(scene, "unipay_dashboard_css.css");
    }
    
    /**
     * Applique le style pour les pages de gestion
     */
    public static void applyManagementStyle(Scene scene) {
        addStylesheet(scene, "main-style.css");
        addStylesheet(scene, "management-style.css");
    }
    
    /**
     * Applique le style pour les dialogues
     */
    public static void applyDialogStyle(Scene scene) {
        addStylesheet(scene, "main-style.css");
        addStylesheet(scene, "dialog-styles.css");
    }
    
    /**
     * Applique un style personnalisé à une scène
     */
    public static void applyStyle(Scene scene, String... stylesheets) {
        addStylesheet(scene, "main-style.css");
        for (String stylesheet : stylesheets) {
            addStylesheet(scene, stylesheet);
        }
    }
    
    /**
     * Applique le style à un nœud Parent directement
     */
    public static void applyStyleToParent(Parent parent, String... stylesheets) {
        for (String stylesheet : stylesheets) {
            String resourcePath = getResourcePath(stylesheet);
            if (resourcePath != null) {
                parent.getStylesheets().add(resourcePath);
            }
        }
    }
    
    /**
     * Ajoute une feuille de style à une scène
     */
    private static void addStylesheet(Scene scene, String filename) {
        String resourcePath = getResourcePath(filename);
        if (resourcePath != null && !scene.getStylesheets().contains(resourcePath)) {
            scene.getStylesheets().add(resourcePath);
        }
    }
    
    /**
     * Obtient le chemin d'accès complet pour une ressource CSS
     */
    private static String getResourcePath(String filename) {
        try {
            URL resource = StyleLoader.class.getResource(CSS_RESOURCE_PATH + filename);
            if (resource != null) {
                return resource.toExternalForm();
            }
            // Fallback: essayer sans le dossier css/
            resource = StyleLoader.class.getResource("/" + filename);
            if (resource != null) {
                return resource.toExternalForm();
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du CSS: " + filename);
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Recharge les styles (utile pour le développement)
     */
    public static void reloadStyles(Scene scene) {
        scene.getStylesheets().clear();
        applyMainStyle(scene);
    }
}
