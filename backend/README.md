# Backend métier MINDCRIME — parcours D1 à D5

Pour lancer le frontend et le backend dans un conteneur, utiliser
`docker compose up --build` depuis la racine du dépôt. Voir les
[instructions Docker](../doc/equipe/DOCKER.md) pour le port, le volume H2 et les
prérequis. La configuration est préparée ; sa construction et son démarrage
restent à vérifier sur un poste disposant de l'accès au moteur Docker.

Le serveur rassemble les contributions D1 à D5 sous Java 21 / Spring Boot 3.5.0.
L'accueil commun relie génération, interrogatoires, contradictions, trajets et
hypothèses sur une même partie ; les parcours autonomes restent accessibles.
Le profil `demo` utilise H2 sur disque et le compte local `demo / mindcrime-demo`.
JDBC et JPA partagent le DataSource, avec des migrations Flyway additives.
Voir le [contrat du parcours commun](../doc/equipe/INTEGRATION_PARCOURS.md).

Les sections de cohabitation D1/D2 et les résultats de simulation ci-dessous
conservent leurs dates et périmètres historiques. Le rapport R2 consigne des
essais sur PostgreSQL 14 antérieurs au raccordement final ; ils ne valident pas
PostgreSQL 17 ni le parcours commun complet. Les
[limites actuelles](../doc/equipe/ARCHITECTURE.md) restent explicites.


## Prérequis et vérification

Un JDK 21 ou plus récent est nécessaire ; le compilateur cible Java 21 avec `--release 21`. Vérifier `java -version` et `JAVA_HOME` avant le build. Node 22.12+ et npm sont nécessaires pour construire l'interface. Le Java système n'est pas modifié par ce projet. Le Maven Wrapper Apache 3.3.4 télécharge Maven 3.9.11 au premier lancement ; un accès réseau est nécessaire pour les outils et dépendances. Le moteur seul utilise uniquement Java ; le serveur utilise les dépendances gérées par Spring Boot.

Depuis la racine, sous PowerShell, choisir au besoin un JDK seulement pour le processus courant :

```powershell
$env:JAVA_HOME = '<chemin-vers-votre-JDK-21-ou-superieur>'
Push-Location frontend
npm.cmd ci
npm.cmd run build
Pop-Location
.\backend\mvnw.cmd -f backend/pom.xml verify
& "$env:JAVA_HOME/bin/java.exe" -jar backend/target/mindcrime-backend-0.1.0-SNAPSHOT.jar
```

Sous un shell POSIX avec `JAVA_HOME` correctement défini :

```bash
npm --prefix frontend ci
npm --prefix frontend run build
sh backend/mvnw -f backend/pom.xml verify
"$JAVA_HOME/bin/java" -jar backend/target/mindcrime-backend-0.1.0-SNAPSHOT.jar
```

Construire le frontend avant le JAR : Maven copie `frontend/dist/` dans les ressources statiques. Puis ouvrir **http://127.0.0.1:8080/** et utiliser le compte local **demo / mindcrime-demo**, déjà indiqué dans l'écran. Le serveur écoute par défaut uniquement sur la boucle locale. Arrêter avec Ctrl+C ; les données restent dans `.data/mindcrime.mv.db`, relativement au dossier depuis lequel le serveur a été lancé. Les commandes ci-dessus supposent la racine du dépôt.

La commande `verify` compile les sources, exécute les tests et produit le JAR serveur avec ses dépendances. Elle échoue si aucun test n'est découvert. Les rapports se trouvent dans `backend/target/surefire-reports/`. Elle produit désormais les rapports JaCoCo commun et D2 ainsi que le contrôle Checkstyle ciblé D2 ; son succès local ne constitue pas un succès CI distant. Pour l'ancienne démonstration console, après compilation : `java -cp backend/target/classes fr.miage.mindcrime.infrastructure.demo.DemonstrationContraintes`.

