# D2 — Détection des contradictions de témoignages

**Yacine Ferdjallah · v0.1.0 / R2**

MINDCRIME est un jeu d'enquête développé à cinq. Chaque membre porte un domaine : génération de l'enquête, contradictions, déplacements, interrogatoires ou déduction. Ma contribution, appelée **D2**, concerne les contradictions de témoignages. **R2** désigne le rendu consacré aux premières fonctionnalités ; `v0.1.0` est la version visée.

## Objectif et résultat

Le joueur saisit un témoignage de présence ou d'absence. D2 le compare aux déclarations accessibles de sa partie, puis affiche les contradictions avec leur motif et leurs références.

Exemple : Alicia est déclarée présente en cuisine à 20 h, puis au jardin au même instant. L'application signale que ces deux affirmations sont incompatibles. Elle ne désigne ni menteur ni coupable.

L'auteur et le suspect concerné sont distincts : Camille peut témoigner au sujet d'Alicia.

### Vocabulaire utilisé

| Terme | Sens dans cette fonctionnalité |
| --- | --- |
| Partie | Une session de jeu, avec ses suspects, lieux et témoignages. Deux parties sont analysées séparément. |
| Témoignage ou déclaration | Une affirmation enregistrée : une personne indique qu'un suspect est présent ou absent d'un lieu à un instant donné. |
| Fait normalisé | Le contenu d'une affirmation après regroupement des témoignages identiques. Le mot « fait » ne signifie pas que l'affirmation est vraie. |
| Source | Référence d'un témoignage qui affirme ce fait. Plusieurs sources peuvent soutenir le même fait. |
| Conflit | Deux faits incompatibles selon les règles de présence/absence. |
| Déclaration accessible | Déclaration que le joueur a le droit de consulter ; les informations cachées sont exclues de son analyse. |

### Parcours concret

1. Camille sélectionne Alicia, la cuisine, un instant et « présence » dans le formulaire.
2. Le serveur vérifie les données et les droits, enregistre le témoignage, puis analyse les déclarations accessibles de la partie.
3. Camille ajoute une présence d'Alicia au jardin au même instant.
4. L'écran affiche le motif « même suspect présent dans deux lieux au même instant » et les références des deux témoignages.

Si le second témoignage concerne une autre heure ou un autre suspect, ces deux affirmations ne déclenchent pas ce conflit D2. Si Camille répète la présence en cuisine, sa nouvelle déclaration rejoint les sources du fait cuisine : le conflit reste unique.

## Ce qui est réalisé

Le navigateur gère la saisie et l'affichage. Il communique avec le serveur par une **API REST**, c'est-à-dire des requêtes HTTP. Le serveur contrôle les données, exécute le moteur de raisonnement et accède à la base de données. Le tableau suivant présente ma contribution dans ces quatre couches.

| Couche | Réalisation |
| --- | --- |
| Base de données | Témoignages enregistrés avec leur partie, auteur, suspect, lieu, instant et visibilité. Migration Flyway ; démonstration sous H2 sur disque. |
| Backend | Moteur Java pur, contrôle des données et cas d'utilisation avec stockage JDBC transactionnel. |
| API REST | Soumission, consultation et analyse sous `/api/v1`. Un témoignage contradictoire reste enregistré : la création retourne 201 avec le résultat métier. |
| Interface | Formulaire React et affichage des conflits calculés par Java, avec les déclarations concernées. |

Les contradictions sont recalculées à partir des témoignages conservés pour tenir compte des nouvelles saisies. Une erreur technique annule l'écriture. Une contradiction métier conserve au contraire le témoignage : dans un jeu d'enquête, une déclaration incohérente constitue une information à examiner. Le code HTTP 201 signifie que la déclaration a été créée, même si son analyse révèle un conflit.

## Fonctionnement de l'algorithme

L'algorithme retenu est une **propagation de contraintes unaires avec domaines symboliques**. Une contrainte est dite unaire car elle concerne une seule position : celle d'un suspect à un instant donné, dans une partie.

Le **domaine** est l'ensemble des lieux encore compatibles avec les déclarations. **Propager une contrainte** consiste à tenir compte d'un témoignage pour réduire ces possibilités. La représentation est **symbolique** car le code conserve les présences et absences par lieu, sans recopier une liste de tous les lieux possibles pour chaque suspect et instant.

1. Regrouper les témoignages identiques en faits, en conservant toutes leurs références.
2. Pour chaque `(partie, suspect, instant)`, indexer les lieux de présence et d'absence.
3. Produire un conflit pour deux présences dans des lieux différents, ou pour une présence et une absence au même lieu.
4. Restituer les conflits et les faits qui les justifient.

Une absence exclut un lieu ; une présence impose un lieu. Deux lieux imposés différents rendent le domaine impossible. Sans présence, la possibilité « autre lieu » reste ouverte : exclure tous les lieux connus ne suffit pas à prouver une contradiction.

### Variables utilisées

| Symbole | Signification |
| --- | --- |
| `v` | Clé `(partie, suspect concerné, instant)`. |
| `X_v` | Lieu du suspect pour cette clé. |
| `D(v)` | Ensemble des lieux encore possibles ; vide si les contraintes sont incompatibles. |
| `T` | Nombre d'occurrences reçues, doublons et entrées signalées non exploitables compris. |
| `F` | Nombre de faits exploitables distincts après regroupement. |
| `K` | Nombre de conflits distincts produits. |
| `L` | Nombre maximal de valeurs d'un domaine explicite, utilisé dans l'alternative en O(T × L). |

