# Rapport d’intégration des PR vers develop — 30 novembre 2026

## Résultat de la simulation et suivi d’exécution

Les simulations locales sont réalisées dans l’ordre **#17 (D3), puis #18 (D4)**.
Les quatre contributions D1 à D4 cohabitent dans le serveur simulé. La correction
des preuves D4 fait partie de la proposition à relire. **L’utilisateur a autorisé la publication et les fusions. La PR #17 est fusionnée
au commit `37a9ae3` ; sa CI après fusion est réussie. La mise à jour de #18
est préparée contre ce develop.** Le suivi ci-dessous conserve les résultats de
simulation et précise les contrôles exigés avant la fusion de #18.

| PR | Auteur | Branche source | Fonctionnalités | Conflits résolus dans la simulation | Tests | Statut |
| --- | --- | --- | --- | --- | --- | --- |
| [#17](https://github.com/salahbekkaripro/MINDCRIME/pull/17) | Melissa — `mbenzidane17` | `melissa-D3` | Réseau, double Dijkstra, déplacement compatible/incompatible/non vérifiable, persistance et écran | `.gitignore`, `frontend/vite.config.ts` ; attentes des tests de migration | 99 tests à cette étape ; 118 dans l’assemblage final | Fusionnée vers develop : `37a9ae3`, CI après fusion réussie |
| [#18](https://github.com/salahbekkaripro/MINDCRIME/pull/18) | Mohamet — `mhtthiam11` | `feature/d4-interrogatoire-v2` | Interrogatoires, backtracking avec anticipation, persistance et écran | `frontend/src/main.tsx` ; positionnement de D4 sur la page D1 ; correction des preuves et de l’atomicité | 118 tests finaux, navigateur et HTTP réels | Mise à jour contre `37a9ae3`, correctifs testés ; CI et fusion à confirmer sur le SHA publié |

D1, développé par `MohamedBoughmadi` sur `mohamed_boughmadi`, est déjà présent dans
le dernier develop : ses commits ont été repris avec la contribution D2. La PR
[#16](https://github.com/salahbekkaripro/MINDCRIME/pull/16), de Yacine
(`yaciiine78`, `yacine_ferdjallah`), est déjà fusionnée le 30 novembre au commit
`18e1a6d`. Elle apporte les contradictions et leur cohabitation avec D1. Elle
n’est pas refusionnée. La PR #10 D4 est fermée sans fusion ; #18 est la proposition
actuelle. Les PR ayant main pour destination sont hors de la sélection.

## État initial et références figées

- Dépôt : `salahbekkaripro/MINDCRIME`, remote origin HTTPS confirmé.
- Copie principale : branche locale `develop`, commit `a1b28ad`, fichiers non suivis
  `.data/`, `backend/`, `frontend/`. Ils sont conservés. Aucun déplacement ou nettoyage.
- Le stash D5 antérieur `stash@{0}` est conservé et n’est pas appliqué.
- `git fetch origin` a récupéré `develop` à
  `18e1a6dd9cf7736c7cc2f079de838e010dc367a0`.
- PR #17 : `6044a5a6116d91d7bb603428832fb56234b21977`.
  Ses commits spécifiques incluent `e544a5d`, le merge déjà présent `78498f7`
  et la feature `6044a5a`. L’état publié reste conflictuel ; aucune résolution
  locale antérieure n’est supposée publiée. Son historique est préservé.
- PR #18 : `505886a5ea8c8d6fdca90e9c462277c2ae07572d` ; commits D4
  `dac5e09` et `505886a`, attribution Mohamet conservée.
- main distant est à `c8e934fa158511da38cbb2c501095f243c1f2708`.
  Aucun checkout, commit, push ou merge sur main.
- Worktree d’intégration : `/tmp/mindcrime-integration-20261130`, branche
  `integration/simulation-develop-20261130` créée depuis origin/develop.
  Worktree témoin détaché : `/tmp/mindcrime-baseline-20261130`.
- Identité configurée examinée avant les commits locaux : `salahbekkaripro` ;
  aucune modification de l’identité Git. Les commits locaux de simulation gardent
  les parents des branches étudiantes ; ils ne seront pas poussés sur develop.

Les références doivent être relues au moment de l’intégration réelle. Un changement
de SHA source ou de develop impose une nouvelle vérification du delta.

## Architecture et ordre retenu

Socle effectif : Java 21, Spring Boot **3.5.0**, Maven Wrapper 3.3.4/Maven 3.9.11,
React 19.1, TypeScript 5.8.3 et Vite 6.4.6. Les descriptions historiques du lancement
ne remplacent pas les fichiers de build. Les dépendances et le lock npm existants
ne sont pas mis à jour. Les moteurs restent Java pur, séparés des contrôleurs,
cas d’utilisation et adaptateurs de stockage.

D1 utilise JPA et les identifiants texte de `partie`. D2 utilise JDBC, ses dossiers
UUID et des droits Basic/CSRF spécifiques. D3 et D4 s’appuient sur la table `partie`
de D1, avec leurs propres tables. Aucun endpoint dupliqué ni classe homonyme
incompatible n’a été identifié entre ces contributions.

**#17 avant #18** : D3 complète d’abord le socle et le build multipage, puis D4
rejoint le point d’entrée D1 effectivement déplacé par D2. D4 n’exige pas D3 à
l’exécution : son plan est autonome. Cet ordre réduit les modifications simultanées
de navigation et permet de vérifier successivement 70, 99 puis 118 tests.

Les parcours restent autonomes selon leurs contrats de cette version. D4 utilise
son scénario écrit à la main et une partie distincte de l’enquête affichée par D1.
Les noms de lieux, les minutes D4, les heures D3 et les Instant/UUID D2 ne sont pas
convertis implicitement. Une partie entièrement unifiée entre les quatre domaines
n’est pas créée par cette intégration.

## Conflits et corrections proposées

| Fichiers | Problème constaté | Résolution locale |
| --- | --- | --- |
| `.gitignore` | Ajouts concurrents | Union des exclusions, conservation de `.data`, des builds, de node_modules, de tsbuildinfo et ajout de `.DS_Store`, sans doublon `.idea` |
| `frontend/vite.config.ts` | D3 remplaçait le build D1/D2 et omettait le proxy | Trois entrées : `index.html` D2, `generation.html` D1/D4, `chronologies.html` D3 ; port 5173 et proxy `/api` vers 127.0.0.1:8080 |
| `frontend/src/main.tsx` | D4 utilisait encore l’ancien point d’entrée D1 devenu l’accueil D2 | Accueil D2 conservé ; montage de D4 sous D1 dans `generation-main.tsx`, ancre `#interrogatoire` ; navigation dans les trois pages |
| `MigrationsCommunesTest.java` | Les tests historiques attendaient exactement une migration nouvelle | Actualisation des nombres, conservation des assertions sur données historiques et idempotence ; test supplémentaire d’une base D1/D2/D3 recevant D4 hors ordre |
| `.github/workflows/ci.yml` | Le checkout forçait le SHA source, donc ne testait pas la fusion proposée | Checkout GitHub par défaut de l’arbre de fusion PR ; nom de job commun ; artefact identifié par le SHA réellement vérifié |
| Port D4, cas d’utilisation et `DeclarationRepositoryAdapter.java` | Perte des preuves entre requêtes, lecture/calcul/écriture non atomiques | Preuves cumulées en BD ; transaction Spring et verrou de ligne par partie couvrant lecture, révélation, sélection et sauvegarde |
| `V2026113001__d4_preuves_revelees.sql` | Aucune table ne conservait les preuves révélées | Migration additive avec clé composée et référence à `partie` ; V1, V4 et migrations D2/D3 conservées octet pour octet |
| `Interrogatoire.tsx` | Une preuve déjà transmise pouvait être décochée dans la session | Désélection désactivée après transmission et indication de conservation côté serveur |
| Tests de cohabitation et de transactions | Ces garanties communes n’étaient pas vérifiées | Coexistence D1/D3/D4 ; preuve omise, isolation entre parties, huit questions concurrentes, rollback JDBC/JPA |

Reproduction du défaut D4 avant correction : révéler P2 en interrogeant Paul à
20h30, puis l’interroger à 21h00 sans renvoyer P2. L’API répondait **Cuisine**,
incompatible avec P2 au Salon à 21h15 (20 minutes de trajet pour 15 disponibles).
Après correction, elle répond **Hall**, y compris après arrêt et redémarrage du
serveur avec les mêmes bases H2 et PostgreSQL. L’algorithme de sélection n’est pas modifié.

Le premier essai D3 a échoué sur les deux attentes historiques de nombre de
migrations (1 attendu, 2 appliquées), et a conduit aux ajustements décrits. Les
nouveaux tests ont aussi été corrigés pour distinguer les migrations SQL du marqueur
de création de schéma Flyway et pour simuler une exception métier non traduite par
le proxy Repository Spring. Les tests restent actifs ; aucune option de contournement
ou désactivation n’est ajoutée au build final.

## Vérifications réellement exécutées

Environnement local : Temurin **21.0.13.1+2** téléchargé dans /tmp avec checksum
SHA-256 contrôlé, sans changement du Java système ; Node **20.19.6**, npm **10.8.2**.
La CI utilise Java 21 et Node 22.13.1 ; cette version exacte de Node n’a pas été
rejouée localement. Le JAVA_HOME initial pointait vers un JBR absent et le Java
système était 17 ; les commandes Maven ont reçu un JAVA_HOME de processus explicite.

| Vérification | Résultat observé |
| --- | --- |
| develop témoin : `npm ci`, `npm run build`, Maven `clean verify` | 70 tests, 0 échec/erreur/ignoré ; build frontend réussi |
| Après #17 : build frontend et Maven `verify` | 99 tests, 0 échec/erreur/ignoré ; trois pages produites |
| Après #18 et corrections : build frontend, Maven `clean verify` puis `verify` après correction du test de rollback | Dernière exécution : **118 tests, 0 échec/erreur/ignoré** ; JAR serveur produit ; TypeScript et Vite réussis |
| `scripts/qualite/rapport_r2.py` | 118 tests ; D2 84,97 % lignes et 74,51 % branches ; 0 violation Checkstyle D2 ; ce périmètre ne représente pas la qualité de tous les domaines |
| `npm ls --all --omit=optional`, Maven `dependency:tree`, `help:effective-pom` | Commandes réussies ; pas de mise à jour des manifests ni du lock ; ce n’est pas un audit exhaustif de vulnérabilités |
| JAR H2 disque, port 18081 | **27 contrôles HTTP** réussis : pages, D1, trois statuts D3, D4, D2 Basic/CSRF, erreurs 400/401/403/404, preuves permanentes ; enquête et déplacement créés avant D4 conservés après mise à niveau |
| JAR PostgreSQL réel **14**, port 18082, cluster privé sur 15432 | **25 contrôles HTTP** réussis, parcours D1 à D4 et cinq migrations appliquées ; profil `demo,postgres` avec référentiel de démonstration |
| Arrêt/redémarrage H2 et PostgreSQL | Preuve P2 stockée avant arrêt, omise dans la première question à 21h00 après reprise : Hall sur les deux bases ; preuve réellement conservée, sans déclaration préalable à cet instant |
| Chromium via Playwright | D2 : saisies et conflits conformes à l’API ; D1 : seed 42, cinq suspects, relecture identique ; D4 : Paul/P2/Hall, historique et preuve désactivée ; D3 : trois statuts et historique |
| Navigateur, pages à 1440 px et 390 px | Aucune exception JavaScript ni réponse API ≥400 pendant le parcours nominal ; navigation et captures inspectées ; largeur de document 390 px sur les trois pages mobiles |
| Vite 5173 → backend 8080 | Trois pages accessibles, deux lectures API et POST création de partie relayés avec succès |
| Workflow YAML | Syntaxe et structure lues, événements, permissions contents:read et checkout de fusion contrôlés ; commandes principales rejouées localement |
| Git | Aucun fichier supprimé par la simulation, aucun marqueur de conflit restant, `git diff --check` réussi |

Les 118 tests comprennent tous les 70 tests du socle, les 29 D3, les 14 D4 et
cinq nouveaux tests d’intégration/migration/transactions. Les tests de permutations
et graphes ne sont pas artificiellement comptés comme des tests JUnit distincts.

## Préservation et traçabilité

Comparaison du contenu avec les sources figées :

- 92 fichiers de production D1/D2 contrôlés : aucun manquant ; seuls les deux
  points d’entrée frontend sont adaptés pour navigation et montage D4.
- 39 fichiers ajoutés D3 (sources et tests) contrôlés : aucun manquant ; seul le
  point d’entrée frontend D3 reçoit la navigation commune.
- 27 fichiers ajoutés D4 (sources et tests) contrôlés : aucun manquant ; les trois
  fichiers Java de port/cas d’utilisation/adaptateur et le composant frontend sont
  adaptés pour la correction des preuves. Les moteurs sont identiques aux originaux.
- Migrations publiées conservées. Aucun `pom.xml`, `package.json` ou lock npm
  modifié par la simulation. Le PDF R1, ses sources et les tags ne sont pas modifiés.
- Les dix axes et les estimations des bilans individuels sont conservés tels que
  proposés par leurs auteurs ; aucun taux IA n’est inventé pour les correctifs.

Usage IA : Codex a réalisé l’analyse, les résolutions, les correctifs ciblés D4,
les nouveaux tests, les scripts de contrôle et la rédaction de ce rapport sur
instruction de l’utilisateur. Les vérifications automatiques sont celles décrites
ci-dessus. Aucune relecture ou approbation humaine supplémentaire n’est revendiquée.
Les auteurs et commits étudiants restent présents dans les parents des merges locaux.

Les journaux, scripts, JSON et captures sont conservés hors Git dans
`/tmp/mindcrime-integration-audit/` : `baseline-maven.log`, `d3-maven-initial.log`,
`d3-maven.log`, `final-maven.log`, `final-frontend.log`, `contributions.json`,
`tests-final.json`, `http-18081.json`, `http-18082.json`, `ui-results.json`,
`proxy-results.json`, `restart-results.json` et captures PNG. Les rapports Maven
complets restent dans `backend/target/`, ignoré. Ces preuves temporaires doivent
être archivées si elles sont nécessaires au rendu ; elles ne constituent pas un
résultat GitHub Actions publié.

## CI/CD, permissions et limites restantes

- CI distante de develop `18e1a6d` : **success**, [run 46424251780](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46424251780).
- Aucun check sur les SHA source examinés de #17 et #18. Les corrections et le
  checkout de fusion proposés doivent encore être publiés et vérifiés par Actions.
- Les règles actives de develop, lues via l’API publique, imposent une PR et
  **une approbation**, annulent les approbations après nouveau commit, exigent la
  résolution des discussions, interdisent suppression et force push. La liste des
  checks obligatoires est vide ; cela ne dispense pas des vérifications demandées.
  Les méthodes autorisées incluent merge. Aucun contournement n’est utilisé.
- Aucune revue GitHub sur les deux PR dans l’état lu. Une validation dans le chat
  ne remplace pas une approbation humaine réellement déposée dans GitHub.
- La CLI était non authentifiée. La première tentative de connexion navigateur
  a expiré (`expired_token`) malgré la confirmation reçue dans le chat ; une
  seconde tentative a été lancée. Les droits effectifs du compte et d’écriture des
  branches restent à confirmer après connexion, sans afficher de jeton.
- Aucun Dockerfile/Compose n’existe dans develop ni dans les apports des deux PR.
  Docker 29.1.3 est installé ; le socket est inaccessible à l’utilisateur courant.
  `docker-compose` est disponible, mais aucun build/démarrage de conteneur n’a pu
  être exécuté. Aucun droit système n’est modifié. Aucun déploiement n’est réalisé.
- PostgreSQL **17** cible non exécuté ; seuls H2 et PostgreSQL **14** réel sont
  vérifiés. Le profil postgres seul attend un référentiel/compte configuré ; le
  test utilise explicitement demo,postgres et des comptes locaux fictifs.
- Les révélations D4 antérieures au correctif n’étaient pas enregistrées : elles
  doivent être renvoyées lors de la reprise d’une ancienne partie. Les déclarations
  et les autres données sont préservées, aucune information historique n’est inventée.
- La démonstration locale n’est pas une validation de sécurité ou de charge de
  production. Les routes D1/D3/D4 conservent leur contrat public local ; seul D2
  utilise actuellement Basic/CSRF. Aucun système multijoueur partagé n’est ajouté.

## Procédure d’exécution autorisée

L’accord explicite de l’utilisateur a été reçu. Avec les permissions et approbations
réelles, la procédure retenue est : mettre à jour la branche existante de #17 avec le develop courant et
les corrections de l’étape D3 ; tester et pousser sur **melissa-D3** ; attendre
la CI, l’approbation humaine et la résolution des discussions ; fusionner #17 par
merge commit. Récupérer ensuite le nouveau develop, rapprocher la branche existante
**feature/d4-interrogatoire-v2** et appliquer les corrections D4 proposées ici ;
retester, pousser, attendre CI et nouvelle approbation, puis fusionner #18 par
merge commit. Vérifier develop après chaque fusion et arrêter en cas d’échec.

Aucun push direct sur develop, aucune nouvelle PR, suppression de branche ou
réécriture d’historique. Les correctifs sont publiés après les vérifications prévues, sur les branches
sources existantes. main reste hors des opérations.


## Exécution après autorisation

La source de #17 a été mise à jour sans force push au commit `3e4fc72`,
parents `6044a5a` et `18e1a6d`, arbre identique à la simulation D3 `115456b`.
Le build frontend et Maven clean verify ont été rejoués : 99 tests réussis.
Les CI [source](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46430403209)
et [fusion proposée](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46430417319)
ont réussi. Le journal CI confirme 99 tests, aucun échec/erreur/ignoré et aucune
violation Checkstyle D2.

L’utilisateur a ensuite demandé explicitement à Codex de déposer l’approbation
GitHub depuis son compte. La [revue #17](https://github.com/salahbekkaripro/MINDCRIME/pull/17#pullrequestreview-6113374656)
identifie sa nature automatisée et ses vérifications ; aucune relecture humaine
supplémentaire n’est affirmée. GitHub a confirmé APPROVED et CLEAN. La fusion
normale par merge commit, sans --admin ni changement des règles, a produit
`37a9ae3442b531f75c80ebeaab8d61da1e4d86b5`.
La [CI develop après #17](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46432917173)
a réussi, et son arbre est identique à celui testé avant fusion.

La branche de #18 est rapprochée de ce develop dans un worktree isolé.
Le conflit du point d’entrée frontend est résolu selon la simulation. Le contenu
applicatif et les tests restent identiques à la simulation finale `17ce648` ; les
correctifs D4 de preuve permanente, transaction et migration additive sont repris.
La publication conserve `505886a` et `37a9ae3` comme parents du merge source.
Le build frontend et les 118 tests ont réussi sur ce contenu avant push ; les CI source
et de fusion proposée sont attendues avant l’approbation automatisée expressément
autorisée et la fusion normale de #18. Aucun nouveau commit de code ne doit être
ajouté entre les contrôles, l’approbation et la fusion sans nouvelle vérification.

La documentation décrit la préparation de #18 ; le SHA de fusion effectif et le
résultat de la CI finale seront vérifiés et transmis après intégration. Aucun tag,
aucune branche n’est supprimé et main reste inchangé. Les fichiers non suivis et
le stash D5 de la copie principale sont préservés.
