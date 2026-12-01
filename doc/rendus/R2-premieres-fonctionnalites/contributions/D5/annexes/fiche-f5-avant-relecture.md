> Archive antérieure à la relecture du 1er décembre 2026. Les statuts ci-dessous sont historiques ; consulter la fiche F5 actuelle.

# F5 — Hypothèses et déductions expliquées

- Version visée : v0.1.0
- Responsable : D5 · Salah-Eddine BEKKARI · `salahbekkaripro`
- Statut : travail restauré et adapté pour cohabiter avec D1–D4 ; scénario autonome vérifié. Relecture de conception par un autre membre et approbation de PR à obtenir. La confirmation antérieure de Salah-Eddine est conservée dans l’historique, sans valoir revue par un autre membre.
- Issue, PR et commit de livraison : à renseigner.

## Besoin et scénario

En tant que joueur, je vois les scénarios encore possibles et les raisons pour lesquelles certains sont écartés, à partir des seuls indices auxquels j'ai accès. En mode Alibi, l'analyse est conditionnelle aux déclarations retenues dans la révision de la partie.

Scénario de bout en bout autonome pour D5 sur une partie de base déjà jouable. Le jeu fournit deux suspects, Alice et Bruno, ainsi qu'un indice public `I-02` sur leurs horaires. Avant l'interrogatoire, l'heure de départ de Bruno manque. Le joueur ouvre l'écran des déductions, demande une analyse et voit Bruno conservé avec la raison « L’heure de départ est inconnue ». Après l'interrogatoire, une nouvelle révision de la même partie révèle l'horaire. Le joueur relance l'analyse et voit l'hypothèse de Bruno écartée, avec l'explication « Le trajet demande huit minutes. Il en avait cinq. » Un second joueur qui n'a pas reçu `I-02` conserve Bruno parmi les scénarios à vérifier. Le résultat est enregistré, restitué par l'API et visible dans l'écran.

Ce scénario s'appuie uniquement sur la partie de base, les deux vérifications simples définies par ses données de démonstration et D5. Il ne requiert pas l'installation des features D1, D2, D3 ou D4. Le raccordement ultérieur à leurs données reste un scénario d'intégration distinct.

## Contrat proposé pour le raccordement

Le cas d'utilisation construit une entrée figée pour une `Partie` et sa révision. Elle contient les variables ordonnées et leurs domaines finis, l'identifiant de la variable suspect, les références d'indices visibles et un budget positif de nœuds décidé côté serveur. Le moteur Java reçoit ces données et des évaluateurs injectés. Les signatures et le type partagé de `Partie` seront confirmés avec l'équipe.

| Domaine | Échange proposé |
| --- | --- |
| Partie de base | Fournit une partie jouable, les suspects, les indices accessibles et une révision. |
| Vérifications disponibles | Contrats optionnels. Le scénario D5 autonome fournit les deux vérifications simples avec ses données de démonstration. En intégration, tout module peut fournir une vérification conforme au contrat. |
| D5 · Déduction | Explore les affectations et renvoie les scénarios compatibles, ceux à vérifier, les branches écartées et leurs motifs. Indique la révision analysée, si la recherche est exhaustive et si la conclusion a pu être établie. |

Pour chaque affectation, une vérification rend `COMPATIBLE` avec les contraintes disponibles, `INDETERMINE` faute d'éléments, ou `INCOMPATIBLE` avec un motif justifié. Si un évaluateur requis n'est pas raccordé, le cas d'utilisation maintient l'incertitude. Un résultat incompatible sur une affectation partielle doit rester vrai pour **toutes** ses extensions. Une erreur de vérification remonte au cas d'utilisation. Un motif qui cite une référence hors du périmètre visible invalide le résultat et ne doit pas apparaître dans la réponse.

Les tests et le scénario de bout en bout D5 fournissent leurs propres règles de vérification dans un jeu de données autonome. En intégration, ces mêmes contrats pourront recevoir des règles d'autres features. Aucune feature ne devient obligatoire pour faire fonctionner le scénario D5.

## Algorithme et garanties

Recherche en profondeur avec retour arrière et élagage. À chaque nœud, le moteur évalue les variables déjà affectées. Une incompatibilité certaine coupe la branche. Dans les autres cas, il essaie les valeurs de la variable suivante. Une affectation complète est conservée dans les scénarios compatibles ou rangée parmi les non résolus, selon les réponses des évaluateurs. L'ordre fixe des variables et de leurs valeurs rend le parcours reproductible pour une même entrée.

