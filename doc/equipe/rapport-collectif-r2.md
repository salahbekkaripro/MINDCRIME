# MINDCRIME — Rapport collectif R2

**Un jeu d'enquête, cinq façons de faire avancer le raisonnement.**

Master 1 MIAGE en apprentissage — Université Paris Nanterre — 2026–2027. Rapport actualisé le 1er décembre 2026.

## Ce que fait le joueur

Une enquête commence par un crime, des suspects et quelques indices. Le joueur interroge les suspects, compare leurs déclarations et vérifie leurs déplacements. Il cherche ensuite quelles hypothèses restent possibles et pourquoi certaines peuvent être écartées.

Le programme ne donne pas une accusation au hasard : chaque résultat repose sur des règles calculées en Java. L'IA nous aide pendant le développement ; elle n'est pas appelée pour résoudre une partie.

## Cinq contributions qui répondent à cinq questions

| Membre | Question traitée et résultat pour le joueur |
| --- | --- |
| D1 — Mohamed BOUGHMADI | Comment créer une enquête résoluble ? Générer un crime et des indices permettant d'identifier un seul coupable. |
| D2 — Yacine FERDJALLAH | Ces témoignages peuvent-ils être vrais ensemble ? Repérer leurs contradictions et citer les déclarations concernées. |
| D3 — Melissa BENZIDANE | Ce déplacement était-il possible ? Comparer le temps disponible au plus court trajet. |
| D4 — Mohamet THIAM | Que répond un suspect ? Produire une réponse cohérente avec ce qu'il sait et ce qu'il a déjà déclaré. |
| D5 — Salah-Eddine BEKKARI | Quelles hypothèses restent possibles ? Expliquer les éliminations et signaler ce qui reste incertain. |

Chaque contribution possède un calcul Java, des données enregistrées, une API et un écran. L'API est le point d'échange entre l'écran et le serveur : le navigateur présente les résultats, le serveur applique les règles.

## Ce qui fonctionne aujourd'hui

Les cinq fonctionnalités disposent de parcours individuels. Un accueil commun les relie autour d'une même enquête : générer, interroger, confronter, vérifier puis déduire. Une information manquante doit rester une incertitude, jamais devenir une preuve contre un suspect.

Le lancement local utilise un compte de démonstration. Le mode **Alibi**, où plusieurs joueurs incarneraient les suspects, n'est pas terminé. Le parcours commun est implémenté ; sa validation complète reste à effectuer.


<!-- pagebreak -->

# Contribution D1 — Mohamed BOUGHMADI

<!-- page-pdf D1:1 -->