La vérification de cohabitation du 29 novembre 2026 réussit avec **70 tests** : les 56 tests D2 antérieurs, les 10 tests D1, deux tests de mise à jour des bases existantes et deux tests HTTP de cohabitation. Les tests D2 vérifient notamment 201 malgré un conflit, les erreurs de requête, l'auteur non falsifiable, le contrôle CSRF, la visibilité et sa révision, la concurrence et les rollbacks. Les 120 permutations et les 2 801 séquences restent chacune dans un seul test JUnit. Les résultats historiques et limites figurent dans la fiche F2 ; la fiche de cohabitation décrit les nouveaux tests.

Sur ce poste, la vérification a utilisé le JDK 23.0.2 avec `--release 21`. Le magasin Java ne reconnaissait pas la chaîne de certificats utilisée pour Maven Central ; l'option suivante a permis d'utiliser les certificats Windows pour ce processus, sans désactiver TLS ni modifier le système :

```powershell
$env:MAVEN_OPTS = '-Djavax.net.ssl.trustStoreType=Windows-ROOT -Djavax.net.ssl.trustStore=NONE'
```

Cette option est propre à Windows et n'est pas nécessaire si votre JDK reconnaît déjà les certificats de votre environnement.

## Mesures R2 et CI de la contribution D2 — historique

`verify` exécute les 70 tests communs, JaCoCo 0.8.13 et Checkstyle Maven 3.6.0 (moteur 9.3). Le rapport complet est dans `backend/target/site/jacoco/index.html` ; le rapport individuel est dans `backend/target/site/jacoco-d2/index.html`. Le manifeste `config/qualite/d2-sources.txt` liste les 37 sources Java D2, y compris les adaptateurs provisoires et la configuration ; seule la classe de démarrage commune est exclue du bilan individuel. Le contrôle Checkstyle porte sur ces mêmes 37 fichiers, pas sur les fichiers des autres membres. Les 14 règles proposées sont dans `backend/config/checkstyle-d2.xml` ; leur réussite n’est pas une note SonarCloud. Aucun seuil collectif de couverture n’est imposé.

Après `clean verify`, lancer `python scripts/qualite/rapport_r2.py`. Le script échoue si la couverture manque, si les périmètres diffèrent, si Checkstyle signale une violation ou si des tests sont en échec/ignorés. Il produit JSON, Markdown et badges datés dans `backend/target/`. Les [preuves locales R2](../doc/membres/D2-yacine-ferdjallah/preuves/r2/r2-d2.md) donnent les compteurs et empreintes exacts. Les résultats ne mesurent pas la couverture frontend.

Lors de la contribution D2, la proposition `.github/workflows/ci.yml` construisait les deux pages et lançait Maven sous Java 21. Le workflow courant construit les cinq pages et exécute la suite commune ; il conserve les rapports sans publier de release. Le workflow D4 observé sur GitHub utilise un autre socle Gradle ; cette proposition Maven reste à coordonner avant intégration commune. La [CI de la PR D2](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46270033414) a depuis réussi sous Temurin 21 ; son artefact a été contrôlé (70 tests, compteurs JaCoCo identiques, zéro violation Checkstyle). Les preuves R2 conservent son SHA. Au moment de cette preuve, la PR D2 était encore en brouillon ; ce statut historique ne décrit pas l'état actuel du dépôt, où les cinq domaines sont raccordés.

Le socle est aligné sur Spring Boot 3.5.0 de `main` pour conserver les fichiers et les tests D1 intacts. H2 2.4.240 et Flyway 11.14.1 restent explicitement fixés afin de préserver le format des anciennes bases D2. Les tests Spring sans URL explicite reçoivent une base mémoire par Surefire et n’ouvrent jamais `.data/mindcrime.mv.db`. Les deux pages séparées isolent les styles sans modifier le CSS de Mohamed.

## Organisation et limites

