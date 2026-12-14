# D5 — R3 : quel indice examiner ensuite ?

**Salah-Eddine BEKKARI · D5-B / F10 · v0.2.0**

Bilan du travail du 9 décembre 2026. La version v0.2.0 désigne l’objectif R3 ;
la contribution est développée sur `feature/d5-prochain-indice-r3`.

## Ce que la fonctionnalité apporte

Au R2, D5 élimine les suspects incompatibles avec les indices connus. Au R3,
il aide le joueur à choisir son prochain examen : il compare les indices encore
disponibles et recommande celui qui devrait réduire le plus l’incertitude.
Le joueur garde le choix de l’indice à examiner. Une phrase traduit le score :
« Cet indice sépare les 4 candidats en 2 groupes de 2 candidats ».

Le besoin vient du plan R1. La réalisation comprend un moteur Java, une sauvegarde
en base, une API et un écran autonome dans `/deductions.html`. Le scénario peut
être joué et repris sans appeler les moteurs D1 à D4. Il utilise néanmoins le
socle partagé du projet : serveur, authentification, base et table `Partie`.

| Attendu pour D5-B au R1 | Réalisation R3 |
| --- | --- |
| Choisir le prochain indice selon son gain d’information | Classement de Shannon, gains affichés et égalités départagées par identifiant |
| Conserver les candidats, partitions et scores | État d’investigation et recommandations sauvegardés ; candidats recalculés à partir des observations et du catalogue versionné |
| Exposer le calcul et expliquer le choix | API REST et écran interactif, avec phrases de recommandation et motifs d’élimination |

Le catalogue actuel est un scénario de démonstration. La connexion à une enquête
commune produite par les autres domaines reste une étape séparée.

## Le choix algorithmique, avec un exemple

Quatre suspects sont possibles. L’indice « couleur de la trace » les sépare en
deux groupes de deux ; l’indice « taille du gant » les sépare en trois et un.
Le premier est recommandé : en moyenne, il départage mieux les candidats.

Ce calcul utilise le **gain d’information de Shannon**. Les suspects ont le même
poids et les examens le même coût. Sur cet exemple, les gains sont respectivement
1 et environ 0,811 bit. Les égalités sont départagées par identifiant, ce qui rend
le résultat reproductible. Les scores ne sont pas des probabilités de culpabilité.

I désigne le nombre d’indices disponibles et H le nombre de candidats compatibles.
Le classement prend O(I × H + I log I) en temps attendu : il compte les réponses
prédites pour chaque indice, puis trie les scores. Les partitions stockées peuvent
occuper O(I × H). Les candidats proviennent
du moteur R2 réutilisé ; ce coût de filtrage est séparé du classement.

**Pourquoi pas un solveur ?** Un solveur de contraintes pourrait calculer les
hypothèses qui respectent les règles. Le moteur R2 remplit déjà cette fonction
dans notre scénario. R3 cherche ensuite quel indice apporterait de l’information :
ce critère resterait à calculer même avec un solveur. Nous avons donc conservé R2
et ajouté Shannon, conformément au besoin R1. Le comparatif avec le minimax et le
hasard précise ce choix ; aucun solveur externe n’a été évalué.

![Classement initial : I-01 et I-02 valent 1 bit, I-03 environ 0,811 bit.](../preuves/r3/01-classement.png)

## Ce que montre la comparaison

Le [comparatif](../preuves/r3/comparaison-strategies.md) exécute cinq cas, dont le
catalogue jouable, avec trois stratégies : Shannon, minimax et hasard uniforme.
On calcule exactement le gain attendu et le nombre de candidats restants après
un examen ; il ne s’agit pas de mesures de vitesse.

- Sur le catalogue jouable, Shannon et minimax laissent 2 candidats en moyenne,
  contre environ 2,167 au hasard.
- Sur un cas asymétrique à 12 candidats, Shannon laisse 3,5 candidats en moyenne,
  mais peut en laisser 6 ; minimax en laisse toujours 4.
- Sur un autre cas, Shannon laisse même 4,5 candidats en moyenne contre 4 pour
  minimax : maximiser les bits ne minimise pas toujours le nombre de candidats.

Shannon correspond au gain d’information demandé au R1. Minimax serait pertinent
si la priorité devenait une garantie sur le pire résultat. Ces cas synthétiques
n’établissent pas une supériorité générale de l’une des stratégies.

## Du classement à la reprise d’une partie

Le serveur crée une investigation et conserve sa réponse secrète. Le moteur de
classement reçoit uniquement les candidats et un modèle de réponses possibles.
Examiner un indice révèle sa réponse, réduit les candidats et périme le classement
précédent. Chaque suspect écarté reçoit une explication liée à une réponse déjà
observée : « Bruno est écarté : l’indice I-02 donne “Cercle”, ce qui ne correspond
pas à cette hypothèse ». Aucun indice encore caché ne justifie une élimination.
Un nouveau calcul tient compte des seuls indices encore disponibles.
Les observations et les recommandations sont conservées en base ; l’identifiant
dans l’URL permet de reprendre après rechargement et reconnexion.

Les doubles examens sont sans effet supplémentaire. Un verrou et une transaction
protègent les mises à jour concurrentes. Si des informations manquent, le système
ne transforme pas cette absence en élimination ou en certitude.

![Après un examen : deux candidats restent et un nouveau classement est calculé.](../preuves/r3/02-apres-examen.png)

## Organisation du code et raccordement

Les responsabilités sont séparées pour que le calcul puisse évoluer sans réécrire
l’écran ni la base :

