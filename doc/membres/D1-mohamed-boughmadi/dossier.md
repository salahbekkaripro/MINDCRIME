# Contribution D1 — Mohamed BOUGHMADI

- Compte GitHub : [MohamedBoughmadi](https://github.com/MohamedBoughmadi)
- Domaine : Génération procédurale, backtracking et optimisation d'indices
- Versions livrées :
  - **v0.1.0 (R2)** : intégrée sur `develop` (PR #12 et #13, validées par `@salahbekkaripro`).
  - **v0.2.0 (R3)** : développée sur `feat/d1-b-difficulte-budget`, prête pour revue vers `develop`.

## Features portées

1. **F1 (`D1-A`, v0.1.0) — Générer une enquête à solution unique :** génération par backtracking spatio-temporel et vérification d'unicité indépendante.  
   Fiche : [v0.1.0-F1-enquete-solution-unique.md](features/v0.1.0-F1-enquete-solution-unique.md)
2. **F2 (`D1-B`, v0.2.0) — Sélection d'indices par difficulté et budget (Branch-and-Bound) + accusation autonome :** optimisation exacte du sous-ensemble d'indices sous contrainte de budget et de score cognitif (`FACILE`, `MOYEN`, `DIFFICILE`) et vérification d'accusation côté serveur sans divulgation du coupable.  
   Fiche : [v0.2.0-F2-difficulte-budget-indices.md](features/v0.2.0-F2-difficulte-budget-indices.md)

## Réalisation dans les quatre couches (v0.1.0 + v0.2.0)

| Couche | Travail réalisé | Fichiers principaux |
| --- | --- | --- |
| BD | Tables `partie`, `enquete`, `enquete_suspect`, `enquete_indice` (`V1__d1_enquetes.sql`) + migration additive `V2026120901__d1_difficulte_budget.sql` (`difficulte`, `budget_indices_max`, `score_difficulte`). | `db/migration/V1__d1_enquetes.sql`, `db/migration/V2026120901__d1_difficulte_budget.sql`, `infrastructure/persistence/` |
| Backend | Moteur Java 21 pur sans Spring/JPA (`GenerateurEnqueteBacktracking`, `SelecteurIndicesBranchAndBound`, `VerificateurUnicite`, `NiveauDifficulte`) + use cases (`GenererEnqueteUseCase`, `ConsulterEnqueteUseCase`, `AccuserSuspectUseCase`). | `moteur/modele/`, `moteur/generation/`, `application/enqueteur/` |
| API REST | `POST /api/v1/parties`, `POST /api/v1/parties/{partieId}/enquetes` (paramètres `difficulte` et `budgetIndicesMax`), `GET /api/v1/parties/{partieId}/enquetes/{enqueteId}`, `POST /api/v1/parties/{partieId}/enquetes/{enqueteId}/accusations` ; erreurs `application/problem+json` (`400`, `404`, `422`). | `api/rest/EnqueteController.java`, `ApiExceptionHandler.java`, `api/dto/` |
| Frontend | Écran autonome React + TypeScript (`/generation.html`) : paramétrage graine / suspects / difficulté / budget, affichage des liaisons du manoir, score cognitif, rechargement via `GET` et soumission d'accusation. | `frontend/generation.html`, `frontend/src/App.tsx`, `src/api/enqueteApi.ts`, `src/types/enquete.ts` |

## Vérifications et intégration

- **Tests backend (`mvn -f backend/pom.xml test`) :** **157/157 réussis** (dont **21 tests D1** : 5 `GenerateurEnqueteBacktrackingTest`, 7 `SelecteurIndicesBranchAndBoundTest`, 1 `ArchitectureMoteurTest`, 8 `EnqueteControllerIntegrationTest`), zéro régression sur D2–D5 et le parcours commun.
- **Frontend et preuves visuelles :** `npm --prefix frontend run build` OK (`tsc -b`), parcours autonome vérifié en live sur `seed = 42` / 5 suspects en `FACILE` (score `4`), `MOYEN` (score `8`, 3 types d'indices) et `DIFFICILE` (score `12`, budget `4/4`) avec accusation incorrecte puis exacte (`preuves/d1-b-difficile-erreur.png`, `preuves/d1-b-difficile-succes.png`).
- **Rétrocompatibilité :** les anciens constructeurs `ParametresGeneration`, `Enquete` et `GenererEnqueteUseCase` sont conservés ; `ServicePartieLiee` fonctionne sans modification.

## Usage de l'IA et prochaines étapes

- Bilan v0.1.0 dans [part-ia.json](part-ia.json) ; bilan v0.2.0 renseigné dans [part-ia-r3.json](part-ia-r3.json) et dans [la fiche F2](features/v0.2.0-F2-difficulte-budget-indices.md).
- **Suite pour R3 :** une fois les 5 features v0.2.0 fusionnées sur `develop`, intégration du mode coopératif **Holmes & Watson** (répartition asymétrique des indices entre deux rôles avec triple contrôle `VerificateurUnicite`) et validation collective Docker / PostgreSQL.

## Références

- R2 (v0.1.0) : Issue #11 · PR [#12](https://github.com/salahbekkaripro/MINDCRIME/pull/12), [#13](https://github.com/salahbekkaripro/MINDCRIME/pull/13) · Relecteur : `@salahbekkaripro`
- R3 (v0.2.0) : Branche `feat/d1-b-difficulte-budget` (PR vers `develop` en cours)