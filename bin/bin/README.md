# UniPayGestion

Application de gestion des paiements de frais de scolarité universitaire développée en Java et JavaFX.

## 🚀 Fonctionnalités

- **Authentification** : Système de connexion et inscription avec gestion des rôles
- **Gestion des étudiants** : CRUD complet, recherche, filtres avancés
- **Gestion des paiements** : Enregistrement, validation, suivi en temps réel
- **Gestion des classes** : Vue d'ensemble par classe avec statistiques financières
- **Tableau de bord** : Statistiques globales et vue d'ensemble
- **Base de données SQLite** : Stockage local des données

## 📋 Prérequis

- Java 17 ou supérieur
- Maven 3.6+
- JavaFX SDK 17+

## 🛠️ Installation

1. Cloner le projet
```bash
git clone <repository-url>
cd GESTION
```

2. Installer les dépendances
```bash
mvn clean install
```

3. Lancer l'application
```bash
mvn javafx:run
```

Ou compiler et exécuter :
```bash
mvn clean package
java -cp target/unipay-gestion-1.0.0.jar com.unipay.Main
```

## 📁 Structure du projet

```
GESTION/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── unipay/
│       │           ├── Main.java
│       │           ├── model/          # Modèles de données
│       │           ├── dao/            # Accès aux données
│       │           └── controller/     # Contrôleurs JavaFX
│       └── resources/
│           ├── *.fxml                 # Interfaces utilisateur
│           └── *.css                  # Styles
├── pom.xml
└── README.md
```

## 🗄️ Base de données

La base de données SQLite est créée automatiquement dans `~/.unipay/unipay_gestion.db` au premier lancement.

### Tables principales :
- `users` : Utilisateurs du système
- `students` : Étudiants
- `classes` : Classes
- `payments` : Paiements
- `academic_years` : Années académiques

### Compte par défaut :
- **Username** : admin
- **Password** : admin123
- **Rôle** : ADMINISTRATEUR

## 🎨 Interface

L'application dispose d'une interface moderne et intuitive avec :
- Design professionnel inspiré des applications financières
- Navigation intuitive avec sidebar
- Tableaux interactifs
- Statistiques en temps réel
- Recherche et filtres avancés

## 📝 Notes

- Les mots de passe sont stockés en clair (à améliorer en production avec hashage)
- La base de données est locale (SQLite)
- L'application nécessite JavaFX pour fonctionner

## 🔧 Développement

Pour contribuer au projet :
1. Fork le repository
2. Créer une branche pour votre fonctionnalité
3. Commiter vos changements
4. Pousser vers la branche
5. Ouvrir une Pull Request

## 📄 Licence

Ce projet est sous licence MIT.
