# 🎨 ARCHITECTURE VISUELLE - Modules Nouveaux

## Flux Complet de l'Application

```
┌─────────────────────────────────────────────────────────────────┐
│                      UniPayGestion Application                   │
│                                                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                    Dashboard Principal                    │  │
│  │                                                            │  │
│  │  [📊 Dashboard] [🎓 Étudiants] [💰 Paiements] [📚 Classes]│  │
│  └──────────────────────────────────────────────────────────┘  │
│           │                    │                  │              │
│           │                    │                  │              │
│        ╔══╩════╗          ╔════╩═════╗      ╔════╩═════╗        │
│        │        │          │          │      │          │        │
│        ▼        ▼          ▼          ▼      ▼          ▼        │
│    ┌────────┐ ┌─────────────────────────┐ ┌──────────────────┐  │
│    │Student │ │  StudentController      │ │ PaymentController │  │
│    │List    │ │                         │ │                  │  │
│    │        │ │ ┌─────────────────────┐ │ │ ┌──────────────┐ │  │
│    │        │ │ │ TableView Students  │ │ │ │TableView     │ │  │
│    │        │ │ │                     │ │ │ │Payments      │ │  │
│    │        │ │ │ [2x Click] ═════╗   │ │ │ │              │ │  │
│    │        │ │ └─────────────────┼─┘ │ │ │ └──────────────┘ │  │
│    │        │ │                   │   │ │ │                  │  │
│    └────────┘ │                   │   │ │ │ [Nouveau Paiement]│  │
│               └─────────────────────┘ │ │ │                  │  │
│                                       │ │ │  ║                │  │
│                                       │ │ │  ║ onClick        │  │
│                                       ▼ │ │  ║                │  │
│                        ┌────────────────┼─┼──╫────────┐       │  │
│                        │                │ │  ║        │       │  │
└────────────────────────┼────────────────┼─┼──╫────────┼───────┘  │
                         │                │ │  ║        │           │
                         ▼                │ │  ║        ▼           │
        ╔════════════════════════════╗   │ │  ║   ╔═══════════════╗ │
        │ StudentDetailsDialog        │   │ │  ║   │ NewPayment    │ │
        ├════════════════════════════╤┘   │ │  ║   │ Dialog        │ │
        │  📋 Infos Personnelles      │   │ │  ║   ├═══════════════┤ │
        │  - Nom                      │   │ │  ║   │  Étudiant     │ │
        │  - Matricule                │   │ │  ║   │  Montant      │ │
        │  - Tél/Email                │   │ │  ║   │  Méthode      │ │
        │  - Classe                   │   │ │  ║   │  Date         │ │
        │  - Adresse                  │   │ │  ║   │  Notes        │ │
        │                             │   │ │  ║   │               │ │
        │  💰 Situation Financière    │   │ │  ║   │ [Enregistrer] │ │
        │  - Montant Total: 5000€     │   │ │  ║   │ [Annuler]     │ │
        │  - Montant Payé: 1500€      │   │ │  ║   └───────┬───────┘ │
        │  - Solde: 3500€             │   │ │  ║           │         │
        │  - Status: EN_RETARD        │   │ │  ║           │         │
        │  - Progression: [▓▓░░░░░░]30%  │   │ │  ║           ▼         │
        │                             │   │ │  ║   ┌──────────────┐   │
        │  📊 Historique Paiements    │   │ │  ║   │ PaymentDAO   │   │
        │  ┌───────────────────────┐  │   │ │  ║   │ create()     │   │
        │  │N° Reçu │ Date│ Montant│  │   │ │  ║   │ generateReceipt()   │
        │  ├───────────────────────┤  │   │ │  ║   │              │   │
        │  │REC-26011...│ 1500€    │  │   │ │  ║   └────────┬─────┘   │
        │  │REC-26010...│ 500€     │  │   │ │  ║            │         │
        │  │REC-26009...│ 1000€    │  │   │ │  ║            ▼         │
        │  └───────────────────────┘  │   │ │  ║   ┌──────────────┐   │
        │                             │   │ │  ║   │ Database     │   │
        │  [Fermer]                   │   │ │  ║   │ (SQLite)     │   │
        └─────────────────────────────┘   │ │  ║   │              │   │
                                          │ │  ║   │ payments tbl │   │
                                          │ │  ║   │ students tbl │   │
                                          │ │  ║   │              │   │
                                          ▼ │  ║   └──────────────┘   │
                    ┌─────────────────────────────┘                    │
                    │    Refresh Controllers       ║                    │
                    │    - LoadPayments()          ║                    │
                    │    - LoadStatistics()        ║                    │
                    │    - UpdateStudentInfo()     ║                    │
                    │                              ║                    │
                    └──────────────────────────────╨────────────────────┘
```

