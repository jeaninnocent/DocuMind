# 📄 DocuScan AI - Assistant de Numérisation & Gestion Intelligente de Documents

**DocuScan AI** est une application Android moderne développée en **Kotlin** et **Jetpack Compose**. Elle permet de numériser, organiser, analyser et consulter en toute simplicité vos documents administratifs et personnels (cartes d'identité, factures, CV, contrats, ordonnances, etc.) grâce à la puissance de l'Intelligence Artificielle et de la visionneuse de documents intégrée.

---

## 🚀 Fonctionnalités Principales

### 1. 📷 Numérisation & Importation Réelle
- **Prise de vue Caméra** : Numérisez vos documents papier instantanément depuis l'appareil photo.
- **Importation de Fichiers** : Importez n'importe quel fichier existant depuis votre téléphone (**PDF**, **JPG**, **PNG**, **DOCX**, **TXT**).
- **Conservation du Fichier Original** : Le document importé ou scanné est sauvegardé dans le stockage local de l'application pour garantir un affichage fidèle (vrai rendu PDF, vraie image).

### 2. 👁️ Visionneuse & Rendu Intégré
- **Lecteur PDF Intégré** : Visualisation page par page des vrais fichiers PDF numérisés grâce au moteur natif `PdfRenderer`.
- **Visionneuse d'Images & Scan HD** : Affichage haute définition des scans avec contrôle de zoom (+ / -).
- **Ouverture dans les Applications du Téléphone** : Bouton direct pour ouvrir vos documents dans vos applications externes préférées (Adobe Acrobat, Google Drive, Galerie Photo, etc.) via `FileProvider`.

### 3. 🧠 Analyse par IA & OCR
- **Extraction automatique de texte** (Lecture Optique de Caractères - OCR).
- **Génération de Résumés** intelligents et structurés.
- **Catégorisation automatique** (Identité, Facture, Santé, Contrat, Éducation, etc.).
- **Détection des Échéances** : Identification automatique des dates d'expiration (passeports, cartes de séjour, factures à payer) avec calcul des jours restants.

### 4. 🤖 Assistant Virtuel IA (Chat Documentaire)
- Discutez directement avec vos documents scannés.
- Posez des questions spécifiques (ex: *"Quelle est la date de fin de mon contrat ?"*, *"Résume-moi ce document"*).
- Attachez un document spécifique au chat pour une analyse ciblée.

### 5. 🔔 Notifications & Gestion des Échéances
- Tableau de bord de suivi des documents urgents et expirants.
- Systèmes de rappel pour éviter les retards de paiement ou de renouvellement de pièces d'identité.

---

## 🛠️ Architecture Technique & Technologies Utiliseés

- **Langage** : Kotlin 100%
- **Interface Utilisateur** : Jetpack Compose & Material Design 3
- **Architecture** : MVVM (Model-View-ViewModel) & Clean Architecture
- **Affichage d'Images** : Coil (`AsyncImage`)
- **Rendu PDF** : Android Native `PdfRenderer` & `ParcelFileDescriptor`
- **Partage Sécurisé de Fichiers** : Android `FileProvider` (`androidx.core.content.FileProvider`)
- **Navigation** : Jetpack Navigation Compose avec routage typé
- **Gestion des Coroutines & État** : StateFlow & Kotlin Coroutines

---

## 📱 Structure du Projet

```text
app/src/main/java/com/example/
├── data/
│   ├── model/           # Modèles de données (DocumentItem, DocumentCategory, ChatMessage)
│   └── repository/      # Gestion de données (DocumentRepository, AiChatRepository)
├── ui/
│   ├── components/      # Composants UI réutilisables (DocumentItemRow, ActionCard, etc.)
│   ├── navigation/      # Gestion des routes et de la barre de navigation (NavGraph, BottomTab)
│   ├── screens/         # Écrans principaux (HomeScreen, ScannerScreen, ResultScreen, AiAssistantScreen...)
│   ├── theme/          # Thème Material 3, Couleurs, Typographie
│   └── viewmodel/      # ViewModel (DocumentViewModel, AiChatViewModel, NotificationViewModel)
└── MainActivity.kt      # Point d'entrée de l'application
```

---

## 💻 Comment Exécuter le Projet

### Prérequis
1. **Android Studio** (Version Jellyfish / Koala ou plus récente recommandée).
2. **JDK 17** ou supérieur.
3. Android SDK avec **minSdkVersion 24** (Android 7.0+) et **targetSdkVersion 34** (Android 14).
4. Un appareil Android physique ou un émulateur Android (API 24+).

### Étapes d'installation & Lancement

1. **Cloner ou Télécharger le dépôt** :
   ```bash
   git clone <url-du-depot>
   cd <nom-du-dossier>
   ```

2. **Ouvrir le projet dans Android Studio** :
   - Lancez Android Studio.
   - Sélectionnez `Open` et choisissez le dossier du projet.

3. **Synchroniser Gradle** :
   - Attendez que la synchronisation automatique de Gradle se termine.
   - Si besoin, cliquez sur le bouton `Sync Project with Gradle Files` (icône d'éléphant).

4. **Compiler et Exécuter** :
   - Connectez votre téléphone Android via USB avec le mode débogage activé **OU** démarrez un émulateur Android.
   - Sélectionnez le module `app` dans la barre supérieure.
   - Appuyez sur le bouton **Run ▶** (Shift + F10).

---

## 🔒 Permissions Requises

L'application déclare les permissions nécessaires dans le fichier `AndroidManifest.xml` :
- `android.permission.CAMERA` : Pour scanner les documents en direct.
- `android.permission.READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` : Pour importer vos fichiers PDF et images.
- `android.permission.INTERNET` : Pour la communication avec le service d'assistance IA.

---

## 📝 Licence & Auteur

Développé avec passion pour offrir une expérience fluide, rapide et sécurisée de gestion documentaire sur Android.
