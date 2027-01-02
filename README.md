# JavaLearn

Application de bureau pour apprendre les bases de Java par la pratique : des leçons courtes, puis des exercices corrigés automatiquement (QCM, texte à trous, correction de bug, écriture de code compilé et exécuté).

Projet POA 2026, EIDD, **groupe 1** : Feriel Abousseddik, Salmane Dkhissi, Ismail Finéré Dembélé, Axelle Dzekoo.

---

## Lancer l'application

### Prérequis

- **JDK 17 ou plus récent**. Il faut un JDK complet, pas seulement un JRE, parce que les exercices de code sont compilés pendant l'exécution.
- **Maven 3.8 ou plus récent** (ou Eclipse, qui inclut Maven).

Pour vérifier les versions installées :

```bash
java -version
mvn -version
```

### Depuis le terminal (recommandé)

```bash
git clone https://github.com/prof-vukasinovic/POA-2026-groupe1.git
cd POA-2026-groupe1
mvn clean package
java -jar target/javalearn-1.0.0-SNAPSHOT.jar
```

`mvn clean package` compile le projet, lance les tests et produit un `.jar` exécutable qui contient toutes les dépendances.

### Depuis Eclipse

1. **File > Import > Maven > Existing Maven Projects**, puis choisir le dossier du projet.
2. Clic droit sur le projet > **Maven > Update Project**.
3. Ouvrir `src/main/java/fr/eidd/javalearn/App.java`, puis clic droit > **Run As > Java Application**.

Vérifier dans **Window > Preferences > Java > Installed JREs** qu'un JDK 17 ou plus récent est sélectionné.

### Données utilisateur

Les comptes et la progression sont enregistrés dans le dossier personnel de l'utilisateur :

```
~/.javalearn/users.json      comptes (mot de passe haché en SHA-256 avec un sel)
~/.javalearn/progress.json   exercices réussis par chaque utilisateur
```

Supprimer ce dossier remet l'application à zéro.

---

## Parcours utilisateur

1. Créer un compte, puis se connecter.
2. Le **tableau de bord** affiche la progression dans chaque chapitre.
3. Choisir un chapitre : lire la leçon, puis faire les exercices à la suite.
4. Chaque réponse reçoit un retour immédiat : correcte ou non, avec une explication.
5. À la fin du chapitre, le score s'affiche et la progression est sauvegardée.

### Contenu pédagogique

| Chapitre | Thème | Exercices |
|---|---|---|
| 1 | Les variables | 8 |
| 2 | Les conditions | 6 |
| 3 | Les boucles | 4 |
| 4 | Les tableaux | 8 |

Chaque chapitre est un fichier JSON dans `src/main/resources/chapters/`. Pour ajouter un chapitre, il suffit d'ajouter un fichier, sans modifier le code Java.

### Types d'exercices

| Type | Principe | Correction |
|---|---|---|
| `MCQ` | Question à choix multiples | Comparaison avec la bonne réponse |
| `FILL_BLANK` | Compléter un trou dans du code | Comparaison du texte après nettoyage des espaces en trop. Les majuscules comptent, comme en Java. |
| `FIX_BUG` | Corriger un programme fourni | Le code est compilé et exécuté (limite de 3 secondes pour arrêter les boucles infinies), puis sa sortie est comparée à la sortie attendue. |
| `WRITE_CODE` | Écrire un programme complet | Même principe que le `FIX_BUG`. |

---

## Architecture

Le projet suit l'organisation **MVC** :

```
fr.eidd.javalearn
├── App                  point d'entrée : crée les services et la fenêtre
├── model                données : Chapter, Lesson, Exercise, User, Progress, Feedback
│   └── exercise         McqExercise, FillBlankExercise, FixBugExercise, WriteCodeExercise
├── service              logique métier : chargement JSON, authentification, progression, exécution de code
├── controller           lien entre la vue et les services
└── view                 interface Swing (FlatLaf)
    └── exercise         un panneau par famille d'exercices
```

### Patrons de conception utilisés

| Patron | Où | Pourquoi |
|---|---|---|
| **Template Method** | `Exercise.check()` | Les étapes de la correction sont les mêmes pour tous les exercices (normaliser, comparer, construire le `Feedback`). Chaque sous-classe ne redéfinit que la comparaison. |
| **Strategy** | `CodeRunner` (`OutputCodeRunner` en V1, `CompilingCodeRunner` en V2) | V1 renvoie le texte tel quel, sans l'exécuter (utile pour les tests). V2 compile et exécute le code. `App` utilise V2. Pour changer de moteur, on modifie une seule ligne dans `App`. |
| **Observer** | `ProgressService` et `ProgressListener` | Le tableau de bord se met à jour dès qu'un exercice est enregistré, sans que le service connaisse la vue. |
| **Singleton** | `Session` | Un seul utilisateur est connecté à la fois, et cette information est accessible partout. |
| **Aiguillage par type** | `ExerciseController` et l'interface `ExerciseView` | Chaque type d'exercice est associé à son panneau. Pour ajouter un type, on crée un panneau et on l'enregistre, sans modifier le contrôleur. |

### Points techniques

- **Navigation** : un `CardLayout` piloté par `NavigationController` passe d'un écran à l'autre : LOGIN, REGISTER, CHAPTERS, LESSON, EXERCISE, DASHBOARD.
- **Exécution du code de l'élève** : le code est compilé dans un dossier temporaire, puis exécuté dans un processus séparé. Tout se passe en arrière-plan (`SwingWorker`), donc l'interface ne se fige jamais.
- **Chargement robuste** : un fichier JSON mal formé, sans identifiant ou avec un type inconnu est ignoré et noté dans le journal. Les autres chapitres se chargent normalement.
- **Journalisation** : Log4j2.

---

## Tests et couverture

```bash
mvn verify
```

- **71 tests JUnit 5**, tous réussis.
- Le rapport de couverture JaCoCo se trouve dans `target/site/jacoco/index.html`.

**Objectif fixé en équipe : 70 % des lignes couvertes dans les couches testables (model, service, controller).** Les classes Swing (`view`) et `App` ne comptent pas dans cet objectif : on les vérifie en lançant l'application, pas avec des tests unitaires.

| Package | Couverture (lignes) |
|---|---|
| `model.exercise` | 87,5 % |
| `service` | 84,6 % |
| `model` | 70,0 % |
| `controller` | 51,8 % |
| **Total model + service + controller** | **74,2 %** ✅ |

---

## Répartition du travail

| Membre | Partie | Contenu principal |
|---|---|---|
| Ismail Finéré Dembélé | P1 | Squelette et architecture, `App`, `ExerciseController` (aiguillage par type), contenu du chapitre 1, intégration finale |
| Feriel Abousseddik | P2 | Fenêtre principale et navigation, panneaux QCM et texte à trous, normalisation des réponses |
| Salmane Dkhissi | P3 | Authentification, session, progression et tableau de bord |
| Axelle Dzekoo | P4 | Exercices de code (compilation, exécution, limite de temps), éditeur de code, build et livraison |

### Organisation Git

- Chaque membre travaille sur sa propre branche. Les branches sont fusionnées par pull request dans la branche d'intégration `feature/squelette-projet`.
- Chaque pull request est relue et fusionnée par un autre membre, à tour de rôle (P1, P2, P3, puis P4).
- Une pull request finale fusionne la branche d'intégration dans `main` pour le rendu.

---

## Technologies

Java 17 · Maven · Swing + FlatLaf · Gson · Log4j2 · JUnit 5 · JaCoCo
