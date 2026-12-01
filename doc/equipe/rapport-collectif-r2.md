# Rapport collectif MINDCRIME R2

**Master 1 MIAGE en apprentissage — Université Paris Nanterre — 2026–2027**

**Bilan actualisé le 1er décembre 2026 — base v0.1.3, captures et graphiques préparés localement.** Première série de fonctionnalités, objectif v0.1.0. Référence applicative intégrée : [main au commit db4929c](https://github.com/salahbekkaripro/MINDCRIME/commit/db4929c1b5a59b22f758e1441905a0cad407e8d0). Les PR documentaires 26 à 29 et le dossier D5 sont repris dans cette actualisation, avec les captures intégrées à chaque contribution et une araignée individuelle par membre. Ce bilan décrit le socle applicatif après les intégrations de novembre ; il ne constitue pas une preuve de dépôt à l'échéance R2 du 24 novembre ni une nouvelle release publiée.

## Projet et résultats

MINDCRIME est un jeu d'enquête dont les conclusions reposent sur des algorithmes Java. Le joueur confronte des indices, des témoignages et des déplacements pour déterminer quels scénarios restent possibles. Aucun appel à une IA générative n'est nécessaire au raisonnement exécuté par l'application.

Les cinq premières contributions sont intégrées dans un même backend et un même frontend. Un accueil commun permet de générer une enquête, d'interroger ses suspects, d'examiner les témoignages, de vérifier les déplacements et de rechercher des hypothèses expliquées. Les écrans autonomes de chaque contribution restent accessibles.

Le mode **Enquêteur** dispose ainsi d'un parcours partagé implémenté. Le mode **Alibi** dispose de briques de déclarations, contradictions et déplacements ; une partie complète avec plusieurs joueurs incarnant les suspects reste à réaliser. L'objectif initial de deux modes entièrement fonctionnels n'est donc pas présenté comme atteint. La validation fonctionnelle complète du nouveau parcours commun reste également à effectuer.

## Équipe et contributions

| Membre | Contribution majeure de la première itération |
| --- | --- |
| D1 — Mohamed BOUGHMADI, MohamedBoughmadi | Génération d'une enquête dont un seul coupable est compatible avec les indices visibles. |
| D2 — Yacine FERDJALLAH, yaciiine78 | Détection des contradictions entre témoignages structurés, avec provenance des faits. |
| D3 — Melissa BENZIDANE, mbenzidane17 | Vérification d'un déplacement à partir d'un graphe de lieux et de durées. |
| D4 — Mohamet THIAM, mhtthiam11 | Réponses cohérentes des suspects, selon la vérité, les preuves et les réponses antérieures. |
| D5 — Salah-Eddine BEKKARI, salahbekkaripro | Recherche d'hypothèses, éliminations justifiées et restitution de l'incertitude. |

Chaque contribution comprend moteur, cas d'utilisation, persistance, API et interface. Les tests, l'intégration, la documentation et la livraison sont des activités collectives ; ils ne remplacent pas les fonctionnalités individuelles.

## Périmètre documentaire

Ce rapport rassemble les cinq dossiers individuels et les décisions d'intégration. Les dossiers individuels conservent leurs résultats historiques, parfois antérieurs aux fusions ; le présent bilan précise les raccordements ultérieurs. Le dossier R1 de quatre pages et ses données IA restent inchangés. Les objectifs futurs sont séparés des réalisations et des vérifications effectivement observées.

<!-- pagebreak -->

# Contribution D1 Mohamed BOUGHMADI

**Domaine : génération procédurale. Feature : produire une enquête à coupable unique.** Mohamed fournit le point de départ du jeu : suspects, lieux, créneaux, crime et indices. Son module construit une énigme dont un seul suspect doit rester compatible avec les informations visibles, au lieu de simplement désigner un coupable que le joueur ne pourrait pas déduire.

## Construction et choix algorithmiques

Le générateur utilise une graine pseudo-aléatoire pour rendre ses résultats reproductibles. Il choisit le contexte du crime, puis affecte les positions des suspects par **backtracking**. Une affectation doit respecter la présence du coupable au crime, l'unicité du lieu d'un suspect à un instant et la continuité des déplacements : entre deux créneaux, rester sur place ou rejoindre un lieu adjacent. Une impasse provoque un retour sur les affectations précédentes.

Une seconde phase construit des indices à partir de cette vérité terrain et les sélectionne de manière **gloutonne** pour écarter les innocents. Le vérificateur indépendant contrôle ensuite les candidats avec les seuls indices visibles. La garantie recherchée est un coupable unique ; plusieurs détails de chronologie peuvent rester compatibles. Un budget d'exploration empêche une recherche non bornée et conserve un statut incomplet lorsqu'il est atteint.

Avec N suspects, T créneaux, L lieux et P indices candidats, la fiche décrit un pire cas O(L^(N×T)) pour la construction, O(P²×N) pour la sélection et O(N×T + L² + P) en mémoire. Le backtracking évite de rejeter systématiquement une enquête entière ; la solution Java conserve aussi un moteur explicable sans solveur externe.

## Réalisation dans les quatre couches

| Couche | Contribution D1 |
| --- | --- |
| Backend | Modèles Java purs et classes GenerateurEnqueteBacktracking, VerificateurUnicite, ParametresGeneration et ResultatGeneration ; cas d'utilisation de génération et de consultation. |
| Base de données | Migration V1, tables partie/enquete/suspects/indices, entités JPA distinctes du domaine et adaptateur de stockage. |
| API REST | Création de partie, génération et consultation sous `/api/v1/parties` ; DTO filtrant la vérité terrain, validation des entrées et erreurs structurées. |
| Frontend | Formulaire de graine et de nombre de suspects, génération, rechargement et affichage du contexte, des suspects et des indices ; parcours conservé dans `/generation.html`. |

## Exemple et vérifications documentées

Une présence confirmée dans un autre lieu à l'heure du crime peut éliminer un suspect ; une présence suffisamment éloignée au créneau voisin peut aussi constituer un alibi. Le générateur ne doit jamais éliminer le coupable réel avec ses propres indices. La démonstration individuelle documente une génération de graine 42, puis sa consultation en base et l'inspection du JSON public.

Les dix tests D1 documentés couvrent cinq scénarios du générateur, un contrôle architectural et quatre contrôles REST. Ils vérifient notamment reproductibilité, unicité, continuité, budget et restitution. Ces tests restent présents dans la suite commune ; ils ne sont pas réexécutés pour cette rédaction.

## Raccordement collectif et limites

Les commits D1 issus des PR 12 et 13 sont conservés dans l'historique intégré. Le raccordement collectif réutilise le générateur sans le réécrire et ajoute un instantané privé des positions pour alimenter D4 après redémarrage. Le graphe sert également au réseau D3. Ce raccordement est un travail collectif ultérieur, distinct de la contribution initiale de Mohamed.

Le graphe reste prédéfini et la difficulté n'est pas encore choisie par le joueur. La prochaine feature D1 prévue porte sur la difficulté et le budget d'indices. Sources : [dossier D1](../membres/D1-mohamed-boughmadi/dossier.md), [fiche D1](../membres/D1-mohamed-boughmadi/features/v0.1.0-F1-enquete-solution-unique.md).

<!-- pagebreak -->

# D1 — Variables, autonomie et recul

## Variables de la génération

| Variable | Sens dans la feature |
| --- | --- |
| N, T, L, E | N suspects (3 à 6), T = 3 créneaux, L = 6 lieux et E = 8 liaisons. |
| seed | Graine entière ; 42 et 5 suspects constituent l'exemple documenté et capturé. |
| presences | Vérité privée : un lieu pour chaque couple suspect/créneau, soit N × T affectations. |
| budgetNoeudsMax | Budget de recherche, 5 000 par défaut ; une interruption reste explicite. |
| P, compatibles | P indices candidats ; suspects encore possibles après sélection. |

Le backtracking a un arbre théorique O(L^(N × T)). Le budget borne les états visités, sans rendre le coût de chaque état indépendant du modèle. La sélection des indices est annoncée dans la fiche en O(N × P), suivie d'un contrôle O(N²) ; ces notations ne sont pas un benchmark. Les alternatives étudiées sont le tirage aléatoire avec rejet, la construction directe d'un cas unique et un solveur de contraintes général. Le choix conserve une recherche explicite et un contrôle d'unicité séparé.

## Seule et raccordée

La page `/generation.html` crée une partie, génère puis recharge une enquête. Le contrat autonome fournit trois routes : POST parties, POST enquetes et GET enquete. Le moteur fonctionne sans appeler D2 à D5, avec ses propres contraintes de déplacement et son vérificateur d'unicité.

Dans le parcours commun, ses suspects et indices alimentent D2/D5, son graphe devient le réseau D3 et ses positions privées préparent les interrogatoires D4. La vérité terrain reste côté serveur. La génération n'est pas une désignation du coupable par le navigateur.

## Prévu, réalisé et retour de Mohamed

La génération à solution unique, les quatre couches et la séparation privé/public sont réalisées. Le graphe est encore fixe et la difficulté n'est pas choisie par le joueur ; difficulté et budget d'indices appartiennent à D1-B.

Mohamed retient comme points positifs la conception de l'unicité, le moteur Java pur et le filtrage de la vérité terrain. Son retour critique porte sur les outils repris trop vite du modèle, la documentation initiale trop longue et les conventions d'intégration fixées tard. Il décrit une estimation IA faite après coup : elle porte sur le résultat produit, pas sur le temps humain. Tests reste à 45 % dans son JSON ; les dix axes sont conservés.

Sources : [fiche F1](../membres/D1-mohamed-boughmadi/features/v0.1.0-F1-enquete-solution-unique.md), [capture S1](../membres/D1-mohamed-boughmadi/preuves/generation-s1.png), [bilan IA D1](../membres/D1-mohamed-boughmadi/part-ia.json). Les vérifications citées sont celles déclarées par l'auteur, sans nouvelle exécution locale pour cette rédaction.

<!-- pagebreak -->

# D1 — Démonstration et bilan IA

![Capture réelle D1](../membres/D1-mohamed-boughmadi/preuves/r2/capture-generation-commune.png)

D1 — Enquête réellement générée, graine 42, cinq suspects ; seuls le crime et les indices publics sont affichés.

**Araignée individuelle — Mohamed BOUGHMADI**

![Répartition individuelle IA D1](../membres/D1-mohamed-boughmadi/preuves/r2/araignee-individuelle.svg)

Taux repris du JSON individuel ; N/R reste distinct de zéro. Le complément ne mesure pas le travail manuel.

<!-- pagebreak -->

# Contribution D2 Yacine FERDJALLAH

**Domaine : contraintes. Feature : détecter les contradictions de témoignages.** Yacine traite les déclarations structurées du jeu et explique lesquelles ne peuvent pas être vraies ensemble. Il sépare la détection logique d'une conclusion de culpabilité : une contradiction indique un problème entre faits déclarés, sans désigner automatiquement le menteur ni le coupable.

## Normalisation et propagation des contraintes

Chaque déclaration précise une partie, un auteur, un suspect concerné, un lieu, un instant et une nature PRESENCE ou ABSENCE. L'auteur et le suspect peuvent être différents. Le moteur regroupe les déclarations identiques en faits normalisés, tout en conservant leurs références sources, puis indexe les présences et absences par suspect et instant.

La **propagation de contraintes unaires** détecte deux familles : présences dans des lieux distincts au même instant, et présence/absence simultanées au même lieu. L'index conserve toutes les affirmations pour restituer tous les conflits et éviter qu'une dernière saisie écrase les précédentes. Les absences seules n'épuisent pas un univers de lieux supposé complet : un lieu non répertorié peut encore être possible.

Par exemple, Alicia en cuisine à 20 h et Alicia au jardin à 20 h sont incompatibles. Une troisième occurrence identique à la première ajoute une source, sans créer un nouveau conflit sémantique. En revanche, cuisine à 20 h puis jardin à 21 h n'est pas une contradiction D2 : la faisabilité du trajet appartient à D3.

Le coût attendu est O(T + K) en temps et mémoire pour T occurrences et K conflits restitués, sous les hypothèses des tables de hachage ; K peut être quadratique. Le résultat ne dépend pas de l'ordre des témoignages. Une information manquante ou un identifiant incohérent n'est pas converti en contradiction métier.

## Réalisation dans les quatre couches

| Couche | Contribution D2 |
| --- | --- |
| Backend | Analyseur Java pur, domaines de présence, faits et provenance ; cas d'utilisation pour soumettre, consulter et analyser les témoignages via des ports. |
| Base de données | Tables d2_, migration V2026112401 et adaptateur JDBC ; visibilité filtrée avant calcul, transaction et verrou de dossier pour les écritures. |
| API REST | Référentiel, témoignages et contradictions par partie ; auteur fourni par le serveur, validation des champs, erreurs problem+json, compte local et protection anti-CSRF. |
| Frontend | Saisie des présences/absences, liste des déclarations, analyse et références des faits incompatibles ; écran autonome `/temoignages.html`. |

## Garanties et vérifications documentées

Les contradictions sont recalculées pour éviter un résultat stocké devenu périmé. Une contradiction valide peut être enregistrée ; une erreur technique ou un dépassement de limite annule la soumission. La visibilité est contrôlée avant l'analyse, et une déclaration cachée ne doit pas modifier la révision publique. La limite d'entrée empêche une troncature silencieuse.

Le dossier D2 documente 58 tests dans ses cinq suites au stade commun D1/D2, dont des scénarios de cohabitation. Les contrôles portent sur permutations, doublons, données invalides, isolation, références, droits, transactions, concurrence et réouverture de base. Les mesures JaCoCo/Checkstyle ciblées sont détaillées dans le bilan technique collectif ; elles ne couvrent pas toute l'application.

## Raccordement collectif et limites

La PR 16 intègre D2 dans develop. Le parcours partagé fournit ensuite les correspondances d'identifiants et de dates ; les réponses D4 alimentent les déclarations D2 et les résultats servent aux évaluateurs D5. Ce raccordement collectif ne modifie pas les règles du moteur de Yacine.

Il n'y a ni compréhension automatique de texte libre, ni contrôle de trajets, ni noyau incompatible minimal dans cette première feature. L'absence de conflit ne prouve pas la vérité. Sources : [dossier D2](../membres/D2-yacine-ferdjallah/dossier.md), [fiche D2](../membres/D2-yacine-ferdjallah/features/v0.1.0-F2-contradictions.md), [bilan R2 D2](../membres/D2-yacine-ferdjallah/R2.md).

<!-- pagebreak -->

# D2 — Variables, autonomie et limites

## Vocabulaire de l'analyse

Un témoignage est une occurrence ; un fait normalisé regroupe les occurrences identiques et leurs références. « Fait » ne signifie pas vérité. Un conflit rend deux faits incompatibles sans désigner un menteur ou un coupable.

| Variable | Sens dans la feature |
| --- | --- |
| v, X_v | Clé partie/suspect/instant et lieu associé à cette clé. |
| D(v) | Domaine de lieux compatibles ; des absences n'excluent pas les lieux inconnus. |
| T, F | T occurrences reçues et F faits distincts après regroupement. |
| K | Nombre de conflits distincts à restituer. |
| L | Taille d'un domaine explicite dans l'alternative O(T × L). |

Une présence en cuisine, une autre au jardin au même instant et un doublon cuisine donnent T = 3, F = 2, K = 1. La répétition ajoute une source, sans créer un autre conflit.

L'indexation justifie le coût attendu O(T + K), sous l'hypothèse d'accès de hachage constants ; les tris, l'accès BD et HTTP restent hors de ce périmètre. K peut être quadratique : 200 présences distinctes au même instant produisent 19 900 paires en conflit. Ce coût n'est donc pas toujours linéaire en T. Un solveur ou un backtracking général ne sont pas nécessaires pour ces contraintes unaires.

## Seule et raccordée

D2 reçoit un instantané autorisé et renvoie une analyse ; un dépôt en mémoire permet un parcours autonome. L'application réelle fournit les références et les droits. D1 apporte les référentiels ; D4 produit des déclarations ; D3 vérifie les trajets entre instants ; D5 réutilise les conflits justifiés. Ces raccordements communs ne sont pas attribués à Yacine seul.

Un témoignage contradictoire reste enregistré : HTTP 201 confirme sa création, pas sa vérité. Une panne technique annule au contraire l'écriture. La révision dépend des données accessibles, sans fuite d'une déclaration privée.

## Prévu et réalisé

La feature prévue est réalisée pour les témoignages structurés, avec moteur, JDBC transactionnel, API et interface. Les points solides sont la provenance, la déduplication et la distinction entre contradiction métier et panne. Les limites sont l'absence de texte libre, de chronologie multi-instants et de groupe incompatible minimal ; ces besoins ne sont pas simulés comme déjà livrés.

Le bilan D2 précise désormais Algorithmique à 35 % et Conception à 30 %. Il sépare ces estimations de la couverture et conserve les objectifs/plafonds. Une relecture Yacine/Salah est déclarée, avec date et observations à préciser ; la présente synthèse n'invente pas de retour personnel supplémentaire.

Sources : [dossier D2](../membres/D2-yacine-ferdjallah/dossier.md), [fiche F2](../membres/D2-yacine-ferdjallah/features/v0.1.0-F2-contradictions.md), [bilan lisible IA](../membres/D2-yacine-ferdjallah/part-ia.md).

<!-- pagebreak -->

# D2 — Démonstration et bilan IA

![Capture réelle D2](../membres/D2-yacine-ferdjallah/preuves/r2/capture-contradiction-commune.png)

D2 — Deux présences du même suspect, au même instant UTC et dans deux lieux distincts, ajoutées au dossier ; les incompatibilités sont affichées avec les références des déclarations.

**Araignée individuelle — Yacine FERDJALLAH**

![Répartition individuelle IA D2](../membres/D2-yacine-ferdjallah/preuves/r2/araignee-individuelle.svg)

Taux repris du JSON individuel ; N/R reste distinct de zéro. Le complément ne mesure pas le travail manuel.

<!-- pagebreak -->

# Contribution D3 Melissa BENZIDANE

**Domaine : chronologies. Feature : vérifier un déplacement déclaré.** Melissa permet de confronter un alibi aux durées de déplacement entre les lieux. Le joueur renseigne un départ et une arrivée ; l'application recherche un trajet et distingue ce qui est possible, impossible ou encore indécidable avec les données disponibles.

## Graphe et double recherche Dijkstra

Le réseau est un graphe non orienté de lieux et de liaisons. Une durée connue est positive ou nulle ; une durée absente reste inconnue. Les constructions contrôlent notamment les identifiants, les extrémités des liaisons et l'absence de doublons de paire. L'indicateur de complétude du réseau intervient dans les conclusions négatives.

Le moteur exécute **Dijkstra deux fois**. La première recherche ignore les liaisons de durée inconnue et fournit un trajet prouvé. La seconde leur attribue provisoirement zéro pour calculer une borne inférieure optimiste ; ce zéro ne devient pas une durée réelle annoncée au joueur. La liste d'adjacence et la file de priorité évitent une exploration exhaustive de tous les chemins. Un départage déterministe rend le résultat reproductible.

Le déplacement est COMPATIBLE si un trajet entièrement connu tient dans le temps disponible. Dans un réseau complet, il est INCOMPATIBLE si même la borne optimiste dépasse ce temps, ou si aucun chemin n'existe. Les autres situations restent NON_VERIFIABLE. Pour V lieux et E liaisons, les deux recherches conservent une complexité O((V + E) log V) en temps et O(V + E) en mémoire.

## Exemple du réseau MANOIR

De Bureau à Cuisine, le trajet Bureau → Bibliothèque → Salon → Cuisine demande neuf minutes. Un déplacement de 20 h à 20 h 10 est compatible ; le même trajet annoncé en cinq minutes est incompatible. De Salon à Cave, un trajet connu demande neuf minutes, mais une liaison inconnue autorise une borne de six minutes : avec sept minutes disponibles, la conclusion reste non vérifiable.

BFS a été écarté car il minimise un nombre d'arêtes et non une durée pondérée. Floyd-Warshall sert de référence dans les tests, mais calcule inutilement toutes les paires pour une simple demande de déplacement.

## Réalisation dans les quatre couches

| Couche | Contribution D3 |
| --- | --- |
| Backend | ReseauLieux, Liaison, CalculateurTrajet, Trajet et VerificateurDeplacement en Java pur ; ports et cas d'utilisation de consultation et de vérification. |
| Base de données | Migration V2026112901 ; tables de réseaux, lieux, liaisons et historique des vérifications rattaché à une partie ; adaptateurs JPA. |
| API REST | Consultation `/api/v1/reseaux/{id}` et création/consultation des vérifications d'une partie ; validation des heures et lieux, erreurs 400/404 structurées. |
| Frontend | `/chronologies.html` : réseau, formulaire, verdict, trajet minimal, durée, motif et historique ; aucun calcul métier dans le navigateur. |

## Vérifications et intégration

Les 29 tests D3 documentés couvrent notamment les durées inconnues, les réseaux incomplets, l'absence de chemin, les cas limites et les API. Une comparaison avec Floyd-Warshall porte sur toutes les paires de 200 graphes pseudo-aléatoires. Le dossier décrit aussi les trois verdicts obtenus sur un serveur réel ; les essais d'intégration ultérieurs sont distingués dans le bilan collectif.

La PR 17 conserve les entrées Vite existantes et le proxy API. Dans le parcours commun, le graphe D1 produit un réseau D3 propre à la partie : une arête vaut un créneau, soit 60 minutes. Les plus courts chemins alimentent D4 et les évaluateurs D5. Le réseau autonome MANOIR reste distinct.

Les durées sont fixes et symétriques ; la suite de déplacements avec fenêtres horaires reste une feature future. Un trajet compatible ne prouve pas la sincérité d'un suspect. Sources : [dossier D3](../membres/D3-melissa-benzidane/dossier.md), [fiche D3](../membres/D3-melissa-benzidane/features/v0.1.0-F1-deplacement-declare.md).

<!-- pagebreak -->

# D3 — Variables, autonomie et recul

## Variables du réseau

| Variable | Sens dans la feature |
| --- | --- |
| V, E | Nombre de lieux et de liaisons du réseau. |
| durée connue | Coût non négatif d'une liaison, exprimé en minutes. |
| durée inconnue | Information manquante, pas un trajet gratuit prouvé. |
| temps disponible | Écart entre l'heure d'arrivée déclarée et le départ, sans passage de minuit. |
| trajet prouvé | Recherche sur les seules liaisons de durée connue. |
| borne inférieure | Recherche optimiste où les durées inconnues valent temporairement zéro. |

Dijkstra est retenu pour les poids non négatifs et la restitution d'un chemin. Les deux recherches conservent l'ordre O((V + E) log V) annoncé dans la fiche ; le facteur deux ne change pas cet ordre. Une borne optimiste trop longue peut prouver une impossibilité dans un réseau complet. Une durée inconnue ne suffit pas à valider un trajet. Les comparaisons avec Floyd-Warshall appartiennent aux tests de propriété documentés, pas à une mesure de vitesse.

## Seule et raccordée

Le réseau fixe MANOIR suffit à démontrer D3 sans les données de D1. L'API charge le réseau, vérifie un déplacement et conserve son historique ; `/chronologies.html` affiche statut, trajet et motif.

En intégration, D1 fournit le réseau adapté de la partie. D4 utilise les durées pour préparer ses réponses ; D5 utilise le vérificateur temporel. D2 contrôle les déclarations au même instant, tandis que D3 traite la possibilité d'aller d'un lieu à un autre. Aucun de ces résultats ne prouve la sincérité d'un suspect.

## Prévu, réalisé et retour de Melissa

Le déplacement isolé est réalisé dans les quatre couches, avec les trois verdicts compatible, incompatible et non vérifiable. Les durées restent fixes et symétriques ; attente sur place, passage de minuit et suite à fenêtres horaires ne sont pas livrés dans D3-A. La prochaine feature vise une suite de déplacements.

Melissa décrit avoir porté l'analyse du besoin, le choix de Dijkstra, l'organisation du code et son intégration, avec une assistance ponctuelle de Claude Code pour la compréhension, des suggestions et des tests. Ses estimations sont conservées sans transformation en mesure de temps. Sa fiche prend en compte les retours de lisibilité, d'indépendance et de justification reçus le 1er décembre. Le point positif du module est de garder un verdict prudent en présence d'inconnues ; sa limite fonctionnelle reste le déplacement isolé sur un réseau déclaré.

Sources : [dossier D3](../membres/D3-melissa-benzidane/dossier.md), [fiche D3-A](../membres/D3-melissa-benzidane/features/v0.1.0-F1-deplacement-declare.md), [bilan IA D3](../membres/D3-melissa-benzidane/part-ia.json). Les essais rapportés par l'auteur ne sont pas relancés pendant cette actualisation.

<!-- pagebreak -->

# D3 — Démonstration et bilan IA

![Capture réelle D3](../membres/D3-melissa-benzidane/preuves/r2/capture-deplacement-incompatible.png)

D3 — Deux lieux reliés par une liaison de 60 minutes, pour 30 minutes disponibles : le serveur renvoie un trajet incompatible avec son motif.

**Araignée individuelle — Melissa BENZIDANE**

![Répartition individuelle IA D3](../membres/D3-melissa-benzidane/preuves/r2/araignee-individuelle.svg)

Taux repris du JSON individuel ; N/R reste distinct de zéro. Le complément ne mesure pas le travail manuel.

<!-- pagebreak -->

# Contribution D4 Mohamet THIAM

**Domaine : comportements des suspects. Feature : interrogatoire cohérent.** Mohamet fait répondre les suspects selon leur rôle, les faits connus et les temps de trajet. L'objectif est d'obtenir un comportement explicable qui s'adapte aux questions, sans réponses prédéfinies pour chaque situation ni dépendance à une API d'IA.

## Sélection d'une réponse et anticipation

Un innocent répond selon la vérité terrain. Le coupable cherche une réponse qui évite de s'accuser tout en restant compatible avec les déclarations déjà faites et les preuves révélées. Deux faits sont compatibles si le temps entre leurs instants permet le trajet entre leurs lieux ; au même instant, ils imposent le même lieu.

Le **backtracking avec anticipation bornée** examine la vérité puis les autres lieux dans un ordre déterministe. Pour le coupable, il rejette les réponses accusatrices ou incompatibles avec les faits connus. Il ajoute ensuite provisoirement une candidate et vérifie qu'une réponse reste possible aux instants voisins, avec une profondeur d'anticipation de 1 par défaut. Si cette anticipation échoue, il retire la candidate et essaie la suivante.

Sans réponse admissible, le suspect peut répondre « Je ne m'en souviens pas ». Ce résultat est conservé comme une limite du comportement, sans fabriquer un lieu certain. Avec p lieux, f faits connus et une profondeur d, la fiche décrit O(p^(d+1) × f) vérifications et O(d + f) en mémoire. Une anticipation locale ne prouve pas la cohérence d'une chronologie arbitrairement longue.

## Exemple de Paul

Dans le scénario autonome, Paul a été placé au Salon à 21 h 15 par un fait connu. Interrogé sur 21 h, il ne peut pas répondre Cuisine si le trajet Cuisine–Salon demande 20 minutes : il n'en aurait que 15. Hall peut être admissible si le trajet ne demande que cinq minutes et que cette réponse ne l'accuse pas à l'heure du crime. L'anticipation vérifie aussi les réponses encore possibles aux instants voisins.

Le mensonge aléatoire a été écarté car il produit rapidement des contradictions. Le choix algorithmique permet de justifier chaque rejet, contrairement à une réponse générée librement.

## Réalisation dans les quatre couches

| Couche | Contribution D4 |
| --- | --- |
| Backend | Plan, Fait, Preuve, SuspectInterroge, ScenarioInterrogatoire et SelecteurReponse en Java pur ; cas d'utilisation d'interrogation et port de persistance. |
| Base de données | Migration V4 et table interrogatoire_declaration ; données de réponse rattachées à la partie et adaptateur JPA. |
| API REST | Consultation du scénario public, question et historique des déclarations ; validation des suspects, instants et preuves. Le statut privé de mensonge n'est pas exposé. |
| Frontend | Choix du suspect et de l'instant, révélation de preuves et historique ; composant d'interrogatoire conservé dans le parcours autonome de génération. |

## Vérifications et corrections collectives

Le bilan initial documente neuf tests du sélecteur et cinq tests REST, dont l'examen des ordres de questions et des combinaisons de preuves. À l'intégration de la PR 18, un essai a révélé qu'une preuve transmise une première fois pouvait être oubliée lors d'une requête suivante. La correction collective ajoute sa persistance, une transaction et un verrou de partie ; les tests ajoutés vérifient permanence, isolation, concurrence et rollback.

Ces ajouts ne sont pas attribués rétroactivement au travail individuel de Mohamet. Le parcours partagé réutilise son sélecteur avec les positions D1, les trajets D3 et un prédicat supplémentaire respectant les contraintes visibles D2. Les réponses précises alimentent aussi D2 dans une même transaction.

La stratégie d'interrogatoire du détective reste prévue pour l'itération suivante ; le jeu multijoueur complet n'est pas livré. Sources : [dossier D4](../membres/D4-mohamet-thiam/dossier.md), [fiche D4](../membres/D4-mohamet-thiam/features/v0.1.0-F4-interrogatoire-coherent.md).

<!-- pagebreak -->

# D4 — Variables, autonomie et recul

## Variables de l'interrogatoire

| Variable | Sens dans la feature |
| --- | --- |
| P, P', t, t' | Lieux et instants en minutes depuis minuit. |
| trajet(P, P') | Durée lue dans le Plan ; elle doit tenir dans l'écart de temps. |
| fait | Position déjà déclarée ou preuve révélée sur ce suspect. |
| lieuCrime, tCrime | Lieu et horaire privés du crime. |
| fenêtre, pas | Fenêtre d'accusation et pas temporel : 15 minutes dans la démonstration. |
| p, f, d | Lieux, faits connus et profondeur d'anticipation (d = 1 par défaut). |

Chaque candidate est comparée à tous les faits connus : la cohérence ne dépend pas de la profondeur d'anticipation. Celle-ci sert à éviter une impasse aux instants voisins ; elle ne garantit pas de résoudre toute chronologie future. La fiche annonce O(p^(d+1) × f), polynomial en p à profondeur fixée, mais exponentiel en d. Les alternatives discutées sont le mensonge aléatoire, l'énumération de chronologies et un solveur générique.

## Seule et raccordée

ScenarioDemo fournit un manoir, trois suspects, trois preuves et ses trajets. Le scénario peut être interrogé sans D1/D2/D3/D5. Les dépendances principales sont : contrôleur, InterrogerSuspectUseCase, SelecteurReponse et port de stockage ; le moteur lit ScenarioInterrogatoire, Plan, Fait et Preuve sans Spring/JPA.

Le parcours commun prépare le scénario avec la vérité D1, les trajets D3 et les contraintes visibles D2. Une réponse devient un témoignage pour D2 puis une entrée D5. Le suspect ne reçoit pas les déclarations privées des autres suspects. La mémoire des preuves révélées et des réponses reste distincte de l'affichage public.

## Prévu, réalisé et retour de Mohamet

L'interrogatoire cohérent est livré ; la stratégie du détective et l'attribution multijoueur des rôles restent futures. Mohamet souligne l'exemple concret de Paul, l'invariant de cohérence et l'utilité de la fiche avant le code. Il indique avoir dû reprendre un premier socle Gradle dans le socle Maven/React retenu par l'équipe.

Son retour signale une livraison concentrée en une soirée, une forte délégation IA et une documentation initiale trop longue. Il conserve les dépassements de plafonds sur six axes et veut prendre davantage en charge l'adaptation de la stratégie d'interrogatoire suivante. Ces propos restent son bilan déclaré ; une revue automatisée ne les convertit pas en preuve d'écriture manuelle.

Sources : [dossier D4 et diagrammes](../membres/D4-mohamet-thiam/dossier.md), [fiche technique](../membres/D4-mohamet-thiam/features/v0.1.0-F4-interrogatoire-coherent.md), [bilan IA D4](../membres/D4-mohamet-thiam/part-ia.json).

<!-- pagebreak -->

# D4 — Démonstration et bilan IA

![Capture réelle D4](../membres/D4-mohamet-thiam/preuves/r2/capture-interrogatoire-commun.png)

D4 — Deux questions posées au même suspect ; les réponses restent visibles dans l’historique de cette partie.

**Araignée individuelle — Mohamet THIAM**

![Répartition individuelle IA D4](../membres/D4-mohamet-thiam/preuves/r2/araignee-individuelle.svg)

Taux repris du JSON individuel ; N/R reste distinct de zéro. Le complément ne mesure pas le travail manuel.

<!-- pagebreak -->

# Contribution D5 Salah-Eddine BEKKARI

**Domaine : déduction. Feature : éliminer les scénarios impossibles et expliquer les conclusions.** Salah-Eddine porte la recherche d'hypothèses à partir des informations visibles. Le module explique les éliminations et conserve les possibilités que les données ne permettent pas de trancher.

## Recherche en profondeur et élagage certain

Le moteur explore des variables ordonnées aux domaines finis par **recherche en profondeur avec retour arrière**. Une pile explicite conserve l'état du parcours. À chaque affectation partielle, des évaluateurs rendent COMPATIBLE, INCOMPATIBLE ou INDETERMINE. Une incompatibilité certaine coupe une branche seulement si elle reste vraie pour toutes ses extensions ; sinon la recherche continue.

Un ordre fixe rend le parcours reproductible ; un budget de nœuds borne l'effort. Avec n variables d'au plus d valeurs, l'arbre peut contenir 1 + d + … + d^n nœuds ; le temps dépend aussi du coût des évaluateurs et des copies. La pile utilise un espace linéaire en profondeur, auquel s'ajoutent les scénarios et motifs conservés.

La restitution distingue **coupable unique, scénario unique, absence de scénario et résultat indéterminé**. Plusieurs scénarios peuvent désigner le même suspect. Une interruption, une vérification manquante ou un scénario non résolu empêchent une conclusion exhaustive injustifiée. Une panne technique remonte comme erreur, sans devenir une preuve d'incompatibilité.

## Exemple et confidentialité

L'exemple autonome utilise Alice et Bruno et un indice public I-02. Tant qu'un horaire manque, Bruno reste à vérifier. Si les données visibles établissent ensuite un trajet de huit minutes avec seulement cinq minutes disponibles, son hypothèse peut être éliminée avec ce motif. Un lecteur n'ayant pas accès à l'indice ne doit pas recevoir la même explication.

Ces données et les deux vues du parcours autonome sont fictives : elles illustrent les contrats et ne constituent pas une authentification multijoueur. Le moteur refuse un motif qui cite une référence hors du périmètre visible.

## Réalisation dans les quatre couches

| Couche | Contribution D5 |
| --- | --- |
| Backend | Douze classes de moteur Java pur, évaluateurs injectés, service de déduction et ports de source/persistance ; source de démonstration remplaçable. |
| Base de données | Migration additive V2026113002, table d5_analyse et recherche par partie, révision et visibilité. Les révisions sont distinguées. |
| API REST | GET/POST `/api/v1/parties/{id}/deduction` ; consultation, calcul, 204 en l'absence de résultat courant et erreurs structurées sans détails sensibles. |
| Frontend | `/deductions.html` : scénarios, motifs, références et avertissements d'incertitude ; noms des suspects repris dans le parcours commun. |

## Reprise, vérifications et raccordement

Le moteur et ses 19 tests proviennent du travail sauvegardé, lui-même issu d'un prototype assisté par IA. Codex a effectué la reprise, l'adaptation Boot 3.5/Jackson 2 et les couches périphériques. Les 28 contrôles supplémentaires documentés lors de l'intégration portent sur le moteur, les interfaces HTTP/persistance, le remplacement de source, la cohabitation et la migration ; la suite atteint alors 146 tests.

La PR 19 préserve les migrations publiées et attribue un numéro distinct à la migration D5 encore non publiée. Le raccordement collectif fournit ensuite les suspects D1, les faits visibles et les vrais évaluateurs D2/D3. Une empreinte du contenu visible identifie la révision ; une nouvelle déclaration invalide le résultat courant. Des faits contradictoires maintiennent l'incertitude.

Le bilan IA indique les apports personnels restant à préciser. La revue par un autre membre et la démonstration complète du parcours commun restent à effectuer. Sources : [dossier D5](../membres/D5-salah-eddine-bekkari/dossier.md), [fiche D5](../membres/D5-salah-eddine-bekkari/features/v0.1.0-F5-hypotheses-expliquees.md).

<!-- pagebreak -->

# D5 — Variables, autonomie et bilan personnel

## Variables de la recherche

| Variable | Sens dans la feature |
| --- | --- |
| variables | Questions et domaines finis ; le parcours commun ne fait varier que suspect. |
| variableCoupable | Nom de la variable suspect, pas l'identité secrète du coupable. |
| partieId, revision | Partie et version des faits visibles analysés. |
| indicesAccessibles | Références autorisées ; tout motif citant une autre référence est refusé. |
| maxNoeuds | Budget de nœuds : 100 dans l'exemple autonome, 1 000 dans le parcours commun. |

Avec n variables, au plus d valeurs, un budget B et un coût C de vérification par nœud, N ≤ min(B, 1 + d + ... + d^n) nœuds sont évalués. Le temps est O(N × (n + C)), copie de l'affectation comprise. La pile occupe O(n), auxquels s'ajoutent résultats et motifs. Pour s suspects et une seule variable, au plus 1 + s nœuds sont évalués hors interruption ; le coût des évaluateurs reste à compter.

Le backtracking rend les éliminations explicites et réutilise les règles injectées. Un solveur externe demanderait de traduire les règles et leurs explications ; aucun avantage de performance n'a été mesuré. L'élagage réduit les visites possibles sans améliorer le pire cas exponentiel du moteur générique.

## Seule et raccordée

Le moteur Java est indépendant de Spring, de la BD et des autres moteurs. L'essai web requiert l'application et la persistance, avec des règles fictives identifiées. Dans le parcours commun, EvaluationsPartieLiee prépare les faits autorisés et les évaluateurs D2/D3 ; ServiceDeduction lance le moteur et enregistre le résultat par un port. La fiche source fournit le diagramme des classes.

## Bilan personnel déclaré par Salah-Eddine

**Points forts :** fonctionnalité complète, résultats expliqués, incertitude préservée et règles injectées permettant le raccordement. **Limites :** recherche actuelle limitée au suspect, complexité potentiellement élevée, absence de comparaison avec un solveur et validation finale du parcours partagé encore nécessaire.

Salah-Eddine indique avoir délégué des tâches qu'il maîtrisait pour privilégier l'idéation, la conception et le pilotage de l'intégration, en réservant davantage de travail manuel aux aspects à approfondir. L'IA a également participé aux réflexions ; il en orientait les demandes et examinait les propositions.

Il a complété son bilan IA rétrospectivement faute de traces complètes, avec l'aide de Codex pour l'estimation et la reformulation. Les taux reposent sur ses souvenirs et les éléments disponibles, sans reconstituer chaque intervention. Pour la rédaction (70 % IA), il décrit le contenu fourni à l'IA, sa rédaction, puis des corrections humaines.

Sources : [bilan personnel](../membres/D5-salah-eddine-bekkari/bilan-personnel.md), [fiche F5 et diagramme](../membres/D5-salah-eddine-bekkari/features/v0.1.0-F5-hypotheses-expliquees.md), [bilan IA D5](../membres/D5-salah-eddine-bekkari/part-ia.json).

<!-- pagebreak -->

# D5 — Démonstration et bilan IA

![Capture réelle D5](../membres/D5-salah-eddine-bekkari/preuves/r2/capture-deduction-commune.png)

D5 — Après les réponses d'Alice, aucun scénario ne satisfait tous les faits retenus. Les cinq éliminations sont expliquées. Ce résultat conditionnel ne prouve pas l'absence de coupable : un témoignage peut être mensonger.

**Araignée individuelle — Salah-Eddine BEKKARI**

![Répartition individuelle IA D5](../membres/D5-salah-eddine-bekkari/preuves/r2/araignee-individuelle.svg)

Taux repris du JSON individuel ; N/R reste distinct de zéro. Le complément ne mesure pas le travail manuel.

<!-- pagebreak -->

# D5 — Incertitude et élimination expliquée

Les vues suivantes sont des exemples autonomes fictifs prédéfinis du même module D5. Elles ne démontrent ni un véritable multijoueur ni un interrogatoire D4 connecté. Les réponses et leurs motifs ont été calculés par le serveur de démonstration ; le contenu des captures n'a pas été modifié.

![D5 avant : horaire inconnu](../membres/D5-salah-eddine-bekkari/preuves/r2/capture-deduction-exemple-avant.png)

**Avant :** l'horaire manque, Bruno reste à vérifier et la conclusion reste indéterminée.

![D5 après : indice disponible](../membres/D5-salah-eddine-bekkari/preuves/r2/capture-deduction-exemple-apres.png)

**Après :** l'indice I-02 permet d'écarter Bruno, avec huit minutes de trajet pour cinq disponibles. Une absence d'information n'a pas été interprétée comme une preuve.

Ces deux vues sont distinctes de la partie commune présentée à la page précédente. Les essais servent à illustrer les comportements affichés, sans remplacer la validation exhaustive du parcours partagé.

<!-- pagebreak -->

# Architecture et données communes

## Organisation du logiciel

Le projet est un monolithe modulaire : **React/TypeScript → API REST → cas d'utilisation et ports → moteurs Java**, avec des adaptateurs de persistance et de configuration. Les moteurs restent indépendants de Spring et JPA ; l'interface affiche les résultats sans calculer la solution. Les contrôleurs valident les requêtes et construisent les DTO publics, tandis que les cas d'utilisation coordonnent règles et stockage.

| Élément | État de l'implémentation intégrée |
| --- | --- |
| Backend | Java 21, Spring Boot 3.5.0, Jackson 2, Maven Wrapper. |
| Frontend | React 19.1, TypeScript 5.8, Vite 6.4.6 ; accueil commun et quatre pages autonomes. |
| Persistance | H2 local sur disque ; profil PostgreSQL ; JPA et JDBC selon les ports, sur la même source de données. |
| Migrations | Flyway 11.14.1 ; sept migrations SQL conservant les données et les ajouts des différents domaines. |
| Livraison technique | JAR Spring Boot embarquant le frontend construit ; CI GitHub Actions Java 21 et Node 22.13.1. |

## Modèles et frontières entre domaines

D1 conserve l'enquête et la vérité terrain ; D2 manipule des occurrences de témoignages avec leurs sources ; D3 représente les réseaux et vérifications ; D4 garde la mémoire des interrogatoires ; D5 stocke des analyses liées à une révision et une visibilité. Ces structures répondent à des besoins différents : le raccordement utilise des contrats et des projections au lieu d'imposer une table unique à tous les moteurs.

Le modèle pivot est la partie. L'application commune associe ses références aux modèles des cinq domaines et conserve un instantané privé des positions. Les positions et le coupable ne sont pas retournés directement ; une projection publique alimente l'interface. Les réponses D4 et leurs occurrences D2 sont enregistrées atomiquement. Les dates, identifiants et durées échangés sont explicités dans le contrat d'intégration.

## Migrations et conservation des données

Les migrations publiées ne sont pas réécrites. Les tables D1, D2, D3 et D4 sont complétées par la conservation des preuves révélées, les analyses D5 et le raccordement commun. La migration D5 encore non publiée a été renommée avant fusion pour éviter un doublon avec la V1 D1. Le chargement hors ordre permet de rapprocher les historiques existants sans supprimer les bases locales.

Une ancienne partie dépourvue de positions privées n'est pas complétée avec des données inventées : elle reste consultable dans son parcours autonome. Les analyses sont isolées par partie et visibilité ; leur révision dépend des informations publiques pertinentes et non des données cachées.

## Sécurité et portée actuelle

Le parcours commun utilise HTTP Basic, un compte local et un jeton anti-CSRF pour les écritures. Le lecteur et l'auteur d'une déclaration proviennent du contexte serveur, sans identité arbitraire acceptée dans la requête. Les contrôleurs utilisent des erreurs structurées et filtrent les détails techniques sensibles.

Ce socle permet une démonstration locale ; il ne constitue ni une authentification multijoueur complète ni un déploiement de production. La cible PostgreSQL et les objectifs futurs sont distingués des versions réellement exercées dans le bilan de vérification. Sources : [contrat du parcours commun](INTEGRATION_PARCOURS.md), [architecture de référence](ARCHITECTURE.md), qui distingue le socle actuel des objectifs encore prévisionnels.

<!-- pagebreak -->

# Raccordements et intégration Git

## Parcours partagé et contrats

L'accueil `/` coordonne une partie persistée : génération D1, interrogatoires D4, déclarations et contradictions D2, déplacements D3, puis déductions D5. Un UUID partagé et des correspondances déterministes relient les identifiants texte D1 aux références UUID D2. La date UTC de création fixe les créneaux 0, 1 et 2 à 20 h, 21 h et 22 h.

Les positions privées générées servent aux réponses des suspects sans être retournées dans l'état public. Une réponse D4 et sa déclaration D2 sont écrites dans la même transaction, sous verrou. La sécurité du parcours utilise le compte local existant, HTTP Basic et un jeton anti-CSRF ; l'identité d'auteur est fournie par le serveur.

| Route commune | Rôle |
| --- | --- |
| POST `/api/v1/enquetes-jeu` | Créer et générer une partie commune. |
| GET `/api/v1/enquetes-jeu/{id}` | Reprendre l'état public de la partie. |
| POST `/api/v1/enquetes-jeu/{id}/questions` | Interroger et enregistrer une réponse avec son témoignage. |
| POST `/api/v1/enquetes-jeu/{id}/deplacements` | Vérifier un déplacement avec le réseau de la partie. |
| GET ou POST `/api/v1/enquetes-jeu/{id}/deduction` | Consulter ou recalculer une analyse. |

Les contrôleurs utilisent des DTO publics et des erreurs structurées. Le parcours commun distingue entrées invalides, ressources absentes ou inaccessibles, authentification et CSRF. Une panne technique n'est jamais interprétée comme une contradiction ou une élimination. Ces contrats sont décrits dans [la fiche de raccordement](INTEGRATION_PARCOURS.md).

## Ordre et corrections d'intégration

| Contribution | Intégration et corrections principales |
| --- | --- |
| D1, PR 12 et 13 | Contribution préexistante sur main ; reprise dans l'ascendance commune en préservant ses commits. |
| D2, PR 16 | Fusion vers develop ; cohabitation avec D1, contrats et données conservés. |
| D3, PR 17 | Fusion vers develop ; combinaison de `.gitignore`, des entrées Vite et du proxy API, ajustement des vérifications de migrations. |
| D4, PR 18 | Fusion vers develop ; montage de l'écran sans remplacer D2, conservation durable des preuves révélées et transactions. |
| D5, PR 19 | Fusion vers develop ; adaptation Boot/Jackson, migration distincte, page autonome et gestion des erreurs. |
| Collectif, PR 20 puis 21 | Raccordement des cinq modules vers develop, puis fusion de develop vers main après CI réussie. |

L'ordre D3, D4, D5 puis raccordement facilite la réutilisation des déplacements par les interrogatoires et des contraintes par les déductions. Les fusions conservent les historiques individuels. Les PR 19, 20 et 21 ont utilisé une exception administrateur explicitement autorisée par le propriétaire, sans changement des protections. Les revues techniques automatisées ne sont pas présentées comme des revues humaines.

Les anciennes pages, les moteurs individuels et leurs contributions documentaires sont conservés. Le rapport d'intégration détaillé se trouve dans [INTEGRATION_PR_2026-11-30.md](INTEGRATION_PR_2026-11-30.md), dont les états de préparation doivent être lus à leur date.

<!-- pagebreak -->

# Vérifications et limites de livraison

## Résultats techniques disponibles

Les chiffres suivants décrivent des exécutions déjà effectuées pendant le développement et l'intégration. Aucune suite applicative, aucun contrôle qualité et aucun nouveau test d'intégration n'ont été relancés pour rédiger ce rapport.

| Vérification | Résultat et périmètre |
| --- | --- |
| Suites Java successives | 70 tests au socle D1/D2, 99 après D3, 118 après D4 et les corrections communes, puis 146 après D5 ; zéro échec, erreur ou test ignoré lors des exécutions correspondantes. Les nombres sont cumulatifs, pas additionnables. |
| TypeScript et Vite | Builds réussis après intégration ; cinq pages produites pour le parcours commun et les parcours autonomes. |
| Raccordement collectif local | Build frontend et packaging Maven avec tests ignorés réussis. Aucun nouveau test d'intégration du parcours commun ajouté ou exécuté localement, à la demande de l'utilisateur. |
| CI de main | [Exécution 46441767894 réussie](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46441767894), sur db4929c : build frontend et suite existante de 146 tests. Cette suite ne démontre pas le nouveau parcours commun de bout en bout. |
| Qualité ciblée D2 | 37 fichiers contrôlés sans violation Checkstyle ; JaCoCo : 294/346 lignes, soit 84,97 %, et 76/102 branches, soit 74,51 %. Ces mesures ne sont pas la couverture globale du projet. |
| Exercices HTTP avant raccordement final | Parcours D1–D4 vérifiés sur H2 et PostgreSQL 14 ; conservation des preuves après redémarrage vérifiée. Ces exercices précèdent le parcours commun et ne valident pas PostgreSQL 17. |
| Navigation avant raccordement final | Parcours autonomes D1–D4 exercés avec Chromium, vérification du proxy Vite et affichage mobile ; validation navigateur complète du nouveau parcours commun encore à faire. |

La CI de la PR vers main a rencontré un HTTP 429 pendant le téléchargement Maven, avant les tests. Une nouvelle tentative a réussi sans désactiver de contrôle. La réussite de la CI confirme son périmètre automatisé, sans remplacer une démonstration métier complète ni une revue humaine.

## Lancement et exploitation

L'application locale sert interface et API sur le même port, 8080 par défaut. En développement séparé, Vite utilise le port 5173 avec proxy `/api` vers le backend. Le profil demo utilise H2 sur disque et un compte local de démonstration ; il ne constitue pas un service multijoueur déployé.

Un lanceur local `lancer.sh` construit le frontend puis exécute un packaging Maven propre sans tests avant de démarrer le JAR. Le nettoyage corrige la présence d'une ancienne migration D5 dans les ressources compilées, responsable d'un doublon V1 malgré des sources correctement numérotées. Le redémarrage a été confirmé par l'utilisateur. Le lanceur a depuis été publié avec v0.1.1 ; la clarification documentaire et la configuration Docker ont été publiées dans develop sous v0.1.2. Docker Compose est validé, mais son build et son démarrage restent à vérifier faute d'accès au moteur Docker. Ces corrections ne modifient pas les moteurs Java ni les écrans applicatifs.

## Travail restant avant validation complète

- Démontrer de bout en bout le parcours commun, notamment reprise de partie, erreurs, droits et invalidation des analyses, puis effectuer la revue humaine correspondante.
- Achever le mode Alibi multijoueur ; le compte unique actuel ne démontre pas ce mode complet.
- Vérifier le parcours commun sur la version PostgreSQL cible et préparer la conteneurisation R3. Aucun Dockerfile ou Compose applicatif n'est livré dans l'état examiné ; aucun conteneur construit ou démarré n'est revendiqué.
- Compléter les bilans IA manquants et vérifier les pièces du rendu avant un dépôt. Aucun nouveau tag, aucune release et aucun déploiement ne sont créés par ce rapport.

<!-- pagebreak -->

# Répartition moyenne estimée équipe et IA

Une seule araignée synthétise les cinq bilans sur les dix compétences. Pour chaque axe, la courbe turquoise représente la moyenne arithmétique des parts IA renseignées ; la courbe violette représente son complément à 100 %. Chaque membre renseigné a le même poids. Les valeurs null sont exclues, tandis qu'un zéro explicite est conservé.

![Répartition collective IA et équipe](../rendus/R2-premieres-fonctionnalites/usage-ia/araignee-collective.svg)

| Compétence | IA moyenne / Équipe | Bilans |
| --- | --- | --- |
| Code | 67 % / 33 % | 5/5 |
| Tests | 54 % / 46 % | 5/5 |
| CI/CD | 28,5 % / 71,5 % | 2/5 |
| Rédaction | 63 % / 37 % | 5/5 |
| Débogage | 58 % / 42 % | 5/5 |
| Validation | 16 % / 84 % | 5/5 |
| Algorithmique | 44 % / 56 % | 5/5 |
| Spécification | 35 % / 65 % | 5/5 |
| Conception | 38 % / 62 % | 5/5 |
| Idéation | 12 % / 88 % | 5/5 |

Seul l'axe CI/CD a un effectif incomplet (2/5) ; les dix axes restent présents et les zéros explicites sont conservés. Les autres axes sont renseignés par les cinq membres. Cette convention donne une synthèse des estimations individuelles, pas une mesure du temps de travail ni une pondération du volume de code. Elle ne produit pas un pourcentage global unique du projet.

Salah-Eddine a renseigné les taux D5 rétrospectivement, faute de traces complètes, avec l'aide de Codex pour l'estimation et la reformulation. Les apports personnels encore à préciser restent signalés dans le bilan source. La répartition figurée ne mesure ni la qualité ni la responsabilité pédagogique de l'équipe.

<!-- pagebreak -->

# Usage de l'IA et prochaines étapes

## Bilans individuels déclarés

Les valeurs ci-dessous reprennent les cinq fichiers `part-ia.json` de v0.1.0. Elles sont des estimations déclarées par contribution, avec des périmètres différents ; elles ne sont pas calculées à partir de Git, des tests ou d'une mesure de temps. **NR** signifie non renseigné ou non applicable selon le bilan source ; cette valeur ne vaut pas zéro. Les dix axes sont conservés. La moyenne par axe de la page précédente est calculée selon la convention explicite retenue ; aucun taux global pondéré du projet n'est déduit de ces déclarations.

| Compétence | Parts IA déclarées par membre |
| --- | --- |
| Code | D1 : 65 % ; D2 : 65 % ; D3 : 40 % ; D4 : 85 % ; D5 : 80 %. |
| Tests | D1 : 45 % ; D2 : 45 % ; D3 : 15 % ; D4 : 80 % ; D5 : 85 %. |
| CI/CD | D1 : NR ; D2 : 57 % ; D3 : 0 % ; D4 : NR ; D5 : NR. |
| Rédaction | D1 : 60 % ; D2 : 70 % ; D3 : 40 % ; D4 : 75 % ; D5 : 70 %. |
| Débogage | D1 : 55 % ; D2 : 65 % ; D3 : 50 % ; D4 : 50 % ; D5 : 70 %. |
| Validation | D1 : 15 % ; D2 : 5 % ; D3 : 0 % ; D4 : 20 % ; D5 : 40 %. |
| Algorithmique | D1 : 25 % ; D2 : 35 % ; D3 : 20 % ; D4 : 60 % ; D5 : 80 %. |
| Spécification | D1 : 25 % ; D2 : 30 % ; D3 : 20 % ; D4 : 50 % ; D5 : 50 %. |
| Conception | D1 : 25 % ; D2 : 30 % ; D3 : 20 % ; D4 : 55 % ; D5 : 60 %. |
| Idéation | D1 : 15 % ; D2 : 10 % ; D3 : 5 % ; D4 : 20 % ; D5 : 10 %. |

Les objectifs et plafonds du [protocole IA](AI_USAGE.md) restent distincts de ces bilans. Des estimations dépassent les plafonds prévisionnels ; elles sont conservées sans réduction artificielle. Les justifications et la méthode de chaque membre demeurent dans ses fichiers individuels : [D1](../membres/D1-mohamed-boughmadi/part-ia.json), [D2](../membres/D2-yacine-ferdjallah/part-ia.json), [D3](../membres/D3-melissa-benzidane/part-ia.json), [D4](../membres/D4-mohamet-thiam/part-ia.json), [D5](../membres/D5-salah-eddine-bekkari/part-ia.json).

## Assistance collective et relectures

Codex a assisté l'analyse des contributions, les résolutions de conflits, des corrections et leurs vérifications, la reprise D5, puis généré les raccordements collectifs à la demande de l'utilisateur. Le moteur D5 et ses tests proviennent d'un travail sauvegardé, lui-même issu d'un prototype assisté par IA. Les contributions manuelles humaines supplémentaires et les revues non documentées ne sont pas présumées.

Le présent rapport et sa mise en forme sont générés par Codex à partir des dossiers étudiants, des fiches et des références Git/CI, sur demande de l'utilisateur. Les contrôles effectués pour ce document portent sur les sources, les liens locaux, la génération et la pagination du PDF. Les sept captures illustrent des actions réellement effectuées sur une base dédiée avec le JAR de la release v0.1.3. Aucune suite de tests n'a été relancée ; ces observations ne valident pas exhaustivement tous les cas du parcours. La relecture humaine de cette synthèse reste à effectuer ; ces travaux documentaires ne sont pas ajoutés artificiellement aux pourcentages individuels.

Le dossier D1 référence une validation par Salah sur la PR 12 ; D2 déclare une relecture Yacine/Salah sans détail daté. Ces mentions conservent leur portée d'origine. Les revues automatisées d'intégration ne remplacent pas une revue par un autre étudiant ; les relectures restantes doivent être renseignées avec leurs observations réelles.

## Préparation de la deuxième itération

Après validation du parcours partagé, les prochaines fonctionnalités prévues sont : difficulté et budget d'indices pour D1 ; groupe minimal de déclarations incompatibles pour D2 ; suite de déplacements avec fenêtres horaires pour D3 ; stratégie d'interrogatoire du détective pour D4 ; choix du prochain indice pour D5. La conteneurisation et la reproductibilité sont collectives.

Le planning détaillé reste dans [RELEASES.md](RELEASES.md). La génération de ce rapport ne fige pas le rendu : le commit retenu, les bilans complétés et les modalités du dépôt devront être vérifiés par l'équipe. Le PDF R1 historique et les cinq dossiers individuels sont conservés comme sources de traçabilité.
