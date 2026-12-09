# D4 — Interrogatoire : le suspect qui ment (D4-A) et le détective qui questionne (D4-B)

Mohamet THIAM ([mht-thiam11](https://github.com/mht-thiam11))

| Feature | Ce que fait l'ordinateur, et avec quel algorithme | Version |
| --- | --- | --- |
| D4-A, interrogatoire cohérent | joue le **suspect** : il ment sans se contredire (retour arrière avec anticipation) | v0.1.0 |
| D4-B, mode Alibi | joue le **détective** : il choisit ses questions pour piéger le joueur (expectimax) | v0.2.0 |

Les deux features utilisent le même manoir et les mêmes règles de trajet, mais inversent les rôles.

## D4-B · Mode Alibi (v0.2.0) : le besoin

MINDCRIME est un jeu d'enquête : un crime a eu lieu dans un manoir, et des suspects disent où ils étaient. Dans D4-A, l'ordinateur joue le suspect et le joueur l'interroge. Le mode Alibi, prévu depuis le premier rendu (R1), inverse les rôles : le joueur incarne Paul, le coupable, et l'ordinateur joue le détective. Le joueur connaît son vrai emploi du temps, mais pas les preuves du détective. Le détective a droit à **3 questions** « Où étiez-vous à … ? ». Pour bien jouer, il doit choisir celles qui ont le plus de chances de faire tomber le joueur.

**Le manoir** compte 5 lieux. Temps de trajet en minutes :

- 5 min entre bibliothèque, salon et hall (deux à deux) ;
- 10 min du hall à la cuisine ou au jardin, 15 min de la cuisine au jardin ;
- 20 min de la cuisine ou du jardin à la bibliothèque ou au salon.

Le crime a lieu dans la bibliothèque à 21h00. Le détective a deux preuves sur Paul : **P1**, un témoin l'a croisé dans le hall à 20h45 ; **P2**, une caméra le filme au salon à 21h15.

**Scénario, feature seule** (page `/alibi.html`) :

- Étape 1 : Le joueur lit son emploi du temps réel : hall à 20h30 et 20h45, bibliothèque à 21h00 (le crime), salon à 21h15 et 21h30.
- Étape 2 : Il clique sur « Commencer l'interrogatoire ». Le détective demande « Où étiez-vous à 20h45 ? » et affiche ses chances de le démasquer (98 %, calcul plus bas).
- Étape 3 : Le joueur choisit un lieu. S'il dit « cuisine », il est démasqué et la preuve P1 s'affiche. S'il dit la vérité, « hall », le détective passe à la question suivante.
- Étape 4 : À la fin, le verdict tombe : « démasqué », avec la raison, ou « relâché faute de preuve ».

La partie a un but, une vérification côté serveur et un verdict. C'est ce qui manquait à D4-A d'après la synthèse de l'enseignant sur la v0.1.0.

```
+--------------------------------------------------------------+
| MINDCRIME - Mode Alibi (D4-B)                                |
| Vous etes Paul Mercier, coupable (bibliotheque, 21h00).      |
| Votre vrai emploi du temps : 20h30 hall  20h45 hall          |
|   21h00 bibliotheque  21h15 salon  21h30 salon               |
|--------------------------------------------------------------|
| Detective : "Ou etiez-vous a 21h00 ?"  [hall v] [Repondre]   |
| Questions restantes : 2   Le detective estime a 89 %         |
|                           ses chances de vous demasquer      |
|--------------------------------------------------------------|
| Vos reponses : 20h45 hall                                    |
+--------------------------------------------------------------+
```

## D4-B · Les variables utilisées

| Variable | Signification |
| --- | --- |
| L, t | un lieu et un instant (20h30, 20h45, … de 15 en 15 minutes) |
| état | les réponses déjà données par le joueur, sous forme de couples (L, t) |
| n, p | nombre d'instants (5) et de lieux (5) |
| k | nombre de questions que le détective calcule à l'avance : celles qui lui restent, au plus 3 |
| f | nombre de preuves du détective sur le joueur (2 : P1 et P2) |
| V | valeur d'un état : la probabilité de démasquer le joueur avant la fin, entre 0 et 1 |

Une réponse (L, t) **démasque** le joueur dans trois cas :

- elle contredit une preuve (L', t') : `trajet(L, L') > |t − t'|`, c'est la règle de trajet de D4-A ;
- elle contredit de la même façon une réponse que le joueur a déjà donnée ;
- c'est un aveu : le lieu et l'heure du crime.

## D4-B · L'algorithme : expectimax

L'expectimax [1] parcourt un arbre qui alterne deux sortes de nœuds :

- **nœud MAX**, le détective choisit : V est le maximum sur les instants pas encore demandés. S'il ne reste aucune question, V = 0.
- **nœud HASARD**, le joueur répond : on ne sait pas ce qu'il dira, donc V est la moyenne sur ses réponses possibles. Une réponse vaut 1 si elle le démasque ; sinon, elle vaut V de l'état suivant, avec une question de moins.

**Modèle du joueur.** Il ne voit pas les preuves. On suppose donc qu'il choisit au hasard, avec la même probabilité, un lieu qui ne contredit pas ses propres réponses. S'il n'en a aucun, il est démasqué (V = 1).

**Avec une question** (k = 1), en partant de rien, le joueur a 5 réponses possibles à chaque instant :

| Question | Réponses qui démasquent Paul | V |
| --- | --- | --- |
| 20h30 | aucune : tous les lieux sont à 15 min ou moins du hall (P1, 15 min plus tard) | 0 |
| 20h45 | 4 sur 5 : P1 impose le hall | 0,8 |
| 21h00 | bibliothèque (aveu), cuisine et jardin (20 min du salon de P2, pour 15 min d'écart) | 0,6 |
| 21h15 | 4 sur 5 : P2 impose le salon | 0,8 |
| 21h30 | cuisine et jardin (20 min du salon de P2) | 0,4 |

Le détective demande donc 20h45, avec V = 0,8.

**Avec deux questions**, il commence aussi par 20h45. Paul est pris 4 fois sur 5. Dans le cas restant (probabilité 0,2), il a dit « hall », et le détective demande 21h15, où il est pris 4 fois sur 5. Donc V = 0,8 + 0,2 × 0,8 = **0,96**. Avec trois questions, le même calcul donne 0,98 : ce sont les 98 % de l'étape 2 du scénario.

**Regarder deux coups à l'avance change le choix.** Paul a dit « hall » à 20h45 et il reste 2 questions. Sur un seul coup, 21h15 vaut 0,8 et 21h00 seulement 0,6. Mais :

- **21h15 d'abord** : Paul est pris 4 fois sur 5. S'il a dit « salon », il ne peut plus répondre à 21h00 que hall, bibliothèque ou salon (cuisine et jardin sont à 20 min du salon). Seule la bibliothèque le trahit (l'aveu) : 1 fois sur 3. V = 0,8 + 0,2 × 1/3 = **0,867**.
- **21h00 d'abord** : Paul est pris 3 fois sur 5. Il reste deux cas, chacun avec 1 chance sur 5. S'il a dit « hall », la question 21h15 le prend 4 fois sur 5. S'il a dit « salon », il n'a plus que 3 réponses possibles à 21h15 (bibliothèque, salon, hall), et 2 le trahissent. V = 0,6 + 0,2 × 4/5 + 0,2 × 2/3 = **0,893**.

Le détective demande donc 21h00 : ce sont les 89 % affichés sur la maquette.

## D4-B · Pourquoi ce choix

| Approche | Verdict | Coût en temps |
| --- | --- | --- |
| Question au hasard | écartée : ignore les preuves | O(1) |
| Glouton : meilleure question sur un seul coup | écartée : myope (0,867 au lieu de 0,893 dans l'exemple) | O(n × p × f) |
| Entropie : réduire l'incertitude sur le coupable | écartée : mesure ce que le détective ignore, pas la chance de piéger un menteur ; c'est l'approche de D5-B (feature de Salah, D5) | O(n × p × h), h = nombre d'hypothèses |
| Minimax : le joueur connaît les preuves | écartée : un tel joueur ne serait jamais pris, toutes les questions vaudraient 0 | comme l'expectimax |
| **Expectimax** | **retenue** : exacte, adaptée à un joueur qui ne voit pas les preuves | **O((n × p)^k × (f + k))** |

Chaque feuille de l'arbre vérifie les f preuves et les k réponses : d'où le facteur (f + k). La mémoire est en O(k² + f) : 2k appels empilés, chacun avec un état d'au plus k réponses. Le coût est exponentiel en k, mais k ≤ 3 : au plus 5 × 5, puis 4 × 5, puis 3 × 5, soit 7 500 feuilles, calculées en une vingtaine de millisecondes. Pour un interrogatoire plus long, on pourrait mémoriser les états déjà évalués ou limiter k à 2.

Références : [1] S. Russell, P. Norvig, Artificial Intelligence: A Modern Approach, 4e éd., 2020, chap. 5 (jeux avec hasard, expectiminimax). [2] B. Ballard, « The *-minimax search procedure for trees containing chance nodes », Artificial Intelligence 21(3), 1983.

## D4-B · Architecture du code

```
api/rest                     application/interrogatoire         moteur/interrogatoire (Java pur)
+-----------------+          +-------------------------+        +-----------------------------+
| AlibiController |--------->| JouerAlibiUseCase       |------->| StrategieDetective          |
|  GET scenario   |          |  demarrer()             |        |  questionSuivante(etat, k)  |
|  POST parties   |          |  repondre(id, lieu)     |        |  valeurMax()    <- MAX      |
|  POST reponses  |          |  consulter(id)          |        |  valeurHasard() <- HASARD   |
+-----------------+          +-----------+-------------+        |  demasque(), aveu(),        |
                                         | port                 |  preuveContredite()         |
                             +-----------v-------------+        +------+----------------+-----+
                             | PartieAlibiRepository-  |               | utilise        | renvoie
                             | Port (interface)        |        +------v-------+  +-----v------------+
                             +-----------^-------------+        | ModeleJoueur |  | ConseilDetective |
infrastructure/persistence               | implemente           | (HASARD)     |  | instant, proba   |
                             +-----------+-------------+        +--------------+  +------------------+
                             | PartieAlibiRepository-  |        EtatAlibi : reponses (liste de Fait)
                             | Adapter (JDBC)          |        reutilise de D4-A : ScenarioInterrogatoire,
                             | alibi_partie,           |          Plan, Preuve, Fait, SelecteurReponse.coherent()
                             | alibi_reponse           |
                             +-------------------------+

PartieAlibi (application) : id, suspectId, reponses, questionsRestantes,
                            questionCourante, probabiliteDemasquer, statut (EN_COURS | DEMASQUE | RELACHE), verdict
```

Le cœur de l'expectimax tient en deux méthodes d'une dizaine de lignes, `valeurMax` (nœud MAX) et `valeurHasard` (nœud HASARD). Les autres classes préparent les données et enregistrent la partie.

## D4-B · Indépendance et raccordement

**Indépendante.** Le mode Alibi a sa page `/alibi.html`, ses propres tables (`alibi_partie`, `alibi_reponse`), le manoir décrit plus haut et ses tests. Il ne dépend d'aucune autre feature. Le test `JouerAlibiUseCaseTest` joue des parties complètes sans Spring ni base, avec un dépôt en mémoire.

**Raccordable.** Le détective ne lit qu'un `ScenarioInterrogatoire` : le plan, le crime, les emplois du temps et les preuves. Les autres features du groupe peuvent le remplir sans toucher à l'algorithme :

- D1 (génération d'enquêtes) fournit le crime, les emplois du temps et des indices, qui deviennent les preuves du détective ;
- D3 (vérification des trajets) fournit les durées les plus courtes entre lieux, à la place de la table écrite à la main ;
- D4-A utilise la même règle de trajet : on peut faire répondre le suspect de D4-A aux questions du détective de D4-B, pour tester l'un contre l'autre ;
- D2 (contradictions entre témoignages) peut vérifier les réponses du joueur comme des témoignages ;
- D5-B choisit le prochain indice à examiner ; D4-B choisit la prochaine question à poser. Les deux sont complémentaires.

L'enseignant propose de faire évoluer MINDCRIME vers un jeu coopératif à deux enquêteurs. Le mode Alibi y trouverait sa place comme rôle d'un troisième joueur : le suspect interrogé.

## D4-B · Réalisation et vérifications

| Couche | Contenu |
| --- | --- |
| BD | migration `V2026120903__d4_alibi.sql`, tables `alibi_partie` et `alibi_reponse` |
| Backend | moteur : `StrategieDetective`, `ModeleJoueur`, `EtatAlibi`, `ConseilDetective` ; application : `JouerAlibiUseCase` ; infrastructure : adaptateur JDBC |
| API REST | `GET /api/v1/alibi/scenario`, `POST /api/v1/alibi/parties`, `GET /api/v1/alibi/parties/{id}`, `POST /api/v1/alibi/parties/{id}/reponses` ; les preuves ne sont jamais envoyées |
| Frontend | `Alibi.tsx` sur la page `/alibi.html` |
| Conteneur | aucune modification : le `Dockerfile` de l'équipe construit le front et le back, donc `/alibi.html` est servie par l'image |

- **Tests** : 18 tests pour D4-B, dans 3 fichiers.
  - `StrategieDetectiveTest` (9 tests) : les valeurs calculées à la main ci-dessus, et le fait que voir plus loin ne fait jamais baisser la valeur.
  - `JouerAlibiUseCaseTest` (5 tests) : des parties complètes sans Spring.
  - `AlibiControllerIntegrationTest` (4 tests) : l'API et la base.
- **Résultat** : `mvnw clean test`, 164 tests sur tout le projet, 0 échec ; build du front réussi.
- **Démonstration** (page `/alibi.html`, application lancée en local) : une seule erreur (« cuisine » à 20h45) fait démasquer le joueur par P1 ; en disant la vérité sauf à 21h00 (« hall », « hall », « salon »), il est relâché.

![Mode Alibi : le joueur est démasqué par la preuve P1](preuves/r3/alibi-demasque.png)

![Mode Alibi : le joueur tient les 3 questions et il est relâché](preuves/r3/alibi-relache.png)

## D4-A · Interrogatoire cohérent (v0.1.0) : le besoin

Feature F4 · PR #18, fusionnée le 30/11/2026.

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

## D4-A · Les variables utilisées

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

## D4-A · Deux règles

- **Cohérence** : une réponse (P, t) est compatible avec un fait (P', t') si `trajet(P, P') ≤ |t − t'|`. Au même instant, elle impose donc le même lieu.
- **Accusation** : dans la fenêtre du crime, une réponse accuse si elle laisse le temps d'être sur les lieux à l'heure du crime : `trajet(P, lieuCrime) ≤ |t − tCrime|`. Hors de la fenêtre, aucune réponse n'accuse. Sans cette fenêtre, presque toutes les vérités du coupable l'accusaient (le manoir est petit) et il finissait par « Je ne m'en souviens pas » dans 80 % des cas.

## D4-A · L'algorithme et pourquoi ce choix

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

## D4-A · Architecture du code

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

## D4-A · Indépendance et raccordement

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

## D4-A · Réalisation et vérifications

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

**Ce que je change pour v0.2.0 (prévu en R2)**

- Me mettre d'accord avec l'équipe sur la structure avant de coder.
- Écrire moi-même l'adaptation de l'expectimax à MINDCRIME : l'algorithme est classique, mais les choix (probabilités des réponses du suspect, score d'une question, profondeur) sont les miens. L'IA servira à relire, à proposer des améliorations et à comparer avec d'autres approches (gain d'information sur un coup, minimax) pour retenir la meilleure version, en justifiant ce choix par la complexité.

**Bilan de v0.2.0**

- Prévu : écrire moi-même le cœur de l'expectimax. Réalisé : j'ai étudié un exemple jouet (le jeu du dé), mais faute de temps le jour du rendu, j'ai demandé à l'IA d'écrire les deux méthodes. Je n'ai donc pas tenu cet objectif. Je dois maintenant savoir dérouler l'arbre à la main sur l'exemple de Paul (0,8 puis 0,96) pour la soutenance.
- Les tests reposent sur des valeurs calculables à la main. Ils ont fait apparaître un résultat inattendu : regarder deux coups à l'avance change la question choisie.
- L'expectimax a été comparé au glouton, à l'entropie et au minimax avant d'être retenu, sur le coût et sur l'exemple.
- J'ai avancé étape par étape (application du squelette, compilation, tests du moteur, tous les tests, démonstration), ce qui m'a permis de corriger tout de suite le seul blocage (Maven absent, remplacé par `mvnw.cmd`).
- À améliorer pour v1.0.0 : commencer plus tôt pour écrire moi-même l'algorithme (appariement hongrois) et ses tests, et rester sous les plafonds.

## Usage de l'IA

**Comment j'ai obtenu les valeurs.** Ce sont des estimations personnelles, axe par axe : la part du résultat final produite par l'IA, et non le temps passé.

**v0.2.0 (D4-B)** : l'IA a produit le code (y compris le cœur de l'algorithme) et le premier jet du texte. J'ai choisi la feature et le mode Alibi, validé les règles du jeu, lancé et vérifié chaque étape sur mon poste et joué les parties de démonstration.

| Axe (part IA D4-B) | Ce que l'IA a fait / ce que j'ai fait |
| --- | --- |
| Code 85 %, Tests 80 % | l'IA a écrit les 4 couches, le cœur de l'expectimax et les tests ; je les ai appliqués, compilés et lancés (164 tests verts) |
| Algorithmique 55 %, Conception 55 % | expectimax choisi en équipe dès R1 ; modèle du joueur, utilité et découpage proposés par l'IA ; je dois savoir dérouler l'arbre |
| Spécification 50 % | règles du mode Alibi (3 questions, preuves cachées, verdict) proposées par l'IA à partir de mon idée, validées par moi |
| Rédaction 70 % | premier jet par l'IA, relu par une IA sans contexte, puis relu et corrigé par moi |
| Débogage 40 %, Validation 15 %, Idéation 10 % | blocage Maven résolu avec l'IA ; tests, démonstration et captures faits par moi ; le mode Alibi est mon idée de R1 |

Je dépasse le plafond sur cinq axes (code 85 % pour 70, tests 80/60, algorithmique 55/30, spécification 50/40, conception 55/30), contre six en v0.1.0. Ce n'est pas le progrès visé : j'avais prévu d'écrire l'algorithme moi-même. La CI/CD est sans objet : la conteneurisation de l'équipe est utilisée telle quelle. Détail : [part-ia-r3.json](part-ia-r3.json).

![Part IA par compétence, D4-B (v0.2.0) comparé à D4-A (v0.1.0) et aux plafonds](part-ia-r3.png)

**v0.1.0 (D4-A)**, pour rappel (courbe grise en pointillés sur l'araignée) :

| Axe (part IA) | Ce que l'IA a fait / ce que j'ai fait |
| --- | --- |
| Code 85 %, Tests 80 % | l'IA a écrit le code et les tests à partir de la fiche ; je les ai lancés, débogués sur mon poste et vérifiés en démonstration |
| Algorithmique 60 %, Conception 55 %, Spécification 50 % | l'IA a proposé l'algorithme et le découpage ; j'ai fixé le rôle D4, les règles du jeu et validé la fenêtre du crime |
| Rédaction 75 % | l'IA a rédigé ; j'ai relu, corrigé et ajouté mes résultats et mon retour d'expérience |
| Débogage 50 %, Validation 20 %, Idéation 20 % | surtout moi : installation, erreurs de build, démonstration, choix de la feature en équipe |

Le groupe s'est fixé un plafond, c'est-à-dire une part maximale d'IA par compétence. Je le dépasse sur six axes (code 85 % pour 70 %, tests 80/60, rédaction 75/70, algorithmique 60/30, conception 55/30, spécification 50/40), parce que la livraison a été réalisée en une soirée. La CI/CD est sans objet pour cette feature. Détail par compétence : [part-ia.json](part-ia.json).


Fiches techniques : [v0.1.0-F4-interrogatoire-coherent.md](features/v0.1.0-F4-interrogatoire-coherent.md) et [v0.2.0-F4B-mode-alibi-expectimax.md](features/v0.2.0-F4B-mode-alibi-expectimax.md).
