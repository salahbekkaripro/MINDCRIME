# Rendus MINDCRIME

| Rendu principal | Rapport collectif unique | Correctif rattaché |
| --- | --- | --- |
| [R1 — v0.0.1](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.0.1) | [PDF R1, quatre pages](R1-lancement/rapport.pdf) · [Annexes](R1-lancement/README.md) | [v0.0.2 — documentation](https://github.com/salahbekkaripro/MINDCRIME/tree/v0.0.2) |
| [R2 — premières fonctionnalités](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.1.3) | [PDF R2, 29 pages](R2-premieres-fonctionnalites/rapport.pdf) · [Annexes](R2-premieres-fonctionnalites/README.md) | [v0.1.4 — lisibilité et diagrammes](https://github.com/salahbekkaripro/MINDCRIME/tree/v0.1.4) |
| [R3 — Enquêtes et alibis](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.2.0) | [PDF R3, 32 pages](../equipe/rapport-collectif-r3.pdf) | |

Le [catalogue](catalogue.json) associe chaque rendu à son commit, sa release et ses correctifs. Les trois rendus principaux sont R1, R2 et R3. Les correctifs restent rattachés à leur rendu. v0.1.4 est le correctif documentaire courant de R2. Le repère v0.1.0 désigne désormais le commit intégré b4e8a56, après correction explicitement autorisée et sauvegarde de son ancienne valeur.

Un correctif ne crée pas un nouveau rendu universitaire. Ses notes et ses fichiers utiles sont regroupés dans la release principale, qui garde un seul PDF collectif. Les ZIP de sources conservent les archives documentaires du dépôt ; ce ne sont pas des rapports supplémentaires à remettre.

R3, R4 et R5 seront ajoutés lorsqu'ils auront du contenu. Aucun dossier vide ni publication de release n'est créé par anticipation.

Chaque rendu contient un rapport, son bilan IA et les annexes disponibles. R2 regroupe également les cinq contributions individuelles, les pièces de vérification présentes dans le dépôt et les références communes. Son araignée collective représente une moyenne par compétence des estimations renseignées, avec ses effectifs et ses limites.

## Sources et génération

Les sources évolutives restent dans [equipe/](../equipe/) et [membres/](../membres/). Les dossiers R1 et R2 sont générés : ne pas corriger leurs copies à la main.

```bash
make -C doc rendus
make -C doc rendu-r2
```

La commande d'actualisation refuse de remplacer une copie générée modifiée manuellement ou contenant des fichiers ajoutés. Les manifestes conservent le commit de base, l'existence de modifications locales et les empreintes des sources et fichiers produits. Générer un dossier ne crée ni tag ni release GitHub et ne dépose pas un devoir.

Les originaux R1 restent inchangés dans `doc/equipe/`. L'ancien chemin `doc/releases/` sert uniquement de renvoi vers cette organisation.
