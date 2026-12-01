# Lancer MINDCRIME avec Docker

Une **image** regroupe l'application et Java. Un **conteneur** est une instance
lancée de cette image. **Compose** décrit sa construction, son port et son volume
de données dans `compose.yaml`.

## Démarrer

Installer Docker avec Compose et Buildx, ou Docker Desktop, puis vérifier :

```bash
docker info
docker compose version
docker buildx version
```

Depuis la racine du dépôt :

```bash
docker compose up --build
```

Ouvrir **http://127.0.0.1:8080/**. Compte local : **demo / mindcrime-demo**.
Le premier build télécharge les images et les dépendances ; il demande un accès
réseau. Java, Maven et Node.js sont fournis par les images, sans installation
sur le poste hôte. Le terminal affiche les journaux ; Ctrl+C arrête le service.

Si Compose est installé sous la commande autonome `docker-compose`, remplacer
`docker compose` par `docker-compose` dans les commandes de cette page. Buildx et
l'accès au moteur Docker restent nécessaires à la construction.

Si le lanceur local occupe déjà le port 8080, choisir un autre port sous Linux/Bash :

```bash
MINDCRIME_PORT=8081 docker compose up --build
```

Puis ouvrir http://127.0.0.1:8081/. Les API utilisent la même adresse que la page ;
le navigateur n'a pas besoin de connaître une adresse interne de conteneur.

## Arrêter et reprendre

Pour démarrer en arrière-plan, suivre les journaux puis arrêter :

```bash
docker compose up --build -d
docker compose logs -f app
docker compose down
```

Les données H2 restent dans le volume nommé `mindcrime-data` de ce projet Compose.
Elles sont séparées des fichiers `.data/` du lanceur local. `down` conserve ce
volume ; `up` le réutilise. Ne pas ajouter `--volumes` si l'on souhaite garder
les enquêtes enregistrées. Conserver le même nom de projet Compose pour reprendre
les mêmes données.

## Ce que construit le Dockerfile

1. Node 22 installe le lock npm et construit les cinq pages React/TypeScript/Vite.
2. Maven 3.9.11 avec Java 21 construit le JAR, frontend inclus, avec
   `clean package -DskipTests`. Cette commande ne lance pas les tests ni la phase
   qualité `verify` ; le workflow CI du dépôt reste inchangé.
3. L'image finale utilise uniquement le JRE 21 et le JAR. Le processus s'exécute
   avec l'UID/GID 10001 et écrit sa base dans `/app/.data`.

Le serveur écoute sur `0.0.0.0` dans le conteneur ; Compose publie uniquement
`127.0.0.1` sur le poste. Le profil `demo` et la base H2 existants sont réutilisés.
Aucun conteneur PostgreSQL ni nouveau mécanisme de comptes n'est ajouté.
Les fichiers `.env`, les configurations Maven personnelles, les données locales,
les JDK et les résultats de build sont exclus du contexte de construction.
Les images officielles sont fixées par empreinte multiarchitecture ; leur mise à
jour devra être volontaire. Le JAR conserve sa version Maven `0.1.0-SNAPSHOT`.

## Vérifications et limites — 1er décembre 2026

- Images Node, Maven et Temurin : références résolues dans le registre officiel,
  avec manifestes Linux amd64 et arm64.
- Configuration Compose : validée avec la commande autonome disponible sur le
  poste, pour le port par défaut et le port 8081.
- Construction et démarrage du conteneur : **non exécutés**. Le compte courant
  reçoit `permission denied` sur `/var/run/docker.sock` ; les sous-commandes
  `docker compose` et `docker buildx` ne sont pas disponibles dans le CLI courant.
- Aucun test applicatif, test d'intégration ou contrôle qualité relancé. La
  validation complète du parcours commun reste celle documentée par le projet.

Un refus d'accès au socket doit être résolu dans l'installation Docker du poste ;
ces fichiers ne modifient ni les groupes de l'utilisateur ni les droits du socket.
Aucune image n'est publiée dans un registre par cette configuration.

Configuration et documentation préparées avec Codex à la demande de l'utilisateur.
Ce travail est commun à l'application, sans attribution exclusive à D5.

Références : [construction en plusieurs étapes](https://docs.docker.com/build/building/multi-stage/),
[volumes persistants](https://docs.docker.com/engine/storage/volumes/),
[configuration Compose](https://docs.docker.com/reference/compose-file/).
