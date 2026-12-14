# Utiliser le parcours D2-B

L'écran se trouve dans **Témoignages · D2**, à l'adresse `/temoignages.html`. Il conserve les témoignages de présence et d'absence et ajoute la présence dans l'un de plusieurs lieux possibles.

## Démonstration du noyau de trois déclarations

1. Ouvrir le dossier avec le compte de démonstration indiqué à l'écran.
2. Garder **Alicia Morel** comme suspect concerné et le même instant pour toutes les saisies. Camille est l'auteur du témoignage ; ce n'est pas le suspect dont il parle.
3. Choisir **Présence parmi plusieurs lieux**, cocher **Cuisine** et **Jardin**, puis enregistrer. Un seul lieu coché ne suffit pas pour ce format.
4. Choisir **Absence**, sélectionner **Cuisine**, puis enregistrer.
5. Garder **Absence**, sélectionner **Jardin**, puis enregistrer.
6. Cliquer sur **Expliquer la contradiction**.

Java retourne un noyau de trois déclarations : présence dans cuisine ou jardin, absence de la cuisine, absence du jardin. L'écran affiche leurs auteurs, leurs lieux, leur instant et leurs références. Chaque référence mène à la ligne correspondante de l'historique.

La garantie affichée signifie que retirer n'importe quelle déclaration rend **ce groupe** cohérent. Elle ne signifie pas que c'est le plus petit groupe possible, qu'il est unique ou que tous les autres conflits du dossier sont résolus. Sans la présence multi-lieux, les deux absences seules laissent possible un autre lieu.

Pour examiner les anciens conflits directs, déplier **Analyse R2 · présences et absences à un seul lieu**. Cette section n'analyse pas les présences multi-lieux ; son verdict ne doit pas être interprété comme un verdict D2-B.

## Comprendre l'état de l'écran

| État | Affichage et action |
| --- | --- |
| Chargement | « Ouverture… », « Actualisation… », « Enregistrement… » ou « Calcul en cours… ». Les actions concurrentes sont désactivées. |
| Erreur | Un message d'alerte séparé du résultat. Un ancien succès éventuellement conservé est identifié comme le résultat précédent. |
| Aucune explication demandée | Invitation à lancer l'analyse, sans verdict déduit du nombre de témoignages. |
| Aucun noyau | « Aucun noyau incompatible détecté », d'après la réponse Java. |
| Noyau garanti | Motif, message du serveur, déclarations retenues et explication de la minimalité par inclusion. |
| Calcul incomplet | « Calcul incomplet » et aucune minimalité garantie. Aucun noyau provisoire n'est affiché. |
| Informations insuffisantes | Message dédié si le serveur retourne NON_VERIFIABLE. Une entrée non exploitable ne devient pas un conflit. |
| Résultat ancien | Avertissement après un enregistrement ou après détection d'une révision différente. L'ancien résultat reste rattaché à sa révision ; relancer l'explication. |
| Lecture non vérifiée | Si la sauvegarde a réussi mais que la relecture échoue, l'écran le précise et demande « Actualiser » avant une nouvelle saisie/analyse. |

Le volet **Contexte de l'analyse** expose la partie, la révision, le périmètre, le profil de règles et les appels du vérificateur. Ces valeurs viennent du backend ; le frontend ne recalcule ni contradiction ni noyau.

Une modification dans un autre onglet n'est pas détectée en continu. **Actualiser** recharge les données ; une demande d'explication sur une ancienne révision reçoit 409, recharge la liste et conserve l'avertissement. Il faut ensuite relancer l'explication. Modifier simplement un champ du formulaire, sans enregistrer, ne change pas les données analysées.

## Vérifier les doublons

Sur un dossier vide, enregistrer deux fois la même présence « Cuisine ou Jardin », puis demander l'explication : aucun noyau n'est détecté. Les deux déclarations ont des références distinctes et restent visibles.

Ajouter ensuite les deux absences de l'exemple : le noyau comporte trois déclarations, et une seule des présences équivalentes y est retenue. Ajouter un doublon de l'absence du jardin rend l'ancien résultat périmé, mais un nouveau calcul conserve un noyau de trois. Les identifiants retenus peuvent changer : l'unicité du noyau n'est pas garantie. Les lignes non retenues sont étiquetées **Non retenue dans ce noyau**, sans prétendre qu'elles ne participent à aucun conflit.

## Construction et essai sur une base séparée

Depuis la racine du dépôt, après sélection d'un JDK 21 ou supérieur dans JAVA_HOME :

```powershell
npm.cmd --prefix frontend run build
.\backend\mvnw.cmd -B -ntp -f backend/pom.xml -DskipTests package
& "$env:JAVA_HOME/bin/java.exe" -jar backend/target/mindcrime-backend-0.1.0-SNAPSHOT.jar --server.port=18082 '--spring.datasource.url=jdbc:h2:mem:d2b-ui-demo;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1'
```

Ouvrir `http://127.0.0.1:18082/temoignages.html`. Cette commande utilise une base H2 en mémoire distincte des données personnelles ; les témoignages de démonstration disparaissent à l'arrêt du processus. `package -DskipTests` prépare le JAR, **sans exécuter les tests**. Pour les tests backend, utiliser la commande `verify` du README.

Pour reproduire un calcul interrompu sur une autre base, ajouter `--mindcrime.d2.extraction.budget-appels=1` au démarrage. Sur le triple incompatible, le moteur établit la contradiction mais ne termine pas les suppressions ; l'écran affiche alors un calcul incomplet. Ce test n'exige aucune modification de l'algorithme.

Les observations réellement faites dans le navigateur, les injections de panne et leurs limites sont conservées dans la [preuve interface](../preuves/r3/interface-20261207.json) et synthétisées dans la [fiche D2-B](../features/v0.2.0-F2-noyau-minimal.md#critères-dacceptation-et-tests). Les contrats JSON restent dans le [guide API](v0.2.0-D2-B.md).
