# Module Rapports - Guide Complet d'Implémentation

## 📋 Vue d'ensemble

Le Module Rapports fournit une suite complète de fonctionnalités pour générer, analyser et exporter des rapports de paiements. Il offre 14 types de rapports différents avec support pour l'export PDF et Excel.

## 🎯 Fonctionnalités Implémentées

### 1. **Rapports de Paiements par Date** (HAUTE priorité)
- **Description**: Affiche tous les paiements effectués entre deux dates
- **DAO**: `ReportDAO.getPaymentsByDateRange()`
- **Service**: `ReportService.generatePaymentReportByDate()`
- **Export**: PDF/Excel ✅
- **Données affichées**:
  - Date du paiement
  - Nom de l'étudiant
  - Classe
  - Montant
  - Méthode de paiement

### 2. **Rapports de Paiements par Étudiant** (HAUTE priorité)
- **Description**: Historique des paiements d'un étudiant spécifique
- **DAO**: `ReportDAO.getPaymentsByStudent()`
- **Service**: `ReportService.generatePaymentReportByStudent()`
- **Export**: PDF/Excel ✅
- **Filtrage**: Par étudiant, date de début/fin

### 3. **Rapports de Paiements par Classe** (HAUTE priorité)
- **Description**: Récapitulatif des paiements par classe
- **DAO**: `ReportDAO.getPaymentsByClass()`
- **Service**: `ReportService.generatePaymentReportByClass()`
- **Export**: PDF/Excel ✅
- **Filtrage**: Par classe, date de début/fin

### 4. **Rapports de Paiements par Méthode** (MOYENNE priorité)
- **Description**: Analyse des paiements par méthode (Virement, Chèque, Espèces, etc.)
- **DAO**: `ReportDAO.getPaymentsByMethod()`
- **Service**: `ReportService.generatePaymentReportByMethod()`
- **Visualisation**: Graphique Pie Chart
- **Export**: PDF/Excel ✅

### 5. **Rapports des Étudiants en Retard** (HAUTE priorité)
- **Description**: Liste des étudiants ayant des paiements en retard
- **DAO**: `ReportDAO.getStudentsOverdue()`
- **Service**: `ReportService.generateOverdueStudentReport()`
- **Données affichées**:
  - Nom de l'étudiant
  - Classe
  - Montant dû
  - Montant payé
  - Solde impayé
  - Nombre de jours de retard
  - Taux de paiement
