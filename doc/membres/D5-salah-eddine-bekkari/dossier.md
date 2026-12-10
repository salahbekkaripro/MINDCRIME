# D5 — Hypothèses et déductions expliquées

**Salah-Eddine BEKKARI · [salahbekkaripro](https://github.com/salahbekkaripro) · R2 / v0.1.0**

Le [bilan personnel en Markdown](bilan-personnel.md) rassemble mes points positifs,
les limites de la feature et mon organisation avec l'IA. Ce texte est destiné à
être repris dans le rapport collectif R2 ; aucun PDF supplémentaire n'est généré.

D5 recherche les suspects encore compatibles avec les indices et explique les
éliminations. Le moteur Java est indépendant de Spring et des moteurs D1 à D4 ;
des évaluateurs lui apportent les règles à vérifier. La contribution comprend le
calcul, sa persistance, une API REST et un écran React.

La **[fiche F5 en deux pages](features/v0.1.0-F5-hypotheses-expliquees.pdf)**
présente le choix d'algorithme, les variables, la complexité, les raccordements,
le prévu et le réalisé, un diagramme de classes et l'araignée individuelle.
Sa [source lisible](features/v0.1.0-F5-hypotheses-expliquees.md) reste modifiable.

Les parcours autonome et commun existent dans le code. Le parcours commun ne
recherche actuellement que le suspect, à lieu et heure du crime fixés ; sa
validation complète de bout en bout reste à effectuer. Le compte local ne
constitue pas une gestion de plusieurs joueurs authentifiés.

- [Contrats, variables internes et preuves de vérification](annexes/contrats-et-verifications.md).
- [Bilan IA individuel](part-ia.json), dont les valeurs alimentent l'araignée.
- [Relecture de compréhension par Codex](annexes/relecture-f5.md), distincte d'une revue humaine.
- Historique préservé : [ancien dossier](annexes/dossier-r2-avant-relecture.md) et
  [ancienne fiche](annexes/fiche-f5-avant-relecture.md).

Le **bilan IA a été complété rétrospectivement par Salah-Eddine BEKKARI**,
faute de traces complètes de son travail antérieur. Les informations et taux
retenus viennent de cette reconstitution personnelle, avec l'aide de Codex pour
les fourchettes et la reformulation. Pour la rédaction, Salah-Eddine décrit le
fonctionnement suivant : il explique à l'IA le travail réalisé, l'IA rédige,
puis il relit et corrige le texte. La part IA retenue est de **70 %**.
Il s'agit d'une estimation, sans reconstitution précise de chaque intervention.

Pour régénérer uniquement cette fiche, avec Python et ReportLab installés :

```bash
python3 -B doc/membres/D5-salah-eddine-bekkari/outils/generer_fiche.py
```

Actualisation documentaire du 1er décembre 2026 avec Codex, sur consignes de
l'utilisateur. Les rendus et releases déjà publiés ne sont pas remplacés.

## Contribution suivante : R3

La [fiche D5-B](features/v0.2.0-F10-prochain-indice.md) décrit le choix du prochain
indice par gain d’information, implémenté en parcours autonome. Le
[bilan R3 séparé](r3/rapport.md) ne remplace ni ce dossier R2 ni ses estimations IA.
