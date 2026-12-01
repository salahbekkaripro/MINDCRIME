# Pages transmises pour le rapport R2

À la demande de l'utilisateur, les sections D1, D2 et D4 du rapport collectif reprennent
les pages des PDF déposés dans Téléchargements. Les captures, diagrammes,
araignées et la mise en page sont conservés. Exception autorisée ensuite par
l'utilisateur : deux commentaires de brouillon sont retirés dans la page 6 D2,
sans modifier les chiffres ni la relecture déclarée. L'extrait original reste conservé.
Cette intégration ne constitue pas une nouvelle revue humaine des contributions.

| Membre | Document reçu | Pages reçues et position dans le collectif | Extrait conservé |
| --- | --- | --- | --- |
| D1 — Mohamed BOUGHMADI | rapport-collectif-r2-D1-corrige.pdf | 2 à 4 | [PDF D1](../membres/D1-mohamed-boughmadi/rapport-r2-transmis.pdf) |
| D2 — Yacine FERDJALLAH | MINDCRIME(partie D2 modifiée).pdf | 5 à 7 | [PDF D2](../membres/D2-yacine-ferdjallah/rapport-r2-transmis.pdf) |
| D4 — Mohamet THIAM | rapport-R2-avec-D4-corrige.pdf | 11 à 13 | [PDF D4](../membres/D4-mohamet-thiam/rapport-r2-transmis.pdf) |

La version D2 utilisée dans le collectif est [l'extrait édité](../membres/D2-yacine-ferdjallah/rapport-r2-edite.pdf).
Le champ `edition` de la configuration documente le retrait ciblé et l'empreinte
de l'original. Les pages 5 et 7 restent identiques ; seuls les commentaires sur
la date/les observations de relecture et sur la synthèse sont retirés page 6.

Seules les trois pages concernées sont extraites de chaque document reçu ; les
autres parties de ces documents ne remplacent pas le travail collectif courant.
Les originaux dans Téléchargements restent intacts. Le corps du collectif conserve
22 pages. Les sept diagrammes de Melissa suivent en annexe A1 à A7 : le PDF complet
compte 29 pages. Cette pagination d'annexe conserve les numéros des pages D1/D2/D4.

## Sources et régénération

- Les extraits `rapport-r2-transmis.pdf` sont les références pour ces trois sections.
  Les anciens dossiers Markdown individuels restent conservés, avec leur état antérieur.
- Dans [la source collective](rapport-collectif-r2.md), les neuf pages sont repérées
  par des commentaires `page-pdf`. La lecture HTML affiche un aperçu de chaque
  page reçue et donne accès au PDF sélectionnable. Ces aperçus PNG ne servent pas
  à produire les pages du PDF final : l'assemblage conserve leurs éléments natifs.
- [La configuration d'assemblage](assemblage-r2.json) indique les positions et les
  empreintes SHA-256 des extraits et des documents reçus. Le générateur contrôle
  empreintes, pagination, format et correspondance des repères avant insertion.
- La même configuration référence l'annexe des diagrammes et son empreinte. Elle
  est ajoutée après les pages principales, sans modifier les pages D1/D2/D4. Les
  illustrations et leur origine sont décrites dans [DIAGRAMMES_R2.md](DIAGRAMMES_R2.md).
- `make -C doc rendu-r2 PYTHON=../.tools/site-docs/bin/python` reconstruit le
  collectif. La commande de construction du site effectue le même assemblage.
  Installer d'abord les dépendances de `site/requirements.txt` : pypdf assure
  l'insertion des pages natives, ReportLab produit les autres pages.

Une prochaine correction de D1, D2 ou D4 doit partir d'un nouveau document transmis
par le membre : remplacer l'extrait et ses aperçus, puis mettre à jour les empreintes
et les positions dans la configuration. Modifier seulement l'ancien dossier
Markdown ne change pas ces pages du collectif. Si le nombre de pages évolue,
adapter aussi les repères, la pagination attendue et les numéros imprimés dans les
documents reçus ; le générateur refuse un décalage implicite.

## Portée de cette préparation

Extraction des neuf pages, aperçus et raccordement du générateur effectués avec
Codex le 1er décembre 2026 à la demande de l'utilisateur. Aucun bilan IA individuel
n'est recalculé. Aucun test applicatif, commit, push, tag ou publication ne résulte
de la génération documentaire. Le PDF R1 historique est conservé.

L'import initial a confirmé l'identité du texte et du rendu des six pages, avec
une comparaison pixel par pixel à 120 dpi. Les autres pages ont ensuite été
révisées pour améliorer leur lisibilité : voir [le relevé de révision](REVISION_R2.md).
Le contrôle de fidélité D2/D4 est maintenu après cette révision. Le PDF corrigé D1
transmis ensuite remplace uniquement les pages 2 à 4, selon la même méthode.
Ces contrôles décrivent l'import initial ; le nettoyage éditorial ultérieur de
la page 6 D2 est contrôlé séparément par rapport à son extrait édité.
La construction
documentaire vérifie les liens, ressources et ancres du site ; les valeurs des
cinq bilans IA et les PDF R1 sont préservés. La méthode D5 est actualisée sur
déclaration de l'utilisateur, sans recalcul des pourcentages.
