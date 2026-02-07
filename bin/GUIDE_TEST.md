# 🧪 GUIDE DE TEST - Modules Nouveaux

## Prérequis
- Projet Maven compilé avec succès
- Base de données SQLite initialisée
- Au moins 3 étudiants créés avec soldes non-nuls

---

## TEST 1: Enregistrement d'un nouveau paiement

### Étapes
1. **Lancer l'application**
   ```
   mvn javafx:run
   ```

2. **Se connecter** avec un compte (ex: admin/password)

3. **Naviguer vers "Paiements"**
   - Sidebar → "💰 Paiements"

4. **Cliquer "Nouveau paiement"**
   - Bouton "Enregistrer un paiement"
   - Dialogue s'ouvre (700x700)

5. **Sélectionner un étudiant**
   - Dropdown "Sélectionner un étudiant..."
   - Vérifier affichage auto des infos:
     - ✓ Nom complet
     - ✓ Matricule
     - ✓ Solde restant
     - ✓ Statut avec couleur

6. **Remplir le formulaire**
   - Montant: `1500.00`
   - Méthode: Sélectionner "ESPECES"
   - Date: Vérifier que c'est aujourd'hui
   - Notes (optionnel): "Acompte versé"

7. **Cliquer "Enregistrer"**
   - Vérifier message: "Paiement enregistré avec succès!"
   - Vérifier N° reçu affiché (format: REC-YYYYMMDD-HHMMSS)
   - Dialogue se ferme

8. **Vérifier dans le tableau**
   - Nouveau paiement visible dans la liste
   - Statut: "EN_ATTENTE"
   - Montant: 1500.00 €

### Tests de Validation

**Test 1a: Montant invalide**
```
Montant: -100
Résultat attendu: Message d'erreur "Le montant doit être supérieur à 0"
```

**Test 1b: Montant trop grand**
```
Montant: 10000000
Résultat attendu: Message d'erreur "Le montant ne peut pas dépasser 9 999 999 €"
```

**Test 1c: Format montant invalide**
```
Montant: "abc"
Résultat attendu: Message d'erreur "Montant invalide. Format: 0.00"
```

**Test 1d: Pas d'étudiant sélectionné**
```
Laisser vide + Enregistrer
Résultat attendu: Message d'erreur "Veuillez sélectionner un étudiant"
```

**Test 1e: Date future**
```
Date: Demain
Résultat attendu: Message d'erreur "La date ne peut pas être dans le futur"
```

---

## TEST 2: Voir les détails d'un étudiant

### Étapes
1. **Naviguer vers "Étudiants"**
   - Sidebar → "🎓 Étudiants"

2. **Double-cliquer sur un étudiant**
   - Tableau affiche liste étudiants
   - Double-clic sur une ligne (ex: "Dupont Jean")
   - Dialogue s'ouvre (1000x850)

3. **Vérifier Infos Personnelles**
   ```
   ✓ Nom complet: Jean Dupont
   ✓ Matricule: MAT-2024-001
   ✓ Téléphone: +212 6XX XXX XXX
   ✓ Email: jean.dupont@example.com
   ✓ Classe: L1 Informatique
   ✓ Date d'inscription: 2024-09-15
   ✓ Adresse: 123 Rue de Paris, 75001 Paris
   ```

4. **Vérifier Situation Financière**
   ```
   ✓ Montant total dû: 5000.00 €
   ✓ Montant payé: 1500.00 €
   ✓ Solde restant: 3500.00 €
   ✓ Statut: EN_RETARD (rouge)
   ✓ Progression: 30.0%
   ✓ Barre de progression: 30% remplie
   ```

5. **Vérifier Historique des Paiements**
   - Tableau affiche colones: N° Reçu | Date | Montant | Méthode | Statut | Notes
   - Exemple de ligne:
     ```
     REC-20260115-120530 | 2026-01-15 | 1000.00 € | ESPECES | EN_ATTENTE | Acompte
     REC-20260110-143022 | 2026-01-10 | 500.00 €  | VIREMENT | VALIDE | -
     ```

6. **Fermer la fenêtre**
   - Clic "Fermer"
   - Retour à StudentController

### Tests Spéciaux

**Test 2a: Étudiant sans paiement**
```
Double-clic sur étudiant avec balance = totalAmount
Résultat attendu: "Aucun paiement enregistré pour cet étudiant."
```

