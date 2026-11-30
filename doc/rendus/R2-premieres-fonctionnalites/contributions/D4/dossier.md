# Contribution D4 — Mohamet THIAM

- Compte GitHub : [mhtthiam11](https://github.com/mhtthiam11)
- Domaine : Comportements des suspects et du détective
- Version en préparation : v0.1.0
- Statut : 4 couches implémentées sur la branche `feature/d4-interrogatoire-v2`, à partir de `main` ; vérifications locales consignées ci-dessous.

## Feature portée

**F4 — Interroger les suspects de manière cohérente** (parcours S4, mode Enquêteur).
Fiche détaillée : [v0.1.0-F4-interrogatoire-coherent.md](features/v0.1.0-F4-interrogatoire-coherent.md).

## Conception et algorithme

Un innocent dit la vérité. Le coupable ment quand la vérité l'accuse, sans contredire ses déclarations passées, les preuves révélées au joueur ni les temps de trajet entre les pièces. Le choix de la réponse est une recherche avec retour arrière (backtracking) et anticipation de profondeur 1 : une réponse n'est retenue que s'il reste une réponse possible aux instants voisins. Complexité O(p^(d+1) × f). La fiche détaille les règles, l'exemple de Paul, les alternatives écartées et les limites.

## Réalisation dans les quatre couches

| Couche | Travail réalisé | Fichiers ou contrats |
| --- | --- | --- |
| BD | Table `interrogatoire_declaration` (clé étrangère vers `partie`), entité JPA et adaptateur de persistance. | `backend/src/main/resources/db/migration/V4__d4_interrogatoire.sql`, `infrastructure/persistence/` (`DeclarationEntity`, `SpringDataDeclarationRepository`, `DeclarationRepositoryAdapter`) |
| Backend | Moteur Java pur (aucun import Spring ni JPA), cas d'utilisation et port de sortie. | `moteur/interrogatoire/` (`SelecteurReponse`, `Plan`, `Fait`, `SuspectInterroge`, `Preuve`, `Reponse`, `ScenarioInterrogatoire`, `ScenarioDemo`), `application/interrogatoire/` (`InterrogerSuspectUseCase`, `DeclarationEnregistree`, `SuspectIntrouvableException`), `application/port/DeclarationRepositoryPort`, `InterrogatoireConfiguration` |
| API REST | Scénario visible sans le coupable, question à un suspect, liste des déclarations ; erreurs `problem+json` (400, 404) ; l'information « mensonge » n'est jamais exposée. | `GET /api/v1/interrogatoires/scenario`, `POST /api/v1/parties/{partieId}/interrogatoires`, `GET /api/v1/parties/{partieId}/interrogatoires` ; `api/rest/InterrogatoireController`, `InterrogatoireExceptionHandler`, `api/dto/` (`QuestionRequest`, `DeclarationDto`, `ScenarioVisibleDto`) |
| Frontend | Écran d'interrogatoire sous l'écran de D1 : nouvelle partie, choix du suspect et de l'instant, preuves à révéler, historique des déclarations. | `frontend/src/components/Interrogatoire.tsx`, `frontend/src/api/interrogatoireApi.ts`, `frontend/src/types/interrogatoire.ts`, une ligne ajoutée dans `frontend/src/main.tsx` |

## Vérifications

- Tests backend : `mvn -f backend/pom.xml clean test` → `Tests run: 24, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` (dont `SelecteurReponseTest` : 9 et `InterrogatoireControllerIntegrationTest` : 5). Un premier lancement sans `clean` échouait à cause d'anciennes classes compilées par VS Code dans `backend/target/`.
- Build front : `npm.cmd --prefix frontend run build` → `30 modules transformed`, `built in 1.10s`, sans erreur.
- Démonstration : `mvn -f backend/pom.xml spring-boot:run` et `npm.cmd --prefix frontend run dev`, puis http://localhost:5173. Partie `PARTIE-85535211`, preuve P2 révélée, questions sur 21h00 : Paul (coupable) répond « Hall » (mensonge cohérent avec la caméra du salon à 21h15), Marie répond « Cuisine » et Louis « Hall » (vérités).

## Usage de l'IA et validation humaine

Le bilan détaillé se trouve dans [part-ia.json](../../usage-ia/bilans-individuels/D4.json). Revue humaine : à renseigner après la revue de la PR par un membre de l'équipe

## Références de livraison

- Branche : `feature/d4-interrogatoire-v2` (repart de `main` pour suivre la structure Maven/React de D1 ; l'ancienne branche `feature/d4-interrogatoire` et sa PR #10, basées sur le template Gradle, sont abandonnées)
- Pull request : PR de `feature/d4-interrogatoire-v2` vers `main`
- Limites et prochaine étape : remplacer l'enquête de démonstration par les enquêtes générées (D1) et les trajets calculés (D3) ; v0.2.0 : stratégie d'interrogatoire du détective (expectimax).
