# Guide de Configuration - UniPayGestion

## ✅ Structure créée

L'application est maintenant complète avec :

### 📦 Modèles (Entities)
- ✅ `User.java` - Gestion des utilisateurs
- ✅ `Student.java` - Gestion des étudiants
- ✅ `Payment.java` - Gestion des paiements
- ✅ `Class.java` - Gestion des classes
- ✅ `AcademicYear.java` - Gestion des années académiques

### 🗄️ Base de données
- ✅ `DatabaseManager.java` - Gestionnaire SQLite
- ✅ Schéma de base de données complet avec toutes les tables
- ✅ Données par défaut (admin/admin123)

### 📊 DAO (Data Access Objects)
- ✅ `UserDAO.java` - Accès aux utilisateurs
- ✅ `StudentDAO.java` - Accès aux étudiants
- ✅ `PaymentDAO.java` - Accès aux paiements
- ✅ `ClassDAO.java` - Accès aux classes
- ✅ `AcademicYearDAO.java` - Accès aux années académiques

### 🎮 Contrôleurs JavaFX
- ✅ `LoginController.java` - Page de connexion
- ✅ `RegisterController.java` - Page d'inscription
- ✅ `DashboardController.java` - Tableau de bord
- ✅ `StudentController.java` - Gestion des étudiants
- ✅ `PaymentController.java` - Gestion des paiements
- ✅ `ClassesController.java` - Gestion des classes
- ✅ `SessionManager.java` - Gestion de session

### 🚀 Application principale
- ✅ `Main.java` - Point d'entrée de l'application
- ✅ `pom.xml` - Configuration Maven avec toutes les dépendances

## 📁 Structure des fichiers

```
GESTION/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── unipay/
│       │           ├── Main.java
│       │           ├── model/
│       │           │   ├── User.java
│       │           │   ├── Student.java
│       │           │   ├── Payment.java
│       │           │   ├── Class.java
│       │           │   └── AcademicYear.java
│       │           ├── dao/
│       │           │   ├── DatabaseManager.java
│       │           │   ├── UserDAO.java
│       │           │   ├── StudentDAO.java
│       │           │   ├── PaymentDAO.java
│       │           │   ├── ClassDAO.java
│       │           │   └── AcademicYearDAO.java
│       │           └── controller/
│       │               ├── LoginController.java
│       │               ├── RegisterController.java
│       │               ├── DashboardController.java
│       │               ├── StudentController.java
│       │               ├── PaymentController.java
│       │               ├── ClassesController.java
│       │               └── SessionManager.java
│       └── resources/
│           ├── Login.fxml
│           ├── register.fxml
│           ├── dasbord.fxml
│           ├── etudiant.fxml
│           ├── paiement.fxml
│           ├── Classe.fxml
│           ├── rapport.fxml
│           ├── unipay_login_css.css
│           └── unipay_dashboard_css.css
├── pom.xml
├── README.md
└── SETUP.md
```

## 🔧 Installation et exécution

### 1. Installer les dépendances Maven
```bash
mvn clean install
```

### 2. Lancer l'application
```bash
mvn javafx:run
```

### 3. Ou compiler et exécuter manuellement
```bash
mvn clean package
java -cp target/unipay-gestion-1.0.0.jar com.unipay.Main
```

## 🔑 Compte par défaut

- **Username**: `admin`
- **Password**: `admin123`
- **Rôle**: `ADMINISTRATEUR`

## 📍 Emplacement de la base de données

La base de données SQLite est créée automatiquement dans :
- **Windows**: `C:\Users\<VotreNom>\.unipay\unipay_gestion.db`
- **Linux/Mac**: `~/.unipay/unipay_gestion.db`

## ✨ Fonctionnalités implémentées

### ✅ Authentification
- Connexion avec validation
- Inscription avec validation des champs
- Gestion des rôles (Administrateur, Caissier, Gestionnaire)
- Session utilisateur

### ✅ Gestion des étudiants
- Liste complète des étudiants
- Recherche avancée (matricule, nom, téléphone)
- Filtres par classe, statut, année
- Statistiques (total, à jour, en retard, impayés)

### ✅ Gestion des paiements
- Enregistrement des paiements
- Validation des paiements
- Suivi par méthode de paiement
- Statistiques journalières et mensuelles
- Génération automatique de numéros de reçu

### ✅ Gestion des classes
- Vue grille et tableau
- Statistiques par classe
- Filtres par département, niveau, année

### ✅ Tableau de bord
- Vue d'ensemble des statistiques
- Paiements récents
- Indicateurs de performance

## 🎨 Interface utilisateur

- Design moderne et professionnel
- Navigation intuitive avec sidebar
- Tableaux interactifs avec tri et recherche
- Statistiques en temps réel
- Responsive et adaptatif

## ⚠️ Notes importantes

1. **Mots de passe** : Actuellement stockés en clair. Pour la production, implémenter le hashage (BCrypt recommandé).

2. **Base de données** : SQLite est embarquée, pas besoin de serveur séparé.

3. **JavaFX** : Nécessite JavaFX 17+ dans le classpath.

4. **Chemins des ressources** : Tous les fichiers FXML et CSS doivent être dans `src/main/resources/`.

## 🐛 Dépannage

### Erreur "SQLite JDBC Driver non trouvé"
- Vérifier que la dépendance `sqlite-jdbc` est dans `pom.xml`
- Exécuter `mvn clean install` pour télécharger les dépendances

### Erreur "FXML non trouvé"
- Vérifier que les fichiers FXML sont dans `src/main/resources/`
- Vérifier les chemins dans les contrôleurs (doivent commencer par `/`)

### Erreur JavaFX
- Vérifier que JavaFX est installé
- Vérifier la version de Java (17+)

## 📝 Prochaines étapes (améliorations possibles)

- [ ] Hashage des mots de passe (BCrypt)
- [ ] Dialogues de création/édition pour étudiants et paiements
- [ ] Export Excel/PDF
- [ ] Impression de reçus
- [ ] Graphiques et visualisations
- [ ] Notifications système
- [ ] Sauvegarde automatique de la base de données
- [ ] Multi-utilisateurs avec permissions granulaires

## 📞 Support

Pour toute question ou problème, consulter le README.md principal.
