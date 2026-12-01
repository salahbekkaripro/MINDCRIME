# Architecture MINDCRIME

État du code relu le **1er décembre 2026**. Ce document décrit le socle actuel ;
les objectifs futurs sont séparés en fin de page. Les anciennes étapes de
conception sont conservées dans [l'historique du socle](HISTORIQUE_SOCLE.md).

## Une application, cinq domaines

Le navigateur utilise une API REST. Les cas d'utilisation coordonnent des moteurs
Java et des ports de stockage ; Spring assemble les adaptateurs. Le frontend
construit par Vite est intégré au JAR, qui sert les pages et l'API.

| Couche | Réalisation actuelle |
| --- | --- |
| Interface | React 19, TypeScript et Vite ; accueil commun et pages autonomes. |
| API | Spring MVC / Spring Boot 3.5.0, routes `/api/v1`, DTO et gestionnaires d'erreurs. |
| Application | Cas d'utilisation, ports, services et raccordement `enquetecommune`. |
| Moteurs | Java 21 sans dépendance Spring/JPA ; algorithmes de génération, contraintes, trajets, interrogatoires et déduction. |
| Persistance | Adaptateurs JDBC et JPA, DataSource commun, migrations Flyway ; H2 sur disque sous `demo`, profil PostgreSQL distinct. |

```text
backend/src/main/java/fr/miage/mindcrime/
├── api/                       REST et DTO
├── application/
│   ├── alibi/                 témoignages et contradictions
│   ├── chronologies/          vérification des déplacements
│   ├── deduction/             service D5 et ports
│   ├── enquetecommune/        coordination D1–D5
│   ├── enqueteur/             génération d'enquêtes
│   ├── interrogatoire/        cas d'utilisation D4
│   └── port/                  contrats d'accès aux données
├── moteur/
│   ├── modele/                objets métier communs
│   ├── generation/            D1
│   ├── contraintes/           D2
│   ├── chronologies/          D3
│   ├── interrogatoire/        D4
│   └── deduction/             D5
└── infrastructure/            configuration et adaptateurs
```

Ce sont les répertoires présents, pas une arborescence à créer. Les anciens noms
prévus `moteur/parties` et `moteur/agents` ne sont pas le découpage actuel de D4.
Les classes sont nommées par responsabilité, sans duplication par étudiant/version.

## Coordination du parcours commun

```mermaid
flowchart TD
    UI["Interface React"] --> API["EnqueteJeuController"]
    API --> S["ServicePartieLiee"]
    S --> G["D1 : génération"]
    S --> I["D4 : interrogatoires"]
    S --> C["D2 : faits et contradictions"]
    S --> T["D3 : déplacements"]
    S --> D["D5 : déductions"]
    D --> E["Évaluateurs préparés par EvaluationsPartieLiee"]
    E --> C
    E --> T
    S --> P["Ports et adaptateurs de persistance"]
    D --> P
    P --> DB[("Base de données")]
```

Les flèches décrivent la coordination fonctionnelle ; le moteur D5 reçoit des
interfaces de vérification, pas des dépendances Spring ou un accès aux tables D2/D3.
`ServicePartieLiee` et `EvaluationsPartieLiee` appartiennent à la couche application.

1. D1 crée l'enquête et le réseau. Une partie liée conserve l'identifiant commun
   et une mémoire privée nécessaire aux interrogatoires.
2. D4 prépare les réponses ; leur enregistrement et les déclarations D2 sont
   coordonnés dans une même transaction, sous verrou.
3. D2 analyse les faits accessibles. D3 utilise le réseau de la partie pour
   vérifier les déplacements ; les réseaux autonomes de démonstration restent distincts.
4. D5 explore les suspects avec les indices visibles et les évaluateurs réels.
   La révision dépend du contenu visible ; une nouvelle déclaration rend une
   ancienne analyse non actuelle.

Les correspondances texte/UUID et créneaux/instants sont explicites. Le graphe
D1 devient un réseau D3 à un créneau par arête. Les règles détaillées, les erreurs
et les garanties sont dans [INTEGRATION_PARCOURS.md](INTEGRATION_PARCOURS.md).

## Autonomie des domaines

| Domaine | Fonction propre | Raccordement |
| --- | --- | --- |
| D1 · Mohamed BOUGHMADI | Génération et contrôle d'unicité. | Fournit suspects, indices, crime et réseau au parcours commun. |
| D2 · Yacine FERDJALLAH | Contradictions sur des déclarations et leurs références. | Reçoit les réponses D4 et fournit les vérifications logiques D5. |
| D3 · Melissa BENZIDANE | Faisabilité temporelle et calcul de trajets. | Reçoit le réseau adapté de D1 et fournit les vérifications temporelles. |
| D4 · Mohamet THIAM | Réponses cohérentes des suspects. | Utilise le scénario privé et les contraintes visibles préparées par l'application. |
| D5 · Salah-Eddine BEKKARI | Recherche d'hypothèses et motifs d'élimination. | Reçoit les données autorisées et des évaluateurs injectés. |

Les parcours autonomes restent accessibles. Le moteur D5 accepte des variables
finies génériques ; le parcours actuel ne fait varier que le suspect, à crime
fixé. Sa source fictive `PartiesExempleD5` n'est pas le raccordement réel.
L'absence d'une vérification requise maintient l'incertitude ; une incompatibilité
partielle doit interdire toutes les extensions de la branche.

## Données, sécurité et frontières

Les modèles métier sont séparés des entités persistantes. `PartieLiee` coordonne
les références communes ; une seule classe ne concentre pas tous les domaines.
JDBC D2 et JPA des autres adaptateurs partagent le DataSource sans accès direct
aux tables d'un autre domaine dans les moteurs.

Flyway applique les migrations additives. Le mode `out-of-order` reprend les
anciennes bases D1/D2, avec leurs versions et checksums conservés. Une évolution
publiée demande une nouvelle migration.

Le parcours commun utilise le compte local, HTTP Basic et CSRF existants. Les
identités ne sont pas fournies dans le corps des actions ; positions privées et
identité du coupable restent côté serveur. Les motifs D5 ne peuvent citer une
référence absente des indices accessibles. Ce socle n'est pas une gestion complète
des comptes, des participants et des droits multijoueurs.

Le profil `demo` utilise H2 sur disque. Le rapport R2 consigne des essais sur
PostgreSQL 14 antérieurs au raccordement final ; ils ne valident pas PostgreSQL 17
ni le parcours commun complet. Les variables de connexion et commandes sont dans
[backend/README.md](../../../../backend/README.md).

## Construction, CI et documents

- `lancer.sh` construit le frontend puis le JAR avec un packaging propre sans tests.
- [CI applicative](../../../../.github/workflows/ci.yml) : frontend, tests backend,
  JaCoCo et Checkstyle ciblé D2. Les preuves D2 ne couvrent pas les cinq domaines.
- [Documentation](../../../../.github/workflows/pages.yml) : rapports, site et publication
  Pages depuis `main`. Les pièces des releases ne sont pas téléversées automatiquement.
- [Docker](DOCKER.md) : image frontend/backend préparée, H2 en volume, processus
  sans root. Configuration Compose validée ; build et démarrage non vérifiés faute
  d'accès au moteur Docker sur le poste de préparation.

Les CI applicative et documentaire ont réussi sur `f95b051`, avant les changements
locaux ultérieurs. Ces résultats ne remplacent ni une revue humaine ni la
vérification de bout en bout du parcours commun.

## Objectifs encore distincts du réalisé

Le mode Alibi multijoueur, les droits complets et la validation finale du parcours
commun restent à compléter. OpenAPI/Swagger, WebSocket, Codecov et SonarCloud
figuraient dans la conception initiale ; ils ne sont pas installés dans le socle
inspecté. PostgreSQL reste la cible de déploiement à confirmer dans l'environnement
retenu. Les prochaines features sont dans [PLAN_FEATURES.md](PLAN_FEATURES.md).

Le développement reste backend et tests en priorité, puis API et frontend, avec
une feature utile dans les quatre couches. Les choix évoluent dans les mêmes
modules et l'historique Git, sans réécriture des contributions ou des rendus.
Harmonisation documentaire avec Codex, sans modification du code ni nouveaux tests.
