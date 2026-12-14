# Intégration R3 dans develop

Travail collectif préparé avec Codex à la demande de l’utilisateur, le 10 décembre
2026. Les PR D2 #33, D1 #34, D4 #36 et D5 #35 sont assemblées localement avant
publication des corrections. Aucune nouvelle relecture humaine n’est revendiquée.

## Contrat commun

Une Partie possède un mode immuable ENQUETE ou ALIBI et un propriétaire serveur.
D1 fournit la difficulté, le budget, le crime, le réseau et la vérité privée.
Les indices sont révélés progressivement ; les positions non examinées restent
privées. Les exemples autonomes des cinq membres sont conservés.

D2 conserve les déclarations, y compris PRESENCE_PARMI, et fournit la révision
visible et le noyau minimal. D3 vérifie les trajets du réseau généré par D1.
D4 reçoit le scénario généré pour les interrogatoires et l’expectimax en mode
Alibi. Les réponses deviennent des déclarations D2 dans la même transaction.
D5 réutilise la déduction R2 avec les contraintes D2-B et recommande des
vérifications de positions sur cette même Partie. L’examen confirme une position
issue de D1 ; un interrogatoire reste une déclaration potentiellement mensongère.

## Recommandation et réponses incertaines

Le catalogue fictif D5 reste réservé à l’écran autonome. Pour le parcours commun,
le modèle utilise seulement les suspects, le crime, le plan D3 et les faits visibles.
Il énumère les trajets possibles de chaque suspect sous chaque hypothèse de
culpabilité, avec un budget explicite. Les candidats sont équiprobables ; les
trajets compatibles d’un suspect dans une hypothèse le sont aussi. Le score est
l’information mutuelle entre la réponse et le coupable supposé : entropie des
réponses moins entropie conditionnelle. Il ne suppose pas qu’un suspect innocent
a forcément une réponse unique. Aucun score n’utilise les positions réelles ou
le vrai coupable. Une énumération interrompue interdit la recommandation.

Les recommandations sont enregistrées avec la révision D2-B et les observations
confirmées. Une nouvelle déclaration ou révélation périme le calcul précédent.
Les modèles et budgets sont explicités dans l’interface ; un score n’est pas une
preuve de culpabilité. En cas de contradictions, aucune unicité n’est annoncée.

## Migrations et conservation

Le numéro 2026120901 est conservé pour D5, déjà utilisé sur le poste de lancement.
Le SQL D1 de la PR non intégrée reçoit le numéro 2026120902, sans changement de son
contenu. D4 reste 2026120903 ; le raccordement utilise 2026121001. Aucun SQL des
rendus R1/R2 n’est réécrit. Les bases personnelles ne servent pas aux tests.
Une base expérimentale D1 ayant déjà appliqué son ancien numéro 2026120901 doit
faire l’objet d’une reprise explicite avant ouverture avec le paquet collectif :
ne pas effacer sa base ni lancer un repair automatique. Les bases D5 existantes
conservent leur migration et leurs données.

## Validation attendue

Compilation backend/frontend, tests ciblés des migrations, des modèles et des
contrats communs, puis parcours navigateur ENQUETE et ALIBI avec reprise. La CI
GitHub garde ses contrôles. Les résultats réels et limites seront ajoutés avant
les fusions distantes. Main, les tags et les releases restent hors périmètre.

## Implémentation et coût du modèle

Le service `ServiceParcoursR3` coordonne les cas d’utilisation étudiants via leurs
ports. `ContexteDeductionR3` fournit au moteur R2 les seuls faits accessibles et
le modèle `ModeleTrajets`. Le modèle factorise les trajectoires des personnes sous
chaque hypothèse de culpabilité, conformément aux règles D1 : une seule personne
au lieu du crime à son créneau, trajets indépendants et contraintes de présence.
Avec H candidats, N suspects, L lieux et T créneaux, l’énumération a une borne
O(H × N × L^T × T), avant classement des N × T vérifications. Le budget partagé
est de 100 000 nœuds ; une interruption rend le résultat incomplet. Les trois
créneaux actuels limitent le volume. Les suspects sont équiprobables à chaque
analyse et les trajectoires compatibles uniformes par personne/hypothèse ; ces
poids ne décrivent pas la distribution réelle du générateur D1.

