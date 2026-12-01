# Captures et araignées du rendu R2

Les captures locales ont été réalisées avec Chromium et le JAR de v0.1.3, sur des bases H2 dédiées. Le rapport réutilise aussi une preuve autonome D1 fournie par Mohamed et la capture autonome du PDF D4 transmis. Les observations ciblées illustrent le rapport ; elles ne constituent pas une suite de tests ni une validation exhaustive du parcours.

Les captures sont intégrées dans la section du membre concerné ; les exemples fictifs D5 restent identifiés. Le rapport comporte 22 pages principales, avec cinq araignées individuelles puis la synthèse de l'équipe, suivies des sept diagrammes de Melissa en annexe. Le PDF de release déjà publié n'est pas remplacé automatiquement.

Les sections D1, D2 et D4 reprennent maintenant les pages des PDF transmis par les
membres : voir [leur provenance et l'assemblage](ASSEMBLAGE_R2.md). La capture
autonome supplémentaire de D4 provient de son PDF ; elle n'a pas été recapturée
dans cette préparation. Les captures listées ci-dessous et leur manifeste
décrivent la série locale initiale, qui reste conservée.

## Vues autonomes privilégiées dans la révision

- [D1 — génération autonome](../membres/D1-mohamed-boughmadi/preuves/generation-s1.png) : preuve fournie par Mohamed, avec graine 42, partie, enquête, statut COUPABLE_UNIQUE et cinq indices. Image originale conservée sans retouche.
- [D3 — déplacement autonome](../membres/D3-melissa-benzidane/preuves/r2/capture-deplacement-autonome.png) : capture du 1er décembre sur /chronologies.html, réseau MANOIR. Bureau à 20 h vers Cuisine à 20 h 05 : trajet minimal neuf minutes, résultat incompatible et historique affichés. JAR v0.1.3, H2 dédié ; observation de navigateur, sans suite de tests automatisée.
- D4 : capture autonome déjà incluse page 12 du PDF transmis, conservée telle quelle. Le retrait autorisé de deux commentaires de brouillon page 6 D2 ne modifie aucune capture ni araignée.

Les anciennes vues communes D1/D3 restent disponibles ci-dessous. Le rapport n'attribue pas la même origine à toutes ses captures.

## Captures réelles

- [D1 — capture-generation-commune](../membres/D1-mohamed-boughmadi/preuves/r2/capture-generation-commune.png) : D1 — Enquête réellement générée, graine 42, cinq suspects ; seuls le crime et les indices publics sont affichés.
- [D4 — capture-interrogatoire-commun](../membres/D4-mohamet-thiam/preuves/r2/capture-interrogatoire-commun.png) : D4 — Deux questions posées au même suspect ; les réponses restent visibles dans l’historique de cette partie.
- [D3 — capture-deplacement-incompatible](../membres/D3-melissa-benzidane/preuves/r2/capture-deplacement-incompatible.png) : D3 — Deux lieux reliés par une liaison de 60 minutes, pour 30 minutes disponibles : le serveur renvoie un trajet incompatible avec son motif.
- [D5 — capture-deduction-commune](../membres/D5-salah-eddine-bekkari/preuves/r2/capture-deduction-commune.png) : D5 — Après les réponses d'Alice, aucun scénario ne satisfait tous les faits retenus. Les cinq éliminations sont expliquées. Ce résultat conditionnel ne prouve pas l'absence de coupable : un témoignage peut être mensonger.
- [D2 — capture-contradiction-commune](../membres/D2-yacine-ferdjallah/preuves/r2/capture-contradiction-commune.png) : D2 — Deux présences du même suspect, au même instant UTC et dans deux lieux distincts, ajoutées au dossier ; les incompatibilités sont affichées avec les références des déclarations.
- [D5 — capture-deduction-exemple-avant](../membres/D5-salah-eddine-bekkari/preuves/r2/capture-deduction-exemple-avant.png) : D5 autonome — Vue fictive prédéfinie « avant » : l’horaire manque, Bruno reste à vérifier et la conclusion est indéterminée. Il ne s’agit pas d’un interrogatoire D4 réel.
- [D5 — capture-deduction-exemple-apres](../membres/D5-salah-eddine-bekkari/preuves/r2/capture-deduction-exemple-apres.png) : D5 autonome — Vue fictive prédéfinie « après » : l’indice I-02 permet d’écarter Bruno (huit minutes de trajet pour cinq disponibles). Ce scénario est distinct de la partie commune.

## Araignées individuelles et collective

Les dix axes et les taux proviennent des JSON des cinq membres, sans modification. Une valeur null est N/R, un zéro explicite reste zéro. La courbe complémentaire vaut 100 moins la part IA renseignée ; elle ne mesure pas la saisie manuelle. La synthèse utilise une moyenne non pondérée par axe, sur les valeurs renseignées.

- [D1 — Mohamed BOUGHMADI](../membres/D1-mohamed-boughmadi/preuves/r2/araignee-individuelle.svg).
- [D2 — Yacine FERDJALLAH](../membres/D2-yacine-ferdjallah/preuves/r2/araignee-individuelle.svg).
- [D3 — Melissa BENZIDANE](../membres/D3-melissa-benzidane/preuves/r2/araignee-individuelle.svg).
- [D4 — Mohamet THIAM](../membres/D4-mohamet-thiam/preuves/r2/araignee-individuelle.svg).
- [D5 — Salah-Eddine BEKKARI](../membres/D5-salah-eddine-bekkari/preuves/r2/araignee-individuelle.svg).
- [Araignée collective](../rendus/R2-premieres-fonctionnalites/usage-ia/araignee-collective.svg).

Les SVG sont vectoriels. La révision distingue le trait IA plein avec ronds pleins
du complément pointillé avec carrés creux, y compris dans les légendes. Cette
évolution concerne D1, D3, D5 et le collectif ; les documents et graphiques D2/D4
transmis sont conservés. Les taux, objectifs et plafonds restent inchangés.

Le PDF D1 corrigé transmis ensuite remplace les pages 2 à 4 : son araignée native
inclut également les plafonds en troisième courbe. L'ancien export SVG D1 reste
conservé comme pièce source ; il ne remplace pas le graphique du PDF transmis.

`python3 -B doc/outils/generate_radars.py` régénère tous les exports sources : ne
pas utiliser cette commande globale pour une révision qui doit préserver les
fichiers D2/D4. L'assemblage PDF reprend toujours leurs pages natives.

Captures, export des graphiques et insertion dans le rapport effectués avec Codex à la demande de l’utilisateur. Le navigateur a uniquement actionné l’interface ; aucun résultat affiché n’a été retouché. Les détails et empreintes des fichiers figurent dans le [manifeste de provenance](CAPTURES_R2.json).
