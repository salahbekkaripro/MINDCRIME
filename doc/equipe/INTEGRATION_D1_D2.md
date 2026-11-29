# Cohabitation D1/D2 et respect des contributions individuelles

## État courant — 29 novembre 2026

D2 part de son commit publié [`7f3b626`](https://github.com/salahbekkaripro/MINDCRIME/commit/7f3b626c2602151cf946986a5e8e99d80b5f3270). D1 est repris de `main` au commit [`c8e934f`](https://github.com/salahbekkaripro/MINDCRIME/commit/c8e934fa158511da38cbb2c501095f243c1f2708), qui contient le dernier commit de Mohamed observé, [`0513f4b`](https://github.com/salahbekkaripro/MINDCRIME/commit/0513f4b). Les 48 fichiers D1 vérifiés (moteur, modèles, application, persistance, API, tests, migration, frontend et contribution documentaire) sont identiques au contenu GitHub, hors représentation CRLF/LF éventuelle. Leur reprise ne transfère pas leur paternité à Yacine.

À la demande de Yacine de préserver les notes individuelles, les adaptations précédemment réalisées dans les fichiers D1 ont été retirées. Les changements nécessaires sont portés par D2 ou par des fichiers communs. Aucun fichier de la branche distante de Mohamed n'est modifié.

## Adaptations communes et D2

| Point | État final |
| --- | --- |
| Serveur | D2 est adapté à Spring Boot 3.5.0, déjà présent dans `main`. Les tests D1 restent originaux, avec Jackson 2. Le Wrapper Maven est conservé. |
| Base locale | JDBC D2 et JPA D1 partagent le DataSource. H2 2.4.240 et Flyway 11.14.1 restent fixés pour préserver les anciennes bases D2 ; Hibernate valide les tables D1. |
| Migrations | Recherche récursive dans `db/migration`, avec mode hors ordre pour ajouter la V1 D1 après V2026112401 D2. Aucun SQL publié n'est réécrit ou renuméroté. |
| Erreurs | Le gestionnaire D1 reste inchangé. L'advice D2, limité à son contrôleur et prioritaire, conserve les validations D2 en 422 et les requêtes illisibles en 400. |
| Accès | Les routes D2 conservent Basic/CSRF et leurs filtres de visibilité. Le filtre D2 ne s'applique plus aux routes de génération D1 : elles conservent leur contrat public local d'origine. Ce compte de démonstration ne constitue pas un système multijoueur. |
| Frontend | React 19 commun, deux entrées Vite : `/` pour D2, `/generation.html` pour D1. Chaque page charge ses styles propres ; le CSS D1 n'est plus préfixé/modifié. Les composants, types et appels API D1 restent originaux. |
| URL D1 | La variable publique `VITE_API_URL` vide, dans `.env`, utilise la même origine ou le proxy Vite sans réécrire son client. Aucun secret n'y figure. |
| Tests | Surefire donne une base mémoire aux tests Spring sans URL explicite ; les tests ne chargent pas la base personnelle `.data/mindcrime.mv.db`. |

La navigation entre pages réinitialise leur état frontend en mémoire. Les enquêtes et témoignages sauvegardés restent en base. Aucune promesse de conservation d'un formulaire non soumis entre pages n'est faite.

## Frontières métier et contrats attendus

Les deux fonctionnalités restent autonomes, conformément au dossier R1 fourni. D1 génère une enquête sans sortie D2 ; D2 analyse ses témoignages sans sortie D1/D3/D5. Les moteurs Java restent inchangés.

| Objet | D1 | D2 | Limite |
| --- | --- | --- | --- |
| Partie | Texte `PARTIE-…`, table `partie` | Dossier UUID, tables `d2_*` | Pas d'identité implicite entre les deux. |
| Suspects et lieux | Identifiants locaux `S1`, `L1`, etc. | UUID rattachés au dossier | Aucun rapprochement automatique par nom ou numéro. |
| Temps | Créneau ordonné, par exemple `20h`, sans date | Instant UTC à la seconde | Une date et une référence communes sont nécessaires pour convertir. |
| Résultat | Enquête visible, sans coupable ni positions cachées | Conflits et sources accessibles au lecteur | Aucun transfert de donnée cachée entre les modules. |

Une passerelle future doit convenir des correspondances avec D1/D4, du temps avec D3 et des résultats avec D5. Aucun accord de l'équipe sur ces contrats n'est déclaré obtenu. L'orchestration commune de l'architecture reste une cible optionnelle pour les futures intégrations, pas une dépendance obligatoire des démonstrations initiales.

La V1 D1 et la V2026112401 D2 sont publiées : les conserver même si le commentaire historique de création D2 indique encore « jamais publiée ». Les prochaines migrations devront être coordonnées ; ne pas effacer l'historique pour résoudre une divergence.

## Vérifications et R2

Build TypeScript/Vite réussi, puis Maven `clean verify` : **70 tests, zéro échec, zéro erreur, aucun ignoré**, avec les dix tests D1 inchangés. Deux tests de migration sur disque vérifient la conservation des données en ajoutant chaque module à la base de l'autre ; deux tests HTTP vérifient leur cohabitation et leurs erreurs propres. L'ajout de deux témoignages D2 contradictoires laisse l'enquête D1 inchangée.

Le JAR final a été parcouru dans le navigateur intégré sur une base séparée : génération D1 originale avec seed 42/cinq suspects, puis D2 avec deux présences d'Alicia Morel en cuisine et au jardin au même instant, affichage de deux témoignages et d'un conflit avec les références. Les styles des deux pages ont été inspectés. L'empreinte de la base personnelle D2 reste identique ; serveur et onglet de vérification ont ensuite été arrêtés/fermés.

Les mesures réelles JaCoCo/Checkstyle, les badges datés et les points restant collectifs figurent dans le [bilan R2 individuel D2](../membres/D2-yacine-ferdjallah/R2.md). Le [workflow Maven de la PR D2](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46270033414) a réussi sous Temurin 21, avec artefact vérifié. Le workflow Gradle observé sur D4 ne se substitue pas à cette exécution. Les règles Checkstyle proposées s'appliquent uniquement aux fichiers D2 et n'imposent pas de réécriture aux autres membres.

Environnement local : JDK 23.0.2 avec cible 21, Node 22.13.1. La CI a aussi validé l’exécution sous Temurin 21 ; PostgreSQL réel reste à vérifier. H2 en mode PostgreSQL ne prouve pas une exécution PostgreSQL. Aucun succès de CI distante, accord de licence, validation pédagogique ou revue humaine nouvelle n'est inventé.

## Publication et trace IA

À la demande de Yacine, les adaptations sont proposées dans la [PR D2 #15](https://github.com/salahbekkaripro/MINDCRIME/pull/15), en brouillon, depuis une nouvelle branche fondée sur main. L’ancienne branche et son répertoire sont conservés. Le commit de code proposé est `e9c6bcc`. Aucune fusion ni aucun déplacement de tag ne sont réalisés. Le tag commun `v0.1.0` pointe encore sur `a1b28ad` et ne contient pas D2. La référence de livraison et la licence relèvent de l'équipe. Le PDF R1 n'est pas réécrit.

Yacine a demandé la cohabitation puis la préservation stricte des fichiers de Mohamed et la préparation R2 de D2. Codex a comparé/repris les sources GitHub, retiré ses adaptations D1, adapté D2 et les fichiers communs, exécuté les tests et la démonstration et documenté les limites. Les sources D1 restent attribuées à Mohamed ; aucun travail manuel humain supplémentaire ni approbation n'est inventé.

## État de publication après regroupement demandé par D2

Le travail D2 est regroupé dans `yacine_ferdjallah`, avec l’historique initial et les commits de préparation. La PR auxiliaire #15 est fermée sans fusion ; les références à sa préparation ci-dessus sont historiques. Aucune fusion vers main, aucune modification des branches des autres membres et aucun déplacement du tag v0.1.0 ne sont réalisés. Le code validé est conservé à l’identique.
