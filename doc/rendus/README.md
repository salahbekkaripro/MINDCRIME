# Rendus MINDCRIME

| Rendu principal | Rapport collectif unique | Correctif rattaché |
| --- | --- | --- |
| [R1 — v0.0.1](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.0.1) | [PDF R1, quatre pages](R1-lancement/rapport.pdf) · [Annexes](R1-lancement/README.md) | [v0.0.1-docs.1 — documentation](https://github.com/salahbekkaripro/MINDCRIME/tree/v0.0.1-docs.1) |
| [R2 — rendu-r2](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/rendu-r2) | [PDF R2, onze pages](R2-premieres-fonctionnalites/rapport.pdf) · [Annexes](R2-premieres-fonctionnalites/README.md) | [v0.1.1 — lancement simplifié](https://github.com/salahbekkaripro/MINDCRIME/releases/tag/v0.1.1) |

Le [catalogue](catalogue.json) est la correspondance de référence entre rendus, commits, releases et correctifs. La version pédagogique visée par R2 est v0.1.0 ; son tag historique ne contient que des documents et n'est pas déplacé. Le nouveau repère `rendu-r2` désigne le commit applicatif intégré `b4e8a56`.

Un patch logiciel ne crée pas un nouveau rendu universitaire. Sa release, lorsqu'elle existe, reprend uniquement le PDF de son rendu : aucun PDF R1 dans un patch R2. Les ZIP des sources conservent les archives documentaires du dépôt ; ils ne constituent pas des rapports supplémentaires à remettre.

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
