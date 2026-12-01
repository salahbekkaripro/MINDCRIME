# MINDCRIME

**Un jeu d’enquête où chaque déduction doit pouvoir s’expliquer.**

Une scène de crime, plusieurs suspects, des témoignages qui ne concordent pas
toujours. À vous de confronter les indices et les horaires pour comprendre qui
pouvait être sur place. Les moteurs Java vérifient les contradictions, les
trajets et les hypothèses, puis expliquent leurs conclusions.

Projet réalisé par cinq étudiants en **M1 MIAGE Apprentissage à l’Université
Paris Nanterre**.

[![CI applicative — main](https://github.com/salahbekkaripro/MINDCRIME/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/salahbekkaripro/MINDCRIME/actions/workflows/ci.yml?query=branch%3Amain)
[![Documentation — main](https://github.com/salahbekkaripro/MINDCRIME/actions/workflows/pages.yml/badge.svg?branch=main)](https://github.com/salahbekkaripro/MINDCRIME/actions/workflows/pages.yml?query=branch%3Amain)

[Site documentaire](https://salahbekkaripro.github.io/MINDCRIME/) ·
[Rapport collectif R2](doc/rendus/R2-premieres-fonctionnalites/rapport.pdf) ·
[Téléchargements](https://github.com/salahbekkaripro/MINDCRIME/releases) ·
[Toute la documentation](doc/README.md)

## Essayer l’application

L’application s’ouvre sur **http://127.0.0.1:8080/**.
Le compte de démonstration est **`demo` / `mindcrime-demo`**.
Choisir l’une des méthodes suivantes.

### Sur votre poste, avec le script

Prérequis : **Linux/Bash, JDK 21 ou plus récent, Node.js 22.12+ et npm**.
Maven est fourni par le projet. Depuis la racine du dépôt :

```bash
./lancer.sh
```

Le script installe les dépendances nécessaires, construit le frontend et le
backend sans exécuter les tests, puis démarre le serveur. Le premier lancement
nécessite un accès Internet. **Ctrl+C** arrête l’application ; les enquêtes
restent dans `.data/lancement-main`.

Pour réutiliser le JAR déjà construit ou choisir un autre port :

```bash
./lancer.sh --no-build
./lancer.sh --port 8081
```

Les options sont expliquées par `./lancer.sh --help`. Pour les commandes
manuelles et Windows, voir le [guide backend](backend/README.md).

### Avec Docker

Prérequis : **Docker avec Compose et Buildx**. Java et Node.js sont fournis par
les images. Depuis la racine :

```bash
docker compose up --build
```

Les données restent dans un volume Docker, séparé de celles du script local.
Pour arrêter : **Ctrl+C**, puis `docker compose down` ; le volume est conservé.
Si le port 8080 est occupé, sous Linux/Bash :

```bash
MINDCRIME_PORT=8081 docker compose up --build
```

Ouvrir alors http://127.0.0.1:8081/. Si votre installation fournit la commande
`docker-compose`, l’utiliser à la place de `docker compose`.

**État de cette configuration :** Compose est validé, mais la construction et le
démarrage du conteneur restent à vérifier sur un poste ayant accès au moteur
Docker. Les [instructions Docker](doc/equipe/DOCKER.md) détaillent le fonctionnement.

### Avec le JAR d’une version publiée

Avec Java 21 ou plus récent, télécharger `mindcrime.jar` depuis la
[release R2](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.1.3),
puis lancer dans le dossier du fichier :

```bash
java -jar mindcrime.jar --spring.profiles.active=demo
```

Cette méthode exécute la version livrée dans R2. Les changements ultérieurs de
`develop` sont disponibles dans les sources de la branche.

## Une première enquête

1. Ouvrir une session avec le compte de démonstration.
2. Cliquer sur **Nouvelle enquête** et consulter les suspects et les indices.
3. Dans **Interrogatoires**, demander à un suspect où il se trouvait à un horaire donné.
4. Confronter les témoignages et vérifier si les déplacements sont possibles.
5. Consulter les déductions : suspects encore possibles, éliminations expliquées
   et informations qui manquent pour conclure.

Les étapes partagent le même dossier. L’adresse de la page permet de reprendre
une enquête après connexion. Les écrans autonomes des différents modules restent
accessibles depuis l’accueil.

Pour préparer une présentation, suivre le [guide de démonstration en cinq minutes](doc/equipe/DEMONSTRATION.md).

## Cinq contributions qui se complètent

| Domaine | Membre | Rôle dans l’enquête |
| --- | --- | --- |
| [D1 — Génération](doc/membres/D1-mohamed-boughmadi/dossier.md) | [Mohamed BOUGHMADI](https://github.com/MohamedBoughmadi) | Générer les enquêtes et sélectionner des indices permettant une solution unique. |
| [D2 — Contraintes](doc/membres/D2-yacine-ferdjallah/dossier.md) | [Yacine FERDJALLAH](https://github.com/yaciiine78) | Repérer les témoignages incompatibles et retrouver les faits qui se contredisent. |
| [D3 — Chronologies](doc/membres/D3-melissa-benzidane/dossier.md) | [Melissa BENZIDANE](https://github.com/mbenzidane17) | Calculer les trajets et vérifier la faisabilité des déplacements. |
| [D4 — Interrogatoires](doc/membres/D4-mohamet-thiam/dossier.md) | [Mohamet THIAM](https://github.com/mhtthiam11) | Choisir les réponses des suspects en respectant les contraintes de leur situation. |
| [D5 — Déductions](doc/membres/D5-salah-eddine-bekkari/dossier.md) | [Salah-Eddine BEKKARI](https://github.com/salahbekkaripro) | Explorer les hypothèses, écarter celles qui sont impossibles et expliquer pourquoi. |

Chaque dossier présente l’algorithme, ses limites et sa réalisation du stockage
jusqu’à l’interface. L’intégration, les tests, la documentation et Docker sont
des activités communes à l’équipe.

## Ce qui reste à compléter

La version actuelle est une démonstration locale à compte unique. Le parcours
commun relie les cinq modules ; sa vérification complète de bout en bout reste
à effectuer. Les tests existants ne suffisent pas à déclarer ce parcours validé.

Le mode **Alibi**, où les joueurs incarneront les suspects, et la gestion réelle
de plusieurs joueurs restent des objectifs. Dans le parcours commun actuel,
D5 fait varier le suspect ; le lieu et l’heure du crime sont fixés. Une analyse
incomplète est signalée comme telle et ne prouve pas l’unicité d’un coupable.

Les contrats et limites des raccordements sont détaillés dans
[le document d’intégration](doc/equipe/INTEGRATION_PARCOURS.md).

## Comment le projet est construit

| Élément | Technologie et rôle |
| --- | --- |
| Interface | React 19, TypeScript et Vite ; affiche les données et appelle l’API. |
| Serveur | Java 21 et Spring Boot 3.5 ; API REST et orchestration des parcours. |
| Raisonnement | Moteurs Java séparés de Spring et de la persistance. |
| Stockage | H2 sur disque pour la démonstration, schéma versionné par Flyway ; profil PostgreSQL disponible, à vérifier dans son environnement cible. |

```text
backend/       API, cas d’utilisation, moteurs Java, persistance et tests
frontend/      écrans React et appels au serveur
lancer.sh      construction et lancement local
Dockerfile     construction de l’image de l’application
compose.yaml   lancement Docker et volume de données
doc/           rapports, contributions, contrats et bilans IA
site/          sources du site documentaire GitHub Pages
```

Le build Vite est intégré au JAR : une seule application sert les pages et
l’API. Les détails techniques sont dans le [guide backend](backend/README.md)
et la [documentation d’architecture](doc/equipe/ARCHITECTURE.md).

## Rapports et versions

| Rendu | Contenu | Rapport | Release |
| --- | --- | --- | --- |
| R1 | Présentation du projet, équipe et conception initiale. | [PDF](doc/rendus/R1-lancement/rapport.pdf) | [v0.0.1](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.0.1) |
| R2 | Contributions des cinq membres, intégration et bilan collectif. | [PDF](doc/rendus/R2-premieres-fonctionnalites/rapport.pdf) | [R2 · v0.1.3](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.1.3) |

**Un rendu correspond à une release et à un PDF collectif de référence.**
Les correctifs `v0.0.2`, `v0.1.1`, `v0.1.2` et `v0.1.3` restent rattachés à R1 ou R2, sans créer de rendu supplémentaire. Le tag initial de R2 reste `v0.1.0` ; sa page de release suit le correctif courant `v0.1.3`. Le JAR et l’archive contenant `lancer.sh` se trouvent dans la release R2.
Les rapports publiés conservent leur état historique ; les dossiers sources
peuvent ensuite évoluer avec le travail de l’équipe.

Le [sommaire documentaire](doc/README.md) donne accès aux annexes, aux fiches
individuelles et aux [prochaines livraisons](doc/equipe/RELEASES.md).

## Travailler sur MINDCRIME

`develop` sert à intégrer les contributions ; `main` porte les versions publiées.
Les changements communs passent par des pull requests. Les
[consignes de contribution](CONTRIBUTING.md) précisent la démarche.

Les workflows [CI applicative](.github/workflows/ci.yml) et
[documentation](.github/workflows/pages.yml) vérifient respectivement le build,
les tests et contrôles backend, puis les rapports et le site. Le workflow
documentaire publie GitHub Pages depuis `main` lorsque ses conditions sont réunies.
Les commandes de lancement ci-dessus ne remplacent pas ces vérifications.

Le projet utilise une assistance IA dont les usages sont décrits dans les bilans
individuels et le [protocole commun](doc/equipe/AI_USAGE.md). Les estimations
annoncent leur méthode et leurs limites ; les revues humaines restant à faire
ne sont pas présentées comme accomplies.