**Test 2b: Étudiant à jour**
```
Sélectionner étudiant avec balance = 0
Résultat attendu:
  - Statut: "A_JOUR" (vert)
  - Progression: 100%
  - Barre: 100% remplie
```

**Test 2c: Étudiant impayé**
```
Sélectionner étudiant avec paidAmount = 0
Résultat attendu:
  - Statut: "IMPAYE" (rouge)
  - Progression: 0%
  - Barre: vide
```

---

## TEST 3: Validation de paiement

### Étapes
1. **Dans PaymentController**
   - Sélectionner un paiement avec statut "EN_ATTENTE"
   - Cliquer "Valider sélectionné"

2. **Vérifier mise à jour**
   - Message: "Paiement validé avec succès"
   - Paiement dans tableau passe à "VALIDE"
   - L'étudiant correspondant a été mis à jour:
     - `paidAmount` augmenté
     - `balance` diminué
     - `status` recalculé (A_JOUR/EN_RETARD/IMPAYE)

3. **Vérifier dans StudentController**
   - Double-clic sur l'étudiant
   - Nouveau paiement visible dans l'historique avec statut "VALIDE"
   - Montants et solde mis à jour

---

## TEST 4: Intégration complète

### Scénario complet
```
1. StudentController → Voir Jean (solde 3500€)
2. PaymentController → Nouveau paiement
3. Sélectionner Jean → 2000€ ESPECES
4. Enregistrer → REC-20260117-143022
5. PaymentController → Valider le paiement
   → Jean.balance = 1500€, status = EN_RETARD
6. StudentController → Double-clic Jean
   → Historique montre nouveau paiement
   → Progression = 71%
7. ✓ Test réussi
```

---

## CHECKLIST FINALE

### Fonctionnalités
- [ ] Création paiement sans erreur
- [ ] N° reçu auto-généré correct
- [ ] Formulaire valide correctement
- [ ] Messages d'erreur affichés
- [ ] Détails étudiant affichent infos complètes
- [ ] Double-clic ouvre dialog
- [ ] Historique chargé correctement
- [ ] Progression % correcte
- [ ] Couleurs statut correctes
- [ ] Validation paiement met à jour étudiant

### Données
- [ ] BD mise à jour après création
- [ ] Numéro reçu unique
- [ ] Dates correctes
- [ ] Montants en € (2 décimales)
- [ ] Statuts cohérents

### UI/UX
- [ ] Dialogues dimensionnés correctement
- [ ] Autocomplete étudiant fonctionne
- [ ] Affichage infos immédiat
- [ ] Boutons fonctionnent
- [ ] Messages clairs et visibles
- [ ] Aucune erreur en console

---

## 🐛 DÉBOGAGE

### Si erreur "Resource not found"
```
Vérifier que les fichiers existent:
- src/main/resources/new_payment.fxml
- src/main/resources/student_details.fxml
- S'assurer que mvn clean install a exécuté copy-resources
```

### Si tableau vide
```
Vérifier:
1. BD initialisée (DatabaseManager.getInstance())
2. Au moins 3 étudiants en BD
3. Étudiants ont solde > 0
```

### Si dialog ne s'ouvre pas
```
Vérifier logs console:
- Exception IOException = chemin FXML invalide
- Exception NPE = controller non injecté
- Exception SQL = problème BD
```

### Si infos non affichées
```
Vérifier:
1. @FXML sur les champs dans controller
2. fx:id cohérent entre FXML et controller
3. Appel de setStudent() ou initialize()
```

---

## 📊 RÉSULTATS ATTENDUS

### Après Test 1 (Paiement)
```
PaymentController:
- Tableau a 1 ligne supplémentaire
- Statut: EN_ATTENTE
- Montant: 1500.00
- N° Reçu: REC-YYYYMMDD-HHMMSS
```

### Après Test 2 (Détails)
```
StudentDetailsDialog:
- Infos affichées sans erreur
- Historique chargé (ou message "Aucun paiement")
- Progression barre correcte
- Couleur statut appropriée
```

### Après Test 3 (Validation)
```
PaymentController:
- Paiement passe à VALIDE
Student (après refresh):
- balance = ancien - montant validé
- status = recalculé
- historique mis à jour
```

---

**Tous les tests doivent passer sans erreur!** ✅
