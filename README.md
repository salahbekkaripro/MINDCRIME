# MINDCRIME

Consulter les [rendus R1 et R2](doc/rendus/README.md) et le [sommaire documentaire](doc/README.md).

[![Rendu R2](https://img.shields.io/badge/rendu-R2-blue)](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.1.0)
[![Patch R2](https://img.shields.io/badge/patch_R2-v0.1.1-green)](https://github.com/salahbekkaripro/MINDCRIME/tree/v0.1.1)
![Licence à définir](https://img.shields.io/badge/licence-à_définir-lightgrey)
[![CI branche D2](https://github.com/salahbekkaripro/MINDCRIME/actions/workflows/ci.yml/badge.svg?branch=yacine_ferdjallah)](https://github.com/salahbekkaripro/MINDCRIME/actions/workflows/ci.yml?query=branch%3Ayacine_ferdjallah)
[![Couverture D2 — mesure locale](doc/membres/D2-yacine-ferdjallah/preuves/r2/couverture-d2.svg)](doc/membres/D2-yacine-ferdjallah/preuves/r2/r2-d2.md)
[![Checkstyle D2 — mesure locale](doc/membres/D2-yacine-ferdjallah/preuves/r2/qualite-d2.svg)](doc/membres/D2-yacine-ferdjallah/preuves/r2/r2-d2.md)

Projet universitaire **M1 MIAGE Apprentissage — Université Paris Nanterre**.
Version initiale : **0.0.1**. Dépôt : [salahbekkaripro/MINDCRIME](https://github.com/salahbekkaripro/MINDCRIME).

MINDCRIME est un jeu d’enquête à moteur algorithmique Java. L’accueil propose
un parcours commun : générer une enquête, interroger ses suspects, confronter les
témoignages, vérifier les déplacements et analyser les hypothèses. Ces étapes
utilisent les mêmes parties, lieux, horaires et données visibles, avec les moteurs
D1 à D5. Les anciens parcours autonomes restent disponibles depuis l’accueil.

Le serveur utilise Java 21 / Spring Boot 3.5, React 19 / TypeScript / Vite et les
migrations Flyway. Le profil local demo utilise H2 sur disque et le compte
`demo / mindcrime-demo`. Les règles et limites du raccordement sont dans
[INTEGRATION_PARCOURS.md](doc/equipe/INTEGRATION_PARCOURS.md). La cible multijoueur,
l’authentification complète et les futures features restent à développer.

## Deux modes de jeu prévus

- **Enquêteur** : le système devra générer un crime fictif, des suspects, des alibis, des preuves et une chronologie. Le joueur interrogera les suspects et analysera les indices pour identifier le coupable. Le moteur devra garantir une solution unique déductible des indices accessibles.
- **Alibi** : les utilisateurs incarneront les suspects, construiront leurs témoignages et répondront aux interrogatoires, avec la possibilité de mentir. Le moteur Java jouera le détective : il recherchera les contradictions et reconstruira les scénarios possibles.

Le caractère innovant recherché tient à l'inversion des rôles joueur/moteur et à un moteur logique commun aux deux modes, capable de fournir des explications fondées sur les contraintes. Cette ambition reste à implémenter et à évaluer.

## Architecture MINDCRIME envisagée

**Front → API REST → Back → BD**

Le backend sera une application Spring Boot unique, organisée en modules métier Java : un **monolithe modulaire**. Son moteur commun alimentera les deux modes. Ce choix permet de tester et d’intégrer les algorithmes de D1 à D5 dans un même programme.

| Couche | Choix MINDCRIME envisagé |
| --- | --- |
| Front | React + TypeScript : enquêtes, interrogatoires et chronologies |
| API REST | Spring Boot 4 / Spring MVC, /api/v1, OpenAPI / Swagger UI ; WebSocket pour les notifications |
| Back | Java 21 : moteur métier pur, cas d’utilisation et interfaces de persistance |
| BD | PostgreSQL 17, Spring Data JPA, migrations Flyway ; Bean Validation aux entrées API |
| Qualité | JUnit 5, Mockito, AssertJ, ArchUnit, JaCoCo, Checkstyle ; GitHub Actions, Codecov et SonarCloud prévus |

Arborescence cible propre au projet, à implémenter :

```text
backend/src/main/java/fr/miage/mindcrime/
├── api/
│   ├── rest/                 actions des joueurs et données visibles
│   ├── websocket/            notifications de partie
│   └── dto/                  entrées, réponses et erreurs API
├── application/
│   ├── enqueteur/            générer, interroger, accuser
│   ├── alibi/                témoigner, interroger, analyser
│   └── port/                 contrats d’accès au stockage
├── moteur/                   domaine commun, Java pur
│   ├── modele/               Partie, Enquete, Suspect, Preuve...
│   ├── generation/           D1 : génération et backtracking
│   ├── contraintes/          D2 : cohérence et contradictions
│   ├── chronologies/         D3 : temps, graphes et déplacements
│   ├── parties/              D4 : règles et états de partie
│   ├── agents/               D4 : comportements et interrogatoires
│   └── deduction/            D5 : hypothèses et explications
└── infrastructure/
    ├── persistence/          adaptateurs JPA, entités et dépôts
    └── configuration/        assemblage Spring, CORS, WebSocket
backend/src/main/resources/db/migration/  schéma Flyway
backend/src/test/java/fr/miage/mindcrime/  tests métier et intégration
frontend/src/                 écrans React, appels API, événements
doc/                          dossier, features, objectifs IA
site/                         page de projet prévue
```

Le moteur ne dépendra ni de Spring, ni de JPA, ni de l’interface. Les cas d’utilisation appelleront le moteur et les ports de stockage ; les adaptateurs JPA implémenteront ces ports. L’API appellera les cas d’utilisation et ne contiendra pas d’algorithmes métier. Des tests ArchUnit devront vérifier ces frontières. Cette séparation par ports et adaptateurs conserve les principes hexagonaux tout en organisant le code autour des besoins de MINDCRIME.

L’entité pivot sera **Partie**. Le backend et ses tests seront développés en premier, puis chaque feature sera reliée à sa persistance, à son API REST et à son écran. Les packages décrivent les responsabilités, pas les étudiants ni les releases ; les versions seront conservées par Git. Voir [l’architecture détaillée](doc/equipe/ARCHITECTURE.md).

## Alignement sur le modèle du professeur

Référence : [template-projet-m1-miage](https://github.com/pascalpoizat/template-projet-m1-miage), [guide](https://github.com/pascalpoizat/template-projet-m1-miage/blob/main/documentation.md), consultés le 20 octobre 2026 (commit `3a11a780f5912bb3876e7ed7902b5cd8f377eb8e`). Le modèle, ses outils et son `CLAUDE.md` sont facultatifs ; les règles du cours sont distinguées dans le guide.

Chaque étudiant doit porter **une feature par itération**, avec un effet sur **BD, backend, API REST et frontend**, et un algorithme non trivial identifié. Un CRUD, une optimisation seule ou une stabilisation ne suffit pas. Le [plan détaillé](doc/equipe/PLAN_FEATURES.md) propose quinze features, dont celles de v1.0.0 ; ces fonctionnalités sont prévisionnelles.

La démarche suivra l’ordre **idéation → back → tests → API REST → front**, avec validation de chaque étape avant la suivante. Chaque fiche précisera complexité, invariants, cas limites, alternatives, impacts des quatre couches et critères d’acceptation. Voir le [modèle de fiche](doc/modeles/feature.md), l'[organisation documentaire](doc/README.md) et les [règles de contribution](CONTRIBUTING.md).

| Attente du cours | État local et suite prévue |
| --- | --- |
| Dossier Markdown/PDF, construction `make -C doc` | Disponible et vérifié localement ; quatre pages A4 |
| Araignée IA, dix axes, dans le dossier et par livraison | Bilan R1 dans `doc/equipe/part-ia.json` ; bilan individuel dans chaque `doc/membres/<membre>/part-ia.json` ; assemblage par release |
| CI, couverture et qualité | Mesures locales et CI Java 21 de la contribution D2 vérifiées ; rapports et périmètre dans le bilan R2 |
| Documentation construite en CI, jointe aux releases avec le JAR | À implémenter ; aucune release automatique disponible |
| Page de projet | Site documentaire et workflow GitHub Pages préparés dans [site/](site/README.md) ; publication distante à activer et vérifier |
| Conteneurisation en v0.2.0 | Prévue ; PostgreSQL sous Compose envisagé dès v0.1.0 |
| Attribution des commits aux comptes des étudiants | Contributions individuelles identifiables par le compte développeur de chaque membre |

React + TypeScript reste le choix de MINDCRIME : le frontend natif du modèle n’est pas imposé. L’organisation modulaire ci-dessus est conçue pour MINDCRIME ; les technologies et contrôles restent à mettre en place. Checkstyle complète les contrôles envisagés ; il ne remplace pas les tests.

## Équipe et répartition des algorithmes

| ID | Étudiant et compte développeur | Responsabilité | Algorithmes prévus |
| --- | --- | --- | --- |
| D1 | [Mohamed BOUGHMADI](https://github.com/MohamedBoughmadi) | Génération automatique des enquêtes | Génération procédurale, backtracking |
| D2 | [Yacine FERDJALLAH](https://github.com/yaciiine78) | Moteur logique et contradictions | Satisfaction et propagation de contraintes |
| D3 | [Melissa BENZIDANE](https://github.com/mbenzidane17) | Chronologies et déplacements | Graphes temporels, Dijkstra |
| D4 | [Mohamet THIAM](https://github.com/mhtthiam11) | Comportements des personnages, moteur de jeu et interactions multijoueurs | Recherche sous contraintes, expectimax, appariement biparti |
| D5 | [Salah-Eddine BEKKARI](https://github.com/salahbekkaripro) | Moteur de déduction et explications | Recherche d'hypothèses, élimination de scénarios impossibles |

Les cinq membres participeront également aux tests, aux revues de code et à l'intégration.

## Planning prévisionnel

| Livraison | Date | Objectif |
| --- | --- | --- |
| R1 | 20 octobre 2026 | Dossier de lancement, architecture, équipe, scénarios, protocole IA et dépôt Git |
| v0.1.0 | 24 novembre 2026 | Première version fonctionnelle des deux modes ; une fonctionnalité majeure identifiable par étudiant |
| v0.2.0 | 8 décembre 2026 | Amélioration algorithmique, nouvelles fonctionnalités et conteneurisation ; une nouvelle fonctionnalité majeure identifiable par étudiant |
| v1.0.0 | 19 janvier 2027 | Troisième feature algorithmique par étudiant, stabilisation et soutenance |

Le [planning détaillé des livraisons](doc/equipe/RELEASES.md) précise les fonctionnalités de chacun, les tâches collectives et les critères de chaque version. Le dossier R1 reste archivé dans `doc/equipe/` ; les livraisons suivantes sont assemblées dans `doc/releases/` après intégration.

R1 et les identifiants développeurs sont dus le **20 octobre 2026 à 23 h 59**. Les devoirs R2, R3 et R4 affichent **12 h 50**, alors que le planning général mentionne 23 h 59 : l’équipe prévoit de déposer à l’heure la plus tôt et vérifiera les horaires des devoirs. Étape intermédiaire le **1er décembre 2026** ; transparents le **18 janvier 2027 à 23 h 59**, soutenance en séance le 19 janvier.

Chaque rendu est individuel et demande l’**URL du commit exact**. Premier état R1 publié : [commit `3f51020`](https://github.com/salahbekkaripro/MINDCRIME/commit/3f510204be40aec7ed44b90e1880e4603c6a38c2), tagué `v0.0.1`. Toute correction ultérieure doit être déposée avec son propre commit si elle est retenue pour le rendu. Le devoir des identifiants demande l’URL du profil GitHub. À la sortie de chaque séance, un commit et un tag SNAPSHOT sont attendus ; les livraisons seront figées avec les tags `v0.1.0`, `v0.2.0` et `v1.0.0`. Le commit et le tag initiaux sont conservés ; les corrections documentaires sont proposées par pull request.

Coefficients : R1 10 %, R2 20 %, R3 20 %, R4 25 %, R5 25 %. Le dossier est limité à quatre pages pour R1 ; il évoluera ensuite sans limite de pages pour R2/R3.

## Contribution D2 pour R2

Le joueur saisit une présence ou une absence ; le backend compare les déclarations accessibles et affiche les incompatibilités avec leurs références. L’algorithme est une propagation de contraintes unaires sur des domaines symboliques indexés, expliquée dans la [fiche F2](doc/membres/D2-yacine-ferdjallah/features/v0.1.0-F2-contradictions.md). Auteur et suspect concerné sont distincts. Les déplacements, la culpabilité et les groupes incompatibles minimaux sont hors périmètre.

Prérequis : Java 21 ou supérieur, Node 22.12+ et npm. Construire avec `npm --prefix frontend ci`, `npm --prefix frontend run build`, puis `sh backend/mvnw -B -ntp -f backend/pom.xml clean verify` (PowerShell : `.\backend\mvnw.cmd -B -ntp -f backend/pom.xml clean verify`). Exécuter `python scripts/qualite/rapport_r2.py` pour contrôler et résumer les rapports réels.

Démonstration D2 : compte `demo / mindcrime-demo`, Alicia Morel présente en cuisine le 24 novembre 2026 à 20:00:00 UTC, puis présente au jardin au même instant ; deux déclarations et une incompatibilité doivent apparaître. Les saisies restent conservées. Les [commandes détaillées](backend/README.md) et le [bilan R2 individuel](doc/membres/D2-yacine-ferdjallah/R2.md) distinguent mesures locales, CI distante, licence et référence de livraison encore attendues.

Le [bilan IA individuel renseigné par Yacine](doc/membres/D2-yacine-ferdjallah/part-ia.md) reprend les valeurs et justifications de son JSON D2. Ces estimations personnelles sont distinctes des mesures de couverture et des règles collectives du projet.

## Installation et exécution

Deux pages Releases regroupent les livraisons : [R1 — v0.0.1](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.0.1) et [R2 — v0.1.0](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.1.0), avec un seul PDF collectif chacune. Les correctifs [v0.0.2](https://github.com/salahbekkaripro/MINDCRIME/tree/v0.0.2) et [v0.1.1](https://github.com/salahbekkaripro/MINDCRIME/tree/v0.1.1) sont uniquement des tags, expliqués dans les notes du rendu concerné. Le lanceur et les sources corrigées sont téléchargeables depuis R2.

Sous Linux/Bash, prévoir un JDK 21 ou plus récent, Node.js et npm. Maven est fourni par le Wrapper du projet.
Depuis la racine :

```bash
./lancer.sh
```

Le script détecte un JDK 21+, prépare les dépendances si le lock a changé, construit
le frontend et reconstruit le JAR avec `clean package` sans exécuter les tests, puis sert l’application sur
http://127.0.0.1:8080/. Compte : `demo / mindcrime-demo`. Arrêt : Ctrl+C.
Les données restent dans `.data/lancement-main`, séparées des bases précédentes.
Utiliser `./lancer.sh --no-build` pour réutiliser le JAR ou `--port 8081` pour changer
le port. `./lancer.sh --help` donne les options. Le script ne modifie pas le Java
système et ne télécharge pas de JDK ; les téléchargements npm/Maven nécessitent
un accès réseau au premier build. Script préparé avec Codex à la demande de l’utilisateur.

Le [README backend](backend/README.md) décrit aussi les commandes manuelles et les limites du parcours commun. L’accueil relie génération, interrogatoires, témoignages, déplacements et déductions sur une même partie. Les anciens parcours autonomes restent accessibles depuis le menu dédié. Les données sont conservées sous `.data/`, ignoré par Git. Le compte reste un compte local de démonstration ; l’authentification multijoueur et Docker Compose ne sont pas implémentés.

Pour régénérer uniquement le dossier PDF, utiliser Python 3 et ReportLab (déjà disponible dans l'environnement de rédaction) :

```bash
make -C doc equipe
pdfinfo doc/equipe/dossier.pdf
```

Pour R1, `make -C doc equipe` compile `doc/equipe/dossier.md` en `doc/equipe/dossier.pdf`, régénère l’araignée et refuse une sortie qui ne contient pas exactement quatre pages A4. Après l'intégration des branches, `make -C doc release VERSION=vX.Y.Z` assemble les documents communs et individuels dans un dossier de release sans écraser une version existante. Python 3, ReportLab et GNU Make sont nécessaires.

## Mise en place et attendus du rendu R1

Le dossier couvre l’équipe de cinq étudiants et ses comptes développeurs, le projet et son caractère innovant, les scénarios d’usage, l’architecture front → API → back → BD, les frameworks envisagés, le protocole IA et l’URL du dépôt principal. Il est conservé en Markdown compilé en PDF dans `/doc` et devra être versionné puis actualisé avec chaque livraison. Un premier état R1 est publié au commit `3f51020`, tagué `v0.0.1` ; les corrections suivantes conservent cet historique.

La fiche pédagogique « Projet » **5E7MAPRO**, année **2026-2027**, transmise par l’équipe, vise un proof-of-concept livré en v1.0.0, un travail itératif, une architecture structurée, une chaîne CI/CD et une évaluation individuelle au sein du groupe. Son descriptif prévoit une autorisation possible de l’IA selon les règles du cours ; sa rubrique évaluation **interdit l’IA lors des évaluations**. Le protocole proposé ne vaut pas dérogation : les consignes propres à chaque livrable évalué encadrent l’assistance autorisée.

Le détail de la mise en place prévue et des responsabilités figure dans [ARCHITECTURE.md](doc/equipe/ARCHITECTURE.md). Le bilan collectif historique de R1 reste séparé des bilans individuels. Après chaque feature, le membre concerné met à jour son JSON avec des estimations justifiées ; les axes sans activité restent N/A. Lors d'une release, les cinq JSON sont copiés sans calculer de moyenne globale trompeuse.

## Documentation et protocole IA

- [Organisation de la documentation](doc/README.md)
- [Dossier collectif R1 — Markdown](doc/equipe/dossier.md) et [PDF A4](doc/equipe/dossier.pdf)
- [Protocole d'utilisation de l'IA](doc/equipe/AI_USAGE.md)
- [Plan des quinze features](doc/equipe/PLAN_FEATURES.md)
- [Livraisons, échéances et responsabilités](doc/equipe/RELEASES.md)
- [Espaces individuels](doc/membres) et [modèles](doc/modeles)

**Développement assisté par IA avec conception, revue et validation humaines systématiques.** Le guide autorise l’IA sans l’imposer. ChatGPT, Codex et GitHub Copilot sont envisagés pour proposer des solutions, générer du texte ou du code, aider au débogage et suggérer des tests. Les étudiants fournissent les idées, les contenus et les consignes, puis pilotent la génération. Ils relisent chaque proposition, corrigent, optimisent et peuvent coder des parties à la main. L’IA pourra aussi aider à concevoir et implémenter les algorithmes dans le périmètre autorisé ; les étudiants devront en maîtriser le fonctionnement, la complexité et les limites. Chaque contribution devra être comprise, revue, testée puis validée par des humains ; les usages significatifs seront documentés. Chaque étudiant devra pouvoir expliquer son code. Les algorithmes métier devront fonctionner en Java sans dépendance obligatoire à une API d'IA.

Ce protocole décrit l’organisation prévue de l’équipe. Aucun usage ne devra dépasser les autorisations pédagogiques applicables. Les badges D2 renvoient à une mesure locale datée et à son périmètre ; ils ne prouvent pas un succès GitHub Actions. La CI Java 21 de la branche D2 est vérifiée et liée dans le bilan R2 ; cela ne constitue pas encore une livraison commune. Le badge du tag commun indique une référence existante qui ne contient pas encore D2 ; il ne déclare pas la contribution livrée. La licence reste à définir collectivement.


## Parcours D5 — hypothèses expliquées

La contribution D5 ajoute `/deductions.html` aux parcours autonomes D1–D4. Le moteur
Java recherche les scénarios, conserve l’incertitude et explique les éliminations
avec les seuls indices visibles. Les analyses sont enregistrées par partie,
révision et visibilité. Le profil `demo` fournit des scénarios fictifs identifiés ;
les contrats de raccordement aux vraies parties restent à confirmer.
Voir la [fiche et les critères D5](doc/membres/D5-salah-eddine-bekkari/features/v0.1.0-F5-hypotheses-expliquees.md)
et le [bilan de contribution](doc/membres/D5-salah-eddine-bekkari/dossier.md).
