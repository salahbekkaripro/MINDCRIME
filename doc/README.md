# Documentation MINDCRIME

## Consulter un rendu

| Rendu | Rapport et annexes |
| --- | --- |
| R1 — lancement | [Dossier R1](rendus/R1-lancement/README.md) · [PDF historique](rendus/R1-lancement/rapport.pdf) |
| R2 — premières fonctionnalités | [Dossier R2](rendus/R2-premieres-fonctionnalites/README.md) · [Rapport collectif PDF](rendus/R2-premieres-fonctionnalites/rapport.pdf) · [Markdown](rendus/R2-premieres-fonctionnalites/rapport.md) |

Le [sommaire des rendus](rendus/README.md) explique leur contenu et leur statut. R2 consacre une page à chaque membre et rassemble l'araignée collective IA/équipe, les bilans individuels, les contributions, les références et les preuves disponibles. Les résultats déjà obtenus et les vérifications restant à effectuer sont distingués.

Une release principale représente un rendu et joint un seul PDF collectif. Les patchs sont présentés sous leur rendu : v0.0.1-docs.1 pour R1, v0.1.1 pour R2. Le [catalogue des livraisons](rendus/catalogue.json) distingue les versions pédagogiques, les tags historiques et les commits réellement livrés ; le repère applicatif R2 est `rendu-r2`, sans déplacer l'ancien tag documentaire v0.1.0.

Le [site documentaire](../site/README.md) prépare une présentation et une lecture HTML des rapports et annexes, avec leurs PDF téléchargeables. Son workflow GitHub Pages est distinct de la CI applicative ; l'activation et la publication distantes doivent être vérifiées avant d'annoncer une adresse active.

## Travailler sur les sources

- `equipe/` : architecture, contrats, planning, protocole IA et source du rapport collectif R2.
- `membres/` : dossiers individuels, fiches de fonctionnalités, bilans IA et preuves sources.
- `modeles/` : modèles de nouvelle contribution.
- `outils/` : génération des documents et graphiques.
- `rendus/` : copies préparées par rendu, avec manifeste de provenance.

Chaque membre conserve ses sources dans `doc/membres/<identifiant>/` ; les documents des autres membres sont préservés. Les dix axes IA restent dans le même ordre ; `null` ne signifie pas 0 %. Les copies de `rendus/` ne sont pas éditées à la main. `releases/` est un ancien point d'entrée conservé comme renvoi.

## Préparer les dossiers R1 et R2

```bash
make -C doc rendus
make -C doc rendu-r1
make -C doc rendu-r2
```

Ces commandes préparent ou actualisent les copies dont le manifeste est intact, sans publication. `make -C doc rapport-r2` reste un alias pour R2. L'actualisation refuse d'écraser des modifications manuelles dans les copies ; corriger les sources puis régénérer.

La commande historique `make -C doc equipe` reconstruit uniquement les originaux R1 et impose quatre pages A4. Elle n'est pas nécessaire pour ranger ou copier le PDF historique.

## Compatibilité des livraisons documentaires

`make -C doc release VERSION=v0.1.0`, `VERSION=rendu-r2` et `VERSION=v0.1.1` désignent le même rendu R2. v0.0.1 et v0.0.1-docs.1 désignent R1 : un correctif ne crée pas de nouveau dossier. Cette commande prépare des documents, pas une release GitHub, et refuse d'écraser un dossier existant. Utiliser `make -C doc rendu-r2` pour actualiser une copie intacte. Les autres versions conservent l'assemblage générique avec vérification des bilans, en attendant leur ajout réel au catalogue.

Les manifestes indiquent le commit applicatif de base et les modifications locales. Une préparation documentaire ne prouve ni un dépôt à l'échéance, ni une revue humaine, ni la création d'une release GitHub.
