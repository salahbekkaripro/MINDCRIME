# Rendus MINDCRIME

| Rendu | Documents à consulter |
| --- | --- |
| R1 — lancement | [Dossier](R1-lancement/README.md) · [PDF historique, quatre pages](R1-lancement/rapport.pdf) |
| R2 — premières fonctionnalités | [Dossier](R2-premieres-fonctionnalites/README.md) · [Rapport collectif, onze pages](R2-premieres-fonctionnalites/rapport.pdf) |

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
