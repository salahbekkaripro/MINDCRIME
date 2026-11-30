# D2 — Yacine Ferdjallah : contradictions de témoignages

Version préparée : v0.1.0 / rendu R2. Compte : [yaciiine78](https://github.com/yaciiine78).

## Mon objectif pour cette version

Ma contribution porte sur une question précise : deux témoignages accessibles peuvent-ils être vrais en même temps ? Le joueur renseigne une présence ou une absence, puis l'application affiche les incompatibilités et les déclarations concernées. Un conflit ne permet pas de désigner un menteur ou un coupable.

Pour garder un périmètre démontrable, je me limite au même suspect et au même instant. Je ne vérifie pas encore les déplacements entre deux heures. Je distingue l'auteur d'un témoignage du suspect dont il parle : Camille peut déclarer qu'Alicia était en cuisine.

## Ce qui est réalisé

| Couche | Réalisation D2 |
| --- | --- |
| BD | Témoignages rattachés à un dossier, un auteur, un suspect, un lieu, un instant et une visibilité ; migration Flyway ; clés étrangères composées ; H2 sur disque pour la démonstration. |
| Backend | Moteur de contraintes en Java pur, objets immuables, cas d'utilisation, ports et adaptateur JDBC transactionnel. |
| API REST | Soumission, lecture des déclarations accessibles et analyse sous `/api/v1`. Une contradiction reste une analyse réussie : l'enregistrement retourne 201. |
| Frontend | Formulaire présence/absence, affichage du verdict, des lieux et des références. Le navigateur ne refait pas le calcul Java. |

Les contradictions sont recalculées à partir des témoignages conservés. Cela évite de stocker un résultat devenu faux après une nouvelle déclaration. Une erreur technique annule l'insertion ; un conflit métier ne l'annule pas.

Les contrats et détails de conception sont dans la [fiche F2](features/v0.1.0-F2-contradictions.md). Le [bilan R2](R2.md) sépare mes preuves des décisions communes de livraison.

## Comment fonctionne l'algorithme

Le moteur réalise une propagation de contraintes unaires sur des domaines de lieux, représentés de manière symbolique. Une variable correspond au triplet `(partie, suspect concerné, instant)`.

Pour chaque variable, il regroupe les présences et les absences par lieu. Chaque fait garde les identifiants des témoignages qui l'affirment. Cette indexation évite qu'une répétition crée plusieurs conflits identiques, tout en conservant ses sources.

Exemple pour Alicia le 24 novembre à 20:00:00 UTC :

| Déclaration ajoutée | Effet | Verdict |
| --- | --- | --- |
| Absente du jardin | Le jardin est exclu ; d'autres lieux restent possibles. | Pas de conflit. |
| Présente en cuisine | La présence impose la cuisine. | Pas de conflit avec l'absence du jardin. |
| Présente au salon | La présence impose aussi un lieu différent au même instant. | Conflit entre cuisine et salon, avec leurs références. |

Le moteur détecte deux cas : deux présences dans des lieux distincts, ou une présence et une absence au même lieu. Il garde une possibilité « autre lieu » implicite : des absences dans tous les lieux connus ne prouvent donc pas une contradiction.

Le verdict ne dépend pas de l'ordre des déclarations. Le regroupement des mêmes contraintes et l'intersection des contraintes de présence/absence donnent les mêmes incompatibilités dans les deux sens. Les doublons changent la liste des sources, pas le nombre de faits ou le verdict.

Avec `T` occurrences et `K` conflits restitués, le coût attendu est **O(T + K)** en temps et en mémoire, sous les hypothèses usuelles des tables de hachage. `K` peut être quadratique si beaucoup de lieux de présence distincts sont affirmés pour une variable. La fiche explique les structures et les limites ; ce n'est pas une mesure de performance.

## Tests et démonstration

Le socle commun et D2 passent **70 tests Java**, sans échec, erreur ou test ignoré. Les cinq suites D2 contiennent 58 tests, dont deux scénarios de cohabitation avec D1 ; les dix tests D1 sont inchangés et deux autres tests vérifient les migrations. Les 120 permutations et les 2 801 séquences sont chacune explorées à l'intérieur d'un test JUnit.

Les tests couvrent notamment les deux types de conflit, les instants ou suspects différents, la liste vide, les doublons, les données invalides ou insuffisantes, l'isolation des dossiers, les références, le contrôle d'accès, les transactions, la concurrence et la fermeture/réouverture de la base. Une donnée invalide ne devient pas une contradiction métier.

La [mesure JaCoCo](../../preuves/D2/r2/r2-d2.md) couvre les 37 sources Java D2, y compris configuration et adaptateurs provisoires : **84,97 % des lignes et 74,51 % des branches**. Le moteur seul atteint 95,49 % des lignes. Checkstyle passe sans violation sur ces mêmes fichiers après correction de neuf imports génériques. La couverture frontend et une note de qualité globale ne sont pas mesurées. Le build frontend et l’audit npm passent aussi après mise à jour compatible de Vite vers 6.4.6, avec zéro vulnérabilité signalée.

Commandes et prérequis détaillés : [backend](../../../../../backend/README.md), [frontend](../../../../../frontend/README.md).

```powershell
npm.cmd --prefix frontend ci
npm.cmd --prefix frontend run build
.\backend\mvnw.cmd -B -ntp -f backend/pom.xml clean verify
python scripts/qualite/rapport_r2.py
```

Le parcours a été vérifié dans le navigateur : Alicia présente en cuisine à 20:00 UTC, puis présente au jardin au même instant ; l'écran affiche deux témoignages et une incompatibilité avec leurs références. Le test utilise une base séparée et ne remplace pas les saisies personnelles.

## Limites et liens avec le groupe

- Les témoignages sont structurés ; il n'y a pas d'analyse automatique d'un texte libre.
- Ni trajet, ni culpabilité, ni groupe incompatible minimal, ni proposition de correction ne sont calculés ici.
- Le compte et le référentiel fixes sont des adaptateurs de démonstration, pas le module multijoueur D4.
- PostgreSQL réel reste à tester. Les tests locaux utilisent JDK 23.0.2 avec cible Java 21 ; la CI a aussi réussi sous Temurin 21.
- Une absence de contradiction ne garantit ni la vérité des déclarations ni un contrôle complet du jeu.
- Les identifiants texte/créneaux D1 et les UUID/instants D2 restent distincts. Une correspondance doit être convenue avant une passerelle.

Les fichiers D1 contrôlés sont identiques au socle GitHub ; les dossiers et modules propres D3/D4/D5 ne sont pas modifiés. Les changements de build, de navigation, de migrations et de CI sont communs et doivent être relus comme tels. La [fiche de cohabitation](../../references/INTEGRATION_D1_D2.md) précise ces frontières. La licence et la référence de livraison relèvent de l'équipe ; aucun tag n'est déplacé.

## Usage de l’IA et démarche personnelle

Le bilan individuel de référence est [part-ia.json](../../usage-ia/bilans-individuels/D2.json), renseigné par Yacine sur sa branche. Les contributions et pourcentages ci-dessous reprennent ses déclarations ; ils ne sont pas calculés à partir des tests ou des commits. Le [bilan lisible](part-ia.md) présente les dix axes et leurs justifications.

Parts IA déclarées : **Code 65 %**, **Tests 45 %**, **CI/CD 57 %**, **Rédaction 70 %**, **Débogage 65 %**, **Validation 5 %**, **Spécification 30 %** et **Idéation 10 %**. Les valeurs **Algorithmique** et **Conception** ne sont pas renseignées ; elles ne valent pas 0 % par défaut. Objectifs, plafonds et estimations personnelles restent distincts.

Dans ce bilan, Yacine indique avoir défini le périmètre et les contraintes, préparé des cas et certains tests, proposé et expliqué l’algorithme, puis utilisé Codex pour des propositions et générations de sources, l’automatisation des vérifications, les explications et la structuration documentaire. Les justifications détaillées sont conservées dans le fichier de référence.

Relecture renseignée dans le bilan : **Yacine et Salah**. La date et les observations détaillées ne sont pas précisées. Cette déclaration de relecture est distincte des exécutions techniques référencées et ne constitue pas une approbation GitHub de la PR.

Les résultats des tests, les compteurs JaCoCo et les contrôles Checkstyle restent des preuves techniques séparées : leurs pourcentages ne mesurent pas la part d’IA.

## Références d'intégration

- Issue de suivi : [#14 — D2/R2 contradictions](https://github.com/salahbekkaripro/MINDCRIME/issues/14).
- Branche de travail et de publication : `yacine_ferdjallah`. L’historique initial et les commits de préparation sont réunis sur cette branche, sans modifier main.
- Ancienne contribution : [`7f3b626`](https://github.com/salahbekkaripro/MINDCRIME/commit/7f3b626c2602151cf946986a5e8e99d80b5f3270), conservée dans l’historique de `yacine_ferdjallah`. Les anciennes modifications locales sont sauvegardées avant regroupement.
- PR courante : [#16 — intégration dans develop](https://github.com/salahbekkaripro/MINDCRIME/pull/16), source `yacine_ferdjallah`, ouverte, non fusionnée.
- Ancienne PR de préparation : [#15](https://github.com/salahbekkaripro/MINDCRIME/pull/15), fermée sans fusion à la demande de regroupement. Une éventuelle PR d’intégration devra partir de `yacine_ferdjallah`.
- Commit de code proposé : [`e9c6bcc`](https://github.com/salahbekkaripro/MINDCRIME/commit/e9c6bcc40e0094d650e7dc00843be48fdd08c232).
- Commit intégré dans `main` : **non disponible avant fusion effective**. Le commit proposé dans la PR ne sera pas présenté comme déjà intégré.
- CI du commit de code proposé : [exécution réussie sous Java 21](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46270033414), artefact contrôlé : 70 tests, mêmes compteurs JaCoCo et même empreinte D2, zéro violation Checkstyle. [Preuve JSON](../../preuves/D2/r2/ci-e9c6bcc.json).
