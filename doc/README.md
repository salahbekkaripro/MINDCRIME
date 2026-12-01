# Documentation MINDCRIME

## Consulter un rendu

| Rendu | Rapport et annexes |
| --- | --- |
| R1 — lancement | [Dossier R1](rendus/R1-lancement/README.md) · [PDF historique](rendus/R1-lancement/rapport.pdf) |
| R2 — premières fonctionnalités | [Dossier R2](rendus/R2-premieres-fonctionnalites/README.md) · [Rapport collectif PDF](rendus/R2-premieres-fonctionnalites/rapport.pdf) · [Markdown](rendus/R2-premieres-fonctionnalites/rapport.md) |

Le [sommaire des rendus](rendus/README.md) explique leur contenu et leur statut. R2 présente chaque membre avec ses explications, ses captures et son araignée individuelle et rassemble l'araignée collective IA/équipe, les bilans individuels, les contributions, les références et les preuves disponibles. Les résultats déjà obtenus et les vérifications restant à effectuer sont distingués.

Seules deux pages Releases sont conservées : R1/v0.0.1 et R2 (base v0.1.0, page de release actualisée sous v0.1.3), avec un PDF collectif chacune. Les correctifs v0.0.2, v0.1.1, v0.1.2 et v0.1.3 restent uniquement des tags ; leurs notes et téléchargements sont regroupés dans leur rendu. Le [catalogue](rendus/catalogue.json) conserve la correspondance des commits et la trace de la normalisation autorisée des anciens noms.

Le [site documentaire publié](https://salahbekkaripro.github.io/MINDCRIME/) présente le projet, les rapports et leurs annexes en HTML et PDF. Le [guide du site](../site/README.md) décrit sa construction. Le déploiement du commit `f95b051` a réussi ; les modifications locales ultérieures n'y sont pas automatiquement visibles. Le workflow Pages est distinct de la CI applicative.

Pour comprendre le socle, lire [l'architecture actuelle](equipe/ARCHITECTURE.md).
Les étapes anciennes et leurs preuves restent dans [l'historique](equipe/HISTORIQUE_SOCLE.md).

Le [guide de démonstration](equipe/DEMONSTRATION.md) propose un parcours de cinq minutes à exécuter, avec les éléments à observer et les limites à expliquer.

Les [captures et araignées R2](equipe/CAPTURES_R2.md) documentent la préparation locale du rapport illustré, avec les fichiers et leur provenance.

Les sections D1, D2 et D4 proviennent des PDF transmis par les membres.
Deux commentaires de brouillon sont retirés page 6 D2 sur demande de l'utilisateur,
en conservant l'original. Le [guide d'assemblage R2](equipe/ASSEMBLAGE_R2.md)
précise les pages retenues et les sources à utiliser pour une prochaine correction.

La [révision de lisibilité](equipe/REVISION_R2.md) simplifie les parties communes,
corrige les incohérences et conserve les contributions. Le PDF comprend 22 pages
principales puis les [sept diagrammes de Melissa](equipe/DIAGRAMMES_R2.md) en annexe
A1 à A7, soit 29 pages. Deux vues expliquent aussi l'architecture dans le corps du rapport.

## Travailler sur les sources

Pour lancer l'application en conteneur, consulter les [instructions Docker](equipe/DOCKER.md).
Le lancement natif reste disponible avec `./lancer.sh` depuis la racine du dépôt.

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

`make -C doc release VERSION=v0.1.0` et `VERSION=v0.1.1` désignent le même rendu R2. v0.0.1 et v0.0.2 désignent R1 : un correctif ne crée pas de nouveau dossier. Cette commande prépare des documents, pas une release GitHub, et refuse d'écraser un dossier existant. Utiliser `make -C doc rendu-r2` pour actualiser une copie intacte. Les noms retirés restent documentés dans l'historique de normalisation du catalogue.

Les manifestes indiquent le commit applicatif de base et les modifications locales. Une préparation documentaire ne prouve ni un dépôt à l'échéance, ni une revue humaine, ni la création d'une release GitHub.
