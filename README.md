# 📱 SmartBudget

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?logo=android" alt="Platform">
  <img src="https://img.shields.io/badge/Language-Kotlin-blue?logo=kotlin" alt="Language">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-orange" alt="UI Framework">
  <img src="https://img.shields.io/badge/MinSDK-24-brightgreen" alt="Min SDK">
  <img src="https://img.shields.io/badge/TargetSDK-34-blue" alt="Target SDK">
</p>

SmartBudget est une application Android de gestion des dépenses personnelles, développée avec **Jetpack Compose** et **Material 3**.

---

## ✨ Fonctionnalités

### 💰 Gestion des Dépenses
- Ajouter, modifier et supprimer des dépenses
- Catégorisation (Alimentation, Transport, Logement, Loisirs, Études, Santé, Autre)
- Méthodes de paiement (Espèces, Carte, Virement)
- Notes et descriptions

### 📊 Statistiques
- Total mensuel avec comparaison vs mois précédent
- Répartition par catégorie avec barres de progression
- Navigation par mois

### ⚙️ Paramètres
- Gestion des catégories (activées/désactivées)
- Ajout de nouvelles catégories
- Conversion de devise (MAD/EUR/USD)
- Export des données en CSV
- Import de données depuis CSV

---

## 🛠️ Installation

### Prérequis
- Android Studio (version 2022+)
- JDK 17
- Gradle 8.2+

### Étapes

1. **Cloner le projet**
   ```bash
   git clone <repository-url>
   cd SmartBudget
   ```

2. **Ouvrir dans Android Studio**
   - File → Open → Sélectionner le dossier SmartBudget
   - Attendre la synchronisation Gradle

3. **Compiler et exécuter**
   - Run → Run 'app'
   - Ou shortcut `Shift + F10`

---

## 📂 Structure du Projet

```
app/src/main/java/com/example/smartbudget/
├── MainActivity.kt              # Navigation principale
├── data/
│   ├── model/                   # Modèles de données
│   │   ├── Category.kt
│   │   ├── Expense.kt
│   │   └── PaymentMethod.kt
│   └── repository/              # Gestion des données
│       ├── ExpenseRepository.kt
│       └── SmartBudgetDbHelper.kt
└── ui/
    ├── screens/                 # Écrans Compose
    │   ├── expenses/
    │   ├── stats/
    │   └── settings/
    └── theme/                   # Thème visuel
        ├── SmartBudgetColors.kt
        └── SmartBudgetTheme.kt
```

---

## 🎨 Thème et Couleurs

| Usage | Couleur |
|-------|---------|
| Primaire | #4CAF50 (Vert) |
| Secondaire | #FF9800 (Orange) |
| Fond | #F5F5F5 (Gris clair) |
| Surface | #FFFFFF (Blanc) |

### Couleurs des catégories
- 🛒 Alimentation : Vert
- 🚇 Transport : Bleu
- 🏠 Logement : Violet
- 🎬 Loisirs : Orange
- 📚 Études : Cyan
- 🏥 Santé : Rouge
- 💼 Autre : Gris

---

## 💾 Base de Données

L'application utilise **SQLite** pour le stockage local :
- Table `categories` : Catégories de dépenses
- Table `expenses` : Dépenses enregistrées

---

## 🔄 Conversion de Devise

| De | Vers | Taux |
|----|------|------|
| MAD | EUR | 0.092 |
| MAD | USD | 0.10 |

---

## 📤 Export/Import CSV

### Export
- Bouton "Exporter" dans Paramètres
- Sauvegarde dans `/Download/smartbudget_export_*.csv`

### Import
- Bouton "Importer" dans Paramètres
- Sélectionne un fichier CSV depuis le téléphone
- Importe les dépenses dans la base de données

---

## 📋 Exemple de CSV

```csv
id,amount,currency,date_ms,category_id,note,payment_method
1,450.0,MAD,1767225600000,1,Courses de la semaine,CARD
2,120.0,MAD,1767312000000,2,Abonnement tram,TRANSFER
```

---

## 🤝 Contribution

Les contributions sont les bienvenues ! N'hésitez pas à ouvrir une issue ou un pull request.

---

## 📄 Licence

Ce projet est privé et développé pour un usage personnel.

---

*Développé avec ❤️ et Jetpack Compose*