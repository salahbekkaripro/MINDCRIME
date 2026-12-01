# Relecture de compréhension — F5

**1er décembre 2026 · Codex · relecture IA simulant un lecteur découvrant le projet.**
Ce contrôle rédactionnel utilise la fiche courte comme point d'entrée ; il ne
constitue ni une expertise indépendante sans contexte ni une revue humaine.

## Questions de lecture et corrections

| Question d'un nouveau lecteur | Réponse désormais explicite dans la fiche |
| --- | --- |
| À quoi sert D5 ? | Garder les suspects compatibles et expliquer les éliminations. Compatible ne veut pas dire coupable prouvé. |
| Qu'est-ce qu'une variable ? | Une question et son domaine de valeurs. L'exemple `suspect = Bruno` précède les noms Java. |
| Cherche-t-on aussi les lieux et horaires ? | Le moteur sait traiter plusieurs variables, mais le raccordement actuel ne fait varier que le suspect. |
| Pourquoi cet algorithme ? | Élimination des branches impossibles, explications conservées, coût exponentiel explicité. Aucune supériorité mesurée sur un solveur n'est revendiquée. |
| Comment fonctionne D5 sans les autres ? | Moteur Java et règles injectées ; essai web avec une source fictive identifiée. L'indépendance métier ne supprime pas le besoin du serveur et de la BD pour l'interface. |
| À quoi servent D1 à D4 lorsqu'ils sont présents ? | D1 fournit l'enquête et le réseau, D4 les réponses, D2 la logique et D3 les trajets ; un adaptateur prépare le contexte D5. |
| Qu'est-ce qui est réellement fini ? | Le calcul, le stockage, l'API, l'écran et le raccordement existent ; le parcours commun complet et le vrai multijoueur ne sont pas déclarés validés. |
| Que montre l'araignée ? | Le bilan rétrospectif renseigné par Salah-Eddine avec l'aide de Codex, les compléments des taux retenus et l'absence de taux CI/CD. |

Le document initial répétait les journaux d'intégration et présentait encore
certains raccordements comme futurs. La fiche courte remplace ces descriptions
par l'état du code, définit ses symboles et compare l'attendu au réalisé. Les
anciens textes et résultats sont conservés dans les annexes historiques.

## Vérification documentaire

La fiche est générée en deux pages A4 par `../outils/generer_fiche.py`, avec
un diagramme de classes et l'araignée issus de sources locales. Les deux pages
sont inspectées sous forme d'images ; les liens relatifs sont contrôlés.
Le bilan IA a ensuite été actualisé selon les estimations retenues par Salah-Eddine : bornes basses des fourchettes proposées, Rédaction à 70 % et Validation à 40 % conservée. Le code métier, le rapport collectif historique et les releases ne sont pas modifiés.
Aucun test applicatif n'est relancé.

**À faire par un membre de l'équipe :** relire la fiche, expliquer l'exemple et
les limites sans assistance, puis consigner son nom, sa date et ses observations.
Cette étape n'est pas considérée comme accomplie par la présente relecture IA.