- `moteur/contraintes/` : déclarations, domaines symboliques, index de faits et provenance, conflits, résultat immuable et erreurs de contrat.
- `application/alibi/AnalyserTemoignages` : charge les déclarations accessibles via `PortDeclarations`, vérifie le contexte et appelle le moteur.
- `application/alibi/SoumettreTemoignage` : contrôle les références, enregistre et analyse dans une transaction fournie par port. `ConsulterTemoignages` expose les lectures autorisées.
- `infrastructure/persistence/DepotTemoignagesJdbc` : stockage relationnel et filtre de visibilité avant calcul. L'adaptateur JDBC est retenu pour cette tranche limitée, sans annotations dans le domaine ; un adaptateur JPA pourra ensuite implémenter les mêmes ports si le socle commun le retient.
- `infrastructure/memoire/DepotDeclarationsEnMemoire` : adaptateur **provisoire** de tests/démonstration. L'appelant de confiance prépare explicitement un instantané par partie et lecteur ; aucune politique d'accès réelle n'est implémentée. Un contexte absent échoue au lieu de simuler une partie vide.
- `infrastructure/demo/DemonstrationContraintes` : données fictives locales ; une présence seule puis deux présences incompatibles avec une répétition. Le résultat attendu est un seul conflit avec les trois identifiants sources répartis sur deux faits.

L'auteur et le suspect concerné sont distincts. Le temps est un `Instant` à la seconde, sans arrondi. La liste des lieux est considérée non exhaustive : des absences seules n'engendrent pas de contradiction. Les occurrences répétées conservent leur provenance et ne multiplient pas le conflit. Le moteur ne calcule ni trajet ni culpabilité ni noyau minimal général.

Les déclarations complètes sont des objets `Declaration`. Les données historiques non exploitables sont transmises explicitement sous forme d'identifiant et raisons ; leur décodage depuis une BD n'existe pas encore. La complétude de l'analyse est indépendante du verdict. Au-delà de 200 occurrences par défaut, une erreur explicite empêche toute troncature ; la limite est configurable au constructeur pour l'intégration et doit être revue avec l'équipe.

Les instantanés sont immuables et les index de calcul locaux. Le port garantit le chargement et la visibilité **avant** le calcul ; le moteur ne peut pas authentifier un utilisateur ni deviner qu'une donnée a été cachée. L'adaptateur JDBC calcule la révision par SHA-256 des seules déclarations visibles, dans un ordre stable. Ajouter une déclaration privée d'un autre auteur ne change ni cette révision, ni la liste, ni le verdict public. Le compte local unique est un adaptateur provisoire, pas l'implémentation D4 des participants.

## Persistance et migrations

Les témoignages conservent partie, auteur, suspect concerné, lieu, instant, nature et visibilité. Les contradictions sont **recalculées**, pour éviter des résultats stockés devenus périmés. Les occurrences identiques sont conservées avec leur provenance ; leur regroupement est réalisé par le moteur.

Flyway explore récursivement `db/migration/` : la V1 D1 crée ses tables d'enquête et `contraintes/V2026112401__d2_temoignages.sql` crée les tables `d2_` et leurs références composées. Les deux migrations publiées sont conservées à l'identique. Le mode `out-of-order=true` permet d'ajouter la V1 D1 à une ancienne base D2 sans renuméroter son historique ni perdre ses données. Les tests couvrent également une base D1 existante recevant D2. Les prochaines migrations et les référentiels communs restent à coordonner avec l'équipe.

La soumission verrouille la ligne du dossier avec `SELECT ... FOR UPDATE`, contrôle les références, insère et analyse le nouvel ensemble dans une même transaction. Une contradiction ne provoque pas de rollback ; une erreur technique ou la limite dépassée annule l'insertion. Toutes les futures voies d'écriture communes devront respecter ce verrou pour conserver la garantie sous concurrence.

Pour PostgreSQL, fournir les variables `MINDCRIME_DB_URL` (URL JDBC), `MINDCRIME_DB_USER`, `MINDCRIME_DB_PASSWORD`, `MINDCRIME_USERNAME`, `MINDCRIME_PASSWORD`, `MINDCRIME_ACTEUR_ID`, puis lancer avec `--spring.profiles.active=postgres`. Ce profil n'insère pas les données de démonstration : il attend les référentiels et accès correspondants. Il reste à tester sur PostgreSQL réel ; le mode PostgreSQL de H2 ne prouve pas cette compatibilité. Aucun secret réel n'est enregistré dans le dépôt.

## Contrat REST implémenté