---

## Détail des Dialogues

### Dialog 1: NewPaymentDialog
```
┌──────────────────────────────────────────────┐
│  Enregistrer un nouveau paiement     [×]      │
├──────────────────────────────────────────────┤
│                                              │
│  Étudiant *                                  │
│  ┌──────────────────────────────────────┐   │
│  │ ▼ Sélectionner un étudiant...        │   │
│  └──────────────────────────────────────┘   │
│                                              │
│  ┌──────────────────────────────────────┐   │
│  │ Nom complet:    Jean Dupont          │   │
│  │ Matricule:      MAT-2024-001         │   │
│  │ Solde restant:  3500.00 €            │   │
│  │ Statut:         EN_RETARD   ●        │   │
│  └──────────────────────────────────────┘   │
│                                              │
│  Détails du paiement                         │
│  Montant (€) *                               │
│  ┌──────────────────────────────────────┐   │
│  │ 1500.00                              │   │
│  └──────────────────────────────────────┘   │
│                                              │
│  Méthode de paiement *                       │
│  ┌──────────────────────────────────────┐   │
│  │ ▼ ESPECES                            │   │
│  └──────────────────────────────────────┘   │
│                                              │
│  Date du paiement *                          │
│  ┌──────────────────────────────────────┐   │
│  │ 2026-01-17                           │   │
│  └──────────────────────────────────────┘   │
│                                              │
│  Notes (optionnel)                           │
│  ┌──────────────────────────────────────┐   │
│  │ Acompte versé                        │   │
│  │                                      │   │
│  └──────────────────────────────────────┘   │
│                                              │
│                    [Annuler] [Enregistrer]   │
└──────────────────────────────────────────────┘
```

### Dialog 2: StudentDetailsDialog
```
┌─────────────────────────────────────────────────────────┐
│  Détails de l'étudiant - Jean Dupont            [×]     │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  📋 Informations personnelles                          │
│  ┌─────────────────────────────────────────────────┐   │
│  │ Nom complet: Jean Dupont    Matricule: MAT-001 │   │
│  │ Téléphone: +212 6XX XXX XXX  Email: jean@ex.com │   │
│  │ Classe: L1 Informatique      Date: 2024-09-15   │   │
│  │ Adresse: 123 Rue de Paris, 75001 Paris         │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
│  💰 Situation financière                              │
│  ┌─────────────────────────────────────────────────┐   │
│  │ Montant total dû: 5000.00 €                    │   │
│  │ Montant payé: 1500.00 €                        │   │
│  │ Solde restant: 3500.00 €                       │   │
│  │                                                 │   │
│  │ Statut: EN_RETARD [◼══════════════] 30%       │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
│  📊 Historique des paiements                           │
│  ┌─────────────────────────────────────────────────┐   │
│  │ N° Reçu           Date       Montant  Statut    │   │
│  ├─────────────────────────────────────────────────┤   │
│  │ REC-20260115-12.. 2026-01-15 1000€   VALIDE    │   │
│  │ REC-20260110-14.. 2026-01-10 500€    VALIDE    │   │
│  │ REC-20260105-09.. 2026-01-05 1500€   VALIDE    │   │
│  │ REC-20260101-16.. 2026-01-01 1000€   EN_ATTENTE│   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
│                                          [Fermer]      │
└─────────────────────────────────────────────────────────┘
```

