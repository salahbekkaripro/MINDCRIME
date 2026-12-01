# Contribution D3 — Melissa BENZIDANE

- Compte GitHub : [mbenzidane17](https://github.com/mbenzidane17)
- Domaine : Chronologies — graphes temporels et Dijkstra
- Version : v0.1.0 (rendu R2)
- Statut : feature D3-A livrée dans les quatre couches. La PR [#17](https://github.com/salahbekkaripro/MINDCRIME/pull/17) a été fusionnée dans `develop`, puis intégrée dans `main` avec les contributions D1 à D5.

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

J'ai réalisé la majeure partie du code et de la documentation de cette fonctionnalité de manière autonome, avec une assistance ponctuelle de Claude Code (Claude Opus 5.5) pour simplifier certaines tâches et faciliter la résolution de certaines erreurs. J'ai effectué les vérifications à l'aide des commandes ci-dessus. Le détail de mon utilisation de l'IA figure dans la section « Usage de l'IA » de [la fiche](features/v0.1.0-F1-deplacement-declare.md). J'ai renseigné l'estimation de la contribution de l'IA par compétence dans [part-ia.json](../../usage-ia/bilans-individuels/D3.json), en fonction du travail réellement effectué.

Relecture : la PR #17 a été approuvée et fusionnée le 30/11/2026 par `salahbekkaripro`. Les retours d'un coéquipier, reçus le 01/12/2026, sont pris en compte dans la fiche (voir sa section 10).

## Références de livraison

- Issue : aucune
- Branche : `melissa-D3`
- Pull request : [#17](https://github.com/salahbekkaripro/MINDCRIME/pull/17), fusionnée dans `develop` (merge `37a9ae3`)
- Commit de la feature : [`6044a5a`](https://github.com/salahbekkaripro/MINDCRIME/commit/6044a5a)
- Prochaine étape : D3-B (v0.2.0), une suite de déplacements avec fenêtres horaires.
