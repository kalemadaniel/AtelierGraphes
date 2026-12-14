# 📊 Atelier des Graphes Orientés et Pondérés

<img width="1062" height="753" alt="tp" src="https://github.com/user-attachments/assets/ed28cc33-91a3-4899-a5e9-71e86e0e662d" />

## 📖 Description

Atelier des Graphes est une application de bureau développée en Java Swing
avec l'interface graphique Nimbus, permettant de créer, représenter,
manipuler et analyser des graphes orientés et pondérés à partir
d'une matrice d'adjacence.

Cette application permet également de déterminer le plus court chemin
entre deux sommets grâce à l'algorithme de Bellman-Ford et de sauvegarder
les données dans une base de données MySQL/MariaDB.

Ce projet a été réalisé dans le cadre d'un travail pratique (TP)
de théorie des graphes.

## 🚀 Fonctionnalités

- ✅ Définition dynamique du nombre de sommets
- ✅ Génération automatique de la matrice d'adjacence
- ✅ Saisie contrôlée des valeurs binaires (0 et 1)
- ✅ Coloration des axes de la matrice
- ✅ Détection et coloration des boucles en orange
- ✅ Verrouillage des boucles par une case à cocher
- ✅ Génération automatique du tableau des pondérations
- ✅ Représentation graphique des sommets et des arcs
- ✅ Affichage des poids sur chaque arc
- ✅ Recherche du plus court chemin
- ✅ Affichage détaillé des calculs
- ✅ Détection des cycles négatifs
- ✅ Sauvegarde des données dans MySQL/MariaDB

## 🛠️ Technologies utilisées

| Technologie | Description |
|-------------|-------------|
| Java 8 | Langage de programmation |
| Java Swing | Interface graphique |
| Nimbus UI | Apparence de l'application |
| Java 2D | Représentation graphique |
| NetBeans 8.0.2 | Environnement de développement |
| Apache Ant | Compilation du projet |
| MySQL / MariaDB | Base de données |
| JDBC | Connexion à la base de données |
| XAMPP 3.3.0 | Environnement serveur local |
| phpMyAdmin | Administration de la base de données |

## 🧮 Fonctionnement

### 1. Matrice d'adjacence

L'utilisateur définit le nombre de sommets puis remplit la matrice
d'adjacence selon les règles suivantes :

- `0` indique l'absence d'un arc.
- `1` indique l'existence d'un arc.
- Une valeur `1` sur la diagonale représente une boucle.

Exemple d'une matrice comportant cinq sommets :

|   | A | B | C | D | E |
|---|---|---|---|---|---|
| **A** | 0 | 1 | 0 | 0 | 0 |
| **B** | 0 | 0 | 1 | 1 | 0 |
| **C** | 0 | 0 | 0 | 0 | 0 |
| **D** | 0 | 0 | 0 | 0 | 1 |
| **E** | 0 | 0 | 0 | 0 | 0 |

### 2. Pondération des arcs

Chaque relation créée dans la matrice génère automatiquement
une ligne dans le tableau des pondérations.

| Arc | Poids |
|-----|------:|
| A → B | 3 |
| B → C | 2 |
| B → D | 4 |
| D → E | 5 |

### 3. Représentation graphique

```mermaid
graph LR
    A((A)) -->|3| B((B))
    B -->|2| C((C))
    B -->|4| D((D))
    D -->|5| E((E))

    classDef sommet fill:#0F695F,color:#fff,stroke:#084C45,stroke-width:2px;
    class A,B,C,D,E sommet;
```

### 4. Recherche du plus court chemin

L'application utilise l'algorithme de **Bellman-Ford** pour déterminer
le chemin de coût minimal entre deux sommets.

Pour un départ du sommet A vers le sommet E :

| Étape | Arc | Calcul | Coût cumulé |
|-------|-----|--------|------------:|
| 1 | A → B | 0 + 3 | 3 |
| 2 | B → D | 3 + 4 | 7 |
| 3 | D → E | 7 + 5 | 12 |

**Chemin optimal**

```text
A → B → D → E
```

**Coût total**

```text
3 + 4 + 5 = 12
```

## 🎨 Code des couleurs

| Couleur | Signification |
|---------|---------------|
| 🔵 Bleu | Sommets d'arrivée |
| 🟢 Vert | Sommets de départ |
| 🟠 Orange | Présence d'une boucle |
| ⚪ Gris | Diagonale verrouillée |

### Description des classes

| Classe | Responsabilité |
|--------|----------------|
| Atelier.java | Interface graphique, matrice et sauvegarde |
| Dessin.java | Dessin des sommets, des arcs et des poids |
| Parcours.java | Algorithme de Bellman-Ford et calcul des chemins |

## ⚙️ Installation et configuration

### Prérequis

- JDK 8
- NetBeans IDE 8.0.2
- XAMPP
- MySQL Connector/J (inclus)

### Installation

1. Télécharger ou cloner le dépôt GitHub.
2. Démarrer XAMPP.
3. Activer les services Apache et MySQL.
4. Ouvrir [phpMyAdmin](http://localhost/phpmyadmin).
5. Importer le fichier `schema.sql`.
6. Ouvrir le projet dans NetBeans.
7. Exécuter le projet avec la touche `F6`.

### Configuration de la base de données

| Paramètre | Valeur par défaut |
|-----------|-------------------|
| Serveur | 127.0.0.1 |
| Port | 3306 |
| Base de données | tp_graphe |
| Utilisateur | root |
| Mot de passe | Selon la configuration locale |

## 🎯 Objectifs pédagogiques

- Comprendre les concepts fondamentaux de la théorie des graphes.
- Manipuler les matrices d'adjacence.
- Maîtriser la programmation événementielle en Java.
- Exploiter les fonctionnalités graphiques de Java 2D.
- Implémenter un algorithme de recherche du plus court chemin.
- Comprendre la communication entre Java et une base de données relationnelle.

Développement Java | Programmation orientée objet | Théorie des graphes

---

⭐ Si ce projet vous intéresse, pensez à laisser une étoile sur GitHub.
