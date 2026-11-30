# Documentation MINDCRIME

## Consulter un rendu

| Rendu | Rapport et annexes |
| --- | --- |
| R1 — lancement | [Dossier R1](rendus/R1-lancement/README.md) · [PDF historique](rendus/R1-lancement/rapport.pdf) |
| R2 — premières fonctionnalités | [Dossier R2](rendus/R2-premieres-fonctionnalites/README.md) · [Rapport collectif PDF](rendus/R2-premieres-fonctionnalites/rapport.pdf) · [Markdown](rendus/R2-premieres-fonctionnalites/rapport.md) |

Le [sommaire des rendus](rendus/README.md) explique leur contenu et leur statut. R2 consacre une page à chaque membre et rassemble l'araignée collective IA/équipe, les bilans individuels, les contributions, les références et les preuves disponibles. Les résultats déjà obtenus et les vérifications restant à effectuer sont distingués.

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

`make -C doc release VERSION=v0.1.0` utilise désormais le dossier R2 ; v0.0.1 correspond à R1. Cette commande refuse d'écraser un dossier existant. Les autres versions conservent l'assemblage générique dans `doc/rendus/<version>/`, avec vérification de la version des cinq bilans.

Les manifestes indiquent le commit applicatif de base et les modifications locales. Une préparation documentaire ne prouve ni un dépôt à l'échéance, ni une revue humaine, ni la création d'une release GitHub.