```mermaid
classDiagram
    class InvestigationD5 {
        <<React>>
    }
    class InvestigationD5Controller
    class ServiceInvestigation
    class MoteurDeduction
    class ClasseurIndices
    class PortInvestigations {
        <<interface>>
    }
    class InvestigationsJdbc
    class CatalogueInvestigation {
        <<interface>>
    }
    InvestigationD5 --> InvestigationD5Controller : REST
    InvestigationD5Controller --> ServiceInvestigation
    ServiceInvestigation --> MoteurDeduction : candidats et motifs R2
    ServiceInvestigation --> ClasseurIndices : classement R3
    ServiceInvestigation --> CatalogueInvestigation : modèle autorisé
    ServiceInvestigation --> PortInvestigations
    InvestigationsJdbc ..|> PortInvestigations
```

Le **moteur Java** ne dépend ni de Spring ni de la base. Le **service applicatif**
coordonne les observations, les calculs et les droits. Le **stockage JDBC** conserve
l’investigation et l’historique des recommandations dans deux nouvelles tables,
ajoutées par migration Flyway sans réécrire les anciennes migrations. Le
**frontend React** affiche les résultats fournis par le serveur ; il ne calcule
ni les scores ni la solution.

L’API utilise le préfixe `/api/v1/d5/investigations` :

| Méthode et chemin après le préfixe | Rôle et succès |
| --- | --- |
| `POST` | Créer une investigation — 201 |
| `GET /{id}` | Lire candidats, observations et éliminations — 200 |
| `POST /{id}/recommandations` | Calculer et enregistrer le classement — 201 |
| `GET /{id}/recommandations` | Relire le classement actuel — 200, ou 204 en son absence |
| `POST /{id}/indices/{indiceId}/examens` | Examiner un indice et actualiser les candidats — 200 |

L’authentification Basic et la protection CSRF viennent du socle commun.
Une ressource absente ou inaccessible donne 404 ; un contexte devenu incompatible
avec le catalogue ou une analyse incertaine donne 409. Après un examen, l’ancienne
recommandation reste dans l’historique mais n’est plus retournée comme actuelle.

Pour raccorder D1 à D4, il faudra fournir un catalogue autorisé de réponses
possibles et organiser leur révélation progressive. Les règles de cohérence et
de déplacement pourront alimenter l’analyse D5 via les contrats existants.
Le classement devra continuer à fonctionner sans lire la vérité cachée.

## Ce qui fonctionne et ce qui reste limité

**Points positifs :** un nouvel algorithme complète réellement R2, la recommandation
est chiffrée et expliquée, et le parcours va du calcul à la sauvegarde puis à la
reprise. Le résultat caché n’influence pas le score : cette propriété est testée.

**Limites :** le catalogue est fictif et fixe, les réponses sont supposées fiables,
et le choix porte sur un seul examen à la fois. Il ne garantit pas la meilleure
suite complète. Le compte de démonstration est unique. Le raccordement au jeu
commun demandera un catalogue d’indices autorisés et une révélation progressive,
sans exploiter les informations privées des autres domaines.

Les contrôles exécutés pendant le développement ont réussi : **39 tests ciblés**, le build TypeScript/Vite
et le parcours dans Chromium : 11 nouveaux tests R3, 27 tests D5 existants et
un contrôle d’architecture. Le test de comparaison regroupe cinq scénarios ;
ce ne sont pas cinq tests JUnit supplémentaires. Le parcours navigateur couvre
la création, les explications, les examens, le recalcul et la reprise ; les
captures correspondent à cette exécution.

Salah-Eddine a également confirmé dans la conversation que le lancement et l’accès
au panneau R3 fonctionnent sur son poste. Ce retour complète les contrôles
automatisés, sans détailler une validation manuelle de chaque cas limite.

La qualité globale, Docker et PostgreSQL réel n’ont
pas été exécutés pour cette tâche. Les [preuves](../preuves/r3/README.md) donnent
les commandes et leur portée ; la [fiche](../features/v0.2.0-F10-prochain-indice.md)
contient le diagramme de classes et les routes REST.

Pour finaliser la livraison, il reste la revue du code final par un autre membre,
le bilan IA chiffré et la publication par PR avec vérification de la CI. Le retour
favorable de D2 déclaré pendant la conception ne constitue pas cette revue finale.

![Après deux examens : un seul candidat reste compatible et aucun examen supplémentaire n’est recommandé.](../preuves/r3/03-un-candidat.png)

## Organisation et aide de l’IA

L’utilisateur a choisi le scénario autonome interactif, demandé la correspondance
au plan R1 et limité les contrôles aux vérifications ciblées. Il a signalé un
retour favorable de D2 sur la conception. Codex a proposé les contrats, généré
l’implémentation et les tests, puis ajouté les explications et le comparatif
demandés. Il a rédigé cette synthèse et exécuté les contrôles locaux ; le retour
sur le lancement de l’application vient de Salah-Eddine.
Ces éléments ne sont pas présentés comme du code saisi manuellement par D5.

L’[araignée R3](araignee.svg) conserve les dix axes. Les parts de cette nouvelle
feature ne sont pas encore chiffrées : chaque axe est marqué N/R, sans zéro
fictif et sans reprendre les estimations rétrospectives du R2. Le
[bilan détaillé](part-ia.json) décrit dès maintenant les interventions connues.

![Araignée R3 : dix axes conservés, taux non renseignés.](araignee.svg)

Références : C. E. Shannon,
[*A Mathematical Theory of Communication*, 1948](https://people.math.harvard.edu/~ctm/home/text/others/shannon/entropy/entropy.pdf) ;
[plan des fonctionnalités](../../../equipe/PLAN_FEATURES.md) ;
[fiche technique D5-B](../features/v0.2.0-F10-prochain-indice.md).
