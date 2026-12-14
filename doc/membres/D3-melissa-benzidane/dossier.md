# Contribution D3 — Melissa BENZIDANE

- Compte GitHub : [mbenzidane17](https://github.com/mbenzidane17)
- Domaine : Chronologies — graphes temporels et Dijkstra
- Versions : v0.1.0 (R2, feature D3-A) et v0.2.0 (R3, feature D3-B)
- Statut : D3-A est livrée et fusionnée. D3-B est réalisée et vérifiée en local sur la branche `feature/d3-b-suite-deplacements` ; PR vers `develop` à ouvrir.

# v0.2.0 — R3 : vérifier un emploi du temps complet (D3-B)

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

## Usage de l'IA et validation humaine (R3)

_À compléter par Melissa._

Relecture de la conception par un coéquipier : à renseigner lorsqu'elle aura eu lieu.

## Références de livraison (R3)

- Branche : `feature/d3-b-suite-deplacements`
- Pull request : à ouvrir vers `develop`
- Commit retenu : à déterminer
- Prochaine étape : mode coopératif Holmes & Watson, part D3, à répartir avec l'équipe.

# v0.1.0 — R2 : vérifier un déplacement déclaré (D3-A)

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

J’ai utilisé l’IA de manière modérée pour relire et optimiser le code de ma fonctionnalité, améliorer la complexité de certains algorithmes et rédiger les tests, puis j’ai fait relire mon code par mes collègues.

![Part de l'IA par compétence — R3](part-ia-r3.png)


## Références de livraison

- Issue : aucune
- Branche : `melissa-D3`
- Pull request : [#17](https://github.com/salahbekkaripro/MINDCRIME/pull/17), fusionnée dans `develop` (merge `37a9ae3`)
- Commit de la feature : [`6044a5a`](https://github.com/salahbekkaripro/MINDCRIME/commit/6044a5a)
- Prochaine étape : D3-B (v0.2.0), une suite de déplacements avec fenêtres horaires.
