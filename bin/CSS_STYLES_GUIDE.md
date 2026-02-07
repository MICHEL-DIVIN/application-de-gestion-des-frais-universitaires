# 🎨 Guide des Styles CSS UniPay Gestion

Système de design professionnel et institutionnel pour l'application UniPay Gestion

---

## 📋 Table des Matières

1. [Vue d'ensemble](#vue-densemble)
2. [Architecture des CSS](#architecture-des-css)
3. [Palette de Couleurs](#palette-de-couleurs)
4. [Composants](#composants)
5. [Utilisation dans les FXML](#utilisation-dans-les-fxml)
6. [Glass Morphism & Effects](#glass-morphism--effects)
7. [Responsive Design](#responsive-design)

---

## Vue d'Ensemble

Le système de design est composé de **4 fichiers CSS principaux**:

| Fichier | Description | Pages |
|---------|-------------|-------|
| **style-modern.css** | Framework global avec variables et composants de base | Toutes les pages |
| **unipay_login_css.css** | Styles spécifiques pour la page de connexion | Login.fxml |
| **unipay_dashboard_css.css** | Styles du dashboard principal et navigation | Tous les dashboards |
| **dialog-styles.css** | Styles pour les dialogues modales | new_payment.fxml, student_details.fxml |
| **pages-styles.css** | Styles pour pages additionnelles | register.fxml, classe.fxml, rapport.fxml |

---

## Architecture des CSS

### Variables Globales (style-modern.css)

```css
.root {
    -fx-primary: #2563eb;           /* Bleu professionnel */
    -fx-primary-dark: #1e40af;      /* Bleu foncé */
    -fx-primary-light: #3b82f6;     /* Bleu clair */
    -fx-secondary: #10b981;         /* Vert succès */
    -fx-danger: #ef4444;            /* Rouge danger */
    -fx-warning: #f59e0b;           /* Orange warning */
    -fx-bg-light: #f8fafc;          /* Arrière-plan clair */
    -fx-bg-white: #ffffff;          /* Blanc pur */
    -fx-text-dark: #1f2937;         /* Texte foncé */
    -fx-text-light: #6b7280;        /* Texte clair */
}
```

### Hiérarchie CSS

```
style-modern.css (Framework global)
    ├── unipay_login_css.css (Login spécifique)
    ├── unipay_dashboard_css.css (Dashboard spécifique)
    ├── dialog-styles.css (Dialogs spécifiques)
    └── pages-styles.css (Autres pages)
```

---

## Palette de Couleurs

### Couleurs Primaires
- **Bleu Principal**: `#2563eb` - Interactivité, boutons principaux
- **Bleu Foncé**: `#1e40af` - États hover, approfondissement
- **Bleu Clair**: `#3b82f6` - Variantes, gradients

### Couleurs Sémantiques
- **Vert (Succès)**: `#10b981` - Confirmations, statuts positifs
- **Orange (Warning)**: `#f59e0b` - Avertissements, attention
- **Rouge (Danger)**: `#ef4444` - Erreurs, actions destructrices

### Couleurs Neutres
- **Gris Clair**: `#f8fafc` - Arrière-plans secondaires
- **Gris Moyen**: `#e2e8f0` - Bordures, séparateurs
- **Gris Foncé**: `#6b7280` - Texte secondaire
- **Noir**: `#1f2937` - Texte principal

---

## Composants

### 1. Boutons

#### Bouton Principal
```css
.btn-primary {
    -fx-background-color: #2563eb;
    -fx-text-fill: white;
    -fx-padding: 10 20 10 20;
    -fx-background-radius: 6;
    -fx-font-weight: bold;
}
```

**Utilisation:**
```xml
<Button styleClass="btn-primary" text="Enregistrer"/>
```

#### Bouton Secondaire
```css
.btn-outline {
    -fx-background-color: transparent;
    -fx-border-color: #2563eb;
    -fx-border-radius: 6;
}
```

#### Bouton Icone
```css
.icon-btn {
    -fx-background-radius: 50;
    -fx-padding: 10;
    -fx-background-color: rgba(37, 99, 235, 0.08);
}
```

### 2. Cartes (Cards)

```css
.stat-card {
    -fx-background-color: #ffffff;
    -fx-border-color: #e2e8f0;
    -fx-border-radius: 12;
    -fx-padding: 20;
    -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.08), 8, 0.5, 0, 4);
}
```

**Utilisation:**
```xml
<VBox styleClass="stat-card">
    <Label styleClass="stat-label" text="Revenu Total"/>
    <Label styleClass="stat-value" text="€2,450.00"/>
</VBox>
```

### 3. Tableaux

```css
.table-view {
    -fx-background-color: #ffffff;
    -fx-border-color: #e2e8f0;
    -fx-border-radius: 8;
}

.table-row-cell:selected {
    -fx-background-color: rgba(37, 99, 235, 0.1);
}
```

### 4. Badges/Statuts

```css
.badge {
    -fx-padding: 6 12 6 12;
    -fx-background-radius: 20;
    -fx-font-weight: bold;
}

.badge-success {
    -fx-background-color: rgba(16, 185, 129, 0.15);
    -fx-text-fill: #059669;
}
```

**Utilisation:**
```xml
<Label styleClass="badge,badge-success" text="Payé"/>
```

### 5. Inputs/Formulaires

```css
.form-input {
    -fx-padding: 12 14 12 14;
    -fx-border-color: #e2e8f0;
    -fx-border-radius: 6;
    -fx-border-width: 1.5;
}

.form-input:focused {
    -fx-border-color: #2563eb;
    -fx-border-width: 2;
    -fx-effect: dropshadow(gaussian, rgba(37, 99, 235, 0.25), 10, 0.6, 0, 4);
}
```

**Utilisation:**
```xml
<TextField styleClass="form-input" promptText="Nom complet"/>
```

---

## Glass Morphism & Effects

### Effet Crystal/Miroir

```css
.glass-container {
    -fx-background-color: rgba(255, 255, 255, 0.85);
    -fx-background-radius: 12;
    -fx-border-color: rgba(255, 255, 255, 0.4);
    -fx-border-radius: 12;
    -fx-border-width: 1;
    -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.1), 15, 0.5, 0, 8);
}
```

### Ombre Professionnelle

```css
.card {
    -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.08), 8, 0.5, 0, 4);
}

.card:hover {
    -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.12), 12, 0.6, 0, 6);
}
```

### Gradients

```css
.gradient-primary {
    -fx-background-color: linear-gradient(to right, #2563eb, #3b82f6);
}

.header-background {
    -fx-background-color: linear-gradient(180deg, #2563eb 0%, #1e40af 100%);
}
```

---

## Utilisation dans les FXML

### Exemple 1: Bouton avec Style

```xml
<Button styleClass="btn-primary" text="Enregistrer Payment"/>
```

### Exemple 2: Carte Statistique

```xml
<VBox styleClass="stat-card">
    <Label styleClass="stat-label" text="Paiements Validés"/>
    <Label styleClass="stat-value" text="€12,500.00"/>
    <Label styleClass="stat-change positive" text="↑ 15% vs mois dernier"/>
</VBox>
```

### Exemple 3: Formulaire

```xml
<VBox styleClass="form-card">
    <Label styleClass="form-card-title" text="Nouveau Paiement"/>
    
    <VBox styleClass="form-section">
        <Label styleClass="form-label" text="Montant €"/>
        <TextField styleClass="form-input" promptText="Entrez le montant"/>
        <Label styleClass="validation-feedback error" text="Le montant est requis"/>
    </VBox>
    
    <HBox styleClass="form-actions">
        <Button styleClass="btn-primary" text="Enregistrer"/>
        <Button styleClass="dialog-button-secondary" text="Annuler"/>
    </HBox>
</VBox>
```

### Exemple 4: Badge Statut

```xml
<HBox spacing="10">
    <Label styleClass="badge,badge-success" text="À jour"/>
    <Label styleClass="badge,badge-warning" text="En retard"/>
    <Label styleClass="badge,badge-danger" text="Non payé"/>
</HBox>
```

### Exemple 5: Page avec Header

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>

<VBox styleClass="page-container" xmlns:fx="http://javafx.com/fxml/1">
    
    <!-- Header -->
    <VBox styleClass="page-header">
        <Label styleClass="page-header-title" text="Gestion des Paiements"/>
        <Label styleClass="page-header-subtitle" text="Gérez tous les paiements étudiants"/>
    </VBox>
    
    <!-- Content -->
    <VBox styleClass="page-content">
        <!-- Votre contenu ici -->
    </VBox>
    
</VBox>
```

---

## Responsive Design

Les styles CSS incluent des breakpoints pour mobile/tablet:

```css
@media (max-width: 1024px) {
    .class-grid {
        -fx-hgap: 12;
        -fx-vgap: 12;
    }
}
```

---

## Intégration avec les Images de Fond

Pour ajouter une image de fond avec effet glass morphism:

```xml
<VBox styleClass="root-pane,with-background">
    <!-- Contenu -->
</VBox>
```

CSS:
```css
.root-pane.with-background {
    -fx-background-image: url('file:///C:/path/to/image.jpg');
    -fx-background-size: cover;
    -fx-background-position: center;
}
```

Le glass morphism gardera la lisibilité sur les images:

```css
.glass-container {
    -fx-background-color: rgba(255, 255, 255, 0.85);  /* 85% opacité */
    -fx-border-color: rgba(255, 255, 255, 0.4);       /* Bordure translucide */
}
```

---

## Bonnes Pratiques

### ✅ À FAIRE

1. **Utiliser les variables de couleur** plutôt que des valeurs hexadécimales directes
2. **Combiner les style classes**: `styleClass="btn-primary btn-small"`
3. **Respecter la hiérarchie** des tailles et poids de police
4. **Tester les états** (hover, focused, selected, disabled)
5. **Maintenir la cohérence** sur toutes les pages

### ❌ À ÉVITER

1. Styles inline dans les FXML
2. Couleurs hardcodées au lieu de variables
3. Shadows/Effects excessifs
4. Inputs sans focus visible
5. Textes non lisibles sur les couleurs de fond

---

## États des Composants

Tous les composants interactifs supportent les états:

```css
.btn-primary {
    /* État normal */
    -fx-background-color: #2563eb;
}

.btn-primary:hover {
    /* État survolé */
    -fx-background-color: #1e40af;
}

.btn-primary:pressed {
    /* État pressé */
    -fx-opacity: 0.9;
}

.btn-primary:disabled {
    /* État désactivé */
    -fx-background-color: #d1d5db;
    -fx-opacity: 0.6;
}

.btn-primary:focused {
    /* État focalisé (accessibilité) */
    -fx-border-color: #fbbf24;
    -fx-border-width: 2;
}
```

---

## Support des Animations

Pour les animations futures, utilisez les classes:

```css
.fade-in {
    -fx-opacity: 0;
}

.slide-in {
    -fx-translate-y: 20;
    -fx-opacity: 0;
}
```

---

## Accessibilité (a11y)

Tous les composants incluent:
- ✓ Focus visible (bordure colorée)
- ✓ Contraste de texte adéquat (WCAG AA)
- ✓ States pour screen readers

---

## Maintenance

### Mise à jour des Couleurs

Pour changer la couleur primaire globalement, modifiez dans `style-modern.css`:

```css
.root {
    -fx-primary: #1f2937;  /* Nouvelle couleur */
}
```

### Ajout de Nouveaux Composants

1. Définir la classe dans le fichier CSS approprié
2. Ajouter les états (hover, focused, disabled)
3. Tester sur toutes les pages
4. Documenter l'utilisation ici

---

## 📞 Support

Pour toute question ou amélioration sur les styles, consultez la documentation complète du projet.

---

**Version**: 1.0  
**Dernière mise à jour**: 2024  
**Système de Design**: UniPay Professional v1.0
