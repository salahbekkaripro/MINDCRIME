# Contribution D3 — Melissa BENZIDANE

- Compte GitHub : [mbenzidane17](https://github.com/mbenzidane17)
- Domaine : Chronologies — graphes temporels, Dijkstra et emplois du temps

Ce dossier présente l'ensemble de mes contributions, dans l'ordre chronologique.

| # | Feature | Rendu | État |
| --- | --- | --- | --- |
| 1 | D3-A — Vérifier un déplacement déclaré | R2 (v0.1.0) | Livrée, PR [#17](https://github.com/salahbekkaripro/MINDCRIME/pull/17) fusionnée |
| 2 | D3-B — Vérifier un emploi du temps complet | R3 (v0.2.0) | En revue, PR [#37](https://github.com/salahbekkaripro/MINDCRIME/pull/37) |
| 3 | F3 — Enquêter à deux, façon Holmes & Watson (feature complémentaire) | R3 (v0.2.0) | Réalisée sur `feature/d3-coop-holmes-watson` ; PR après la fusion de #37 |

# 1. D3-A — Vérifier un déplacement déclaré (R2, v0.1.0)

## Feature portée

**F1 — Vérifier un déplacement déclaré** (parcours autonome S3, mode Alibi).
Fiche détaillée : [v0.1.0-F1-deplacement-declare.md](features/v0.1.0-F1-deplacement-declare.md).

## Conception et algorithme

Dijkstra (file de priorité binaire, O((V + E) log V)) sur un réseau de lieux à durées fixes et non négatives, exécuté deux fois :

1. sur les seules liaisons de durée connue, pour obtenir un trajet **prouvé** ;
2. en comptant 0 pour les durées inconnues, pour obtenir une **borne inférieure**.

Le déplacement est **compatible** si le trajet prouvé tient dans le temps disponible. Il est **incompatible** si, dans un réseau complet, même la borne dépasse le temps disponible ou si aucun chemin n'existe. Sinon il est **non vérifiable**. Invariants, exemple déroulé, alternatives et limites : voir la fiche.

## Réalisation dans les quatre couches

| Couche | Travail réalisé | Fichiers ou contrats |
| --- | --- | --- |
| BD | Tables du réseau (lieux, liaisons, durée `NULL` = inconnue) et historique des vérifications rattaché à `partie` ; réseau de démonstration `MANOIR` | `backend/src/main/resources/db/migration/chronologies/V2026112901__d3_reseaux_deplacements.sql`, `infrastructure/persistence/chronologies/` |
| Backend | Moteur Java pur, ports, cas d'utilisation, adaptateur JPA, configuration Spring | `moteur/chronologies/`, `application/chronologies/`, `application/port/chronologies/`, `infrastructure/configuration/ChronologiesConfiguration.java` |
| API REST | `GET /api/v1/reseaux/{id}`, `POST` et `GET /api/v1/parties/{partieId}/deplacements/verifications` ; erreurs `problem+json` 400/404 | `api/rest/chronologies/`, `api/dto/chronologies/` |
| Frontend | Page React « Vérifier un déplacement » : réseau, formulaire, statut, trajet, motif, historique | `frontend/chronologies.html`, `frontend/src/chronologies/` |

## Vérifications

- **29/11/2026, branche `melissa-D3` seule** : `mvn -f backend/pom.xml verify` → 39 tests, 0 échec (dont 29 tests D3) ; build du frontend sans erreur ; les trois statuts sont obtenus via l'API sur le serveur réel, et une saisie invalide renvoie `400`. Les trois statuts et l'historique ont ensuite été contrôlés dans le navigateur.
- **01/12/2026, `main` intégré** : `./backend/mvnw -f backend/pom.xml verify` → 146 tests, 0 échec, dont les 29 tests D3.
- Non vérifié : l'exécution sur un PostgreSQL réel (les tests utilisent H2 en mode PostgreSQL).

Pour lancer la démonstration (JDK 21 requis) :

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home   # chemin Homebrew de ce poste
./backend/mvnw -f backend/pom.xml spring-boot:run   # API sur http://localhost:8080
npm --prefix frontend run dev                       # puis ouvrir http://localhost:5173/chronologies.html
```

## Usage de l'IA et validation humaine

J'ai réalisé la majeure partie du code et de la documentation de cette fonctionnalité de manière autonome, avec une assistance ponctuelle de Claude Code (Claude Opus 5.5) pour simplifier certaines tâches et faciliter la résolution de certaines erreurs. J'ai effectué les vérifications à l'aide des commandes ci-dessus. Le détail de mon utilisation de l'IA figure dans la section « Usage de l'IA » de [la fiche](features/v0.1.0-F1-deplacement-declare.md). J'ai renseigné l'estimation de la contribution de l'IA par compétence dans [part-ia.json](part-ia.json), en fonction du travail réellement effectué.

Relecture : la PR #17 a été approuvée et fusionnée le 30/11/2026 par `salahbekkaripro`. Les retours d'un coéquipier, reçus le 01/12/2026, sont pris en compte dans la fiche (voir sa section 10).

## Références de livraison

- Issue : aucune
- Branche : `melissa-D3`
- Pull request : [#17](https://github.com/salahbekkaripro/MINDCRIME/pull/17), fusionnée dans `develop` (merge `37a9ae3`)
- Commit de la feature : [`6044a5a`](https://github.com/salahbekkaripro/MINDCRIME/commit/6044a5a)
- Prochaine étape : D3-B (v0.2.0), une suite de déplacements avec fenêtres horaires.

# 2. D3-B — Vérifier un emploi du temps complet (R3, v0.2.0)

## Feature portée

**F2 — Vérifier un emploi du temps complet**, avec une affaire chronométrée jouable seule.
Fiche détaillée : [v0.2.0-F2-suite-deplacements.md](features/v0.2.0-F2-suite-deplacements.md).

D3-A vérifiait un seul déplacement. D3-B vérifie toute la soirée déclarée par un suspect, c'est-à-dire une suite d'étapes. Chaque étape comporte un lieu, une fenêtre d'arrivée et un temps passé sur place. D3-B indique la première étape impossible.

La synthèse du prof relevait qu'il manquait à D3 « une affaire qui fournisse au joueur les emplois du temps à vérifier ». D3-B la fournit : trois suspects déclarent leur soirée, le joueur vérifie leurs emplois du temps, puis désigne le menteur. Le serveur contrôle l'accusation sans révéler la solution.

## Conception et algorithme

- **Dijkstra entre étapes successives :** le `CalculateurTrajet` de D3-A calcule le trajet le plus court d'une étape à la suivante.
- **Propagation de l'arrivée au plus tôt :** départ = max(arrivée, ouverture de la fenêtre) + temps sur place. Si l'arrivée suivante dépasse la fin de la fenêtre, l'étape est bloquante.
- **Pourquoi arriver au plus tôt suffit :** l'attente est permise, donc arriver plus tôt n'empêche jamais la suite. Suivre une seule heure par étape suffit pour décider s'il existe un emploi du temps réalisable.
- **Durées inconnues :** comme en D3-A, une propagation prouvée (durées connues) et une propagation optimiste (inconnues comptées 0) donnent les statuts compatible, incompatible et non vérifiable.
- **Complexité :** O(k · (V + E) log V) pour k étapes.

Exemple, sur l'affaire « Les alibis chronométrés du manoir » :
- Alice est compatible, avec 7 min d'attente au Salon ;
- Bruno est incompatible à l'étape 2, car il arrive à 20:25 au Bureau alors que la fenêtre ferme à 20:23 ;
- Chloé est non vérifiable, car le trajet Jardin–Cave a une durée inconnue.

Le joueur doit désigner Bruno.

## Réalisation dans les quatre couches

| Couche | Travail réalisé | Fichiers ou contrats |
| --- | --- | --- |
| BD | Affaire chronométrée (suspects, étapes, solution gardée côté serveur), vérifications d'emplois du temps et leurs étapes, accusations, rattachées à `partie` | `backend/src/main/resources/db/migration/chronologies/V2026121201__d3_emplois_du_temps.sql`, `infrastructure/persistence/chronologies/EmploisDuTempsJdbc.java` |
| Backend | Moteur Java pur (`VerificateurEmploiDuTemps`, `EmploiDuTemps`, `EtapeEmploiDuTemps`, `AffaireChronometree`), cas d'utilisation et ports | `moteur/chronologies/`, `application/chronologies/`, `application/port/chronologies/`, `ChronologiesConfiguration.java` |
| API REST | `GET /api/v1/affaires-chronometrees/{id}` ; `POST` et `GET /api/v1/parties/{id}/emplois-du-temps/verifications` ; `POST /api/v1/parties/{id}/affaires-chronometrees/{affaireId}/accusations` ; erreurs `problem+json` 400/404 | `api/rest/chronologies/EmploisDuTempsController.java`, `api/dto/chronologies/` |
| Frontend | Page « Emplois du temps » : affaire, vérification de chaque suspect étape par étape (arrivée, attente, verdict), accusation ; navigation commune aux deux pages D3 | `frontend/emplois-du-temps.html`, `frontend/src/chronologies/EmploisDuTempsApp.tsx`, `NavigationModules.tsx` |

## Vérifications (12/12/2026)

- `./backend/mvnw -f backend/pom.xml verify` : **348 tests, 0 échec**. Les 15 nouveaux tests D3-B comprennent un test de propriété qui compare le résultat à une programmation dynamique minute par minute, sur 300 cas aléatoires.
- Trois tests communs de migration comptaient le nombre exact de migrations. Leur compteur a été augmenté de 1 pour la migration D3-B ; leurs assertions sur les données sont inchangées.
- `npm run build` : sans erreur.
- Serveur réel : les trois verdicts de l'affaire et les deux accusations (Chloé incorrecte, Bruno correcte) sont obtenus, et la solution n'apparaît pas dans la réponse de lecture.
- Non vérifié : l'exécution sur un PostgreSQL réel.

Démonstration : lancer le backend et le frontend comme indiqué plus bas, puis ouvrir `http://localhost:5173/emplois-du-temps.html`.

## Usage de l'IA et validation humaine (D3-B)

J’ai utilisé l’IA de manière modérée pour relire et optimiser le code de ma fonctionnalité, améliorer la complexité de certains algorithmes et rédiger les tests, puis j’ai fait relire mon code par mes collègues.
![Part de l'IA par compétence — D3-B](part-ia-r3.png)

Relecture de la conception par un coéquipier : à renseigner lorsqu'elle aura eu lieu.

## Références de livraison (D3-B)

- Branche : `feature/d3-b-suite-deplacements`
- Pull request : [#37](https://github.com/salahbekkaripro/MINDCRIME/pull/37) vers `develop`, en revue
- Commit retenu : à déterminer

# 3. Feature complémentaire — Enquêter à deux, façon Holmes & Watson (livrée avec R3)

## Feature portée

**F3 — Enquête coopérative à deux rôles.** Fiche détaillée : [v0.2.0-F3-enquete-cooperative.md](features/v0.2.0-F3-enquete-cooperative.md).

Cette feature s'ajoute à D3-B dans le rendu R3. Elle ne fait pas partie du plan initial (D3-A, D3-B, D3-C) : elle répond à la recommandation du prof de distinguer MindCrime des autres jeux d'enquête.

La synthèse du prof montre que MindCrime, PROCTOR et PlotTwist traitent en partie les mêmes problèmes. Pour s'en distinguer, il propose un jeu **coopératif** dans l'esprit de Sherlock et Watson.
- Deux joueurs enquêtent sur la même affaire, chacun avec un rôle différent : **Holmes** voit les emplois du temps, **Watson** les témoignages.
- L'enquête se découvre **par chapitres**.
- Les joueurs se transmettent au plus **trois conclusions par coup de fil**, puis **accusent ensemble**.
- L'affaire est construite pour qu'aucun des deux ne puisse conclure seul.

## Conception et algorithme

- **Test d'alibi par insertion (moteur D3) :** on insère l'étape « scène du crime, à l'heure du crime » à chaque position de l'emploi du temps déclaré, puis on vérifie chaque suite avec le vérificateur de D3-B.
  - si une insertion est compatible, le suspect est *coupable possible* ;
  - si toutes sont incompatibles, il a un *alibi solide* ;
  - sinon, il est *non vérifiable* : une information manquante n'innocente personne ;
  - un emploi du temps déjà impossible ne protège personne.
  - Complexité : O(k² · (V + E) log V) pour k étapes.
- **Module Watson :** les témoignages sont analysés par l'analyseur de contradictions de D2, appelé sans modification. Un témoignage non contredit qui place le suspect ailleurs à l'heure du crime l'écarte.
- **Vérificateur de répartition :** il contrôle que les pièces de Holmes seules laissent au moins deux suspects, celles de Watson aussi, et que leur mise en commun n'en laisse qu'un. Une affaire qui ne respecte pas cette garantie est refusée.

Exemple, sur l'affaire « Le collier du Jardin » (crime au Jardin à 20 h 30) :
- Holmes écarte Alice et David, qui ont un alibi solide ;
- Watson écarte Chloé et David, placés ailleurs par un témoignage ;
- les deux témoignages sur Bruno se contredisent ;
- la mise en commun désigne Bruno.

## Impacts sur les autres features

Aucun code métier de D1, D2, D4 ou D5 n'est modifié. Le module Watson appelle l'analyseur de D2 tel quel. Chaque partie coopérative crée une ligne dans la table commune `partie`. La migration F3 augmente de 1 les compteurs de deux tests communs de migration. Le détail figure dans la section 5 de la fiche.

## Réalisation dans les quatre couches

| Couche | Travail réalisé | Fichiers ou contrats |
| --- | --- | --- |
| BD | Affaire coopérative (pièces par rôle et par chapitre, solution côté serveur), parties à deux, joueurs, coups de fil, propositions d'accusation | `backend/src/main/resources/db/migration/coop/V2026121202__f3_enquete_cooperative.sql`, `infrastructure/persistence/coop/PartiesCoopJdbc.java` |
| Backend | Test d'alibi (`VerificateurAlibi`), modules Holmes et Watson, vérificateur de répartition, cas d'utilisation de la partie | `moteur/chronologies/`, `application/coop/`, `infrastructure/configuration/CoopConfiguration.java` |
| API REST | `/api/v1/coop/parties` : création, inscription, vue du joueur, chapitre suivant, coups de fil, accusation ; joueur identifié par l'en-tête `X-Joueur-Coop` ; erreurs 400/404/409 | `api/rest/coop/`, `api/dto/coop/` |
| Frontend | Page « Enquête à deux » : invitation par code ou lien, pièces du rôle, analyse, journal des appels, accusation commune, rafraîchissement automatique | `frontend/enquete-a-deux.html`, `frontend/src/coop/` |

## Vérifications (13/12/2026)

- `./backend/mvnw -f backend/pom.xml verify` : **359 tests, 0 échec**. Les 11 tests F3 comprennent une propriété comparée à une programmation dynamique sur 300 cas aléatoires.
- `npm run build` : sans erreur.
- Partie complète jouée à deux sur le serveur réel : progression par chapitres, analyses différentes selon le rôle, trois coups de fil puis refus du quatrième, accusation commune correcte.
- Non vérifié : l'exécution sur un PostgreSQL réel.

Démonstration : ouvrir `http://localhost:5173/enquete-a-deux.html` dans deux onglets, créer la partie dans le premier et la rejoindre avec le code dans le second.

## Usage de l'IA et validation humaine (F3)

J’ai utilisé l’IA de manière modérée pour explorer des pistes qui permettraient à mon jeu d’enquête de se démarquer de ceux des autres groupes, puis pour relire et optimiser mon code, améliorer la complexité de certains algorithmes et m’aider à rédiger les tests, avant de faire relire mon code par mes collègues.

![Part de l'IA par compétence — F3](part-ia-f3.png)

Relecture de la conception par un coéquipier : à renseigner lorsqu'elle aura eu lieu.

## Références de livraison (F3)

- Branche : `feature/d3-coop-holmes-watson`, construite sur `feature/d3-b-suite-deplacements`
- Pull request : à ouvrir vers `develop` après la fusion de la PR #37 (D3-B), sur laquelle elle s'appuie
- Commit retenu : à déterminer
