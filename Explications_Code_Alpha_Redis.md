# Explications Détaillées du Code (Projet α-Redis)

Ce document explique ligne par ligne ou bloc par bloc le fonctionnement de chaque classe de notre projet α-Redis. Il est conçu pour vous aider à comprendre parfaitement le code en vue d'une présentation ou d'une soutenance.

---

## 1. Les Fondations : Les Maillons et la Valeur

Puisque nous n'avons pas le droit d'utiliser les structures Java toutes faites, nous devons tout construire à partir de "maillons" (des objets qui pointent les uns vers les autres).

### `NoeudListe.java` (Pour les listes `LPUSH` / `RPUSH`)
```java
public class NoeudListe {
    public String valeur;
    public NoeudListe precedent; // Pointeur vers l'élément de gauche
    public NoeudListe suivant;   // Pointeur vers l'élément de droite

    public NoeudListe(String valeur) {
        this.valeur = valeur;
        this.precedent = null;
        this.suivant = null;
    }
}
```
**Explication :** C'est la brique de base pour nos listes doublement chaînées. Chaque maillon contient la donnée (la `valeur`) et deux "flèches" (`precedent` et `suivant`) pour pouvoir parcourir la liste dans les deux sens, ce qui est obligatoire pour faire des opérations rapides aux deux extrémités.

### `ValeurDonnee.java` (Le conteneur flexible)
```java
public class ValeurDonnee {
    public String valeurChaine;
    public ListeDouble valeurListe;
    public boolean estUneListe;

    // ... constructeurs ...
}
```
**Explication :** Dans Redis, une clé (ex: "prenom") peut contenir un texte ("Alpha") OU une liste de textes. Cette classe sert de boîte. Elle contient soit l'un, soit l'autre, et le booléen `estUneListe` permet de savoir rapidement quel type de donnée est stocké dans la boîte pour éviter les erreurs (ex: essayer de faire un `LPUSH` sur un texte simple).

### `NoeudHachage.java` (Pour gérer les collisions)
```java
public class NoeudHachage {
    public String cle;
    public ValeurDonnee valeur;
    public NoeudHachage suivant; // Pointeur pour le chaînage séparé

    public NoeudHachage(String cle, ValeurDonnee valeur) { ... }
}
```
**Explication :** C'est la brique de base de la table de hachage (le moteur). Si la fonction de hachage donne le même index pour deux clés différentes (une "collision"), le tableau pointera vers le premier `NoeudHachage`, qui lui-même pointera vers le `suivant`. C'est la technique du "chaînage séparé".

---

## 2. La logique métier : La Liste Doublement Chaînée

### `ListeDouble.java`
Cette classe gère l'insertion et la suppression aux extrémités en complexité O(1).
```java
public class ListeDouble {
    public NoeudListe tete;  // Le tout premier élément (à gauche)
    public NoeudListe queue; // Le tout dernier élément (à droite)
```
**Explication :** Avoir un pointeur direct vers la `tete` et la `queue` est le secret pour atteindre une complexité de O(1). Sans le pointeur `queue`, il faudrait parcourir toute la liste un par un pour ajouter à la fin (ce qui serait une complexité O(N)).

```java
    public void insererEnTete(String valeur) {
        NoeudListe nouveauNoeud = new NoeudListe(valeur);
        if (tete == null) { // Si la liste est vide
            tete = nouveauNoeud;
            queue = nouveauNoeud;
        } else {
            nouveauNoeud.suivant = tete;
            tete.precedent = nouveauNoeud;
            tete = nouveauNoeud;
        }
    }
```
**Explication (`LPUSH`) :** On crée un nouveau maillon. Si la liste est vide, ce maillon devient à la fois la tête et la queue. Sinon, on l'accroche avant l'ancienne tête, on met à jour les flèches `suivant` et `precedent`, et on déclare que ce nouveau maillon est la nouvelle tête.

---

## 3. Le Moteur Principal : La Base de Données

### `BaseDeDonneesAlpha.java`
C'est le cœur du projet.

**Le Tableau (L'index) :**
```java
    private NoeudHachage[] tableau;
    private int capacite; // Taille totale du tableau
    private int taille;   // Nombre d'éléments actuellement stockés
```
**Explication :** Le tableau est initialisé à 1024 cases. L'accès à une case d'un tableau en mémoire vive est instantané (O(1)), c'est ce qui rend notre base très rapide.

**La Fonction de Hachage (DJB2) :**
```java
    private int calculerIndexHachage(String cle) {
        long hachage = 5381;
        for (int i = 0; i < cle.length(); i++) {
            hachage = ((hachage << 5) + hachage) + cle.charAt(i); 
        }
        return (int) (Math.abs(hachage) % capacite);
    }
```
**Explication :** Cette fonction mathématique prend le mot de la clé (ex: "utilisateur") et le transforme en un nombre entier. L'opération `modulo capacite` (`% capacite`) garantit que le nombre généré tombera toujours dans les limites de notre tableau (par exemple entre 0 et 1023).

**Ajout et Résolution de Collisions (`definirElement`) :**
```java
        int index = calculerIndexHachage(cle);
        NoeudHachage courant = tableau[index];

        // 1. Chercher si la clé existe déjà dans la liste de cette case
        while (courant != null) {
            if (courant.cle.equals(cle)) {
                courant.valeur = valeur; // Si oui, on met à jour !
                return;
            }
            courant = courant.suivant;
        }

        // 2. Si elle n'existe pas, on l'ajoute !
        NoeudHachage nouveauNoeud = new NoeudHachage(cle, valeur);
        nouveauNoeud.suivant = tableau[index]; // On l'accroche à ce qu'il y avait avant
        tableau[index] = nouveauNoeud;         // On le place dans la case du tableau
        taille++;
```
**Explication :** C'est la mécanique principale du `SET`. On calcule l'index. On regarde ce qu'il y a dans la case correspondante. S'il y a déjà des éléments (collision), on les parcourt (`courant.suivant`) pour voir si notre clé existe déjà. Si oui, on remplace la valeur. Si non, on rajoute notre nouveau maillon au tout début de cette case.

**L'Agrandissement Dynamique (`redimensionnerSiBesoin`) :**
```java
    private void redimensionnerSiBesoin() {
        if (taille >= capacite * 0.75) { ... }
```
**Explication :** Si le tableau se remplit à 75%, il y aura de plus en plus de collisions, et la base deviendra lente (elle passera en O(N) car les listes de collisions seront longues). Pour éviter ça, on crée un tableau deux fois plus grand, on recalcule les index (hash) de tous les éléments existants, et on les range dans le nouveau tableau.

---

## 4. L'Interpréteur : Le CLI

### `Main.java`
```java
        Scanner scanner = new Scanner(System.in);
        while (true) {
            String ligne = scanner.nextLine().trim();
            String[] parties = ligne.split("\\s+");
            String commande = parties[0].toUpperCase();
            // ... switch (commande) ...
```
**Explication :** C'est la seule partie du code qui utilise une fonction Java prête à l'emploi (`Scanner`). Le `while(true)` fait tourner le programme indéfiniment. On récupère la ligne tapée par l'utilisateur, on la coupe aux espaces (`split`), et on utilise un bloc `switch` pour exécuter l'action correspondante (`SET`, `GET`, etc.) dans notre moteur `BaseDeDonneesAlpha`.
