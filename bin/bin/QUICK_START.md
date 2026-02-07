# 🚀 QUICK START - 5 minutes pour tester

## 1️⃣ Vérifier les fichiers (30 sec)

```bash
# Vérifier que tous les fichiers sont présents
ls -la src/main/java/com/unipay/controller/New*
ls -la src/main/java/com/unipay/controller/Student*
ls -la src/main/resources/new_payment.fxml
ls -la src/main/resources/student_details.fxml
```

Vous devez voir:
```
✓ NewPaymentDialogController.java
✓ StudentDetailsDialogController.java
✓ new_payment.fxml
✓ student_details.fxml
```

---

## 2️⃣ Compiler le projet (2 min)

```bash
# Dans le dossier projet
cd "d:\ Consultation\GESTION"

# Compiler
mvn clean compile

# Ou build complet
mvn clean package
```

**Résultat attendu**: `BUILD SUCCESS`

---

## 3️⃣ Lancer l'application (1 min)

```bash
# Option 1: Avec Maven
mvn javafx:run

# Option 2: Direct
java -cp target/unipay-gestion-1.0.0.jar com.unipay.Main
```

L'application démarre → **Page Login**

---

## 4️⃣ Test rapide (1.5 min)

### A. Se connecter
```
Username: admin
Password: password
(ou autre compte utilisateur)
```

### B. Test 1: Enregistrer un paiement
1. **Menu → "💰 Paiements"**
2. **Clic "Nouveau paiement"** → Dialogue s'ouvre
3. **Sélectionner étudiant** → Infos affichées auto
4. **Montant**: `1500`
5. **Méthode**: `ESPECES`
6. **Clic "Enregistrer"**
7. **✓ Paiement créé avec N° reçu**

### C. Test 2: Voir détails étudiant
1. **Menu → "🎓 Étudiants"**
2. **Double-clic sur un étudiant** → Dialogue détails
3. **Vérifier**:
   - Infos personnelles affichées
   - Situation financière visible
   - Tableau historique chargé
   - Barre progression (%)
4. **Clic "Fermer"**

### D. Test 3: Valider paiement
1. **Retour "💰 Paiements"**
2. **Sélectionner paiement EN_ATTENTE** (celui créé)
3. **Clic "Valider sélectionné"**
4. **✓ Status passe à VALIDE**
5. **Montant payé étudiant augmenté**

---

## ✅ Résultats attendus

| Action | Résultat |
|--------|----------|
| Nouveau paiement | Dialog s'ouvre, validation, N° reçu généré |
| Sélection étudiant | Infos (nom, matricule, solde) affichées auto |
| Détails étudiant | Dialog avec 3 sections: perso, financière, historique |
| Double-clic étudiant | Dialog détails s'ouvre |
| Validation paiement | Status EN_ATTENTE → VALIDE, Student mis à jour |

---

## 🐛 Troubleshooting rapide

### "Erreur compilation"
```bash
# Vérifier Maven installé
mvn -version

# Vérifier Java
java -version  # Doit être >= 17

# Nettoyer + recompiler
mvn clean compile -U
```

### "Dialog ne s'ouvre pas"
```
Vérifier:
1. Fichiers FXML existent
2. Pas d'erreur console
3. FXMLLoader chemin correct
```

### "BD vide"
```
La DB se crée automatiquement au premier lancement
Attendre quelques secondes après "Connexion"
```

### "Bouton 'Nouveau paiement' ne fait rien"
```
Vérifier:
1. showPaymentDialog() modifiée dans PaymentController
2. FXMLLoader correct
3. No exceptions en console
```

---

## 📊 Ressources

| Fichier | Quand l'utiliser |
|---------|-----------------|
| **GUIDE_TEST.md** | Tests détaillés |
| **RESUME_EXECUTIF.md** | Vue d'ensemble rapide |
| **RAPPORT_IMPLEMENTATION.md** | Détails complets |
| **ARCHITECTURE_VISUELLE.md** | Comprendre le flux |

---

## ✨ Prochaines étapes (optionnel)

Après le test rapide:

1. **Lire GUIDE_TEST.md** → Tests complets
2. **Valider tous les cas** → Voir checklist
3. **Consulter RAPPORT_IMPLEMENTATION.md** → Détails
4. **Déployer en production** → Mettre à jour serveur

---

## 💡 Tips

✅ Les dialogues sont **modales** (bloquent les autres fenêtres)  
✅ Le double-clic sur la table ouvre **directement** les détails  
✅ Les paiements sont en état **EN_ATTENTE** jusqu'à validation  
✅ L'étudiant se **met à jour automatiquement** après validation  
✅ Tous les montants sont en **euros (€)** avec **2 décimales**  

---

**Estimated time: 5 minutes ⏱️**

Après ce test rapide, vous pouvez:
- ✅ Confirmer que tout fonctionne
- ✅ Identifier les besoins spécifiques
- ✅ Lancer les tests complets
- ✅ Déployer en production

---

*Pour aide: Consulter GUIDE_TEST.md ou RAPPORT_IMPLEMENTATION.md*
