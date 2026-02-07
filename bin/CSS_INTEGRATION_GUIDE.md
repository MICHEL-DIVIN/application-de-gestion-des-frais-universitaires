# 🎨 GUIDE CSS - SYSTÈME DE DESIGN COHÉRENT

## Vue d'ensemble

Le système CSS de UniPay utilise une architecture modulaire avec:
- **main-style.css** - Styles de base pour tous les composants
- **management-style.css** - Styles spécifiques pour les pages de gestion
- **dialog-styles.css** - Styles pour les fenêtres de dialogue
- **login/dashboard CSS** - Styles spécifiques page-par-page
- **StyleLoader.java** - Gestionnaire centralisé du chargement CSS

---

## 1. Architecture CSS

### Hiérarchie des fichiers

```
css/
├── main-style.css              (Base - Toujours chargé)
├── management-style.css        (Pages de gestion)
├── dialog-styles.css           (Dialogues)
├── unipay_login_css.css        (Login spécifique)
├── unipay_dashboard_css.css    (Dashboard spécifique)
├── pages-styles.css            (Pages générales)
└── style-modern.css            (Legacy - à fusionner)
```

### Ordre de chargement

```java
// Pour pages de gestion
StyleLoader.applyManagementStyle(scene);

// Pour dialogues
StyleLoader.applyDialogStyle(scene);

// Custom
StyleLoader.applyStyle(scene, "custom.css");
```

---

## 2. Système de Couleurs

### Palette Principale

```css
--primary-color: #2196F3      /* Bleu - Primaire */
--secondary-color: #FF9800    /* Orange - Secondaire */
--success-color: #4CAF50      /* Vert - Succès */
--warning-color: #FF9800      /* Orange - Avertissement */
--danger-color: #FF5252       /* Rouge - Danger */
--info-color: #2196F3         /* Bleu - Information */
```

### Neutres

```css
--text-primary: #212121       /* Texte principal */
--text-secondary: #757575     /* Texte secondaire */
--text-light: #BDBDBD         /* Texte léger */

--background-light: #FAFAFA   /* Fond léger */
--background-default: #FFFFFF /* Fond par défaut */
--background-dark: #F5F5F5    /* Fond sombre */

--border-color: #E0E0E0       /* Bordure standard */
--border-light: #F0F0F0       /* Bordure légère */
```

---

## 3. Classes de Composants

### Boutons

#### Boutons primaires
```xml
<Button text="Enregistrer" class="btn-primary"/>
<Button text="Valider" class="btn-success"/>
<Button text="Attention" class="btn-warning"/>
<Button text="Supprimer" class="btn-danger"/>
<Button text="Annuler" class="btn-secondary"/>
```

#### Tailles
```xml
<Button class="btn-sm"/>        <!-- Petit -->
<Button/>                        <!-- Défaut -->
<Button class="btn-lg"/>        <!-- Grand -->
```

### Champs de texte

```xml
<TextField class="form-field"/>
<TextArea class="form-field"/>
<PasswordField class="form-field"/>
```

Les styles de validation s'appliquent automatiquement:
```xml
<TextField class="form-field error"/>
```

### Combo Box

```xml
<ComboBox class="form-field"/>
<ComboBox class="form-field error"/>
```

### Tableaux

```xml
<TableView class="data-table"/>
<TableView class="dialog-table"/>
```

### Cartes et conteneurs

```xml
<!-- Carte standard -->
<VBox class="card">
    <Label text="Titre" class="card-header"/>
    <VBox class="card-body">
        <!-- Contenu -->
    </VBox>
</VBox>

<!-- Glass morphism -->
<VBox class="glass-container"/>

<!-- Stat box -->
<VBox class="stat-box primary">
    <Label text="Titre" class="label-stat-title"/>
    <Label text="100" class="label-stat-value"/>
</VBox>
```

### Badges

```xml
<Label text="Payé" class="badge badge-success"/>
<Label text="En attente" class="badge badge-warning"/>
<Label text="Retard" class="badge badge-danger"/>
```

---

## 4. Utilisation dans les FXML

### Import des stylesheets

```xml
<BorderPane xmlns="..." xmlns:fx="...">
    <stylesheets>
        <String fx:value="@/css/main-style.css"/>
        <String fx:value="@/css/management-style.css"/>
    </stylesheets>
    
    <!-- Contenu -->
</BorderPane>
```

### Exemple complet - Dialogue