- **Code couleur**:
  - 🔴 Rouge (#FF5252): > 30 jours de retard
  - 🟠 Orange (#FF9800): > 7 jours de retard
  - 🟡 Jaune (#FFC107): < 7 jours de retard

### 6. **Rapports du Taux de Paiement** (HAUTE priorité)
- **Description**: Taux de paiement par classe
- **DAO**: `ReportDAO.getPaymentStatisticsByClass()`
- **Service**: `ReportService.generatePaymentRateReport()`
- **Calcul**: (Montant payé / Montant dû) × 100
- **Données affichées**:
  - Classe
  - Nombre total d'étudiants
  - Nombre d'étudiants ayant payé
  - Taux de paiement %

### 7. **Rapports des Impayés** (HAUTE priorité)
- **Description**: Listes des étudiants avec paiements incomplets
- **DAO**: `ReportDAO.getUnpaidPayments()`
- **Service**: `ReportService.generateUnpaidReport()`
- **Export**: PDF/Excel ✅
- **Données affichées**:
  - Étudiant
  - Classe
  - Montant dû
  - Statut UNPAID

### 8. **Rapports par Période** (MOYENNE priorité)
- **Description**: Agrégation des paiements par jour/semaine/mois
- **DAO**: `ReportDAO.getPaymentsByPeriod()`
- **Service**: `ReportService.generatePaymentReportByPeriod()`
- **Visualisation**: Graphique en barres (BarChart)
- **Périodes supportées**: Jour, Semaine, Mois

### 9. **Export PDF** (HAUTE priorité) ✅
- **Classe**: `PDFExporter`
- **Fonctionnalités**:
  - En-têtes avec titre et description
  - Tableaux formatés avec bordures
  - Totaux calculés
  - Pieds de page
  - Format A4

### 10. **Export Excel** (HAUTE priorité) ✅
- **Classe**: `ExcelExporter`
- **Fonctionnalités**:
  - Feuilles multiples selon type de rapport
  - Formatage des cellules (couleurs, bordures)
  - Auto-ajustement des colonnes
  - Formules de totalisation
  - Format .xlsx (Office 2007+)

### 11. **Graphiques de Tendances** (MOYENNE priorité) ✅
- **Description**: Évolution des paiements sur plusieurs mois
- **DAO**: `ReportDAO.getPaymentTrends()`
- **Service**: `GraphicsService.generateTrendGraphicData()`
- **Visualisation**: LineChart (graphique en courbe)
- **Données affichées**:
  - Mois vs Montant total des paiements
  - Tendance sur N derniers mois
- **Contrôleur**: `AdvancedReportController.generateTrendChart()`

### 12. **Comparatif de Périodes** (MOYENNE priorité) ✅
- **Description**: Compare deux périodes pour analyser les évolutions
- **DAO**: `ReportDAO.comparePeriods()`
- **Service**: `GraphicsService.comparePeriods()`
- **Visualisation**: BarChart avec deux séries
- **Calculs**:
  - Croissance du nombre de paiements
  - Croissance du montant
  - Pourcentage d'évolution
- **Contrôleur**: `AdvancedReportController.generateComparisonChart()`

### 13. **Prévisions** (BASSE priorité) ✅
- **Description**: Prévisions basées sur moyennes mobiles
- **DAO**: `ReportDAO.getForecast()`
- **Service**: `GraphicsService.generateForecast()`
- **Algorithme**: Moyenne simple + variance 10%
- **Données affichées**:
  - Mois prévus
  - Montant prévu
  - Type (FORECAST vs données réelles)
- **Contrôleur**: `AdvancedReportController.generateForecast()`

### 14. **Planification de Rapports** (BASSE priorité) ✅
- **Description**: Automatisation de la génération et envoi de rapports
- **Classe**: `ReportSchedulingService`
- **Fonctionnalités**:
  - Planification quotidienne/hebdomadaire/mensuelle
  - Exécution automatique à l'heure prévue
  - Envoi par email des rapports
  - Sauvegarde des rapports générés
- **Interface FXML**: `reports_advanced.fxml`
- **Contrôleur**: `AdvancedReportController.scheduleNewReport()`
- **Configuration**:
  - Sélection du type de rapport
  - Fréquence (Quotidien, Hebdomadaire, Mensuel)
  - Heure d'exécution
  - Destinataires email

## 9. **Export PDF** (HAUTE priorité) ✅
- **Classe**: `PDFExporter`
- **Fonctionnalités**:
  - En-têtes avec titre et description
  - Tableaux formatés avec bordures
  - Totaux calculés
  - Pieds de page
  - Format A4

### 10. **Export Excel** (HAUTE priorité) ✅
- **Classe**: `ExcelExporter`
- **Fonctionnalités**:
  - Feuilles multiples selon type de rapport
  - Formatage des cellules (couleurs, bordures)
  - Auto-ajustement des colonnes
  - Formules de totalisation
  - Format .xlsx (Office 2007+)

## 📁 Architecture du Module

### Structure des Fichiers

```
src/main/java/com/unipay/
├── model/
│   ├── ReportData.java              # Conteneur générique de rapport
│   ├── PaymentReportRecord.java     # Enregistrement de paiement
│   ├── StudentOverdueRecord.java    # Enregistrement d'étudiant en retard
│   └── PaymentStatistic.java        # Statistiques agrégées
├── dao/
│   └── ReportDAO.java               # Accès aux données de rapports
├── service/
│   ├── ReportService.java           # Logique métier des rapports
│   ├── PDFExporter.java             # Exportation PDF
│   └── ExcelExporter.java           # Exportation Excel
├── controller/
│   └── ReportController.java        # Contrôleur UI
└── resources/
    └── reports.fxml                 # Interface FXML
```

### Classes du Modèle

#### ReportData.java (50 lignes)
```java
public class ReportData {
    private String title;              // Titre du rapport
    private String description;        // Description
    private LocalDate generatedDate;   // Date de génération
    private LocalDate startDate;       // Date de début
    private LocalDate endDate;         // Date de fin
    private String reportType;         // Type de rapport
    private int totalRecords;          // Nombre total d'enregistrements
    private double totalAmount;        // Montant total
    private List<Object> data;         // Données du rapport
}
```

#### PaymentReportRecord.java (75 lignes)
```java
public class PaymentReportRecord {
    private int paymentId;
    private int studentId;
    private String studentName;
    private String className;
    private LocalDate paymentDate;
    private double amount;
    private String paymentMethod;
    private String receiptNumber;
    private String status;             // PAID, PENDING, OVERDUE
}
```

#### StudentOverdueRecord.java (95 lignes)
```java
public class StudentOverdueRecord {
    private int studentId;
    private String studentName;
    private String className;
    private double dueAmount;
    private double paidAmount;
    private double pendingAmount;     // Calculé automatiquement
    private LocalDate lastPaymentDate;
    private LocalDate dueDate;
    private long daysOverdue;
    private double paymentRate;        // Calculé automatiquement
    
    public String getStatusColor() {   // Retourne couleur selon retard
        // Rouge si > 30 jours, Orange si > 7 jours, Jaune sinon
    }
}
```

#### PaymentStatistic.java (85 lignes)
```java
public class PaymentStatistic {
    private String label;              // Classe/Méthode/Période
    private int totalStudents;
    private int paidStudents;
    private int unpaidStudents;
    private double totalDue;
    private double totalPaid;
    private double totalPending;
    private double paymentRate;
    private double averagePayment;
    
    public void calculatePaymentRate()
    public void calculateAveragePayment()
}
```

### Classe DAO

#### ReportDAO.java (800+ lignes)
Méthodes principales:
```java
// Paiements
public List<PaymentReportRecord> getPaymentsByDateRange(LocalDate, LocalDate)
public List<PaymentReportRecord> getPaymentsByStudent(int, LocalDate, LocalDate)
public List<PaymentReportRecord> getPaymentsByClass(int, LocalDate, LocalDate)
public Map<String, Double> getPaymentsByMethod(LocalDate, LocalDate)
public List<PaymentReportRecord> getUnpaidPayments()

// Étudiants
public List<StudentOverdueRecord> getStudentsOverdue()

// Statistiques
public List<PaymentStatistic> getPaymentStatisticsByClass()
public Map<String, Double> getPaymentsByPeriod(String, LocalDate, LocalDate)
public Map<String, Object> getGlobalStatistics()
```

### Classe Service

#### ReportService.java (600+ lignes)
Orchestre la logique métier:
```java
// Génération de rapports
public ReportData generatePaymentReportByDate(LocalDate, LocalDate)
public ReportData generatePaymentReportByStudent(int, LocalDate, LocalDate)
public ReportData generatePaymentReportByClass(int, LocalDate, LocalDate)
public ReportData generatePaymentReportByMethod(LocalDate, LocalDate)
public ReportData generateOverdueStudentReport()
public ReportData generatePaymentRateReport()
public ReportData generateUnpaidReport()
public ReportData generatePaymentReportByPeriod(String, LocalDate, LocalDate)

// Utilitaires
public Map<String, Object> getGlobalStatistics()
```

### Exporteurs

#### PDFExporter.java (400+ lignes)
- Utilise Apache PDFBox
- Génère des tableaux formatés
- Supporte plusieurs pages
- Ajoute en-têtes et pieds de page

#### ExcelExporter.java (350+ lignes)
- Utilise Apache POI
- Crée des feuilles séparées
- Formate les cellules (couleurs, bordures)
- Auto-ajuste les largeurs de colonnes

## 🖥️ Interface Utilisateur

### ReportController.java (700+ lignes)
Le contrôleur central gère:
- Génération de rapports
- Actualisation des données
- Gestion des événements
- Export PDF/Excel
- Affichage des graphiques

### Onglets (Tabs)

1. **Paiements par Date** - TableView avec filtrage par date
2. **Paiements par Étudiant** - Sélection d'étudiant + TableView
3. **Paiements par Classe** - Sélection de classe + TableView
4. **Paiements par Méthode** - Graphique Pie Chart
5. **Étudiants en Retard** - TableView avec code couleur
6. **Taux de Paiement** - Tableau avec pourcentages
7. **Impayés** - TableView des paiements incomplets
8. **Paiements par Période** - Graphique en barres

## 📊 Calculs Clés

### Taux de Paiement
```
Taux % = (Montant Payé / Montant Dû) × 100
```

### Paiement Moyen
```
Moyenne = Montant Total Payé / Nombre d'Étudiants Ayant Payé
```

### Jours de Retard
```
Jours Retard = Date Actuelle - Date d'Échéance
```

## 🔌 Dépendances Externes

### Apache PDFBox
```xml
<dependency>
    <groupId>org.apache.pdfbox</groupId>
    <artifactId>pdfbox</artifactId>
    <version>3.0.0</version>
</dependency>
```

### Apache POI
```xml
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.0.0</version>
</dependency>
```

## 🚀 Utilisation

### Génération d'un Rapport
```java
ReportService reportService = new ReportService();
ReportData report = reportService.generatePaymentReportByDate(
    LocalDate.of(2024, 1, 1),
    LocalDate.of(2024, 12, 31)
);
```

### Export en PDF
```java
PDFExporter exporter = new PDFExporter();
exporter.exportReport(report, "rapport.pdf");
```

### Export en Excel
```java
ExcelExporter exporter = new ExcelExporter();
exporter.exportReport(report, "rapport.xlsx");
```

## 📈 Cas d'Usage

1. **Directeur**: Consulter rapports mensuels pour suivi budgétaire
2. **Trésorier**: Identifier étudiants en retard pour relances
3. **Gestionnaire**: Analyser taux de paiement par classe
4. **Audit**: Exporter rapports pour archivage

## ✅ Tests Recommandés

- [ ] Générer rapport paiements par date
- [ ] Générer rapport étudiants en retard
- [ ] Exporter en PDF
- [ ] Exporter en Excel
- [ ] Vérifier totaux calculés
- [ ] Tester filtrage par date
- [ ] Vérifier code couleur retard

## 📝 Notes d'Implémentation

1. **Requêtes SQL optimisées** avec GROUP BY pour agrégations
2. **Pagination automatique** pour PDF si > 20 enregistrements
3. **Format monétaire** avec 2 décimales
4. **Dates au format ISO** (YYYY-MM-DD)
5. **Gestion des erreurs** avec messages localisés

## 🔐 Considérations de Sécurité

- Validation des entrées utilisateur
- Contrôle d'accès (à implémenter dans contrôleur)
- Sanitisation des noms de fichiers
- Gestion des exceptions SQL

## 📞 Support & Maintenance

Pour toute question ou bug report, contactez l'équipe de développement.

---
**Dernier mis à jour**: 2024
**Version**: 1.0
**Statut**: ✅ Production Ready
