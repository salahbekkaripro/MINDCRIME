# Bilan IA — lecture simple

**Yacine FERDJALLAH · D2 · v0.1.0**

Cette page présente le bilan sans avoir à lire le JSON. Elle reprend les dix compétences de [part-ia.json](part-ia.json).

## Répartition des interventions

| Compétence | Mon apport : cadrage et pilotage | Assistance de Codex |
| --- | --- | --- |
| Code | Demander un moteur Java pur et un parcours complet en quatre couches, avec des responsabilités séparées. | Proposer et générer des sources du moteur, des cas d’utilisation, de la persistance, de l’API et de l’interface. |
| Tests | Transmettre les cas attendus : conflits, doublons, données manquantes, parties distinctes, ordre des déclarations et références retournées. | Générer et compléter les tests, automatiser leur exécution et restituer leurs résultats. |
| CI/CD | Demander des mesures réelles de couverture et de qualité et l’exécution des tests dans la CI. | Préparer le workflow et les rapports, exécuter les contrôles et vérifier les artefacts. |
| Rédaction | Préciser les documents attendus, demander des explications accessibles et des révisions de la présentation. | Structurer et rédiger des propositions de texte, exemples et comptes rendus techniques. |
| Débogage | Demander un parcours fonctionnel et des corrections compatibles avec le socle et les autres contributions. | Identifier les causes techniques observées et proposer/appliquer des correctifs, puis les contrôler. |
| Validation | Fixer les critères de fin et demander la préservation des fichiers et données des autres membres. | Exécuter les builds, tests, mesures et essais de navigateur, puis comparer les résultats CI. |
| Algorithmique | Retenir le périmètre présence/absence et demander l’explication des domaines, de la provenance, de l’ordre et de la complexité. | Proposer, expliquer et implémenter la propagation de contraintes unaires indexée. |
| Spécification | Transmettre le parcours utilisateur, les règles et les situations à couvrir. | Formaliser les contrats, les limites et les critères d’acceptation. |
| Conception | Demander une architecture séparée et des contrats explicites avec les autres domaines. | Proposer les structures, ports, transactions et formats de résultats. |
| Idéation | Apporter le contexte du projet et l’objectif D2 de détection de contradictions. | Approfondir les pistes de réalisation et les exemples. |

## Comment lire les pourcentages

Les objectifs et plafonds ci-dessous sont des repères prévisionnels du projet. La part réelle n’est pas chiffrée dans le JSON : « non renseignée » ne veut pas dire 0 %. Les taux JaCoCo de couverture Java sont une autre mesure.

| Compétence | Objectif prévu | Plafond prévu | Part réelle |
| --- | ---: | ---: | --- |
| Code | 60 % | 70 % | Non chiffrée |
| Tests | 50 % | 60 % | Non chiffrée |
| CI/CD | 60 % | 80 % | Non chiffrée |
| Rédaction | 60 % | 70 % | Non chiffrée |
| Débogage | 50 % | 70 % | Non chiffrée |
| Validation | 10 % | 20 % | Non chiffrée |
| Algorithmique | 20 % | 30 % | Non chiffrée |
| Spécification | 20 % | 40 % | Non chiffrée |
| Conception | 20 % | 30 % | Non chiffrée |
| Idéation | 10 % | 30 % | Non chiffrée |

## Vérifications disponibles

- 70 tests communs réussis, dont 58 dans les suites D2.
- Mesures de couverture Java et contrôles Checkstyle : [preuves R2](preuves/r2/r2-d2.md).
- CI Java 21 : [preuve détaillée](preuves/r2/ci-e9c6bcc.json).
- Relecture par un coéquipier : à renseigner avec son nom, la date et ses observations.

## Où ouvrir cette page

Sur GitHub, ouvrir **part-ia.md** dans la branche **yacine_ferdjallah** : le tableau est affiché directement. Dans VS Code, ouvrir ce fichier puis utiliser **Ctrl + Maj + V** pour l’aperçu Markdown.
