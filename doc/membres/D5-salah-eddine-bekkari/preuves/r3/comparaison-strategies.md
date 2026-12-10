# Comparaison D5 R3 : Shannon, minimax et hasard

Résultat généré par `ComparaisonStrategiesIndiceTest`. Cinq scénarios synthétiques, candidats équiprobables, réponses déterministes, examens de même coût et un seul examen. Le vrai candidat n'intervient dans aucune stratégie.

Shannon utilise le classeur de production. Minimax minimise la taille du pire groupe ; les deux départagent par identifiant et s'arrêtent en l'absence de gain possible. Le hasard effectue un examen choisi uniformément parmi tous les indices disponibles. Sa ligne donne l'espérance exacte sur tous ces choix, pas une simulation ni un tirage particulier.

La moyenne restante vaut Σ(nᵢ²/H). Le gain en bits est l'entropie des réponses possibles. Le pire cas du hasard prend le maximum sur les choix ET les réponses possibles. Sans examen recommandé, les H candidats restent.

## Équilibre — 4 candidats

- I-01 : [2, 2]
- I-02 : [3, 1]
- I-03 : [4]

| Stratégie | Choix | Gain attendu (bits) | Candidats restants en moyenne | Pire nombre restant |
| --- | --- | ---: | ---: | ---: |
| Shannon | I-01 | 1.000 | 2.000 | 2 |
| Minimax | I-01 | 1.000 | 2.000 | 2 |
| Hasard uniforme | Tous équiprobables | 0.604 | 2.833 | 4 |

## Asymétrie — 12 candidats

- I-01 : [6, 1, 1, 1, 1, 1, 1]
- I-02 : [4, 4, 4]

| Stratégie | Choix | Gain attendu (bits) | Candidats restants en moyenne | Pire nombre restant |
| --- | --- | ---: | ---: | ---: |
| Shannon | I-01 | 2.292 | 3.500 | 6 |
| Minimax | I-02 | 1.585 | 4.000 | 4 |
| Hasard uniforme | Tous équiprobables | 1.939 | 3.750 | 6 |

## Objectifs différents — 12 candidats

- I-01 : [7, 1, 1, 1, 1, 1]
- I-02 : [4, 4, 4]

| Stratégie | Choix | Gain attendu (bits) | Candidats restants en moyenne | Pire nombre restant |
| --- | --- | ---: | ---: | ---: |
| Shannon | I-01 | 1.947 | 4.500 | 7 |
| Minimax | I-02 | 1.585 | 4.000 | 4 |
| Hasard uniforme | Tous équiprobables | 1.766 | 4.250 | 7 |

## Catalogue jouable D5 — 4 candidats

- I-01 : [2, 2]
- I-02 : [2, 2]
- I-03 : [3, 1]

| Stratégie | Choix | Gain attendu (bits) | Candidats restants en moyenne | Pire nombre restant |
| --- | --- | ---: | ---: | ---: |
| Shannon | I-01 | 1.000 | 2.000 | 2 |
| Minimax | I-01 | 1.000 | 2.000 | 2 |
| Hasard uniforme | Tous équiprobables | 0.937 | 2.167 | 3 |

## Aucun indice discriminant — 4 candidats

- I-01 : [4]
- I-02 : [4]

| Stratégie | Choix | Gain attendu (bits) | Candidats restants en moyenne | Pire nombre restant |
| --- | --- | ---: | ---: | ---: |
| Shannon | Aucun | 0.000 | 4.000 | 4 |
| Minimax | Aucun | 0.000 | 4.000 | 4 |
| Hasard uniforme | Tous équiprobables | 0.000 | 4.000 | 4 |

## Interprétation et limites

Shannon optimise l'information moyenne, minimax la garantie du pire cas. Sur l'équilibre, ils choisissent le même indice et évitent les choix inutiles possibles au hasard. Sur l'asymétrie, Shannon préfère les réponses qui isolent parfois immédiatement un candidat, mais son pire groupe est plus grand. Le troisième scénario montre même une moyenne de candidats restants moins bonne avec Shannon (4,5 contre 4) malgré un meilleur gain en bits. Il serait donc faux d'affirmer que Shannon minimise toujours le nombre moyen de candidats restants.

Ces cinq cas, dont la partition du catalogue jouable, illustrent des compromis ; ils ne prouvent pas une supériorité générale, ne mesurent pas la durée réelle du programme et n'évaluent pas une suite complète d'examens. Aucun solveur externe n'a été testé. Shannon reste retenu pour le besoin R1 : choisir le prochain indice selon son gain d'information, avec un résultat explicable.
