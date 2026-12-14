# Livraisons et responsabilités

MINDCRIME — planning prévisionnel établi au rendu R1, le 20 octobre 2026. La version initiale est **0.0.1**. Le calendrier ci-dessous conserve les objectifs initiaux. La correspondance des rendus publiés avec les tags figure dans le catalogue et en fin de page. Le premier état documentaire R1 est publié au [commit `3f51020`](https://github.com/salahbekkaripro/MINDCRIME/commit/3f510204be40aec7ed44b90e1880e4603c6a38c2), tagué `v0.0.1`. Les corrections documentaires ultérieures ont leurs propres commits ; le tag initial est conservé.

Source des échéances : texte de CoursEnLigne transmis par l’équipe. Le [guide du professeur](https://github.com/pascalpoizat/template-projet-m1-miage/blob/main/documentation.md) complète les règles de travail. La lecture de `documentation.pdf` à la racine du template est demandée par le cours ; l’équipe doit s’appuyer sur ce guide pour ses livraisons.

## Calendrier des rendus

| Jalon | Échéance indiquée | Résultat attendu |
| --- | --- | --- |
| R1 · lancement | 20 octobre 2026, 23 h 59 | Dossier de quatre pages PDF et Markdown dans `/doc`, URL du commit de rendu ; dépôt individuel par chacun |
| Identifiants développeurs | 20 octobre 2026, 23 h 59 | Chaque étudiant dépose l’URL du compte avec lequel il fera ses commits |
| R2 · v0.1.0 | 24 novembre 2026, 12 h 50 dans le devoir | Une feature majeure par étudiant, deux modes fonctionnels visés, CI, README/badges et dossier actualisé |
| Étape intermédiaire | 1er décembre 2026, en séance | Point sur l’intégration, les difficultés et les fonctionnalités de v0.2.0 |
| R3 · v0.2.0 | 8 décembre 2026, 12 h 50 dans le devoir | Une nouvelle feature majeure par étudiant, conteneurisation et dossier actualisé |
| R4 · v1.0.0 | 19 janvier 2027, 12 h 50 dans le devoir | Proof-of-concept final, fonctionnalités prévues, stabilisation et livraison |
| R5 · transparents | 18 janvier 2027, 23 h 59 | Support de soutenance déposé la veille ; soutenance en séance le 19 janvier |

**Écart à prendre en compte :** le planning général annonce 23 h 59 pour les rendus, tandis que les devoirs R2, R3 et R4 affichent 12 h 50. Pour organiser le travail, l’équipe retiendra **12 h 50, l’heure la plus tôt**, et vérifiera les échéances affichées dans les devoirs avant chaque dépôt. L’horaire général n’est pas présenté comme une prolongation de celui du devoir. Le dossier pourra dépasser quatre pages après R1 : le contrôle de quatre pages reste propre au PDF historique R1, tandis que les dossiers de release ont une longueur libre.

Coefficients : R1 **10 %**, R2 **20 %**, R3 **20 %**, R4 **25 %**, R5 **25 %**. Le travail est collectif mais l’évaluation est individualisée ; chaque membre dépose chaque rendu dans son propre espace devoir.

## Fonctionnalités par release et par personne

Les identifiants A, B et C désignent respectivement les trois itérations. Chaque feature doit avoir un effet sur BD, backend Java, API REST et frontend. Les algorithmes et impacts sont détaillés dans [PLAN_FEATURES.md](PLAN_FEATURES.md).

| Responsable | v0.1.0 — A | v0.2.0 — B | v1.0.0 — C |
| --- | --- | --- | --- |
| D1 · Mohamed BOUGHMADI | Enquête à solution unique | Difficulté choisie avec budget d’indices | Carte de lieux jouable sous contraintes |
| D2 · Yacine FERDJALLAH | Contradictions de témoignages | Groupe minimal de déclarations incompatibles | Correction minimale d’un témoignage |
| D3 · Melissa BENZIDANE | Un déplacement déclaré | Suite de déplacements avec fenêtres horaires | Chronologie compatible ou conflit temporel |
| D4 · Mohamet THIAM | Interrogatoire cohérent des suspects | Stratégie d'interrogatoire du détective | Attribution équilibrée des rôles |
| D5 · Salah-Eddine BEKKARI | Hypothèses et explications | Choix du prochain indice | Indices suffisants pour une accusation |

Chaque porteur préparera la fiche de sa feature, son algorithme et ses tests en priorité, puis ses migrations, son cas d’utilisation, son API et son écran. Une revue par un autre membre et une démonstration du scénario seront prévues avant intégration. Les nouvelles fonctionnalités ne seront pas remplacées par une simple optimisation ou une stabilisation.

## Organisation du travail collectif

Chaque étudiant développe les fonctionnalités de son domaine, selon le tableau des releases. Les cinq membres participent collectivement aux tests, aux revues de code, à la documentation, à la CI/CD et aux livraisons. Aucune de ces activités communes n’est attribuée exclusivement à un étudiant.

Le backend et ses tests sont développés en priorité, puis chaque fonctionnalité est reliée à la base de données, à l’API REST et à l’interface. Les tâches partagées sont réparties au fil du travail ; elles ne remplacent pas les fonctionnalités majeures individuelles attendues à chaque itération.

## Préparation des versions

**v0.1.0.** Construire le backend et les tests en priorité, intégrer les cinq features A sur les quatre couches et démontrer les deux modes. Prévoir CI, mesures de couverture et qualité, README et badges fondés sur des résultats réels, dossier actualisé et déclaration de l’usage réel de l’IA. Publier la page de projet ; faire construire la documentation par la CI et la joindre à la release. Les objectifs et le bilan documentaire de R1 ne remplacent pas le bilan réel du développement livré.

**v0.2.0.** Ajouter les cinq features B, réaliser la conteneurisation, vérifier l’ensemble en environnement reproductible, actualiser le dossier, la page et le bilan IA. Le point du 1er décembre prépare cette intégration.

**v1.0.0.** Ajouter les capacités C prévues, stabiliser le proof-of-concept et préparer une démonstration. Chaque étudiant prépare l’explication de son code et de ses algorithmes. Déposer les transparents le 18 janvier et présenter le produit le 19 janvier.

## Figer et déposer un rendu

À la fin de chaque séance, un commit et un tag de pré-livraison sont demandés, par exemple `v0.1.0-SNAPSHOT`. Lors d’une livraison, le commit retenu doit être identifié par le tag final correspondant : `v0.1.0`, `v0.2.0` ou `v1.0.0`. Les tags d’une release finale figent le rendu ; les règles d’évolution des tags SNAPSHOT seront convenues sans réécrire silencieusement les références déjà publiées.

Avant le dépôt : vérifier les identités Git, les résultats applicatifs réellement disponibles, le dossier et son PDF, les badges, la déclaration IA, la page et les pièces de release. Puis consigner le SHA exact et fournir son URL dans le devoir. Chaque membre effectue son dépôt individuel. Le rendu des identifiants utilise, lui, l’URL du profil développeur, pas celle d’un commit.

Au lancement R1, le 20 octobre 2026, l'application, les CI et la page n'étaient pas encore opérationnelles. Cet état est historique : le socle D1–D5, les workflows et le site existent désormais. La publication des pièces de release reste manuelle. Voir [l'historique](HISTORIQUE_SOCLE.md) pour les étapes et les preuves ; le calendrier ne prouve pas un dépôt aux échéances d'origine.


## Organisation documentaire par rendu

Les dossiers préparés se trouvent désormais dans [doc/rendus/](../rendus/README.md) :
R1-lancement et R2-premieres-fonctionnalites. Les sources communes et individuelles
restent respectivement dans `doc/equipe/` et `doc/membres/`.
`make -C doc rendus` prépare les deux dossiers ; `make -C doc rendu-r2` actualise
R2 uniquement si sa copie générée est intacte. Les originaux R1 restent inchangés.
Le manifeste consigne les sources, le commit de base et les modifications locales ;
il ne prouve pas une publication, un dépôt à l'échéance ou une revue humaine.
Le [rapport collectif R3](rapport-collectif-r3.pdf) est distribué depuis sa source dans `doc/equipe/` et repris sur GitHub Pages. L’ancien répertoire `doc/releases/` conserve un renvoi.

## Correspondance des releases et correctifs

Le [catalogue](../rendus/catalogue.json) distingue trois releases principales, R1/v0.0.1, R2/v0.1.0 et R3/v0.2.0. Chaque release possède un seul PDF collectif. Les correctifs v0.0.2 (documentation R1) et v0.1.1 (lancement R2) sont uniquement des tags ; leurs notes et fichiers sont regroupés dans la release du rendu.

La normalisation du 1er décembre 2026 a été explicitement autorisée après sauvegarde. v0.0.2 reprend le commit de l'ancien nom v0.0.1-docs.1 ; v0.1.0 reprend le commit intégré b4e8a56, auparavant nommé rendu-r2. L'ancienne valeur documentaire a1b28ad du tag v0.1.0 reste restaurable depuis le bundle et les métadonnées sauvegardés. Aucun commit n'est supprimé et les URL de commit restent valides.

La [fiche de classement](CLASSEMENT_RENDUS.md) détaille les repères, la sauvegarde et les possibilités de restauration. Le planning R1 plus haut reste un état historique ; cette normalisation ne prétend pas avoir été publiée aux échéances d'origine.
