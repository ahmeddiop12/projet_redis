# Rapport de Projet : α-Redis
**Moteur de stockage NoSQL In-Memory**

---

## 1. Introduction

**α-Redis** est un système de gestion de base de données (SGBD) NoSQL orienté Clé-Valeur, fonctionnant entièrement en mémoire (In-Memory). Il s'inspire du célèbre moteur Redis, avec pour objectif principal d'offrir des opérations de lecture et d'écriture en temps constant : **O(1)**.

Ce projet a été développé en **Java** en partant de zéro (from scratch). Conformément aux contraintes académiques, aucune structure de données native de Java (comme `HashMap`, `ArrayList` ou `LinkedList`) n'a été utilisée pour le moteur de stockage principal. Toutes les structures ont été conçues et codées à la main.

---

## 2. Architecture et Structures de Données

Le cœur du projet repose sur la combinaison stricte de trois structures de données fondamentales :

### A. Le Tableau Dynamique (L'ossature)
L'index principal de notre base de données est un tableau de références (`NoeudHachage[]`). Ce tableau agit comme la mémoire centrale. S'il devient trop rempli (taux de remplissage > 75%), sa taille est automatiquement doublée pour garantir que les performances restent optimales (amortissement en O(1)).

### B. La Table de Hachage (L'indexation)
Pour transformer une clé textuelle en un index dans notre tableau, nous avons implémenté la célèbre fonction de hachage **DJB2**. Cet algorithme a été choisi car il est rapide à calculer et offre une excellente distribution pour les chaînes de caractères.

```java
// Extrait : Fonction de hachage DJB2
private int calculerIndexHachage(String cle) {
    long hachage = 5381;
    for (int i = 0; i < cle.length(); i++) {
        hachage = ((hachage << 5) + hachage) + cle.charAt(i); // hachage * 33 + c
    }
    return (int) (Math.abs(hachage) % capacite);
}
```

### C. Les Listes Chaînées (La flexibilité)
Les listes chaînées sont utilisées pour deux cas précis dans ce projet :

1. **Usage Interne (Gestion des collisions)** : 
   La méthode du *chaînage séparé* est utilisée. Si deux clés différentes génèrent le même index de hachage, elles sont stockées dans une liste simplement chaînée à cet index. La classe `NoeudHachage` possède donc un pointeur vers le `suivant`.
   
2. **Usage Métier (Les Listes Doublement Chaînées)** :
   Le moteur supporte un type de donnée "Liste". Une clé peut stocker une chaîne OU une liste de chaînes. Nous avons créé la classe `ListeDouble` contenant des maillons `NoeudListe` avec un pointeur `precedent` et `suivant`. Cela permet des insertions et suppressions aux extrémités (`LPUSH`, `RPOP`) en stricte complexité O(1).

---

## 3. Les Classes du Projet

L'architecture logicielle a été découpée pour être lisible et modulaire :

1. **`Main.java`** : L'interpréteur de commandes textuelles. Il boucle en attendant l'entrée de l'utilisateur, découpe la commande (ex: `SET clé valeur`) et appelle la méthode correspondante dans le moteur.
2. **`BaseDeDonneesAlpha.java`** : Le moteur principal. Contient le tableau dynamique, la logique de hachage, et l'implémentation des commandes.
3. **`ValeurDonnee.java`** : Un conteneur générique permettant à une case de la base de stocker soit une valeur de type texte simple (`String`), soit une structure plus complexe (`ListeDouble`).
4. **`NoeudHachage.java`** : Un maillon utilisé dans le tableau principal pour gérer les collisions.
5. **`ListeDouble.java` & `NoeudListe.java`** : Les classes gérant les opérations de liste (Push/Pop) en O(1) grâce au double chaînage (Tête et Queue).

---

## 4. Spécifications de l'API & Complexités

Toutes les opérations suivantes ont été implémentées et garantissent une complexité théorique de **O(1)** (temps constant) :

### Opérations sur les chaînes de caractères :
- **`SET key value`** : Insère ou met à jour une valeur. Calcule le hash de la clé et l'insère directement dans la case correspondante du tableau.
- **`GET key`** : Récupère la valeur. Calcule le hash, se rend à la case et retourne la valeur.
- **`DEL key`** : Supprime la clé et sa valeur du moteur de stockage.

### Opérations sur les listes :
- **`LPUSH key value`** : Crée une liste (si inexistante) et insère l'élément en tête (à gauche).
- **`RPUSH key value`** : Insère l'élément en queue (à droite).
- **`LPOP key`** : Extrait, retourne et supprime le premier élément (en tête) de la liste.
- **`RPOP key`** : Extrait, retourne et supprime le dernier élément (en queue).

---

## 5. Conclusion

La conception de **α-Redis** nous a permis de comprendre les mécanismes fondamentaux des bases de données modernes. En refusant l'utilisation des structures natives, nous avons pu maîtriser la gestion de la mémoire, les pointeurs algorithmiques (références Java), la résolution des collisions de hachage et l'importance des complexités spatiales et temporelles.