---

## Schéma des Données

```
┌─────────────────────────────┐
│        Student              │
├─────────────────────────────┤
│ id                   (PK)   │
│ matricule       (UNIQUE)    │
│ first_name                  │
│ last_name                   │
│ phone                       │
│ email                       │
│ date_of_birth               │
│ address                     │
│ class_id              (FK)  │
│ academic_year_id      (FK)  │
│ total_amount          ($)   │
│ paid_amount           ($)   │ ◄─── Mise à jour par updatePaymentAmount()
│ balance               ($)   │ ◄─── Recalculé
│ status   (A_JOUR/EN_RETARD) │ ◄─── Recalculé
│ enrollment_date             │
│ active                      │
└─────────────────────────────┘
          ▲
          │ 1
          │
          │ N
          └─────────────────────────────┐
                                        │
                                   ┌────┴──────────────────┐
                                   │     Payment           │
                                   ├──────────────────────┤
                                   │ id           (PK)    │
                                   │ receipt_number (UQ)  │ ◄─ Généré: REC-YYYYMMDD-HHMMSS
                                   │ student_id   (FK)    │
                                   │ amount       ($)     │
                                   │ payment_method       │
                                   │ payment_date  (<=NOW)│
                                   │ status  (EN_ATTENTE) │
                                   │ validated_by         │
                                   │ validated_at         │
                                   │ notes                │
                                   │ created_at           │
                                   └──────────────────────┘
```

---

## États et Transitions

### Payment States
```
                    ┌─────────────┐
                    │ EN_ATTENTE  │ ◄─── Initial (création)
                    └──────┬──────┘
                           │
                       [Valider]
                           │
                           ▼
                    ┌─────────────┐
                    │   VALIDE    │ ──► Student updated
                    └─────────────┘
                    
                           ou
                           
                    ┌─────────────┐
                    │   ANNULE    │ ◄─── (optionnel)
                    └─────────────┘
```

### Student Status Calculation
```
balance = total_amount - paid_amount

IF balance <= 0
    status = "A_JOUR"        ✓ [GREEN]
ELSE IF balance < total_amount
    status = "EN_RETARD"     ⚠ [ORANGE]
ELSE
    status = "IMPAYE"        ✗ [RED]
```

---

## Classes et Interactions

```
┌──────────────────────────────────────────────────────────┐
│                  PaymentController                       │
├──────────────────────────────────────────────────────────┤
│ - paymentDAO: PaymentDAO                                 │
│ - studentDAO: StudentDAO                                 │
│                                                          │
│ + handleNewPayment()       ◄─── Click "Nouveau paiement" │
│ + showPaymentDialog()                                    │
│ + handleValidateSelected() ◄─── Validation du paiement   │
│ + loadPayments()           ◄─── Refresh                  │
└──────────┬──────────────────────────────────────────────┘
           │
           │ creates
           ▼
┌──────────────────────────────────────────────────────────┐
│            NewPaymentDialogController                    │
├──────────────────────────────────────────────────────────┤
│ - studentDAO: StudentDAO                                 │
│ - paymentDAO: PaymentDAO                                 │
│ - createdPayment: Payment                                │
│                                                          │
│ + initialize()                                           │
│ + setupPaymentMethods()                                  │
│ + loadStudents()            ◄─── ComboBox items          │
│ + updateStudentInfo()       ◄─── Display on select       │
│ + validateForm()            ◄─── Input validation        │
│ + handleSave()              ◄─── Create + Save           │
│ + getCreatedPayment()       ◄─── Return to parent        │
└──────────────────────────────────────────────────────────┘
           
           
┌──────────────────────────────────────────────────────────┐
│                 StudentController                        │
├──────────────────────────────────────────────────────────┤
│ - studentDAO: StudentDAO                                 │
│ - paymentDAO: PaymentDAO                                 │
│ - studentsTable: TableView<Student>                      │
│                                                          │
│ + setupTable()              ◄─── Double-click handler    │
│ + showStudentDetailsDialog()                             │
│ + loadStudents()            ◄─── Refresh                 │
└──────────┬──────────────────────────────────────────────┘
           │
           │ creates
           ▼
┌──────────────────────────────────────────────────────────┐
│          StudentDetailsDialogController                  │
├──────────────────────────────────────────────────────────┤
│ - studentDAO: StudentDAO                                 │
│ - paymentDAO: PaymentDAO                                 │
│ - student: Student                                       │
│                                                          │
│ + setStudent(Student)       ◄─── Pass student to show   │
│ + displayStudentInfo()      ◄─── Show personal info     │
│ + setupPaymentsTable()      ◄─── Configure table        │
│ + loadPaymentHistory()      ◄─── Get payments           │
│ + getCreatedPayment()       ◄─── N/A                    │
└──────────────────────────────────────────────────────────┘
```

