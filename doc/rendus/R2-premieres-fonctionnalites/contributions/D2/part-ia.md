# Bilan IA D2 — lecture simple

**Yacine FERDJALLAH · v0.1.0 · branche yacine_ferdjallah**

Cette page reprend le [bilan individuel renseigné par Yacine](../../usage-ia/bilans-individuels/D2.json). Les valeurs et attributions sont celles déclarées par l’auteur. Les résultats techniques des tests et de la CI restent documentés séparément.

## Parts IA déclarées, objectifs et plafonds

![Usage IA D2 : objectifs, plafonds et estimations individuelles déclarées](part-ia.svg)

Le graphique concerne uniquement D2 : prévisions à gauche, bilan déclaré à droite. Les dix compétences sont renseignées. [Version PNG](part-ia.png).

Les pourcentages « part IA » sont des estimations personnelles saisies dans le JSON. Les objectifs et plafonds sont des repères prévisionnels. Aucun taux moyen collectif n’est calculé.

| Compétence | Parti IA | Objectif prévu | Plafond prévu |
| --- | ---: | ---: | ---: |
| Code | 65 % | 60 % | 70 % |
| Tests | 45 % | 50 % | 60 % |
| CI/CD | 57 % | 60 % | 80 % |
| Rédaction | 70 % | 60 % | 70 % |
| Débogage | 65 % | 50 % | 70 % |
| Validation | 5 % | 10 % | 20 % |
| Algorithmique | 35 % | 20 % | 30 % |
| Spécification | 30 % | 20 % | 40 % |
| Conception | 30 % | 20 % | 30 % |
| Idéation | 10 % | 10 % | 30 % |

Le bilan indique **35 % pour Algorithmique** et **30 % pour Conception**. Les taux JaCoCo de couverture Java ne sont pas des parts IA.

Le graphique est généré directement depuis `part-ia.json`. Pour le régénérer depuis la racine du dépôt avec Python et Matplotlib :

```powershell
python doc/membres/D2-yacine-ferdjallah/outils/generer_araignee.py
```

## Contributions et assistance décrites dans le bilan

Les justifications ci-dessous sont reprises du JSON de référence.

### Code

Périmètre et contraintes définis dans les demandes de Yacine. Assistance de Codex pour proposer et générer des sources D2 : moteur, cas d’utilisation, persistance, API et interface. Le code retenu respecte la séparation des couches ; le moteur fonctionne sans appel à une IA.

### Tests

Yacine a transmis les comportements, cas à vérifié et à générer quelques tests. Codex a aidé à automatiser leur exécution et leur restitution. Les résultats sont référencés : 70 tests communs réussis, dont 58 dans les suites D2.

### CI/CD

Préparation du workflow Maven/Node/Java 21 et des rapports avec Codex, selon les exigences demandées. Les exécutions GitHub et les artefacts contrôlés sont conservés comme preuves. Le travail est regroupé sur la branche personnelle, sans fusion vers main.

### Rédaction

Yacine a fourni les attentes et demandé des explications adaptées au projet. Codex a aidé à structurer le dossier, la fiche et les README, avec exemples, résultats et limites.

### Débogage

Assistance de Codex pour rechercher les causes des erreurs.

### Validation

Contrôles organisés autour des critères : tests métier, API, persistance, couverture, qualité et parcours utilisateur. Codex a exécuté les vérifications techniques et comparé les artefacts CI ; les références permettent de retrouver les résultats.

### Algorithmique

Périmètre présence/absence retenu et transmis par Yacine. Yacine a proposé et expliqué la propagation de contraintes unaires, sa représentation indexée et son implémentation. Codex détaille l’exemple, les invariants, la complexité et les limites nécessaires à son explication.

### Spécification

Parcours utilisateur et situations attendues transmis par Yacine. Assistance de Codex pour formaliser les règles, les contrats, les cas limites et les critères d’acceptation.

### Conception

Démarche guidée par les exigences de Yacine : moteur Java pur, responsabilités séparées et préservation des autres modules

### Idéation

Le contexte du projet, la responsabilité D2 et l’objectif de détection sont fournis par Yacine. Les pistes de réalisation ont été approfondies avec Codex.

## Relecture renseignée par l’auteur

- Personnes indiquées : **Yacine, Salah**.
- Déclaration : La relecture a été faite par Yacine et Salah en supplément
- Date, observations détaillées et référence de compte rendu : non renseignées dans le JSON.
- Cette rubrique reprend une déclaration du bilan ; elle n’atteste pas une approbation GitHub.

## Vérifications techniques séparées

- 70 tests communs réussis, dont 58 dans les suites D2, dans les exécutions référencées.
- Couverture Java et Checkstyle : [preuves R2](../../preuves/D2/r2/r2-d2.md).
- CI Java 21 : [preuve détaillée](../../preuves/D2/r2/ci-e9c6bcc.json).

## Ouvrir cette page sans le code

Sur GitHub, ouvrir **part-ia.md** dans **yacine_ferdjallah** et choisir **Preview / Aperçu**. Dans VS Code, ouvrir ce fichier puis utiliser **Ctrl + Maj + V**. Le fichier `part-ia.json` reste la source des données.
