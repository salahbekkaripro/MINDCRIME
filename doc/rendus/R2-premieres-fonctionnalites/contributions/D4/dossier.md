# D4 — Interrogatoire cohérent des suspects

Mohamet THIAM ([mhtthiam11](https://github.com/mhtthiam11)) · feature F4 · version v0.1.0 · PR #18, fusionnée le 30/11/2026

## Le besoin

Le joueur demande à un suspect : « Où étiez-vous à 21 h 00 ? ». Un innocent dit la vérité. Le coupable ment quand la vérité l'accuse, mais sans jamais contredire ce qu'il a déjà dit, les preuves que le joueur a découvertes ni le temps qu'il faut pour aller d'une pièce à l'autre. Sans cette cohérence, le mensonge se repère immédiatement et l'enquête n'a plus d'intérêt.

**Ce que sait le suspect.** Comme dans un vrai interrogatoire, chaque suspect est interrogé séparément : il connaît seulement ce qu'il a lui-même déclaré et les preuves que le joueur lui a montrées. Il n'a pas accès aux déclarations des autres suspects.

**Scénario d'usage, feature seule.** (1) Le joueur crée une partie. (2) Il choisit un suspect et un instant, et peut lui montrer une ou plusieurs preuves. (3) Il clique sur « Interroger » et la réponse s'ajoute à l'historique. (4) En comparant les réponses aux preuves, il repère les mensonges ou les « Je ne m'en souviens pas ».

```
+----------------------------------------------------------------+
| MINDCRIME - Interrogatoire     Crime : Bibliotheque a 21h00    |
| [Nouvelle partie] Suspect [Paul v] A [21h00 v] [Interroger]    |
|----------------------------------------------------------------|
| Preuves a montrer au suspect                                   |
|  [ ] P1 (Paul)  Louis a croise Paul dans le hall a 20h45       |
|  [x] P2 (Paul)  La camera du salon filme Paul a 21h15          |
|  [ ] P3 (Marie) Le chef a vu Marie en cuisine a 21h00          |
|----------------------------------------------------------------|
| Declarations (3)                                               |
|  Paul Mercier   21h00  "J'etais dans le hall."  (mensonge)     |
|  Marie Lenoir   21h00  "J'etais dans la cuisine."              |
|  Louis Garnier  21h00  "J'etais dans le hall."                 |
+----------------------------------------------------------------+
  Maquette de l'ecran reel (la mention "mensonge" n'est pas affichee au joueur).
```

## Les variables utilisées

| Variable | Signification |
| --- | --- |
| P, P' | des lieux (pièces du manoir) |
| t, t' | des instants, en minutes depuis minuit (21 h 00 = 1260) ; ils vont de 15 en 15 (le « pas ») |
| trajet(P, P') | temps de trajet en minutes entre deux lieux, lu dans le `Plan` |
| fait | « le suspect était au lieu P à l'instant t » : une déclaration passée ou une preuve révélée |
| lieuCrime, tCrime | le lieu et l'instant du crime |
| fenêtre | de tCrime − 15 min à tCrime + 15 min : seule zone où une réponse peut accuser |
| p | nombre de lieux (5 dans le scénario de démonstration) |
| f | nombre de faits déjà connus sur le suspect |
| d | profondeur d'anticipation (1 par défaut) |
| n | nombre total d'instants de l'enquête (5 dans la démonstration) |

## Deux règles

- **Cohérence** : une réponse (P, t) est compatible avec un fait (P', t') si `trajet(P, P') ≤ |t − t'|`. Au même instant, elle impose donc le même lieu.
- **Accusation** : dans la fenêtre du crime, une réponse accuse si elle laisse le temps d'être sur les lieux à l'heure du crime : `trajet(P, lieuCrime) ≤ |t − tCrime|`. Hors de la fenêtre, aucune réponse n'accuse. Sans cette fenêtre, presque toutes les vérités du coupable l'accusaient (le manoir est petit) et il finissait par « Je ne m'en souviens pas » dans 80 % des cas.

## L'algorithme et pourquoi ce choix

Une **réponse candidate** est un lieu que le suspect pourrait annoncer. Le **retour arrière** (backtracking) consiste à essayer une candidate, puis à revenir en arrière et à passer à la suivante si elle mène à une impasse. Pour le coupable, on essaie les lieux dans un ordre fixe : la vérité d'abord, puis les autres par ordre alphabétique. On écarte une candidate si elle est incohérente ou accusatrice. Sinon, on l'ajoute provisoirement aux faits et on vérifie qu'il restera au moins une réponse possible aux instants voisins (t − 15 et t + 15) qui n'ont pas encore de fait : c'est l'**anticipation**, une forme de *forward checking* [2]. Si ce n'est pas le cas, on la retire et on passe à la suivante. Si aucune ne tient, le suspect répond « Je ne m'en souviens pas », ce qui devient un indice.

| Approche | Pourquoi | Coût |
| --- | --- | --- |
| Mensonge tiré au hasard | écarté : contradiction dès la deuxième question | O(1) |
| Énumérer toutes les chronologies du suspect | écarté : exponentiel dès que l'enquête s'allonge (n = nombre d'instants) | O(p^n) |
| Solveur de contraintes générique (SAT, CSP) | écarté : surdimensionné, dépendance externe, moins facile à expliquer | exponentiel au pire |
| **Retour arrière avec anticipation bornée** | **retenu** : polynomial en p et f à profondeur fixée (mais exponentiel en d, d'où d = 1), mémoire O(d + f), quelques centaines de vérifications par question (p = 5, d = 1, f ≈ 10) | **O(p^(d+1) × f)** |

**Pourquoi d = 1 suffit.** La cohérence ne dépend pas de d : chaque réponse est vérifiée contre **tous** les faits connus, donc le coupable ne peut jamais se contredire, même avec d = 0 (c'est ce que vérifie le test d'invariant). L'anticipation sert seulement à éviter qu'il se retrouve bloqué et réponde « Je ne m'en souviens pas » trop tôt. Augmenter d coûterait p fois plus à chaque niveau pour un gain limité : elle évite les impasses immédiates, pas toutes celles d'une chronologie très longue.

Références : [1] S. Russell, P. Norvig, *Artificial Intelligence: A Modern Approach*, 4e éd., 2020, chap. 6 (recherche avec retour arrière pour les problèmes de contraintes) ; [2] R. Haralick, G. Elliott, « Increasing tree search efficiency for constraint satisfaction problems », *Artificial Intelligence* 14(3), 1980 (*forward checking*).

**Exemple.** Le crime a lieu dans la bibliothèque à 21 h 00. Paul est coupable : il y était, et il a déjà dit « salon à 21 h 15 ». À la question « 21 h 00 ? » :

- bibliothèque : accuse (trajet 0 ≤ écart 0), écartée ;
- cuisine : incohérente, 20 min pour rejoindre le salon alors qu'il n'en a que 15, écartée ;
- hall : cohérent (5 ≤ 15) et n'accuse pas (5 > 0). Anticipation : 21 h 15 est déjà couvert ; à 20 h 45, « cuisine » resterait possible (10 min du hall, et 20 min de la bibliothèque > 15, donc pas d'accusation). Paul répond « hall ».

## Architecture du code

```
Couches et dépendances
api/rest                application/interrogatoire        moteur/interrogatoire (Java pur)
+-------------------+   +-------------------------+       +-----------------------------+
| Interrogatoire-   |-->| InterrogerSuspectUseCase|------>| SelecteurReponse            |
| Controller        |   |  executer()             |choisir|  choisir()                  |
+-------------------+   +------------+------------+       |  coherent() accusatrice()   |
                                     | utilise le port    +--------------+--------------+
                        +------------v------------+                      | lit
                        | DeclarationRepository-  |       +--------------v--------------+
                        | Port (interface)        |       | ScenarioInterrogatoire      |
                        +------------^------------+       |  Plan : trajets entre lieux |
infrastructure/persistence           | implemente         |  SuspectInterroge : verite  |
                        +------------+------------+       |  Preuve, Fait, Reponse      |
                        | DeclarationRepository-  |       +-----------------------------+
                        | Adapter -> table SQL    |
                        +-------------------------+

Modèle du moteur (attributs principaux)
ScenarioInterrogatoire : plan, lieuCrime, instantCrime, fenetreCrimeMinutes,
                         instants, pasMinutes, suspects, preuves
Plan                   : lieux, trajet(a, b) en minutes (matrice symétrique)
SuspectInterroge       : id, nom, coupable, verite (instant -> lieu)
Preuve                 : id, suspectId, lieu, instant, description  -- enFait() --> Fait
Fait                   : lieu, instant
Reponse                : lieu (null = « je ne m'en souviens pas »), mensonge
```

Le moteur ne dépend ni de Spring ni de la base : il se teste seul. Le cas d'utilisation rassemble les faits connus (preuves révélées et déclarations passées), appelle `SelecteurReponse.choisir()` et enregistre la réponse.

## Indépendance et raccordement

**Indépendante.** La feature fonctionne seule : `ScenarioDemo` fournit un manoir écrit à la main (5 lieux, 3 suspects, 3 preuves), avec ses propres trajets, sa page d'interrogatoire et ses tests. Elle a été développée et vérifiée avant que les autres modules soient branchés.

**Raccordée.** Tout passe par `ScenarioInterrogatoire`, il suffit de le construire à partir des autres modules. Ce raccordement a été réalisé collectivement à l'intégration (PR #20).

```
 D1 Generation : ou etait chaque suspect ---+
 D3 Trajets : temps entre les lieux --------+--> D4 Interrogatoire
 D2 Contradictions : rester compatible -----+          |
    avec les indices de l'enquete et ses               | chaque reponse
    propres declarations                               v devient un temoignage
                                          D2 Contradictions --> D5 Deductions
```

Le suspect reste limité à ce qu'il sait : ses propres déclarations et les indices de l'enquête, jamais les déclarations des autres suspects.

## Réalisation et vérifications

| Couche | Contenu |
| --- | --- |
| BD | migration `V4__d4_interrogatoire.sql`, table `interrogatoire_declaration` liée à `partie` |
| Backend | `moteur/interrogatoire/`, `InterrogerSuspectUseCase`, adaptateur JPA |
| API REST | `GET /api/v1/interrogatoires/scenario`, `POST` et `GET /api/v1/parties/{partieId}/interrogatoires` ; « mensonge » n'est jamais exposé |
| Frontend | `Interrogatoire.tsx` : suspect, instant, preuves à révéler, historique |

- **Tests** : 14 tests pour D4. 9 tests unitaires, dont l'invariant « le coupable ne se contredit jamais », vérifié sur les 120 ordres possibles des 5 questions × 4 combinaisons des 2 preuves qui concernent Paul. Et 5 tests d'API. `mvn clean test` avant intégration : 24 tests (les 14 de D4 et les 10 de D1), 0 échec.
- **Démonstration** : preuve P2 révélée, Paul répond « Hall » à 21 h 00, Marie « Cuisine » et Louis « Hall » (vérités).

## Retour d'expérience

**Ce qui a bien marché**

- L'algorithme est simple à expliquer avec un exemple (Paul) et il se teste bien : un seul invariant vérifié sur toutes les combinaisons a suffi à me convaincre qu'il ne se contredit jamais.
- Avoir écrit la fiche avant le code m'a évité de partir dans tous les sens : le code a suivi les règles de la fiche.
- L'IA m'a fait gagner beaucoup de temps sur le code répétitif (persistance, API, écran) et m'a aidé à débloquer mon installation (Git, Java, Maven, Node sous Windows).

**Ce qui a moins bien marché**

- J'ai commencé sur un socle (le template du prof, avec Gradle) différent de celui choisi ensuite par l'équipe (Maven et React) : j'ai dû tout refaire dans la bonne structure.
- J'ai livré en une seule soirée, donc j'ai trop délégué à l'IA : je dépasse les plafonds sur six axes, et j'ai dû ensuite reprendre chaque fichier pour être capable de l'expliquer.
- Le premier rapport généré était trop long et trop technique ; il a fallu le réécrire plus court.

**Ce que je change pour v0.2.0**

- Me mettre d'accord avec l'équipe sur la structure avant de coder.
- Écrire moi-même l'adaptation de l'expectimax à MINDCRIME : l'algorithme est classique, mais les choix (probabilités des réponses du suspect, score d'une question, profondeur) sont les miens. L'IA servira à relire, à proposer des améliorations et à comparer avec d'autres approches (gain d'information sur un coup, minimax) pour retenir la meilleure version, en justifiant ce choix par la complexité.

## Usage de l'IA

**Comment j'ai obtenu les valeurs.** Ce sont des estimations personnelles, axe par axe : la part du résultat final produite par l'IA, et non le temps passé (une demande à l'IA prend quelques secondes, la relecture et les tests beaucoup plus).

| Axe (part IA) | Ce que l'IA a fait / ce que j'ai fait |
| --- | --- |
| Code 85 %, Tests 80 % | l'IA a écrit le code et les tests à partir de la fiche ; je les ai lancés, débogués sur mon poste et vérifiés en démonstration |
| Algorithmique 60 %, Conception 55 %, Spécification 50 % | l'IA a proposé l'algorithme et le découpage ; j'ai fixé le rôle D4, les règles du jeu et validé la fenêtre du crime |
| Rédaction 75 % | l'IA a rédigé ; j'ai relu, corrigé et ajouté mes résultats et mon retour d'expérience |
| Débogage 50 %, Validation 20 %, Idéation 20 % | surtout moi : installation, erreurs de build, démonstration, choix de la feature en équipe |

Le groupe s'est fixé un plafond, c'est-à-dire une part maximale d'IA par compétence. Je le dépasse sur six axes (code 85 % pour 70 %, tests 80/60, rédaction 75/70, algorithmique 60/30, conception 55/30, spécification 50/40), parce que la livraison a été réalisée en une soirée. La CI/CD est sans objet pour cette feature. Détail par compétence : [part-ia.json](../../usage-ia/bilans-individuels/D4.json).

![Part IA par compétence](part-ia.svg)

Fiche technique détaillée : [v0.1.0-F4-interrogatoire-coherent.md](features/v0.1.0-F4-interrogatoire-coherent.md).
