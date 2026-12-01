# F5 — Contrats, variables internes et vérifications

Complément technique à la [fiche courte](../features/v0.1.0-F5-hypotheses-expliquees.md).
État lu dans le code au commit `f95b051`, le 1er décembre 2026.

## Contrats et cas limites

`SourcePartieDeduction.charger(partieId, joueurAuthentifie)` fournit un contexte
autorisé : requête, visibilité et vérificateurs logique/temporel. Le contrôleur
autonome l'utilise ; le raccordement commun construit directement le même type
de contexte avec `EvaluationsPartieLiee`. `ServiceDeduction` lance le moteur et
enregistre une `AnalyseDeduction` par le port `HistoriqueDeduction`.

- Les domaines de valeurs sont finis, non vides et sans doublons ; les noms des
  variables sont distincts et `variableCoupable` doit être l'un d'eux.
- Révision négative ou budget non positif : entrée refusée.
- `INCOMPATIBLE` sur une hypothèse partielle doit exclure toutes ses extensions.
  Cette propriété est une obligation des évaluateurs, pas une preuve automatique du moteur.
- Une contradiction certaine prime sur une autre vérification indéterminée.
  Un évaluateur logique ou temporel absent produit une incertitude explicite.
- Un motif citant un indice non accessible déclenche une erreur ; il n'est pas
  simplement masqué dans une conclusion quand même présentée comme valide.
- Budget atteint avant épuisement de la pile : résultat incomplet. Terminer
  exactement au budget peut en revanche être exhaustif.
- Plusieurs scénarios peuvent désigner le même suspect ; un suspect unique
  n'est annoncé que si la recherche est exhaustive et sans scénario non résolu.
- Une panne technique n'est jamais interprétée comme une élimination métier.

## Variables internes de `MoteurDeduction`

| Variable | Rôle |
| --- | --- |
| `affectations` | Association variable → valeur le long du chemin courant. |
| `pile` | Étapes du parcours en profondeur ; évite la récursion Java. |
| `profondeur` | Nombre de variables déjà affectées à cette étape. |
| `prochaineValeur` | Position de la prochaine valeur à essayer dans le domaine. |
| `evaluee` | Évite d'évaluer de nouveau une étape après retour d'un enfant. |
| `visites` | Compteur de nœuds effectivement évalués ; comparé à `maxNoeuds`. |
| `interrompue` | Signale que le budget a arrêté la recherche avant sa fin. |
| `compatibles` | Affectations complètes admises par toutes les vérifications. |
| `nonResolus` | Affectations complètes restant indéterminées, avec leurs raisons. |
| `eliminations` | Branches écartées et motifs citant les indices autorisés. |

Les symboles de complexité `n`, `d`, `B`, `N` et `C` sont des notations
mathématiques définies dans la fiche, pas de nouveaux champs Java. Le budget
borne les nœuds, pas la durée ni la taille des motifs. Aucune comparaison de
performance avec un solveur externe n'a été exécutée.

## Preuves existantes et limites

Le [journal historique](dossier-r2-avant-relecture.md) conserve les commandes et
résultats du 30 novembre : 146 tests communs, dont 19 tests du moteur D5, ainsi
que des contrôles HTTP, persistance, source remplaçable et cohabitation. Les
mesures Checkstyle/JaCoCo qui y figurent concernent D2 ; elles ne sont pas une
couverture D5. Les exemples multi-variables figurent dans
`backend/src/test/java/fr/miage/mindcrime/moteur/deduction/MoteurDeductionTest.java`.

La [CI du commit f95b051](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46622246323)
a réussi avant cette actualisation documentaire. Elle ne constitue pas un essai
complet du parcours commun ni une vérification des présentes modifications.
Le code de raccordement existe ; le compte local n'offre pas un véritable
multijoueur authentifié. La revue par un autre membre reste à documenter.

Pour cette tâche, seuls la génération documentaire, la pagination, les liens et
la mise en page sont contrôlés. Aucun test applicatif ou contrôle qualité n'est
relancé, conformément à la consigne de l'utilisateur.

## Reprise

Prochaines étapes : faire relire la fiche par un autre membre, étayer les apports
personnels du bilan IA, puis vérifier le parcours commun complet lorsque ce
travail sera autorisé. Le bilan IA a été complété rétrospectivement par Salah-Eddine, avec l'aide de
Codex et sans mesure instrumentée des contributions. La trace historique et les versions publiées sont conservées.