| Opération | Réponse |
| --- | --- |
| `POST /api/v1/parties` | Partie D1 créée, identifiant texte |
| `POST /api/v1/parties/{partieId}/enquetes` | Enquête D1 générée à partir de `seed` et `nombreSuspects`, sans données cachées |
| `GET /api/v1/parties/{partieId}/enquetes/{enqueteId}` | Enquête D1 visible conservée en base |
| `GET /api/v1/session` | Identité du compte local, dossier de démonstration et jeton CSRF |
| `GET /api/v1/parties/{id}/referentiel` | Suspects, lieux et référence temporelle accessibles |
| `GET /api/v1/parties/{id}/temoignages` | Objet contenant `revision` et `declarations` |
| `GET /api/v1/parties/{id}/temoignages/{declarationId}` | Déclaration accessible, sinon 404 |
| `GET /api/v1/parties/{id}/contradictions` | Analyse calculée par Java, faits et sources des conflits |
| `POST /api/v1/parties/{id}/temoignages` | 201, `Location` consultable, déclaration créée et analyse, même en cas de contradiction |

Les routes D2 utilisent des UUID ; les routes D1 utilisent les identifiants texte du générateur. Corps POST D2 : `suspectConcerneId`, `lieuId`, `instant` complet UTC à la seconde, `nature` PRESENCE/ABSENCE. L'auteur est fourni par le contexte serveur. Les champs inconnus, notamment `auteurId` ou `visibilite`, sont rejetés. Les nouvelles déclarations sont publiques dans ce périmètre ; l'API n'offre pas d'édition des droits. Les gestionnaires d'erreurs sont limités à leur contrôleur : la validation D1 reste en 400, les données D2 manquantes restent en 422.

Authentification HTTP Basic pour l'adaptateur local, jeton anti-CSRF transmis dans `X-XSRF-TOKEN` et cookie associé. Les identifiants restent en mémoire de l'interface ; aucune identité n'est acceptée d'un simple en-tête UUID. La stratégie stateless garde le jeton entre les requêtes Basic successives, tout en validant le jeton à chaque écriture. Les erreurs sont en `application/problem+json` : 400 pour un corps illisible ou des valeurs/champs inconnus, 422 pour données manquantes, précision temporelle invalide ou limite dépassée, 401 sans authentification, 403 sans jeton CSRF valide, 404 pour ressource absente ou non accessible, 503 pour indisponibilité SQL. Aucun détail SQL n'est retourné.

## Démonstration

Sur une base de démonstration initialement vide (les saisies déjà réalisées sont conservées au redémarrage) :

1. Choisir « Témoignages · D2 » et ouvrir le dossier avec le compte de démonstration.
2. Sélectionner Alicia Morel, Présence, Cuisine, le 24 novembre 2026 à 20:00:00 UTC ; enregistrer.
3. Conserver le suspect et l'instant, sélectionner Jardin, puis enregistrer.
4. Observer deux témoignages et une incompatibilité, avec les lieux et les références des déclarations.
5. Répéter un des témoignages : trois sources, toujours une seule incompatibilité de ce type.

Le frontend consomme les résultats Java ; il ne calcule pas les contradictions. Il compare les révisions des lectures pour éviter d'afficher une liste et une analyse de versions différentes. L'auteur et le suspect concerné sont affichés séparément. Les référentiels sont des données fictives fixes, pas le générateur D1 ou les comportements D4.

Pour D1, choisir « Génération · D1 », générer une enquête avec la graine et le nombre de suspects proposés. Le bouton de consultation relit l'enquête sauvegardée. Aucune saisie D2 n'est nécessaire. Les fichiers frontend et API D1 sont identiques à GitHub, avec leur accès public local existant. D2 conserve Basic/CSRF sur ses propres routes. Les positions secrètes et le coupable ne sont pas retournés à l’interface.

