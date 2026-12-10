# Bilan IA D2-B / R3

**Yacine Ferdjallah | 8 décembre 2026 | v0.2.0 visée**

## Lecture des valeurs

Les dix pourcentages ci-dessous sont les estimations déclarées par Yacine dans la conversation pour R3. Ils ne sont ni mesurés dans le code ni déduits de la couverture des tests. Aucune moyenne globale n'est calculée.

Les objectifs/plafonds connus concernent R2. Ils sont rappelés comme historique ; ils ne deviennent pas des objectifs/plafonds R3 sans décision explicite. Les valeurs R3 correspondantes restent absentes dans le JSON, et non à zéro.

| Compétence | Part IA R3 | Objectif R2 historique | Plafond R2 historique |
| --- | ---: | ---: | ---: |
| Code | 65 % | 60 % | 70 % |
| Tests | 50 % | 50 % | 60 % |
| CI/CD | 80 % | 60 % | 80 % |
| Rédaction | 67 % | 60 % | 70 % |
| Débogage | 45 % | 50 % | 70 % |
| Validation | 5 % | 10 % | 20 % |
| Algorithmique | 25 % | 20 % | 30 % |
| Spécification | 30 % | 20 % | 40 % |
| Conception | 30 % | 20 % | 30 % |
| Idéation | 25 % | 10 % | 30 % |

![Araignée des dix estimations IA R3](part-ia-r3.png)

## Usages effectifs et démarche personnelle

Yacine a défini l'évolution attendue, les scénarios, les garanties et l'ordre des travaux. Il a demandé un calcul Java autonome, la conservation de R2, les contrôles d'accès, les essais et la préservation des autres contributions.

Codex a assisté la conception et produit/adapté du code et des tests dans les quatre couches, exécuté les vérifications, analysé les erreurs et rédigé la documentation. L'automatisation a servi notamment à répéter les tests, explorer de petits ensembles exhaustivement, contrôler les références et produire les graphiques et le rapport.

- **Code :** Yacine a demandé le parcours D2-B de bout en bout et la préservation des autres domaines. Codex a proposé, généré et adapté les sources métier, applicatives, JDBC, API et React.
- **Tests :** Yacine a demandé les cas et propriétés à vérifier. Codex a généré les suites, les oracles sur petits jeux et automatisé leurs exécutions. Aucune exécution manuelle personnelle supplémentaire n'est déduite.
- **CI/CD :** Réutilisation du socle commun ; Codex a inspecté les builds et préparé les procédures isolées. Aucune nouvelle réussite CI distante ni exécution Docker n'est attestée.
- **Rédaction :** Yacine a fixé les attentes et demandé une explication accessible. Codex a structuré les fiches, les bilans, les preuves et le PDF.
- **Débogage :** Assistance de Codex pour rechercher les causes d'erreur et adapter D2, avec contrôles après correction.
- **Validation :** Validation personnelle déclarée par Yacine dans sa demande du 8 décembre 2026 ; les vérifications techniques automatisées sont attribuées à leur exécution assistée. Aucune revue indépendante n'est inventée.
- **Algorithmique :** Besoin de noyau minimal et méthode par suppression demandés par Yacine. Codex a proposé et réalisé le vérificateur, l'extraction, les invariants et l'analyse de complexité.
- **Spécification :** Yacine a transmis le périmètre, les résultats et les cas limites attendus. Codex a formalisé les contrats, statuts et critères.
- **Conception :** Yacine a imposé le moteur Java pur, les couches séparées et le maintien des interfaces. Codex a détaillé et réalisé les modèles, ports et adaptateurs.
- **Idéation :** Yacine a choisi l'évolution D2-B et le rythme des étapes. Codex a aidé à examiner les options et l'extension multi-lieux.

## Validation et mesures

Yacine déclare sa validation personnelle dans sa demande du 8 décembre 2026. Aucune exécution manuelle des tests par lui ni relecture R3 d'un coéquipier n'est documentée par cette seule déclaration. Le PDF généré reste un artefact à consulter.

Les mesures techniques sont distinctes : 283 tests communs réussis, dont 137 ajoutés D2-B ; zéro violation Checkstyle sur 62 sources D2 ; couverture de tout Java D2 (R2+R3) : 702/802 lignes et 325/403 branches. Les pourcentages IA, y compris « Validation 5 % », restent des estimations déclarées ; ils ne réattribuent pas les commandes ni leur exécution.

Le moteur en production fonctionne sans appel à une IA. Docker reste indisponible ; une procédure préparée n'est pas une validation conteneur.

Données : [part-ia-r3.json](part-ia-r3.json).
Rapport : [R3.md](R3.md).
Historique R2 conservé : [part-ia.json](part-ia.json) et [part-ia.md](part-ia.md).
