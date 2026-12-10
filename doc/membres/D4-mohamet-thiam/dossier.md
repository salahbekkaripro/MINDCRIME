# D4 — Interrogatoire : le suspect qui ment (D4-A) et le détective qui questionne (D4-B)

Mohamet THIAM ([mht-thiam11](https://github.com/mht-thiam11)) · Fiches techniques : [v0.1.0-F4-interrogatoire-coherent.md](features/v0.1.0-F4-interrogatoire-coherent.md) et [v0.2.0-F4B-mode-alibi-expectimax.md](features/v0.2.0-F4B-mode-alibi-expectimax.md).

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

## D4-A · Interrogatoire cohérent (v0.1.0), en résumé

Feature livrée en R2 (PR #18, fusionnée le 30/11/2026) ; détail complet dans la [fiche v0.1.0](features/v0.1.0-F4-interrogatoire-coherent.md).

- **Besoin** : quand le joueur demande à un suspect où il était, un innocent dit la vérité ; le coupable ment quand la vérité l'accuse, sans jamais contredire ses déclarations passées, les preuves montrées ni les temps de trajet.
- **Deux règles** : cohérence, `trajet(L, L') ≤ |t − t'|` entre deux faits ; accusation, dans une fenêtre de ± 15 min autour du crime, une réponse accuse si `trajet(L, lieuCrime) ≤ |t − tCrime|`.
- **Algorithme** : retour arrière avec anticipation. On essaie la vérité, puis les autres lieux par ordre alphabétique ; un lieu est gardé s'il est cohérent, non accusateur, et s'il laisse une réponse possible aux instants voisins. Sinon : « Je ne m'en souviens pas ».
- **Complexité** : O(p^(d+1) × f) en temps, O(d + f) en mémoire (p lieux, f faits connus, d = 1 instant d'anticipation). Écartés : mensonge au hasard (contradictions), énumération des chronologies (O(p^n)), solveur générique (surdimensionné).
- **Exemple** : Paul, coupable, a déjà dit « salon à 21h15 ». À « 21h00 ? », la bibliothèque l'accuse, la cuisine est à 20 min du salon, il répond « hall ».
- **Vérifié** par 14 tests, dont l'invariant « le coupable ne se contredit jamais » sur toutes les combinaisons de questions et de preuves.

## Retour d'expérience

**v0.1.0 (D4-A)**

- Ce qui a marché : un algorithme simple à expliquer sur l'exemple de Paul, et la fiche écrite avant le code, que le code a suivie.
- Ce qui a moins marché : j'ai d'abord travaillé sur le socle Gradle du prof, avant que l'équipe choisisse Maven et React, et il a fallu refaire la structure. La livraison s'est faite en une soirée, avec une part d'IA au-dessus des plafonds sur six axes ; j'ai ensuite relu chaque fichier pour pouvoir l'expliquer. La première version du rapport était trop longue, je l'ai raccourcie.

**v0.2.0 (D4-B)**

- Ce qui a marché : avancer étape par étape (squelette, compilation, tests du moteur, tous les tests, démonstration), ce qui a permis de régler tout de suite le seul blocage (Maven absent du terminal, remplacé par `mvnw.cmd`). Les tests reposent sur des valeurs calculables à la main, et ils ont montré un résultat inattendu : regarder deux coups à l'avance change la question choisie.
- Ce qui a moins marché : j'avais prévu d'écrire seul le cœur de l'expectimax. Faute de temps le jour du rendu, les deux méthodes ont été écrites avec l'IA, à partir de l'exemple du jeu du dé que j'avais étudié. Je me prépare à les dérouler à la main pour la soutenance.
- Pour v1.0.0 : commencer plus tôt l'appariement hongrois (D4-C) pour en écrire moi-même le cœur et les tests.

## Usage de l'IA

**Comment j'ai obtenu les valeurs.** Ce sont des estimations personnelles, axe par axe : la part du résultat final produite par l'IA, et non le temps passé.

**v0.2.0 (D4-B)** : l'IA a produit le code (y compris le cœur de l'algorithme) et le premier jet du texte. J'ai choisi la feature et le mode Alibi, validé les règles du jeu, lancé et vérifié chaque étape sur mon poste et joué les parties de démonstration.

| Axe (part IA D4-B) | Ce que l'IA a fait / ce que j'ai fait |
| --- | --- |
| Code 80 %, Tests 70 % | l'IA a écrit les 4 couches, le cœur de l'expectimax et les tests ; je les ai appliqués, compilés et lancés (164 tests verts), et j'ai recalculé à la main les valeurs attendues du moteur |
| Algorithmique 55 %, Conception 55 % | expectimax choisi en équipe dès R1 ; modèle du joueur, utilité et découpage proposés par l'IA ; je dois savoir dérouler l'arbre |
| Spécification 50 % | règles du mode Alibi (3 questions, preuves cachées, verdict) proposées par l'IA à partir de mon idée, validées par moi |
| Rédaction 70 % | premier jet par l'IA, relu par une IA sans contexte, puis relu et corrigé par moi |
| Débogage 40 %, Validation 15 %, Idéation 10 % | blocage Maven résolu avec l'IA ; tests, démonstration et captures faits par moi ; le mode Alibi est mon idée de R1 |

Je dépasse le plafond sur cinq axes (code 80 % pour 70, tests 70/60, algorithmique 55/30, spécification 50/40, conception 55/30), contre six en v0.1.0. La CI/CD est sans objet : la conteneurisation de l'équipe est utilisée telle quelle. Détail : [part-ia-r3.json](part-ia-r3.json).

![Part IA par compétence, D4-B (v0.2.0) comparé à D4-A (v0.1.0) et aux plafonds](part-ia-r3.png)

**v0.1.0 (D4-A)**, pour rappel : courbe grise en pointillés sur l'araignée, détail dans [part-ia.json](part-ia.json).