---

## Flux de Validation Paiement

```
┌─────────────────┐
│  Formulaire OK  │
└────────┬────────┘
         │
         ▼
┌────────────────────┐
│ validateForm()     │
├────────────────────┤
│ ✓ Student selected │
│ ✓ Amount > 0       │
│ ✓ Amount < 10M     │
│ ✓ Method selected  │
│ ✓ Date valid       │
│                    │
│ ALL OK? ──► return │
│ NO?  ──► showError │
└────────┬───────────┘
         │
         ▼
┌────────────────────────────────┐
│ generateReceiptNumber()        │
│ Format: REC-YYYYMMDD-HHMMSS    │
│ Exemple: REC-20260117-143022   │
└────────┬───────────────────────┘
         │
         ▼
┌────────────────────────────────┐
│ Payment.create()               │
│ - Set ID (auto-increment)      │
│ - Save to DB                   │
│ - DatabaseManager.commit()     │
└────────┬───────────────────────┘
         │
         ▼
┌────────────────────────────────┐
│ Dialog Close                   │
│ → showInfo("Reçu: REC-...")    │
│ → PaymentController.loadXxx()  │
│ → Parent view refreshed        │
└────────────────────────────────┘
```

---

## Tables Affichées

### StudentController - TableView<Student>
```
┌─────────────────────────────────────────────────────────────────┐
│ Matricule │ Nom      │ Tél    │ Montant │ Payé  │ Solde │ Statut│
├─────────────────────────────────────────────────────────────────┤
│ MAT-001   │ Dupont J │ 06xxx │ 5000€   │ 1500€ │ 3500€ │ EN_R..│
│ MAT-002   │ Martin P │ 06yyy │ 3500€   │ 3500€ │ 0€    │ A_JOU │
│ MAT-003   │ Moreau L │ 06zzz │ 5000€   │ 0€    │ 5000€ │ IMPA..│
│                                                  [Double-clic] ▲
└─────────────────────────────────────────────────────────────────┘
```

### PaymentController - TableView<Payment>
```
┌─────────────────────────────────────────────────────────┐
│ N° Reçu        │ Date       │ Montant │ Méthode  │ Stat │
├─────────────────────────────────────────────────────────┤
│ REC-20260117.. │ 2026-01-17 │ 1500€   │ ESPECES  │ EN_A │
│ REC-20260115.. │ 2026-01-15 │ 1000€   │ VIREMENT │ VALI │
│ REC-20260110.. │ 2026-01-10 │ 500€    │ MOBILE_M │ VALI │
│                                       [Valider] ◄
└─────────────────────────────────────────────────────────┘
```

---

**Architecture complète et fonctionnelle!** ✨