Références techniques consultées : [modules Spring Boot 4](https://docs.spring.io/spring-boot/4.0/reference/using/build-systems.html), [protection CSRF](https://docs.spring.io/spring-security/reference/7.0/servlet/exploits/csrf.html).

Le build minimal D2 initial est maintenant rapproché du parcours D1 repris de GitHub, sans modifier leurs moteurs. Le Wrapper et son JAR proviennent de la distribution Apache officielle `org.apache.maven.wrapper:maven-wrapper-distribution:3.3.4:bin`. Le script Windows recherche `.mvn` à partir de son propre dossier pour fonctionner depuis la racine du dépôt. Le [bilan individuel renseigné par Yacine](../doc/membres/D2-yacine-ferdjallah/part-ia.md) décrit les contributions et les estimations d’assistance IA D2 à partir de son JSON. Ces déclarations restent distinctes des résultats de tests, de couverture et de CI référencés. Les sources D1 restent attribuées à Mohamed.


## Simulation d’intégration D3/D4 — 30 novembre 2026

La branche temporaire de simulation ajoute les déplacements D3 (Dijkstra, réseau MANOIR,
statuts COMPATIBLE/INCOMPATIBLE/NON_VERIFIABLE et historique) et les interrogatoires D4
(scénario autonome écrit à la main, réponses et historique). Les routes D3/D4 utilisent
la table `partie` de D1 ; les dossiers UUID et les droits D2 restent distincts.
L’API D3 est sous `/api/v1/reseaux/{id}` et `/api/v1/parties/{id}/deplacements/verifications`.
L’API D4 est sous `/api/v1/interrogatoires/scenario` et `/api/v1/parties/{id}/interrogatoires`.

Le défaut constaté de perte des preuves entre deux questions D4 est corrigé par une
migration additive `V2026113001__d4_preuves_revelees.sql`, un port transactionnel et un
verrou de ligne sur la partie. Les preuves sont cumulées côté serveur ; la lecture de
l’historique, le choix de réponse et son enregistrement sont atomiques. La migration V4
et les moteurs publiés restent inchangés. Les révélations antérieures à cette correction
n’étaient pas stockées et ne peuvent pas être reconstruites : pour une ancienne partie D4,
renvoyer les preuves déjà connues lors de sa reprise.

Le [rapport de simulation](../doc/equipe/INTEGRATION_PR_2026-11-30.md) donne les résultats
réels, les références exactes et les limites. Les résultats D1/D2 plus haut sont historiques ;
ils ne représentent pas la totalité des tests de cette simulation. Les contributions
examinées à cette étape ne fournissaient aucun Dockerfile et aucune fusion distante
n'avait encore été effectuée dans cette simulation. La préparation Docker et les
publications ultérieures sont distinguées dans les guides actuels.


## D5 — Hypothèses et déductions expliquées

Le panneau **R3 · Quel indice examiner ?** de `/deductions.html` ajoute un parcours
autonome : connexion demo, nouvelle investigation, classement des indices par gain
d'information, examen puis reprise en base. Les exemples R2 ci-dessous sont
conservés. Le scénario R3 est fictif et distinct du jeu commun ; voir la
[fiche D5-B](../doc/membres/D5-salah-eddine-bekkari/features/v0.2.0-F10-prochain-indice.md)
et les [vérifications R3](../doc/membres/D5-salah-eddine-bekkari/preuves/r3/README.md).

Le moteur D5 effectue une recherche en profondeur avec retour arrière, élagage
certain et budget de nœuds. Il distingue scénarios compatibles, non résolus et
éliminations expliquées ; une recherche incomplète ne prouve jamais l’unicité.
Les motifs ne peuvent référencer que les indices visibles du contexte.

Après le build commun décrit plus haut, ouvrir `/deductions.html` avec le profil
`demo` par défaut. Les trois exemples sont fictifs, publics et autonomes :

| Partie | Résultat |
| --- | --- |
| `exemple` | Alice reste possible ; I-02 justifie l’élimination de Bruno |
| `sans-horaire` | Bruno reste à vérifier : heure de départ inconnue |
| `sans-d3` | Vérificateur temporel manquant : résultat indéterminé |

Les boutons d’interrogatoire présentent trois vues prédéfinies d’une même partie
fictive : avant la révélation, après I-02, et un second lecteur qui ne connaît
pas I-02. Il s’agit d’une démonstration de visibilité, pas du parcours D4 ni d’un
système d’authentification multijoueur.

- `POST /api/v1/parties/{id}/deduction` calcule et mémorise l’analyse autorisée.
- `GET` sur cette ressource retourne 200 avec la dernière analyse de la révision
  et visibilité courantes, ou 204 si elle n’existe pas. Partie inaccessible :
  404 ; source absente ou résultat stocké illisible : 503 `problem+json`.
- `SourcePartieDeduction` construit le contexte, la révision, la visibilité et les
  évaluateurs. Les deux évaluateurs sont optionnels ; leur absence conserve
  l’incertitude. Un bean réel peut remplacer la source d’exemple, ce qui est testé.
- Les exemples ne sont actifs que sous `demo` ou `d5-exemple`. Le profil postgres
  seul exige un fournisseur réel ; pour les essais fictifs sur PostgreSQL, activer
  explicitement `demo,postgres` avec les variables de test.
- `V2026113002__d5_analyses.sql` crée la table dédiée et son index, sans réécrire
  les cinq migrations existantes. Les bases personnelles ne sont pas ouvertes par
  les tests. Une ancienne base autonome D5 issue de la V1 sauvegardée exige une
  reprise explicite de son historique ; aucun repair ou effacement automatique.

Voir la [fiche D5](../doc/membres/D5-salah-eddine-bekkari/features/v0.1.0-F5-hypotheses-expliquees.md)
et le [bilan D5](../doc/membres/D5-salah-eddine-bekkari/dossier.md) pour les tests,
l’origine assistée du code, la revue encore attendue et les limites de raccordement.


## Parcours commun de l’accueil

`/` propose désormais un dossier partagé entre les cinq moteurs. Créer une enquête
produit un UUID commun et une correspondance déterministe entre les codes D1 et
les UUID D2. Le réseau D3 est construit depuis le graphe D1 : une liaison représente
un créneau d’une heure. Les dates sont ancrées au jour UTC de création et sont
conservées dans le dossier. Le réseau d’exemple MANOIR reste disponible séparément.

D4 reçoit les positions privées générées par D1, conservées dans un nouvel
instantané côté serveur. Ses réponses précises sont écrites dans le dossier D2
avec la mémoire d’interrogatoire, dans une transaction commune. D5 reçoit les
indices visibles et déclarations accessibles de cette partie et réutilise les
vrais moteurs D2/D3. Si les faits retenus se contredisent déjà, la conclusion reste
indéterminée. Les conclusions sont conditionnelles aux témoignages retenus.

Les routes `/api/v1/enquetes-jeu`, `/{id}`, `/{id}/questions`, `/{id}/deplacements`
et `/{id}/deduction` utilisent l’authentification Basic et le CSRF déjà en place.
Les routes D2 existantes acceptent le même UUID de dossier. Seules des projections
publiques sont retournées ; ni les positions privées ni le coupable n’apparaissent.
La révision d’analyse est une empreinte des seules données visibles, et non un
compteur temporel ; elle reste stable au redémarrage et invalide une analyse après
une nouvelle déclaration. La migration additive V2026113003 conserve les anciennes
parties et leurs migrations ; elle ne fabrique pas de positions historiques manquantes.

Ce raccordement reste un parcours local à compte unique. Aucun nouveau test
d’intégration n’est ajouté ni exécuté localement à la demande de l’utilisateur.
Les builds sont vérifiés et la CI existante s’exécute normalement lors du push.

## Parcours collectif R3

L’accueil utilise `/api/v1/enquetes-jeu-r3` avec une Partie commune, les modes
Enquête/Alibi, difficulté et budget D1, faits D2-B, trajets D3, interrogatoires et
expectimax D4, puis déduction et recommandation D5. Les anciennes API restent
accessibles pour leurs exemples ; les routes publiques D1/D4 refusent les parties
R3 liées pour préserver leur contrôle d’accès.

Les [contrats R3](../doc/equipe/INTEGRATION_R3.md) expliquent les migrations, les
anciennes bases D1 et la procédure de reprise sur copie. Les preuves du parcours
et les commandes sont dans [le bilan de validation](../doc/equipe/preuves/r3/README.md).