L’interface sert les mêmes observations à D2, D3 et D5. Une observation confirmée
n’est pas confondue avec un témoignage : la projection comporte la liste des
examens et leurs déclarations sources. Les conclusions restent conditionnelles
aux déclarations retenues ; une contradiction interdit la recommandation.
Le score D1 et la difficulté sont conservés sans remplacer le calcul de Shannon.

En mode Alibi, le scénario et le plan proviennent de la partie D1/D3. La réponse
est persistée dans les tables D4 et comme déclaration D2 dans la même transaction.
Le joueur ne reçoit pas les preuves ou les probabilités calculées sur les preuves
privées du détective. Une réponse porte l’instant attendu : une ancienne question
rejouée est refusée en 409. Les anciennes routes publiques D1/D4, les routes
publiques D3/D4 sous `/parties` et le parcours R2 refusent les parties liées R3.
Les routes D2 restent disponibles sur les faits autorisés ; en Alibi, les réponses
passent par l’interrogatoire pour conserver l’état du jeu.

## Reprise d’une ancienne base H2 D1

Arrêter l’application avant la reprise. L’outil suivant est réservé aux bases
locales de démonstration H2 avec le compte `sa` sans mot de passe ; il refuse un
historique ne correspondant pas à l’ancienne migration D1. Utiliser un JDK 21 et
le pilote H2 déjà téléchargé par Maven :

```bash
"$JAVA_HOME/bin/java" -cp "$HOME/.m2/repository/com/h2database/h2/2.4.240/h2-2.4.240.jar" \
  scripts/integration/ReprendreBaseD1.java \
  /chemin/ancienne-base-d1 /chemin/nouvelle-base-integree
```

Les chemins sont fournis sans suffixe `.mv.db`. La destination doit être absente.
L’outil ouvre l’original en lecture seule, exporte les tables puis recrée une
copie. Seule la copie reçoit la correspondance d’historique D1 `0901 → 0902`, avec
le même checksum SQL. L’application intégrée peut ensuite migrer cette copie.
Le test vérifie l’empreinte SHA-256 inchangée de l’original, la conservation de la
partie et la validation Flyway de la copie. Il n’existe aucun `repair` automatique.
Le chemin habituel du script `lancer.sh` n’est pas changé par cet outil : choisir
explicitement la copie par l’URL JDBC pour le premier démarrage.

Les anciennes parties du parcours R2 restent lisibles ; leurs indices déjà
accessibles restent connus et sont pris en compte par l’adaptateur D5. Les
nouvelles actions de révélation R3 se jouent sur les nouvelles parties. Les
rapports et preuves des rendus précédents restent historiques.

## Limites de livraison

Le compte unique de démonstration est conservé. Le mode par partie fixe une vue
détective ou suspect ; il ne constitue pas un système multijoueur authentifié.
L’intégration du 10 décembre utilisait D3-A. Aucun nouveau tag,
release ou déploiement de main n’est demandé. Les résultats d’exécution et captures
figurent dans [les preuves collectives](preuves/r3/README.md).

## Emplois du temps de Mélissa (PR 37)

Dans les modes Enquête et Alibi, l’onglet Déplacements permet de vérifier de 1 à 20 étapes sur le réseau de la partie. Le serveur rattache chaque résultat au suspect et au dossier du joueur connecté. La lecture du dossier restitue les étapes et leur verdict. Vérifier un récit hypothétique ne crée aucune observation D2. L’affaire autonome du manoir reste accessible depuis l’accueil.

## Enquête à deux (PR 38)

Depuis l’accueil, Holmes crée une partie et Watson la rejoint avec son code. Leurs jetons donnent accès à des pièces différentes de l’affaire du manoir. Les deux rôles partagent l’avancement des chapitres, trois appels et une accusation commune. Le serveur enregistre chaque action sous verrou de partie. L’interface transmet le chapitre et, lors d’un appel, le nombre d’appels affiché pour détecter les doubles envois. L’affaire utilise D3 pour les alibis et D2 pour les témoignages. La génération d’affaires coopératives par D1 reste une évolution.