```xml
<BorderPane xmlns="..." xmlns:fx="...">
    <stylesheets>
        <String fx:value="@/css/main-style.css"/>
        <String fx:value="@/css/dialog-styles.css"/>
    </stylesheets>

    <!-- En-tête -->
    <top>
        <VBox class="dialog-header" spacing="4">
            <Label text="Titre" class="title"/>
            <Label text="Sous-titre" class="subtitle"/>
        </VBox>
    </top>

    <!-- Contenu -->
    <center>
        <VBox class="dialog-content">
            <!-- Formulaire -->
            <VBox class="form-group">
                <Label text="Nom:"/>
                <TextField class="form-field" promptText="Entrez le nom"/>
            </VBox>
        </VBox>
    </center>

    <!-- Pied de page -->
    <bottom>
        <HBox class="dialog-footer">
            <Button text="Enregistrer" class="btn-primary btn-lg"/>
            <Button text="Annuler" class="btn-secondary"/>
        </HBox>
    </bottom>
</BorderPane>
```

---

## 5. Classes utilitaires

### Espacements

```xml
<!-- Margin (externe) -->
<VBox class="mt-sm"/>      <!-- Margin top small -->
<VBox class="mb-md"/>      <!-- Margin bottom medium -->
<VBox class="ml-lg"/>      <!-- Margin left large -->
<VBox class="mr-0"/>       <!-- Margin right 0 -->

<!-- Padding (interne) -->
<VBox class="padded"/>     <!-- padding: 16 -->
<VBox class="padded-sm"/>  <!-- padding: 8 -->
<VBox class="padded-lg"/>  <!-- padding: 24 -->

<!-- Gaps (spacing internal) -->
<VBox class="gap-sm"/>     <!-- spacing: 8 -->
<VBox class="gap-md"/>     <!-- spacing: 12 -->
<VBox class="gap-lg"/>     <!-- spacing: 16 -->
```

### Texte

```xml
<Label text="Gras" class="bold"/>
<Label text="Italique" class="italic"/>
<Label text="Grisé" class="text-muted"/>
<Label text="Centré" class="text-center"/>
```

### Tailles

```xml
<VBox class="full-width"/>   <!-- pref-width: Infinity -->
<VBox class="full-height"/>  <!-- pref-height: Infinity -->
```

---

## 6. StyleLoader - Utilisation

### Dans un contrôleur

```java
package com.unipay.controller;

import com.unipay.util.StyleLoader;
import javafx.scene.Scene;

public class MyController {
    
    @FXML
    private void initialize() {
        // Styles appliqués automatiquement par FXML
    }
}
```

### Dans Main ou Stage setup

```java
// Pour une page de gestion
Stage stage = new Stage();
Scene scene = new Scene(root);
StyleLoader.applyManagementStyle(scene);
stage.setScene(scene);

// Pour un dialogue
Stage dialog = new Stage();
Scene scene = new Scene(root);
StyleLoader.applyDialogStyle(scene);
stage.setScene(scene);

// Personnalisé
StyleLoader.applyStyle(scene, "custom.css", "extra.css");
```

### Appliquer à un Parent

```java
Parent parent = FXMLLoader.load(getClass().getResource("/myview.fxml"));
StyleLoader.applyStyleToParent(parent, 
    "main-style.css", 
    "management-style.css"
);
```

---

## 7. Design Patterns

### Layout type - Page de gestion

```xml
<BorderPane class="management-page">
    <!-- Header -->
    <top>
        <VBox class="header">
            <Label text="Titre Page" class="title"/>
            <Label text="Description" class="subtitle"/>
        </VBox>
    </top>

    <!-- Toolbar/Filters -->
    <center>
        <VBox class="content">
            <!-- Filters -->
            <HBox class="toolbar">
                <VBox class="toolbar-group">
                    <TextField class="toolbar-search" promptText="Rechercher..."/>
                </VBox>
                <ComboBox class="toolbar-filter"/>
                <HBox class="toolbar-actions">
                    <Button text="Nouveau" class="btn-primary"/>
                </HBox>
            </HBox>

            <!-- Main Content -->
            <TableView class="data-table"/>
        </VBox>
    </center>
</BorderPane>
```

### Layout type - Dialogue

```xml
<BorderPane>
    <top>
        <VBox class="dialog-header">
            <Label class="title"/>
        </VBox>
    </top>

    <center>
        <VBox class="dialog-content">
            <!-- Formulaire -->
        </VBox>
    </center>

    <bottom>
        <HBox class="dialog-footer">
            <Button class="btn-primary"/>
            <Button class="btn-secondary"/>
        </HBox>
    </bottom>
</BorderPane>
```

### Stats Dashboard

```xml
<VBox class="stats-container">
    <HBox class="stats-row">
        <VBox class="stat-card primary">
            <Label class="stat-label" text="Total"/>
            <Label class="stat-value" text="150"/>
        </VBox>
        <VBox class="stat-card success">
            <Label class="stat-label" text="Payés"/>
            <Label class="stat-value" text="120"/>
        </VBox>
    </HBox>
</VBox>
```

---

## 8. Couleurs par état

### Succès
```css
-fx-text-fill: #4CAF50;         /* Texte */
-fx-background-color: #E8F5E9;  /* Fond léger */
-fx-border-color: #4CAF50;      /* Bordure */
```