Deux présences simultanées en cuisine et au jardin, plus une répétition de la présence en cuisine, donnent **T = 3, F = 2, K = 1**. Le doublon ajoute une source au fait cuisine, sans créer un autre conflit.

### Choix et complexité

Les contraintes de cette version se traitent indépendamment par suspect et instant. L'indexation évite de comparer les témoignages de variables différentes et permet d'expliquer chaque conflit. Un backtracking ou un solveur général n'est pas nécessaire pour ces deux règles.

Le coût attendu du moteur est **O(T + K) en temps et en mémoire**, avec des accès aux tables de hachage en temps constant attendu : lecture de T occurrences, stockage des faits et sources, puis production de K conflits. Ce coût exclut la base de données, les tris et la réponse HTTP.

Cette notation décrit l'évolution du travail nécessaire quand le volume augmente, sans donner une durée en secondes. Une table de hachage permet ici de retrouver les informations par clé, par exemple les présences d'Alicia à 20 h, sans parcourir tous les témoignages à chaque recherche. « Attendu » précise l'hypothèse habituelle sur le coût de ces accès.

K peut être quadratique : 200 présences dans 200 lieux différents pour une même variable produisent 19 900 conflits. Le moteur n'est donc pas toujours linéaire. Aucun gain de durée n'est revendiqué ; les alternatives et la justification détaillée figurent dans la [fiche F2](features/v0.1.0-F2-contradictions.md#complexité-et-limites).

## Autonomie et liens avec les autres domaines

D2 reçoit un instantané de déclarations et renvoie une analyse. Son moteur fonctionne sans appeler les moteurs des autres membres. Un dépôt en mémoire et des données fictives permettent de le démontrer seul ; l'application réelle fournit les références et les droits d'accès.

Un **instantané** est l'ensemble des déclarations retenues pour une analyse, accompagné de sa partie, de sa version de données et de son périmètre visible. Le dépôt en mémoire remplace temporairement la lecture en base par des données préparées pour les tests. Les règles Java restent les mêmes lorsque l'application fournit ensuite de vraies données enregistrées.

| Domaine | Connexion avec D2 |
| --- | --- |
| D1 — Génération | Fournir suspects, lieux et indices visibles, adaptés au format des déclarations. D1 garde la génération et l'unicité. |
| D3 — Chronologies | Partager identifiants et temps. D2 vérifie les contradictions au même instant ; D3 vérifie les déplacements entre instants. |
| D4 — Interrogatoire | Transformer une réponse exploitable en déclaration et fournir le contexte d'accès. D2 ne choisit pas les réponses des agents. |
| D5 — Déduction | Exploiter les conflits justifiés pour évaluer des hypothèses. Une information manquante ne justifie pas une élimination. |

Le socle commun contient déjà des adaptateurs dans `application/enquetecommune/`. Ils convertissent références et horaires, enregistrent des réponses et appellent D2. L'accord sur tous les contrats reste à confirmer avec l'équipe ; ces raccordements communs ne sont pas attribués à D2 seul.

## Prévu, réalisé et limites

Le parcours prévu par [D2-A](../../references/PLAN_FEATURES.md#d2-a--fonctionnement-prévu-yacine-ferdjallah) est réalisé sur des témoignages structurés. Les principales adaptations sont le domaine symbolique plutôt qu'une liste de lieux parcourue à chaque contrainte, et H2 pour la démonstration plutôt qu'une instance PostgreSQL validée. Le [bilan R2](R2.md#travail-prévu-et-travail-réellement-réalisé) compare les objectifs et les résultats.

Les déplacements, la compréhension d'un texte libre et le choix du coupable ne sont pas traités par D2-A. Les versions suivantes envisagent de rechercher un groupe incompatible minimal et des corrections possibles : cela demande de sélectionner les déclarations responsables ou celles à modifier, au-delà de l'affichage des paires en conflit de cette version. PostgreSQL réel et la reprise d'anciennes données incomplètes restent à vérifier ou réaliser. Les comptes et listes de suspects/lieux locaux sont provisoires.

## Vérifications et traçabilité

La mesure R2 du 29 novembre comprend **58 tests D2**, dans un total de 70 tests avec le socle D1 et les migrations : aucun échec, erreur ou test ignoré. Les tests couvrent les règles, doublons, ordre, données insuffisantes, isolation, accès, API et persistance. Couverture D2 : **84,97 % des lignes et 74,51 % des branches** ; zéro violation Checkstyle sur 37 sources Java. Voir les [preuves datées](../../preuves/D2/r2/r2-d2.md) et les [commandes de vérification](R2.md#vérifications-reproductibles).

Le 1er décembre, la compilation et l'exécution isolées de 20 sources D2 ont aussi réussi : une présence donne aucun conflit ; deux présences incompatibles et un doublon donnent un conflit avec trois sources. Cette démonstration est distincte du parcours web vérifié le 29 novembre.

## Usage de l'IA pour D2

![Usage IA D2 : objectifs, plafonds et estimations individuelles déclarées](part-ia.svg)

À gauche, les objectifs et plafonds prévus ; à droite, la part d'IA déclarée pour chaque compétence. Les dix axes et leurs valeurs proviennent de [part-ia.json](../../usage-ia/bilans-individuels/D2.json), pour la feature de contradictions D2, dont **35 % pour Algorithmique** et **30 % pour Conception**. Ces estimations sont distinctes de la couverture des tests.

Les contributions sont détaillées dans le [bilan lisible](part-ia.md). Relecture déclarée : Yacine et Salah ; date et observations à préciser. Les références d'issue, PR et CI figurent dans le [bilan R2](R2.md#références).
