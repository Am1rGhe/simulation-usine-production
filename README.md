# Simulation d'Usine de Production

Ce projet est une simulation d'usine de production en Java qui modélise un système de fabrication avec des tapis roulants, des machines de traitement et des stations de production.

## Description

Le système simule une usine de production où :
- Des **produits** (minerais, poudres, lingots, etc.) sont extraits et transformés
- Des **tapis roulants** transportent les produits entre les différentes stations
- Des **machines** traitent les produits selon des recettes spécifiques
- Des **stations** (mines, moulins, fournaises, etc.) effectuent différentes opérations

## Structure du Projet

### Classes Principales

#### `Usine`
Classe principale qui représente l'usine. Elle contient :
- Une grille de stations (`Station[][]`)
- Un système logistique (`Logistique`) pour gérer les tapis roulants
- Des méthodes pour configurer les tapis roulants et placer les stations

#### `Logistique`
Gère le système de transport des produits :
- Configuration des tapis roulants (horizontaux et verticaux)
- Placement et mouvement des produits sur les tapis
- Gestion des connexions entre tapis roulants

#### `Station` (classe abstraite)
Classe de base pour toutes les stations de l'usine. Les stations peuvent :
- Être placées à des positions spécifiques
- Exécuter des opérations à chaque cycle (`tic()`)

#### `Machine` (classe abstraite)
Classe abstraite pour les machines de traitement qui :
- Gèrent des recettes de production
- Traitent des ingrédients pour produire des produits finis
- Ont des temps de traitement spécifiques

### Types de Stations

#### `Mine`
Extrait des minerais (Acanthite, Cassiterite, Chalcocite, Charbon) avec des temps d'extraction variables.

#### `Moulin`
Transforme les minerais en poudres (Poudre Acanthite, Poudre Cassiterite, Poudre Chalcocite).

#### `Fournaise`
Fusionne des matériaux pour créer des produits comme le Litharge ou le Lingot Bronze.

#### `FournaiseDeGrillage`
Effectue le grillage de matériaux pour produire des oxydes (Oxyde Argent, Oxyde Cuivre, Oxyde Étain).

#### `FournaiseDeCoupellation`
Transforme les oxydes en lingots (Lingot Argent, Lingot Cuivre, Lingot Étain).

#### `Touraille`
Transforme le charbon en coke.

#### `Vendeur`
Vend les produits finis et enregistre les ventes.

### Autres Classes

- **`Produit`** : Représente un produit avec sa position (x, y) et son identité
- **`IdentiteProduit`** : Enumération des différents types de produits
- **`TapisRoulant`** : Enumération des différents types de tapis roulants (directions)
- **`Direction2D`** : Gère les directions dans l'espace 2D
- **`PlacementIncorrectException`** : Exception levée lors d'un placement incorrect

## Fonctionnalités

### Configuration des Tapis Roulants
- Placement de tapis roulants horizontaux : `setTapisHorizontal(y, x1, x2)`
- Placement de tapis roulants verticaux : `setTapisVertical(x, y1, y2)`
- Connexion automatique des tapis roulants adjacents

### Placement des Stations
- Placement de stations à des positions spécifiques
- Vérification de la validité du placement
- Marquage automatique des cases occupées

### Simulation
- Méthode `tic()` pour avancer d'un cycle de simulation
- Les produits se déplacent automatiquement sur les tapis roulants
- Les machines traitent les produits selon leurs recettes

## Tests

Le projet inclut des tests unitaires avec JUnit :
- **`LogistiqueTest`** : Tests du système logistique
- **`UsineTest`** : Tests des différentes stations et machines

## Utilisation

### Exemple de base

```java
// Créer une usine de taille 5x5
Usine usine = new Usine(5, 5);

// Configurer des tapis roulants
usine.setTapisHorizontal(2, 0, 4);  // Tapis horizontal à y=2
usine.setTapisVertical(4, 0, 4);     // Tapis vertical à x=4

// Placer une mine
Mine mine = new Mine(IdentiteProduit.ACANTHITE, 0, 2);
usine.setStation(0, 2, mine);

// Simuler un cycle
usine.tic();
```

## Compilation et Exécution

Pour compiler le projet :
```bash
javac *.java
```

Pour exécuter les tests (avec JUnit) :
```bash
java -cp .:junit-platform-console-standalone.jar org.junit.platform.console.ConsoleLauncher --scan-class-path
```

## Architecture

Le projet suit une architecture orientée objet avec :
- **Héritage** : `Station` → `Machine` → machines spécifiques
- **Polymorphisme** : Méthodes abstraites `tic()` et `placer()`
- **Encapsulation** : Accès contrôlé aux données internes
- **Exceptions** : Gestion des erreurs de placement

## Notes

- Les produits se déplacent avec une précision de 0.00001
- La distance de base pour le mouvement est de 0.05 par cycle
- Les stations occupent des cases spécifiques sur la grille
- Les tapis roulants peuvent être connectés automatiquement
