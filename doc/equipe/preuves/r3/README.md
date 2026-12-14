# Validation du raccordement R3 — 10 décembre 2026

Vérifications locales exécutées avec Codex pendant l’intégration des PR #33 (D2),
#34 (D1), #36 (D4) et #35 (D5). Elles portent sur le code collectif assemblé dans
develop, avant les fusions GitHub. Les preuves individuelles antérieures restent
historiques et ne sont pas remplacées.

## Backend

Java Temurin 21, Maven Wrapper du dépôt. `JAVA_HOME` est positionné sur le JDK 21
pour le processus, sans modifier le système. Commande depuis la racine :

```bash
sh backend/mvnw -q -f backend/pom.xml \
  -Dtest=ParcoursCommunR3Test,MigrationR3RepriseTest,ModeleTrajetsCommunTest,MigrationsCommunesTest,MigrationContraintesTest,RaccordementContraintesSpringTest,RaccordementsD2BTest,RecommandationIndiceTest,D5InvestigationApiTest,D5InvestigationPersistenceTest,EnqueteControllerIntegrationTest,AlibiControllerIntegrationTest,StrategieDetectiveTest \
  test
```

**53 tests : zéro échec, zéro erreur, zéro ignoré**, d’après Surefire.

| Périmètre | Nombre |
| --- | ---: |
| Parcours commun R3 : D1 → D5 → D2, D4/D3, multi-lieux, droits, révisions et Alibi | 6 |
| Modèle de trajectoires public et information conditionnelle | 2 |
| Reprise d’anciennes bases D1 et D5 | 2 |
| Migrations historiques R2 | 4 |
| Migration D2-B et raccordements D2 | 8 |
| API D1 autonome | 8 |
| API et stratégie D4 autonomes | 13 |
| Moteur, API et persistance D5 autonomes | 10 |

Le test de reprise D1 lance le programme Java sur deux bases temporaires ;
il vérifie le checksum SHA-256 inchangé de l’original, la partie conservée et les
migrations du paquet collectif sur la copie. Le test D5 conserve sa migration
2026120901 et une investigation existante. Les assertions historiques R2 restent
bornées à leur version d’origine ; la migration complète a son propre contrôle.

Les premiers essais ont révélé puis corrigé la réécriture destructrice d’une
entité enquête liée, un retour nul refusé par le contrat transactionnel D2 et
l’absence d’attestation temporelle dans le contexte D5 alors que le modèle avait
vérifié D3. Ces cas ont été corrigés dans le raccordement. Aucun contrôle existant
n’a été désactivé pour obtenir le succès.

Le modèle de trajectoires D5 est aussi compilé seul avec `javac --release 21`,
sans les classes des autres domaines : son réseau est un contrat Java public,
alimenté par l’adaptateur D3.

## Frontend et parcours réel

```bash
npm run build --prefix frontend
sh backend/mvnw -q -f backend/pom.xml -Dmaven.test.skip=true package
```

TypeScript et Vite réussis ; JAR créé. Démonstration sur le profil demo, port local
18084, base H2 dédiée sous `.tools/integration-r3/live/`, distincte des données
personnelles de `lancer.sh`. Les tests n’ouvrent pas la base personnelle.

Parcours Chromium piloté par Playwright, avec `seed = 42`, 5 suspects :

1. Création d’une partie Enquête avec difficulté et budget D1, sans indice révélé.
2. Analyse D5 : plusieurs candidats ; classement des vérifications par gain de Shannon.
3. Examen de la position recommandée : déclaration D2 créée, ancien conseil périmé ;
   une nouvelle analyse atteint un candidat compatible sur ce cas.
4. Question D4 sur la même partie, réponse consignée ; trajet D3 vérifié.
5. Présence parmi deux lieux et deux absences : noyau minimal D2-B obtenu.
6. Rechargement et reconnexion : données conservées et explication recalculable.
7. Nouvelle partie Alibi sur scénario D1 : questions expectimax D4, réponses dans
   D2 et D4, verdict RELACHE. Les preuves et scores privés du détective restent absents.
8. Arrêt et redémarrage du serveur sur la même base : les deux parties sont reprises,
   avec le noyau de l’enquête et le verdict/historique Alibi conservés.

Aucune erreur JavaScript relevée durant ce parcours. Les règles DEMASQUE/RELACHE
sont également couvertes par les tests D4 ; un seul verdict a été capturé dans
le parcours navigateur collectif.

- [Recommandation sur la partie commune](01-conseil-commun.png)
- [Déduction après examen](02-deduction-commune.png)
- [Noyau minimal de la même partie](03-noyau-commun.png)
- [Mode Alibi sur enquête générée](04-alibi-commun.png)

## Portée

La campagne locale de qualité globale et `verify` n’ont pas été relancés. Les
workflows GitHub restent actifs et doivent réussir sur les branches corrigées
avant fusion. Docker et PostgreSQL réel n’ont pas été exécutés pour ce raccordement.
Aucun taux de couverture, performance mesurée ou avis humain n’est déduit de ces
résultats. Les corrections et les contrôles décrits ici sont assistés par Codex ;
les contributions et commits des étudiants sont préservés.