Page reproduite telle que transmise par D1, sans reformulation. [Ouvrir la page du PDF source](../membres/D1-mohamed-boughmadi/rapport-r2-transmis.pdf#page=1).

![Page 2 du rapport transmis par D1](../membres/D1-mohamed-boughmadi/preuves/r2/rapport-transmis/page-02.png)

<!-- pagebreak -->

# D1 — Réalisation, scénario et retour personnel

<!-- page-pdf D1:2 -->

Page reproduite telle que transmise par D1, sans reformulation. [Ouvrir la page du PDF source](../membres/D1-mohamed-boughmadi/rapport-r2-transmis.pdf#page=2).

![Page 3 du rapport transmis par D1](../membres/D1-mohamed-boughmadi/preuves/r2/rapport-transmis/page-03.png)

<!-- pagebreak -->

# D1 — Démonstration autonome et bilan IA

<!-- page-pdf D1:3 -->

Page reproduite telle que transmise par D1, sans reformulation. [Ouvrir la page du PDF source](../membres/D1-mohamed-boughmadi/rapport-r2-transmis.pdf#page=3).

![Page 4 du rapport transmis par D1](../membres/D1-mohamed-boughmadi/preuves/r2/rapport-transmis/page-04.png)

<!-- pagebreak -->

# Contribution D2 Yacine FERDJALLAH

<!-- page-pdf D2:1 -->

Page reproduite telle que transmise par D2, sans reformulation. [Ouvrir la page du PDF source](../membres/D2-yacine-ferdjallah/rapport-r2-transmis.pdf#page=1).

![Page 5 du rapport transmis par D2](../membres/D2-yacine-ferdjallah/preuves/r2/rapport-transmis/page-05.png)

<!-- pagebreak -->

# D2 — Variables, autonomie et limites

<!-- page-pdf D2:2 -->

Page D2 avec retrait des commentaires de brouillon, selon la demande de l’utilisateur. [Ouvrir la page du PDF source](../membres/D2-yacine-ferdjallah/rapport-r2-edite.pdf#page=2).

![Page 6 du rapport transmis par D2](../membres/D2-yacine-ferdjallah/preuves/r2/rapport-edite/page-06.png)

<!-- pagebreak -->

# D2 — Démonstration et bilan IA

<!-- page-pdf D2:3 -->

Page reproduite telle que transmise par D2, sans reformulation. [Ouvrir la page du PDF source](../membres/D2-yacine-ferdjallah/rapport-r2-transmis.pdf#page=3).

![Page 7 du rapport transmis par D2](../membres/D2-yacine-ferdjallah/preuves/r2/rapport-transmis/page-07.png)

<!-- pagebreak -->

# D3 — Vérifier un déplacement déclaré

**Melissa BENZIDANE — Chronologies.** Un suspect affirme être passé du Bureau à la Cuisine en cinq minutes. Le joueur doit pouvoir vérifier si le plan autorise réellement ce trajet.

## Chercher le trajet le plus court

Le plan est un **graphe** : les lieux sont les points, les passages sont les liens et leur poids est une durée en minutes. Dijkstra recherche le chemin dont la durée totale est la plus faible.

Il ne suffit pas de compter les passages : un passage de dix minutes peut être plus lent que trois passages de deux minutes. C'est pourquoi un parcours en largeur, qui minimise le nombre de passages, ne convient pas ici.

## Ne pas inventer les durées manquantes

Le moteur lance Dijkstra deux fois. La première recherche utilise uniquement les durées connues. La seconde attribue provisoirement zéro aux durées inconnues pour obtenir le meilleur cas imaginable, sans prétendre que ces passages sont réellement gratuits.

| Verdict | Ce que le résultat signifie |
| --- | --- |
| Compatible | Un trajet connu tient dans le temps annoncé. Cela ne prouve pas que le suspect l'a emprunté. |
| Incompatible | Dans un plan complet, même le meilleur cas est trop long, ou aucun chemin n'existe. |
| Non vérifiable | Les informations ne suffisent pas à décider. |

## Exemple autonome : le plan MANOIR

Bureau → Bibliothèque → Salon → Cuisine demande **neuf minutes**. Dix minutes disponibles donnent un verdict compatible ; cinq minutes donnent un verdict incompatible. Si une durée inconnue peut changer la réponse, le moteur conserve « non vérifiable ».

## Ce qui a été réalisé

| Couche | Réalisation |
| --- | --- |
| Calcul Java | CalculateurTrajet cherche le chemin ; VerificateurDeplacement compare les durées et produit le motif. |
| Données | Plans, lieux, liaisons et historique des vérifications ; migration V2026112901 et stockage JPA. |
| API | Consultation du plan, vérification d'un déplacement et lecture de son historique. |
| Écran | /chronologies.html : plan, formulaire, verdict, trajet et historique. |

Les 29 tests D3 documentés couvrent les durées inconnues, les plans incomplets et les cas limites. Une comparaison avec Floyd-Warshall vérifie les distances sur 200 graphes pseudo-aléatoires. Le bilan commun distingue ces résultats des essais du parcours intégré.

Source : [fiche D3 et exemples](../membres/D3-melissa-benzidane/features/v0.1.0-F1-deplacement-declare.md).

<!-- pagebreak -->

# D3 — Coût, autonomie et recul

## Les variables utiles

| Variable | Signification |
| --- | --- |
| V, E | Nombre de lieux et de liaisons du plan. |
| Durée connue | Temps de passage en minutes, positif ou nul. |
| Durée inconnue | Information manquante ; elle n'est pas une durée réelle de zéro minute. |
| Temps disponible | Écart entre l'heure d'arrivée déclarée et l'heure de départ. |

Une liste d'adjacence décrit les voisins de chaque lieu. Une file de priorité choisit le lieu suivant à explorer. Le coût des deux recherches reste **O((V + E) log V)** en temps et **O(V + E)** en mémoire. Les lancer deux fois change le facteur constant, pas l'ordre de grandeur.

Bellman-Ford est inutile pour des durées sans poids négatif. Floyd-Warshall calcule toutes les paires de lieux, alors que le joueur n'en demande qu'une ; il sert de référence aux tests. A* demanderait une estimation adaptée des distances, absente du modèle.

## Un plan de démonstration indépendant

Le réseau fixe MANOIR permet de montrer la fonctionnalité sans générer d'enquête D1. Les routes autonomes sont :

- GET /api/v1/reseaux/{reseauId} → **200**, plan chargé.
- POST /api/v1/parties/{partieId}/deplacements/verifications → **201**, vérification enregistrée.
- GET /api/v1/parties/{partieId}/deplacements/verifications → **200**, historique retrouvé.

Une saisie incorrecte donne 400 ; une ressource absente donne 404. Dans le parcours commun, le plan vient de D1 ; D4 utilise ses durées et D5 réutilise ses verdicts. D2 garde un rôle différent : détecter des déclarations contradictoires, notamment au même instant.

## Prévu, réalisé et retour de Melissa

Le déplacement isolé est réalisé. Les durées restent fixes et symétriques ; le passage de minuit et la suite de déplacements avec fenêtres horaires restent à traiter.

Melissa décrit avoir porté l'analyse du besoin, le choix de Dijkstra, la structure du code et son intégration, avec Claude Code pour des explications, suggestions et tests. Elle retient la prudence face aux informations inconnues. La principale limite est de vérifier un déplacement isolé, sans encore gérer toute une chronologie.

## Références

E. W. Dijkstra, « A note on two problems in connexion with graphs », 1959. Cormen et al., Introduction to Algorithms, 3e éd., chapitre 24 : plus courts chemins.

Sources : [fiche D3](../membres/D3-melissa-benzidane/features/v0.1.0-F1-deplacement-declare.md), [bilan IA D3](../membres/D3-melissa-benzidane/part-ia.json).

<!-- pagebreak -->

# D3 — Démonstration et bilan IA

![Capture réelle D3](../membres/D3-melissa-benzidane/preuves/r2/capture-deplacement-autonome.png)

D3 autonome — Sur MANOIR, Bureau à 20 h → Cuisine à 20 h 05 : le trajet minimal demande neuf minutes, pour cinq disponibles. Le résultat incompatible est enregistré dans l’historique.

**Araignée individuelle — Melissa BENZIDANE**

![Répartition individuelle IA D3](../membres/D3-melissa-benzidane/preuves/r2/araignee-individuelle.svg)

Taux repris du JSON individuel ; N/R reste distinct de zéro. Le complément ne mesure pas le travail manuel.

<!-- pagebreak -->

# Contribution D4 Mohamet THIAM

<!-- page-pdf D4:1 -->

Page reproduite telle que transmise par D4, sans reformulation. [Ouvrir la page du PDF source](../membres/D4-mohamet-thiam/rapport-r2-transmis.pdf#page=1).

![Page 11 du rapport transmis par D4](../membres/D4-mohamet-thiam/preuves/r2/rapport-transmis/page-11.png)

<!-- pagebreak -->

# D4 — Variables, autonomie et recul

<!-- page-pdf D4:2 -->

Page reproduite telle que transmise par D4, sans reformulation. [Ouvrir la page du PDF source](../membres/D4-mohamet-thiam/rapport-r2-transmis.pdf#page=2).

![Page 12 du rapport transmis par D4](../membres/D4-mohamet-thiam/preuves/r2/rapport-transmis/page-12.png)

<!-- pagebreak -->

# D4 — Démonstration et bilan IA

<!-- page-pdf D4:3 -->

Page reproduite telle que transmise par D4, sans reformulation. [Ouvrir la page du PDF source](../membres/D4-mohamet-thiam/rapport-r2-transmis.pdf#page=3).

![Page 13 du rapport transmis par D4](../membres/D4-mohamet-thiam/preuves/r2/rapport-transmis/page-13.png)

<!-- pagebreak -->

# D5 — Expliquer les hypothèses

**Salah-Eddine BEKKARI — Déduction.** Le joueur ne veut pas seulement une liste de suspects : il veut comprendre pourquoi une hypothèse est éliminée et ce qui empêche encore de conclure.

## Essayer les possibilités, garder les raisons

Le moteur explore les valeurs possibles des variables, par exemple le suspect. Il avance en profondeur puis revient au choix précédent : c'est une recherche avec retour arrière, ou **backtracking**.

À chaque étape, des règles rendent trois réponses : **compatible**, **incompatible** ou **indéterminé**. Une branche est coupée seulement si son impossibilité est certaine et ne peut pas être réparée par les choix suivants. Un simple manque d'information ne suffit pas à éliminer une hypothèse.

La recherche distingue quatre conclusions : aucun scénario, un scénario unique, plusieurs scénarios, ou un résultat incomplet. Plusieurs scénarios peuvent désigner le même coupable. Un budget limite l'exploration ; son épuisement interdit d'annoncer une certitude injustifiée.

## Exemple : huit minutes de trajet, cinq disponibles

Dans la démonstration autonome, Alice et Bruno sont des personnages fictifs. Sans horaire, Bruno reste à vérifier. Si un indice accessible établit huit minutes de trajet pour cinq minutes disponibles, son hypothèse peut être écartée avec la référence de cet indice.

L'explication ne doit pas révéler un indice caché. Une erreur de stockage ou de serveur reste une erreur technique, jamais une preuve contre un suspect.

## Ce qui a été réalisé

| Couche | Réalisation |
| --- | --- |
| Calcul Java | MoteurDeduction explore les hypothèses ; les règles sont injectées. ServiceDeduction coordonne la recherche et son enregistrement. |
| Données | Migration V2026113002 et table d5_analyse. Une analyse est liée à une partie, aux faits examinés et à leur visibilité. |
| API | GET /api/v1/parties/{id}/deduction → 200 ou 204 sans analyse courante ; POST sur la même route → 200. Ressource inaccessible : 404 ; service indisponible : 503. |
| Écran | /deductions.html affiche possibilités, éliminations, motifs et incertitudes. |

## Vérifications et raccordement

L'intégration D5 est documentée avec 28 contrôles supplémentaires couvrant notamment le moteur, les interfaces et la persistance. La suite commune atteint alors 146 tests. Le bilan collectif précise l'assistance IA utilisée pour cette réalisation.

Dans l'enquête commune, D5 reçoit les suspects D1 et les règles D2/D3 adaptées aux informations accessibles. Une nouvelle déclaration rend l'ancienne analyse périmée. Le bilan personnel est présenté à la page suivante.

Source : [fiche D5](../membres/D5-salah-eddine-bekkari/features/v0.1.0-F5-hypotheses-expliquees.md).

<!-- pagebreak -->

# D5 — Choix techniques et bilan personnel

## Les variables de la recherche

| Variable | Signification |
| --- | --- |
| variables | Questions et valeurs possibles ; le parcours commun fait varier seulement le suspect. |
| variableCoupable | Nom de cette variable, pas identité secrète du coupable. |
| partieId, revision | Partie et version des faits examinés. |
| indicesAccessibles | Références que l'explication est autorisée à citer. |
| maxNoeuds | Budget : 100 dans l'exemple autonome et 1 000 dans le parcours commun. |

Pour n variables d'au plus d valeurs, l'arbre comporte au plus **1 + d + … + d<sup>n</sup>** nœuds. Avec un budget B, au plus V = min(B, 1 + d + … + d<sup>n</sup>) nœuds sont évalués. Si une vérification coûte C, le temps est O(V × (n + C)), copie des choix comprise. La pile occupe O(n), plus les résultats et motifs conservés. Une seule variable avec s suspects donne au plus 1 + s nœuds, hors interruption.

## Pourquoi ce choix, plutôt qu'un solveur ?

Le retour arrière permet de suivre le raisonnement et de réutiliser les règles de vérification. Un solveur externe demanderait de traduire ces règles et de restituer leurs explications. Aucun comparatif ne démontre ici un gain de vitesse de l'une ou l'autre solution ; le choix privilégie la simplicité d'intégration et l'explication.

Le moteur fonctionne sans Spring ni base de données. Le parcours web autonome ajoute stockage et règles fictives. Dans l'enquête commune, des adaptateurs fournissent les vraies informations et les évaluateurs D2/D3.

## Bilan personnel de Salah-Eddine

**Points forts :** une fonctionnalité complète, des éliminations expliquées, une gestion prudente de l'incertitude et un moteur raccordable aux autres domaines.

**Points à améliorer :** seul le suspect varie dans le parcours commun ; la recherche générique reste exponentielle ; aucun comparatif avec un solveur n'a été réalisé. La validation finale du parcours partagé reste nécessaire.

Salah-Eddine explique avoir délégué des tâches qu'il maîtrisait pour se concentrer sur l'idéation, la conception et le pilotage de l'intégration. Il a privilégié le travail manuel sur les sujets à approfondir. L'IA a également participé aux réflexions : son rôle consistait à orienter les demandes, examiner les propositions et décider des adaptations.

Pour la rédaction (70 % IA), Salah-Eddine décrit à l'IA le travail réalisé, puis relit et corrige le texte proposé. Il a renseigné manuellement ses taux d'usage IA ; leur méthode et leurs limites accompagnent l'araignée à la page suivante.

Sources : [bilan personnel](../membres/D5-salah-eddine-bekkari/bilan-personnel.md), [bilan IA](../membres/D5-salah-eddine-bekkari/part-ia.json). Référence algorithmique : Russell et Norvig, Artificial Intelligence: A Modern Approach, 4e éd., chapitre 6.

<!-- pagebreak -->

# D5 — Démonstration et bilan IA

![Capture réelle D5](../membres/D5-salah-eddine-bekkari/preuves/r2/capture-deduction-commune.png)

D5 — Après les réponses d'Alice, les cinq hypothèses sont éliminées avec leurs motifs. Cette conclusion dépend des faits retenus, qui peuvent contenir un témoignage mensonger.

**Araignée individuelle — Salah-Eddine BEKKARI**

![Répartition individuelle IA D5](../membres/D5-salah-eddine-bekkari/preuves/r2/araignee-individuelle.svg)

D5 indique ne pas avoir pu récupérer l'estimation automatique antérieure et avoir ajusté les taux manuellement. **Ces estimations sont à interpréter avec précaution.**

<!-- pagebreak -->

# D5 — Incertitude et élimination expliquée

Les vues suivantes sont des exemples autonomes fictifs prédéfinis du même module D5. Elles ne démontrent ni un véritable multijoueur ni un interrogatoire D4 connecté. Les réponses et leurs motifs ont été calculés par le serveur de démonstration ; le contenu des captures n'a pas été modifié.

![D5 avant : horaire inconnu](../membres/D5-salah-eddine-bekkari/preuves/r2/capture-deduction-exemple-avant.png)

**Avant :** l'horaire manque, Bruno reste à vérifier et la conclusion reste indéterminée.

![D5 après : indice disponible](../membres/D5-salah-eddine-bekkari/preuves/r2/capture-deduction-exemple-apres.png)

**Après :** l'indice I-02 permet d'écarter Bruno, avec huit minutes de trajet pour cinq disponibles. Une absence d'information n'a pas été interprétée comme une preuve.

Ces deux vues sont distinctes de la partie commune présentée à la page précédente. Les essais servent à illustrer les comportements affichés, sans remplacer la validation exhaustive du parcours partagé.

<!-- pagebreak -->

# Du clic du joueur au résultat expliqué

## Une application, quatre responsabilités

**Écran → API → calcul Java → stockage.** L'écran recueille la demande. L'API la transmet au serveur. Le moteur applique les règles. Le stockage conserve la partie et ses résultats. L'écran affiche ensuite la réponse, sans calculer lui-même la solution.

![Architecture et classes principales](preuves/r2/architecture-classes-globale.png)

Diagramme fourni par Melissa, PR 30. Les boîtes regroupent les responsabilités ; une flèche indique qu'un élément en utilise un autre. Les moteurs D1 à D5 restent séparés des outils web et de base de données. Le centre commun les coordonne, sans recopier leurs algorithmes.

## Pourquoi cette séparation nous aide

Un moteur reçoit des données et renvoie un résultat : il peut être essayé avec un petit exemple indépendant. Le même moteur peut ensuite être utilisé dans l'enquête commune. Les interfaces appelées ports permettent de changer la façon de charger ou d'enregistrer les données sans réécrire les règles du jeu.

La partie est le point de rencontre des cinq domaines. Chaque domaine conserve ses propres données ; le raccordement traduit les identifiants, horaires et durées nécessaires. Les positions secrètes et le coupable restent côté serveur.

## Les outils, simplement

React et TypeScript affichent les écrans. Java 21 et Spring Boot 3.5 servent l'API et les moteurs. H2 conserve la démonstration locale ; un profil PostgreSQL est prévu. Flyway applique les évolutions de la base. Le JAR regroupe le serveur et les pages web pour simplifier le lancement.

Source : [architecture détaillée](ARCHITECTURE.md). Le diagramme décrit le code au commit 468cf8e.

<!-- pagebreak -->

# Comment les cinq contributions se rejoignent

## Le parcours d'une même enquête

D1 crée le crime, le plan, les suspects et les indices. D4 utilise l'histoire privée et les durées D3 pour répondre aux questions. Chaque réponse devient une déclaration examinée par D2. D3 vérifie les déplacements demandés par le joueur. D5 compare enfin les hypothèses aux informations visibles et explique les éliminations.

![Classes et relations du parcours commun](preuves/r2/raccordement-classes-global.png)

Diagramme de classes fourni par Melissa, PR 30. **ServicePartieLiee** est le coordinateur. Il appelle les moteurs existants et conserve les données d'une même partie ; il ne remplace aucun de leurs calculs.

## Ce qui doit rester cohérent

Une réponse et sa déclaration sont enregistrées ensemble. Une nouvelle déclaration rend l'ancienne analyse D5 périmée. Les explications ne révèlent pas les positions privées. Les règles D2 vérifient la logique ; D3 vérifie les durées. Une donnée manquante reste une incertitude.

## Pourquoi plusieurs recherches avec retour arrière ?

D1 cherche une histoire valide ; D4 cherche une réponse cohérente ; D5 explore les hypothèses restantes. Leurs arbres portent sur des choix différents. Le retour arrière garde ces décisions explicites et facilite les explications. Choco, OR-Tools ou SAT demanderaient un modèle et une gestion des explications supplémentaires ; aucune supériorité de performance n'est revendiquée sans comparaison. Référence : Russell et Norvig, 4e éd., chapitre 6.

L'historique Git conserve les contributions et leurs corrections : [bilan d'intégration](INTEGRATION_PR_2026-11-30.md). Les contrats et routes du parcours commun sont détaillés dans [le guide de raccordement](INTEGRATION_PARCOURS.md).

<!-- pagebreak -->

# Vérifications et limites

## Des résultats à lire avec leur périmètre

Ce tableau rassemble les exécutions déjà documentées. Aucune suite Java/React, aucun contrôle qualité et aucun test d'intégration n'ont été relancés pour cette révision du rapport.

| Vérification | Résultat disponible et limite |
| --- | --- |
| Tests Java | 70 au socle D1/D2, puis 99, 118 et enfin 146 après D5 ; aucun échec lors des exécutions correspondantes. Ces nombres sont successifs, pas additionnables. |
| Frontend | Compilation TypeScript et construction Vite réussies après intégration. |
| CI de référence | [Exécution 46441767894](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46441767894), commit db4929c : construction et suite de 146 tests réussies. Ce n'est pas une démonstration complète de l'enquête commune. |
| Qualité ciblée D2 | 37 fichiers sans violation Checkstyle ; couverture de 84,97 % des lignes et 74,51 % des branches sur ce périmètre, pas sur toute l'application. |
| API et navigation | Des parcours individuels D1–D4 ont été exercés sur H2 et PostgreSQL 14, avant le raccordement final. Ils ne valident pas tout le parcours commun ni PostgreSQL 17. |
| Captures | Observations ciblées des écrans et de leurs résultats ; elles illustrent le fonctionnement, sans constituer une suite de tests exhaustive. |
| Docker | Dockerfile et compose.yaml fournis ; configuration Compose validée précédemment pour 8080 et 8081. Construction et démarrage non exécutés : accès au moteur Docker refusé sur le poste. |

## Lancer la démonstration

Depuis la racine du dépôt, **./lancer.sh** construit sans tests et lance http://127.0.0.1:8080/. Le compte local est **demo / mindcrime-demo**. Les données H2 restent sur disque. Le lanceur a été publié sous v0.1.1 ; la configuration Docker a été ajoutée à develop sous v0.1.2.

Avec Docker installé et accessible, **docker compose up --build** est la commande prévue. Le guide [Docker](DOCKER.md) explique le port et le volume conservant les parties. La présence des fichiers ne signifie pas que le conteneur a été validé en fonctionnement.

## Limites techniques et prochaines étapes

- Dérouler l'enquête commune de bout en bout : reprise de partie, erreurs, droits et mise à jour des analyses.
- Vérifier le lancement des conteneurs et le parcours commun sur la version PostgreSQL cible.
- Développer le mode Alibi multijoueur, au-delà du compte de démonstration actuel.

Ces limites sont regroupées ici pour distinguer clairement réalisation, exécution technique et validation métier.

<!-- pagebreak -->

# Équipe et IA : la répartition

Chaque axe représente une activité. Le trait **plein avec ronds pleins** donne la moyenne IA ; le trait **pointillé avec carrés creux** donne le complément à 100 %. Ce complément ne mesure pas directement les lignes saisies à la main ni le temps humain.

![Répartition collective IA et équipe](../rendus/R2-premieres-fonctionnalites/usage-ia/araignee-collective.svg)

| Compétence | IA moyenne / Complément | Bilans |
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

Pour chaque activité, nous faisons la moyenne des estimations renseignées, avec le même poids par membre. Les valeurs absentes sont exclues ; un zéro déclaré reste zéro. La CI/CD n'a que deux réponses : sa moyenne est donc moins représentative. Il n'y a pas de pourcentage unique de l'ensemble du projet.

Les taux D5 ont été ajustés manuellement, selon la méthode indiquée avec son araignée. Ils appellent donc une prudence particulière dans la lecture de cette moyenne.

Les objectifs et plafonds restent dans les bilans sources, séparément des résultats.

<!-- pagebreak -->

# IA : notre méthode et la suite

## Comment nous estimons son apport

Chaque membre estime, activité par activité, la place de l'IA à partir des tâches et traces disponibles. Ces taux approximatifs décrivent l'assistance au résultat produit ; ce ne sont ni des chronomètres ni des statistiques Git. L'IA peut générer beaucoup de texte ou de code rapidement, tandis qu'une décision de conception ou une relecture humaine prend du temps sans produire autant de lignes.

| Compétence | D1 / D2 / D3 / D4 / D5 : part IA estimée |
| --- | --- |
| Code | 65 / 65 / 40 / 85 / 80 % |
| Tests | 45 / 45 / 15 / 80 / 85 % |
| CI/CD | NR / 57 / 0 / NR / NR |
| Rédaction | 60 / 70 / 40 / 75 / 70 % |
| Débogage | 55 / 65 / 50 / 50 / 70 % |
| Validation | 15 / 5 / 0 / 20 / 40 % |
| Algorithmique | 25 / 35 / 20 / 60 / 80 % |
| Spécification | 25 / 30 / 20 / 50 / 50 % |
| Conception | 25 / 30 / 20 / 55 / 60 % |
| Idéation | 15 / 10 / 5 / 20 / 10 % |

NR signifie non renseigné ou non applicable, pas zéro. Les justifications, objectifs et plafonds sont conservés dans les cinq bilans individuels. Certains taux dépassent les plafonds prévus ; ils n'ont pas été diminués pour masquer cet écart.

Pour D5, l'ajustement manuel repose sur les souvenirs et les traces disponibles, avec une aide de Codex pour l'estimation et la formulation. Les interventions manuelles ne peuvent pas être détaillées intégralement.

## Ce qui vient des membres et de l'assistance

Les membres ont défini les besoins, orienté les demandes et examiné les propositions. Les outils IA ont contribué aux explications, au code, aux tests et à la rédaction. Codex a réalisé des adaptations d'intégration et la synthèse collective ; pour D5, il a repris le moteur et ses 19 tests issus d'un prototype assisté, puis adapté les interfaces Boot/Jackson. Une relecture du rapport a été effectuée.

Les captures ont plusieurs origines : preuve autonome D1 fournie par Mohamed, capture D4 reçue dans son PDF, captures locales du parcours commun et exemples fictifs D5. Le [relevé des captures](CAPTURES_R2.md) précise leur provenance. Les sept diagrammes de classes fournis par Melissa (PR 30) suivent en annexe, avec leur propre pagination A1 à A7. Ils sont aussi disponibles dans [la lecture des diagrammes](DIAGRAMMES_R2.md).

## R3 : de nouvelles capacités de calcul

La prochaine itération vise une feature majeure par membre : recherche d'indices sous contraintes de difficulté (D1), noyau minimal de contradictions (D2), suite de déplacements avec fenêtres horaires (D3), stratégie d'interrogatoire par expectimax (D4), choix d'un indice par gain d'information (D5). Ces pistes devront être justifiées et validées ; elles ne sont pas encore livrées. Docker et la reproductibilité restent un travail collectif.

Les [bilans individuels](../rendus/R2-premieres-fonctionnalites/usage-ia/bilans-individuels/), le [protocole IA](AI_USAGE.md) et le [plan des features](PLAN_FEATURES.md) détaillent cette méthode et les objectifs de la prochaine itération.
