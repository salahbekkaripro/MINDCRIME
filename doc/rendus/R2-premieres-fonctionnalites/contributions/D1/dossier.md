# Contribution D1 — Mohamed BOUGHMADI

- Compte GitHub : [MohamedBoughmadi](https://github.com/MohamedBoughmadi)
- Domaine : Génération procédurale et backtracking
- Version livrée : v0.1.0 (R2)
- Statut : implémentée sur les 4 couches, validée par `@salahbekkaripro` (PR #12 et #13) et intégrée sur `develop`.

## Feature portée

**F1 — Générer une enquête à solution unique** (parcours autonome S1 sur `/generation.html` et point d'entrée du parcours commun).
Fiche complète (scénario autonome avec capture, variables, choix d'algorithme et références, complexité, routes REST, prévu vs réalisé, retour perso et araignée IA) : [v0.1.0-F1-enquete-solution-unique.md](features/v0.1.0-F1-enquete-solution-unique.md).

## Réalisation dans les quatre couches

| Couche | Travail réalisé | Fichiers principaux |
| --- | --- | --- |
| BD | Tables `partie`, `enquete`, `enquete_suspect`, `enquete_indice` (migration `V1__d1_enquetes.sql`) + entités JPA séparées du moteur pur. | `backend/src/main/resources/db/migration/V1__d1_enquetes.sql`, `infrastructure/persistence/` (`EnqueteRepositoryAdapter`, entités JPA) |
| Backend | Moteur Java 21 pur sans Spring/JPA (backtracking spatio-temporel, sélection gloutonne d'indices, vérificateur d'unicité indépendant) + ports et cas d'utilisation. | `moteur/modele/`, `moteur/generation/` (`GenerateurEnqueteBacktracking`, `VerificateurUnicite`), `application/enqueteur/` |
| API REST | `POST /api/v1/parties`, `POST /api/v1/parties/{partieId}/enquetes`, `GET /api/v1/parties/{partieId}/enquetes/{enqueteId}` avec DTOs filtrant la vérité terrain et erreurs `application/problem+json` (`400`, `404`, `422`). | `api/rest/EnqueteController.java`, `ApiExceptionHandler.java`, `api/dto/EnqueteVisibleDto.java` |
| Frontend | Écran React + TypeScript autonome (`/generation.html`) pour créer une partie, générer une enquête (`seed`, `nombreSuspects`), recharger via `GET` et afficher crime, suspects et indices visibles. | `frontend/generation.html`, `frontend/src/App.tsx`, `src/api/enqueteApi.ts`, `src/types/enquete.ts` |

## Vérifications et intégration

- **Tests backend :** `mvn -f backend/pom.xml test` → **10/10 réussis** (**5 tests unitaires JUnit 5** `GenerateurEnqueteBacktrackingTest`, 1 test ArchUnit `ArchitectureMoteurTest`, 4 tests d'intégration REST `EnqueteControllerIntegrationTest`), conservés intacts dans la suite globale de `develop`.
- **Frontend et preuve visuelle :** `npm --prefix frontend run build` OK (`tsc -b`), et scénario autonome S1 capturé en live sur `seed = 42` / 5 suspects (`preuves/generation-s1.png` : `COUPABLE_UNIQUE`, zéro fuite du coupable).
- **Intégration équipe :** cohabitation D1/D2 réglée sans toucher au code ni au SQL D1 (`INTEGRATION_D1_D2.md`), et moteur D1 réutilisé tel quel dans le parcours commun `/api/v1/enquetes-jeu` (`INTEGRATION_PARCOURS.md`).

## Usage de l'IA et prochaines étapes

- Bilan détaillé dans [part-ia.json](../../usage-ia/bilans-individuels/D1.json) et dans la section retour personnel (méthode d'estimation et biais) de [la fiche F1](features/v0.1.0-F1-enquete-solution-unique.md).
- **Retenu pour la suite :** valider l'exécution sur un vrai serveur PostgreSQL, éviter les outils ajoutés par mimétisme du modèle (comme Flyway en v0.1.0), puis concevoir `D1-B` (v0.2.0) avec un vrai nouvel algorithme d'optimisation d'indices/difficulté.

## Références

- Issue : #11 · PR validées : [#12](https://github.com/salahbekkaripro/MINDCRIME/pull/12), [#13](https://github.com/salahbekkaripro/MINDCRIME/pull/13) · Relecteur : `@salahbekkaripro`