Avec `n` variables d'au plus `d` valeurs, l'arbre complet peut contenir jusqu'à `1 + d + … + dⁿ` nœuds. Le temps est proportionnel aux nœuds visités, multipliés par le coût des évaluations et de la copie du chemin courant. La pile et l'affectation courante utilisent un espace linéaire en profondeur. La mémoire des résultats dépend aussi du nombre de scénarios et de motifs conservés. Un budget de nœuds borne le parcours. L'énumération exhaustive sans élagage reste utile comme référence de test sur de petits jeux. Un solveur externe ajouterait une dépendance et demanderait un travail spécifique de restitution des motifs.

- Un conflit certain permet d'écarter une branche même si une autre vérification reste indéterminée.
- Une recherche interrompue peut fournir des résultats partiels. Elle ne suffit pas pour annoncer un scénario unique, un suspect unique ou l'absence de scénario.
- Plusieurs scénarios compatibles peuvent désigner le même suspect. L'unicité d'un suspect et celle du scénario sont calculées séparément.
- Une conclusion définitive exige un parcours exhaustif sans scénario non résolu. Une incompatibilité citée dans la réponse doit être expliquée par des données visibles au moment de l'analyse.

## Conception des quatre couches

| Couche | Contrat |
| --- | --- |
| BD | Conserver l'analyse et ses motifs liés à l'identifiant de la partie de base, à sa révision et au périmètre de visibilité utilisé. Restituer uniquement une analyse correspondant aux droits du joueur. |
| Backend | Mettre le parcours dans `moteur/deduction`. Le cas d'utilisation prépare les entrées autorisées, injecte les évaluateurs, puis appelle le port de persistance. |
| API REST | Proposer `GET /api/v1/parties/{id}/deduction` pour restituer le résultat visible et sa révision. Définir avec l'équipe l'action qui déclenche le calcul. Prévoir une erreur structurée si la partie est introuvable ou inaccessible. |
| Frontend | Afficher les scénarios compatibles, les éliminations justifiées et l'état incomplet. L'écran utilise la réponse de l'API et distingue une révision courante d'une analyse qui doit être recalculée. |

## Critères d'acceptation

- [x] Un motif visible et valide écarte la branche B avec sa référence `I-02`.
- [x] Une partie de base jouable, sans autre feature installée, permet d'ouvrir D5, de lancer l'analyse, de voir l'explication et de retrouver le résultat après sauvegarde.
- [x] Sur une même partie, le joueur 1 voit l'heure inconnue en révision 1 et l'élimination justifiée par I-02 en révision 2. Au même moment, le joueur 2 conserve l'hypothèse ouverte avec une raison publique. L'API et l'écran respectent ces vues distinctes.
- [x] Une contradiction certaine écarte toutes les extensions de l'affectation concernée. Sur de petits jeux, les scénarios compatibles coïncident avec une énumération de référence.
- [x] Le moteur distingue plusieurs scénarios pour un même suspect et préserve l'incertitude quand le budget interrompt la recherche.
- [x] Une panne d'évaluateur et un motif citant un indice caché sont distingués d'une incompatibilité métier.
- [x] Une feature ajoutée peut fournir une vérification au contrat D5 sans devenir requise pour le scénario autonome ni modifier son comportement quand elle est absente.

## Relecture et traçabilité

Salah-Eddine a confirmé la relecture de la fiche avant le développement. Nom du relecteur et observations à compléter par l'équipe. La répartition des responsables et fournisseurs des contrats reste modifiable par l'équipe.

