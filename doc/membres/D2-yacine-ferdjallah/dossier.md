# D2 - Contraintes et explication des contradictions

**Yacine Ferdjallah | R3 / version visée v0.2.0 | État du 8 décembre 2026**

MINDCRIME est un jeu d'enquête développé à cinq. D2 vérifie si les témoignages peuvent être vrais simultanément. Il ne choisit ni le menteur ni le coupable. Chaque analyse porte sur une partie et sur les seules déclarations accessibles au joueur.

## De R2 à R3

R2 détectait les contradictions directes entre deux affirmations de présence ou d'absence. R3 ajoute une **explication minimale par inclusion** : un groupe incompatible dont chaque déclaration est nécessaire à ce conflit. Ce groupe n'est pas forcément le plus petit de tous les groupes possibles, et plusieurs noyaux peuvent exister.

Exemple : Alicia est en Cuisine ou au Jardin à 20 h ; elle est absente de la Cuisine ; elle est absente du Jardin. Les trois ensemble sont incompatibles. En retirer une suffit à rendre les deux autres compatibles. Sans la première affirmation, un autre lieu reste possible : les lieux connus ne sont pas supposés exhaustifs.

## Parcours réalisé et architecture

Le joueur ouvre l'écran des témoignages, sélectionne le suspect, l'instant et une présence, une absence ou une présence parmi plusieurs lieux. L'auteur est celui qui enregistre la déclaration ; il est distinct du suspect dont elle parle.

Après enregistrement, **Expliquer la contradiction** demande le calcul au serveur Java. L'écran affiche les déclarations retenues, leurs références et le motif. Il distingue absence de noyau, garantie obtenue, calcul incomplet, erreur et résultat ancien après modification.

| Couche | Réalisation D2-B |
| --- | --- |
| Moteur Java pur | Vérification des domaines possibles, puis suppressions successives pour extraire un noyau. Aucun accès réseau, Spring ou base dans le calcul. |
| Application | Lecture d'un instantané autorisé, contrôle de sa révision et orchestration de l'extraction. |
| Persistance | Réutilisation des témoignages R2 ; migration additive pour les déclarations multi-lieux. Résultats recalculés à la demande. |
| API et interface | Routes R3 sous /api/v1 et écran React ; anciennes routes R2 conservées. Le navigateur ne refait pas l'algorithme. |

## Choix algorithmique

Les règles portent sur une seule position à la fois : celle d'un suspect à un instant donné. Le vérificateur réduit des ensembles de lieux, sans chercher des scénarios complets. L'extracteur retire ensuite une déclaration chaque fois que le conflit subsiste.

Avec n entrées, m identifiants exploitables distincts et au plus L possibilités par variable, l'extraction aboutie d'un ensemble incompatible effectue exactement m + 1 vérifications. Son temps attendu est O(n × L + m log m + m² × L), donc O(n² × L), et sa mémoire O(n × L). La fiche détaille ces variables et la preuve de minimalité. Aucun benchmark n'est revendiqué.

## Autonomie et raccordements

Le moteur s'exécute seul avec des données préparées ; sa démonstration isolée ne dépend que de java.base. Dans l'application, D1 fournit le référentiel d'enquête et D4 les témoignages. D3 partage les conventions temporelles et conserve la responsabilité des déplacements. D5 peut réutiliser les références du noyau, son motif et son contexte.

Les échanges réels D1/D4/D3 ont été testés. D5 consomme encore le circuit R2 : une présence multi-lieux n'invalide pas son ancien cache. Les indices D1 ne sont pas automatiquement importés par le port R3, et le bouton R3 reste dans l'écran autonome D2. L'intégration commune complète n'est donc pas annoncée.

## Vérifications et limites

Le dernier build backend consigné réussit avec **283 tests au total**, sans échec, erreur ni test ignoré, dont **137 tests ajoutés pour D2-B**. Le frontend construit correctement. Le parcours à trois déclarations, les doublons, les erreurs, l'interruption et le résultat ancien ont été contrôlés dans le navigateur.

JaCoCo mesure **87,53 % des lignes et 80,65 % des branches sur l'ensemble Java D2, R2 et R3 réunis**. Checkstyle ne relève aucune violation sur 62 sources D2. Ces mesures ne sont pas des pourcentages d'IA.

Docker est indisponible sur le poste : la procédure isolée est préparée, mais aucun build d'image, démarrage ou redémarrage avec volume n'est validé. La relecture R3 d'un coéquipier reste à renseigner. La contribution est préparée sur yacine_ferdjallah ; son commit ne doit pas être confondu avec la référence collective intégrée. Aucun tag R3 n'est créé ou déplacé.

## Documents et traçabilité

- [Bilan individuel R3](R3.md) : prévu/réalisé, parcours, algorithme, tests et limites.
- [PDF individuel R3](../../../output/pdf/MINDCRIME-D2-R3-v0.2.0.pdf) : rapport de huit pages avec l'araignée.
- [Vérification finale](preuves/r3/verification-finale-20261208.json) : essais relancés, correction de la restitution CI et limites avant intégration.
- [Fiche technique D2-B](features/v0.2.0-F2-noyau-minimal.md) : contrats, variables, invariants et critères.
- [Usage IA R3 lisible](part-ia-r3.md) et [données R3](part-ia-r3.json) : estimations déclarées et rôles effectifs.
- [API R3](api/v0.2.0-D2-B.md), [parcours navigateur](api/parcours-D2-B.md), [validation Docker](validation-docker/README.md).
- Historique préservé : [R2](R2.md), [fiche R2](features/v0.1.0-F2-contradictions.md), [bilan IA R2](part-ia.md) et [ancien dossier figé](preuves/r2/dossier-avant-r3-20261208.txt).

![Araignée IA R3 : estimations déclarées par Yacine](part-ia-r3.png)

Les scripts propres à D2, dans outils/, régénèrent les artefacts R3 sans toucher à ceux de R2 : generer_araignee_r3.py puis generer_rapport_r3.py (Python, Matplotlib et ReportLab).
