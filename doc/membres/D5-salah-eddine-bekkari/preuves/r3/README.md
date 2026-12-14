# Vérifications D5 R3 — 9 décembre 2026

Vérifications exécutées localement par Codex, sur la contribution D5-B. Elles
ne représentent pas une CI distante ni une validation des contributions R3 D1–D4.
Les rapports R2 et leurs preuves ne sont pas remplacés.

## Backend

Java Temurin 21, via le JDK local `.tools/jdk-21` (chemin propre au poste).
Depuis la racine, avec `JAVA_HOME` et `PATH` positionnés pour ce processus :

```bash
sh backend/mvnw -q -f backend/pom.xml \
  -Dtest=RecommandationIndiceTest,D5InvestigationApiTest,D5InvestigationPersistenceTest,ComparaisonStrategiesIndiceTest,ArchitectureMoteurTest,MoteurDeductionTest,ParcoursDeductionTest,CohabitationDeductionTest,ConfigurationExemplesDeductionTest \
  test
```

**39 tests, zéro échec, zéro erreur, zéro ignoré**, relevés dans les XML Surefire :

| Classe | Nombre | Portée |
| --- | ---: | --- |
| RecommandationIndiceTest | 3 | Gains 0/1/2 bits et 0,811 ; égalités, permutations, données inconnues, absence de recommandation et entrées invalides |
| D5InvestigationApiTest | 6 | Parcours REST, invalidation après examen, authentification/CSRF, propriétaire, erreurs, indépendance du secret, double examen concurrent, contexte incomplet/version différente ; explications fondées sur les observations, sans fuite de résultats futurs |
| D5InvestigationPersistenceTest | 1 | Migration sur H2 disque, rollback, nouvelles connexions, reprise et péremption |
| MoteurDeductionTest | 19 | Règles R2 existantes |
| ParcoursDeductionTest | 5 | Application D5 R2 existante |
| CohabitationDeductionTest | 1 | Cohabitation HTTP D5 existante |
| ConfigurationExemplesDeductionTest | 2 | Exemples autonomes R2 existants |
| ComparaisonStrategiesIndiceTest | 1 | Cinq scénarios dans un test : Shannon, hasard uniforme et minimax ; vérification des choix et des compromis |
| ArchitectureMoteurTest | 1 | Absence de dépendance Spring/JPA/API dans le moteur, y compris le nouveau classeur |

Une première exécution a été corrigée : un test attendait 401 avant le contrôle
CSRF, alors que Spring renvoie 403 sans jeton. L’assertion a été séparée en cas
GET non authentifié / POST avec CSRF non authentifié / POST authentifié sans CSRF.
La configuration de sécurité n’a pas été affaiblie. Un ancien `.class` local
incohérent a nécessité `clean test` au début des vérifications.

Les rapports techniques restent dans `backend/target/surefire-reports/`, hors Git.
Les tests REST utilisent MockMvc et H2 mémoire ; ils n’ouvrent pas la base personnelle.
Le test de persistance utilise un dossier temporaire et de nouvelles connexions,
pas un redémarrage complet de Spring.

## Frontend et lancement

```bash
npm run build --prefix frontend
sh backend/mvnw -q -f backend/pom.xml -Dmaven.test.skip=true package
```

Compilation TypeScript et build Vite réussis ; JAR créé. Le JAR a été démarré avec
le profil `demo`, port local 18083 et base H2 dédiée sous `.tools/d5-r3/live/`.
Ce lancement a réellement appliqué la nouvelle migration et servi `/deductions.html`.

Essai Chromium automatisé avec Playwright : connexion, création, gains initiaux
1 / 1 / 0,811, examen I-01, deux candidats, recalcul I-02, rechargement,
reconnexion, reprise du classement sauvegardé, examen I-02, puis état à un candidat.
Les phrases de recommandation et les motifs des éliminations sont contrôlés,
y compris après reprise. Aucune erreur JavaScript relevée. Les trois captures sont prises sur cette même
investigation, dans le panneau R3 ; elles ne montrent pas une intégration D1–D4.

- [01 — Classement initial](01-classement.png)
- [02 — Recalcul après examen](02-apres-examen.png)
- [03 — Un candidat compatible](03-un-candidat.png)

Le serveur a été relancé sur la même base pour confirmer la reprise après arrêt.

## Comparatif reproductible

Le [résultat détaillé](comparaison-strategies.md) est une copie de
`backend/target/comparaison-d5-r3.md`, produit par le test de comparaison ci-dessus.
Pour le régénérer seul :

```bash
sh backend/mvnw -q -f backend/pom.xml -Dtest=ComparaisonStrategiesIndiceTest test
```

Les cinq cas utilisent des candidats équiprobables, des réponses déterministes
et des examens de même coût. Le hasard est évalué par sa moyenne exacte sur tous
les choix disponibles, sans tirage simulé. Le comparatif mesure l’information et
les candidats restants après un examen ; aucun temps d’exécution n’est annoncé.
Le catalogue jouable est inclus, ainsi que des cas où Shannon et minimax divergent.

## Limites des vérifications

Pas de `verify`, de Checkstyle ou de campagne de qualité globale, conformément au
périmètre choisi. Pas de Docker, de PostgreSQL réel, de test de charge ni de
parcours commun D1–D5 de bout en bout. Aucune couverture chiffrée ou réussite de
CI distante n’est déduite de ces tests ciblés. Les pourcentages IA R3 ne sont
pas calculés à partir des résultats de tests.