Codex a rédigé cette proposition, repris les classes de déduction et leurs tests depuis le [prototype séparé](https://github.com/salahbekkaripro/MINDCRIME-demo/tree/cba137a15054a6cd97fd04a4771175495ff3e111/backend/src/main/java/fr/miage/mindcrime/moteur/deduction), puis réalisé le service, les adaptateurs, l'écran et les tests de parcours sur la branche D5. Les vérifications de la branche universitaire sont consignées dans le [dossier du membre](../dossier.md).

Vérification de la référence sur le commit `cba137a`. Le moteur Java pur et `DemonstrationDeduction` ont compilé avec `javac --release 17`. L'exécution de la démonstration donne un scénario unique avec P1 et P2, deux scénarios après retrait de P2 et une conclusion indéterminée avec un budget d'un nœud. Cette vérification porte sur le prototype et ses évaluateurs fictifs. La cible du projet reste Java 21.


## Reprise et cohabitation avec develop — 30 novembre 2026

La demande de l’utilisateur porte sur D5 pour R2, après correction de la mention
initiale D2. Le travail non commité de `feature/d5-hypotheses-r2` est repris du
stash sans l’appliquer sur la copie principale ni le supprimer. La branche est
rapprochée de develop `159de13`, qui contient D1 à D4. Les sources métier du moteur
D5 et leurs 19 tests sont préservés.

Adaptations : Boot 3.5/Jackson 2 existants conservés, sérialisation et tests adaptés,
migration D5 non publiée V1 renommée en `V2026113002__d5_analyses.sql` pour éviter
la V1 D1, erreurs `problem+json` limitées au contrôleur D5 et page Vite dédiée
`deductions.html` avec navigation depuis les trois pages existantes. Aucun SQL
publié, manifest Maven/npm ou fichier de verrouillage n’est réécrit. Le PDF R1
et ses sources sauvegardées ne sont pas repris dans cette contribution.

Le profil de démonstration commun active les exemples fictifs D5 ; hors demo et
d5-exemple, l’absence d’une vraie `SourcePartieDeduction` donne 503. Un fournisseur
explicite peut remplacer les exemples, ce qui est testé au niveau du contexte
Spring. Les règles logiques et temporelles des exemples restent des doublures
identifiées. Aucun raccordement aux vraies parties, aux référentiels D2 ou aux
interrogatoires D4 n’est inventé. Les vues « joueurs » de la démonstration sont
prédéfinies et publiques ; elles ne constituent pas une authentification multijoueur.

Les nouveaux contrôles couvrent le remplacement de la source, la cohabitation D1/D5
et le maintien de la sécurité D2, la migration depuis les cinq SQL déjà intégrés
et le refus d’une analyse stockée illisible sans fuite de son contenu. Les résultats
finals et limites sont consignés dans le dossier D5 et le README backend.

Usage significatif d’IA : Codex a restauré les sources, rédigé les adaptateurs et
les tests d’intégration, adapté l’écran et préparé la publication. Le code récupéré
avait déjà une origine assistée documentée. Les dix axes de part-ia.json sont
conservés, sans inventer de taux individuels ni de corrections manuelles humaines.
La revue par un autre membre reste à effectuer, sur le code et cette fiche.


## Vérifications et publication préparée — 30 novembre 2026

- JDK Temurin 21.0.13.1+2 ; Node 20.19.6 / npm 10.8.2.
- `npm ci --prefix frontend`, puis `npm run build --prefix frontend` : réussis,
  TypeScript validé et quatre pages Vite produites.
- `sh backend/mvnw -B -ntp -f backend/pom.xml clean verify`, avec JAVA_HOME de
  processus : **146 tests, zéro échec/erreur/ignoré, BUILD SUCCESS**. Les 118 tests
  D1–D4 sont conservés. Les 28 contrôles supplémentaires sont les 19 tests du moteur,
  cinq tests HTTP/persistance D5, deux tests de source remplaçable, un test de
  cohabitation et un test de migration.
- Le script commun de mesures a été exécuté avant l’instruction d’arrêt des
  contrôles qualité : 146 tests, 37 fichiers D2 contrôlés, zéro violation ; périmètre
  D2 inchangé (84,97 % lignes et 74,51 % branches), pas une couverture globale D5.
- Un passage verify sans clean avait produit un rapport Checkstyle vide depuis
  son cache. Un build propre a rétabli les 37 fichiers attendus, sans assouplir le
  manifeste ni désactiver les contrôles.
- Aucun nouveau test de qualité local n’est lancé après la demande de l’utilisateur.
  Aucun nouveau parcours navigateur n’est annoncé exécuté pour cette reprise.
  Les tests HTTP automatisés ci-dessus ne remplacent pas une revue visuelle.
- Le moteur de 12 classes est identique au code sauvegardé. POM, dépendances npm,
  lock, migrations publiées et PDF R1 sont conservés. Le stash initial reste intact.
- La CI commune se déclenchera automatiquement sur le SHA publié ; ses résultats
  distants seront renseignés après observation. La revue par un autre membre reste
  nécessaire et doit porter sur la fiche et le code.


## Actualisation du bilan IA et du rapport collectif

Les dix axes du bilan sont conservés avec les estimations de l'usage réel, établies avec l'aide de l'IA et indiquées
dans `../part-ia.json` ; la CI/CD reste non renseignée. Les apports personnels en
Code, Tests, Rédaction et Algorithmique sont encore à préciser avec des exemples
réels. Ils ne sont pas déduits des taux ni inventés à partir d'une relecture.
Le rapport collectif détaille séparément chaque contribution. L'araignée commune
présente une moyenne non pondérée par axe sur les taux renseignés et une part
équipe calculée par complément, avec les effectifs et sans taux global du projet. Codex a reformulé
les justifications et produit les graphiques vectoriels à la demande de
l'utilisateur. Vérifications limitées aux données et à la génération documentaire ;
aucune suite applicative relancée, aucune revue humaine supplémentaire affirmée.
Prochaine étape : préciser les apports personnels et relire le bilan et le rapport.
