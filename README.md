<div align="center">

# 🎬 Club Vidéo — Gestion d'un club de location

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=java)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-8.0-00758f?style=flat-square&logo=mysql)
![Maven](https://img.shields.io/badge/Maven-3.6+-red?style=flat-square&logo=apachemaven)
![License](https://img.shields.io/badge/Licence-ESGIS%202025--2026-green?style=flat-square)

**Application JavaFX de gestion d'un club de location de cassettes vidéo.**  
Projet académique — Licence 2 DA & IABD — ESGIS, Lomé, Togo

</div>

---

## ✨ Fonctionnalités

- 🔐 **Authentification** — Deux rôles : Administrateur / Gestionnaire (SHA2-256)
- 📊 **Tableau de bord** — Statistiques temps réel, graphique PieChart, alertes retards
- 📼 **Gestion des cassettes** — Catégories, Titres, Cassettes avec notion d'exemplaire
- 👥 **Gestion des abonnés** — CRUD complet + email + téléphone + contact direct
- 📋 **Locations & Retours** — Recherche autocomplete, quota max 3 cassettes/abonné
- 📧 **Contact** — Envoi d'email aux abonnés via le client mail natif
- 🔔 **Notifications** — Panneau glissant d'alertes (retards > 7 jours / > 14 jours)
- 🌙 **Thème sombre / clair** — Bascule dynamique sur toute l'application
- 📄 **Export PDF** — Export des listes via iText 5.5.13.3

---

## 🛠 Stack technique

| Technologie | Usage |
|---|---|
| Java 21 + JavaFX | Interface graphique (FXML) |
| SQLite (embarqué) + JDBC | Base de données — aucune installation requise |
| Apache Maven | Gestionnaire de dépendances |
| MERISE (MCD/MLD/MPD) | Modélisation du SI |
| Pattern MVC + DAO | Architecture applicative |
| iText 5.5.13.3 | Export PDF |
| FontAwesome 4 | Icônes via CSS @font-face |

---

## 🚀 Installation

### Prérequis

- Java 21+
- Maven 3.6+
- *(MySQL non requis — SQLite est embarqué dans l'app)*

### 1. Base de données

> ✅ **Rien à faire.** La base SQLite est créée automatiquement au premier lancement.
> Elle est stockée dans `%APPDATA%\ClubVideoESGIS\club_video.db` (Windows).

### 2. Icônes FontAwesome

Télécharger `fontawesome-webfont.ttf` (FA 4.7) et le placer dans :
```
src/main/resources/com/clubvideo/fonts/fontawesome-webfont.ttf
```

### 4. Lancer l'application

```bash
mvn clean javafx:run
```

---

## 🔑 Identifiants de test

| Rôle | Login | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `admin123` |
| Gestionnaire | `gestionnaire` | `gest2024` |

---

## 📁 Structure du projet

```
club-video/
├── src/main/java/com/clubvideo/
│   ├── MainApp.java
│   ├── database/        ← Connexion MySQL (singleton)
│   ├── model/           ← JavaBeans : Abonne, Cassette, Titre...
│   ├── dao/             ← Accès données : AbonneDAO, LocationDAO...
│   ├── util/            ← ThemeManager, NotificationService, ExportPDF
│   └── controller/      ← Contrôleurs JavaFX (un par page)
├── src/main/resources/
│   ├── fxml/            ← Interfaces (login, accueil, abonnes...)
│   └── css/             ← Thèmes sombre + clair
├── club_video_database.sql
└── pom.xml
```

---

## 👥 Équipe

| Membre | Rôle |
|---|---|
| AFELI Yao Bienvenu | Chef de projet |
| ADANDJI Yaovi | Développeur |
| DIALLO Mariam | Développeuse |
| DOE-BRUCE Folly | Développeur |

**Encadreur :** M. AKANATE — ESGIS, Lomé, Togo  
**Année académique :** 2025 – 2026

---

<div align="center">
  <sub>ESGIS — École Supérieure de Gestion, d'Informatique et des Sciences</sub>
</div>
