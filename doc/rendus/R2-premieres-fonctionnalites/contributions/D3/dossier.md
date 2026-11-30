# Contribution D3 — Melissa BENZIDANE

- Compte GitHub : [mbenzidane17](https://github.com/mbenzidane17)
- Domaine : Chronologies — graphes temporels et Dijkstra
- Version en préparation : v0.1.0
- Statut : feature D3-A implémentée dans les quatre couches et vérifiée en local sur la branche `melissa-D3`. Relecture par un coéquipier et PR vers `develop` : à faire.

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

Constatées le 29/11/2026 (JDK 21.0.13, Maven 3.10.2, Node 22.20.0) :

- `mvn -f backend/pom.xml verify` → 39 tests, 0 échec, `BUILD SUCCESS` (dont 29 tests D3 ; les tests D1 restent au vert).
- `npm ci && npm run build` (dans `frontend/`) → build sans erreur des pages D1 et D3.
- Serveur réel lancé : les trois statuts sont obtenus et enregistrés via l'API, et une saisie invalide renvoie `400`.
- Reste à vérifier : le rendu dans le navigateur (`http://localhost:5173/chronologies.html`) et l'exécution sur PostgreSQL réel.

Pour lancer la démonstration :

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home   # chemin Homebrew de ce poste
mvn -f backend/pom.xml spring-boot:run          # API sur http://localhost:8080
npm --prefix frontend run dev                   # puis ouvrir http://localhost:5173/chronologies.html
```

## Usage de l'IA et validation humaine

J'ai réalisé la majeure partie du code et de la documentation de cette fonctionnalité de manière autonome, avec une assistance ponctuelle de Claude Code (Claude Opus 5.5) pour simplifier certaines tâches et faciliter la résolution de certaines erreurs. J'ai effectué les vérifications à l'aide des commandes ci-dessus. Le détail de mon utilisation de l'IA figure dans la section « Usage de l'IA » de [la fiche](features/v0.1.0-F1-deplacement-declare.md). J'ai renseigné l'estimation de la contribution de l'IA par compétence dans [part-ia.json](../../usage-ia/bilans-individuels/D3.json), en fonction du travail réellement effectué. La revue humaine par un coéquipier reste à renseigner lorsqu'elle aura eu lieu.
## Références de livraison

- Issue : à créer
- Branche : `melissa-D3`
- Pull request : à créer vers `develop`
- Commit retenu : à déterminer
- Limites et prochaine étape : relecture par un coéquipier, puis D3-B (v0.2.0 : suite de déplacements avec fenêtres horaires).
