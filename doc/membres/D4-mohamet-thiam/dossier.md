# D4 — Interrogatoire cohérent des suspects

Mohamet THIAM ([mhtthiam11](https://github.com/mhtthiam11)) · feature F4 · version v0.1.0 · PR #18, fusionnée le 30/11/2026

## Le besoin

Le joueur demande à un suspect : « Où étiez-vous à 21 h 00 ? ». Un innocent dit la vérité. Le coupable ment quand la vérité l'accuse, mais sans jamais contredire ce qu'il a déjà dit, les preuves que le joueur a découvertes ni le temps qu'il faut pour aller d'une pièce à l'autre. Sans cette cohérence, le mensonge se repère immédiatement et l'enquête n'a plus d'intérêt.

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

Pour le coupable, on essaie les lieux dans un ordre fixe : la vérité d'abord, puis les autres par ordre alphabétique. On écarte un candidat s'il est incohérent ou accusateur. Sinon, on l'ajoute provisoirement aux faits et on vérifie qu'il restera au moins une réponse possible aux instants voisins (t − 15 et t + 15) qui n'ont pas encore de fait. Si ce n'est pas le cas, on le retire (retour arrière) et on passe au suivant. Si aucun ne tient, le suspect répond « Je ne m'en souviens pas », ce qui devient un indice.

| Approche | Pourquoi | Coût |
| --- | --- | --- |
| Mensonge tiré au hasard | écarté : contradiction dès la deuxième question | O(1) |
| Énumérer toutes les chronologies du suspect | écarté : exponentiel dès que l'enquête s'allonge (n = nombre d'instants) | O(p^n) |
| Solveur de contraintes générique (SAT, CSP) | écarté : surdimensionné, dépendance externe, moins facile à expliquer | exponentiel au pire |
| **Retour arrière avec anticipation bornée** | **retenu** : polynomial en p et f à profondeur fixée (mais exponentiel en d, d'où d = 1), mémoire O(d + f), quelques centaines de vérifications par question (p = 5, d = 1, f ≈ 10) | **O(p^(d+1) × f)** |

**Limite assumée** : l'anticipation ne regarde que les instants voisins. Elle évite les impasses immédiates, pas toutes les impasses d'une chronologie très longue. Augmenter d multiplie le coût par p à chaque niveau.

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
infrastructure/persistence           | implémente         |  SuspectInterroge : vérité  |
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

**Raccordée.** Tout passe par `ScenarioInterrogatoire`, il suffit de le construire à partir des autres modules. Dans le parcours commun, D1 (génération de l'enquête) fournit où était chaque suspect, D3 (calcul des trajets entre lieux) remplit le `Plan`, D2 (détection des contradictions entre témoignages) ajoute une règle : la réponse ne doit pas contredire les témoignages déjà enregistrés. Chaque réponse devient ensuite un témoignage que D2 analyse et que D5 (déduction des hypothèses) utilise. Ce raccordement a été réalisé collectivement à l'intégration (PR #20).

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

Le code, les tests et la documentation ont été produits avec Claude à partir de ma fiche, puis exécutés, vérifiés et relus par moi. Le groupe s'est fixé un plafond, c'est-à-dire une part maximale d'IA par compétence. Je le dépasse sur six axes : code (85 % pour 70 %), tests (80/60), rédaction (75/70), algorithmique (60/30), conception (55/30) et spécification (50/40), parce que la livraison a été réalisée en une soirée. Je reste dans les plafonds pour le débogage, la validation et l'idéation ; la CI/CD est sans objet pour cette feature. Détail par compétence : [part-ia.json](part-ia.json).

![Part IA par compétence](part-ia.svg)

Fiche technique détaillée : [v0.1.0-F4-interrogatoire-coherent.md](features/v0.1.0-F4-interrogatoire-coherent.md).
