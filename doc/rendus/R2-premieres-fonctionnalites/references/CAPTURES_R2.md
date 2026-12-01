# Captures et araignées du rendu R2

Les captures ont été réalisées avec Chromium et le JAR de v0.1.3, sur une base H2 dédiée. Les contrôles sont des observations ciblées pour illustrer le rapport, pas une suite de tests ni une validation exhaustive du parcours.

Les captures sont intégrées dans la section du membre concerné ; les exemples fictifs D5 restent identifiés. Le rapport collectif comporte désormais 22 pages dans cette préparation locale, avec cinq araignées individuelles puis la synthèse de l’équipe. Le PDF de release déjà publié n’est pas remplacé automatiquement.

## Captures réelles

- [D1 — capture-generation-commune](../preuves/D1/r2/capture-generation-commune.png) : D1 — Enquête réellement générée, graine 42, cinq suspects ; seuls le crime et les indices publics sont affichés.
- [D4 — capture-interrogatoire-commun](../preuves/D4/r2/capture-interrogatoire-commun.png) : D4 — Deux questions posées au même suspect ; les réponses restent visibles dans l’historique de cette partie.
- [D3 — capture-deplacement-incompatible](../preuves/D3/r2/capture-deplacement-incompatible.png) : D3 — Deux lieux reliés par une liaison de 60 minutes, pour 30 minutes disponibles : le serveur renvoie un trajet incompatible avec son motif.
- [D5 — capture-deduction-commune](../preuves/D5/r2/capture-deduction-commune.png) : D5 — Après les réponses d'Alice, aucun scénario ne satisfait tous les faits retenus. Les cinq éliminations sont expliquées. Ce résultat conditionnel ne prouve pas l'absence de coupable : un témoignage peut être mensonger.
- [D2 — capture-contradiction-commune](../preuves/D2/r2/capture-contradiction-commune.png) : D2 — Deux présences du même suspect, au même instant UTC et dans deux lieux distincts, ajoutées au dossier ; les incompatibilités sont affichées avec les références des déclarations.
- [D5 — capture-deduction-exemple-avant](../preuves/D5/r2/capture-deduction-exemple-avant.png) : D5 autonome — Vue fictive prédéfinie « avant » : l’horaire manque, Bruno reste à vérifier et la conclusion est indéterminée. Il ne s’agit pas d’un interrogatoire D4 réel.
- [D5 — capture-deduction-exemple-apres](../preuves/D5/r2/capture-deduction-exemple-apres.png) : D5 autonome — Vue fictive prédéfinie « après » : l’indice I-02 permet d’écarter Bruno (huit minutes de trajet pour cinq disponibles). Ce scénario est distinct de la partie commune.

## Araignées individuelles et collective

Les dix axes et les taux proviennent des JSON des cinq membres, sans modification. Une valeur null est N/R, un zéro explicite reste zéro. La courbe complémentaire vaut 100 moins la part IA renseignée ; elle ne mesure pas la saisie manuelle. La synthèse utilise une moyenne non pondérée par axe, sur les valeurs renseignées.

- [D1 — Mohamed BOUGHMADI](../preuves/D1/r2/araignee-individuelle.svg).
- [D2 — Yacine FERDJALLAH](../preuves/D2/r2/araignee-individuelle.svg).
- [D3 — Melissa BENZIDANE](../preuves/D3/r2/araignee-individuelle.svg).
- [D4 — Mohamet THIAM](../preuves/D4/r2/araignee-individuelle.svg).
- [D5 — Salah-Eddine BEKKARI](../preuves/D5/r2/araignee-individuelle.svg).
- [Araignée collective](../usage-ia/araignee-collective.svg).

Les SVG sont vectoriels. Pour les régénérer : `python3 -B doc/outils/generate_radars.py`. Les taux, objectifs et plafonds sont conservés dans les JSON individuels.

Captures, export des graphiques et insertion dans le rapport effectués avec Codex à la demande de l’utilisateur. Le navigateur a uniquement actionné l’interface ; aucun résultat affiché n’a été retouché. Les détails et empreintes des fichiers figurent dans le [manifeste de provenance](CAPTURES_R2.json).