### Avertissement
```css
-fx-text-fill: #FF9800;         /* Texte */
-fx-background-color: #FFF3E0;  /* Fond léger */
-fx-border-color: #FF9800;      /* Bordure */
```

### Erreur
```css
-fx-text-fill: #FF5252;         /* Texte */
-fx-background-color: #FFEBEE;  /* Fond léger */
-fx-border-color: #FF5252;      /* Bordure */
```

### Information
```css
-fx-text-fill: #2196F3;         /* Texte */
-fx-background-color: #E3F2FD;  /* Fond léger */
-fx-border-color: #2196F3;      /* Bordure */
```

---

## 9. Responsive Design

### Breakpoints (CSS custom properties)

```css
:root {
    /* Mobile */
    --mobile-width: 320px;
    
    /* Tablet */
    --tablet-width: 768px;
    
    /* Desktop */
    --desktop-width: 1024px;
}
```

### Utilisé via code Java

```java
if (stage.getWidth() < 768) {
    // Appliquer styles mobile
} else {
    // Appliquer styles desktop
}
```

---

## 10. Checklist Implémentation CSS

### Pour une nouvelle page

- [ ] Importer `main-style.css` (base)
- [ ] Importer `management-style.css` (si page de gestion)
- [ ] Importer `dialog-styles.css` (si dialogue)
- [ ] Ajouter classes aux conteneurs root
- [ ] Appliquer classes aux composants
- [ ] Tester responsive design
- [ ] Vérifier contraste couleurs
- [ ] Tester au contraste

### Pour un nouveau composant

- [ ] Définir classe CSS
- [ ] Utiliser variables CSS (--primary-color, etc.)
- [ ] Supporter états :hover, :pressed, :disabled
- [ ] Prévoir adaptations dark mode
- [ ] Documenter utilisation

---

## 11. Exemples d'utilisation

### Exemple 1 - Formulaire

```xml
<VBox class="form-section" spacing="12">
    <Label text="Informations" class="section-title"/>
    
    <VBox class="form-group">
        <Label text="Nom complet"/>
        <TextField class="form-field" promptText="Jean Dupont"/>
    </VBox>
    
    <VBox class="form-group">
        <Label text="Email"/>
        <TextField class="form-field" promptText="email@example.com"/>
    </VBox>
    
    <VBox class="form-group">
        <Label text="Département"/>
        <ComboBox class="form-field">
            <items>
                <FXCollections fx:factory="observableArrayList">
                    <String fx:value="Informatique"/>
                    <String fx:value="Gestion"/>
                </FXCollections>
            </items>
        </ComboBox>
    </VBox>
</VBox>
```

### Exemple 2 - Barre d'outils

```xml
<HBox class="toolbar" spacing="8">
    <!-- Groupe 1: Recherche -->
    <VBox class="toolbar-group">
        <TextField class="toolbar-search" promptText="Rechercher..."/>
    </VBox>
    
    <!-- Groupe 2: Filtres -->
    <ComboBox class="toolbar-filter" promptText="Filtrer par..."/>
    
    <!-- Spacer -->
    <Region HBox.hgrow="ALWAYS"/>
    
    <!-- Groupe 3: Actions -->
    <HBox class="toolbar-actions" spacing="8">
        <Button text="Nouveau" class="btn-primary"/>
        <Button text="Exporter" class="btn-secondary"/>
    </HBox>
</HBox>
```

### Exemple 3 - Stat cards

```xml
<GridPane hgap="16" vgap="16">
    <columnConstraints>
        <ColumnConstraints percentWidth="25"/>
        <ColumnConstraints percentWidth="25"/>
        <ColumnConstraints percentWidth="25"/>
        <ColumnConstraints percentWidth="25"/>
    </columnConstraints>
    
    <!-- Card 1 -->
    <VBox class="stat-card primary" GridPane.rowIndex="0" GridPane.columnIndex="0">
        <Label text="Total Classes" class="stat-label"/>
        <Label text="45" class="stat-value"/>
    </VBox>
    
    <!-- Card 2 -->
    <VBox class="stat-card success" GridPane.rowIndex="0" GridPane.columnIndex="1">
        <Label text="Actives" class="stat-label"/>
        <Label text="42" class="stat-value"/>
    </VBox>
</GridPane>
```

---

## 12. Performance & Optimisation

### Bonnes pratiques

- ✅ Réutiliser les classes CSS
- ✅ Utiliser les variables CSS (--primary-color)
- ✅ Éviter les styles inline en FXML
- ✅ Charger CSS une seule fois par scene
- ✅ Utiliser !important seulement si nécessaire

### À éviter

- ❌ Redéfinir les mêmes couleurs partout
- ❌ Styles complexes dans les contrôleurs
- ❌ CSS en ligne pour chaque composant
- ❌ Recharger CSS à chaque action

---

**Guide Créé:** 17 janvier 2026  
**Version:** 1.0  
**Statut:** Production-Ready
