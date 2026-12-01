# Rendus principaux et correctifs

Le [catalogue](../rendus/catalogue.json) associe chaque rendu à son PDF collectif, son commit de référence, sa release principale et ses correctifs. Il alimente la présentation du site et les métadonnées des dossiers générés.

| Rendu | Repère principal | Correctif regroupé |
| --- | --- | --- |
| R1 | v0.0.1, commit 3f51020 | v0.0.2, documentation |
| R2 | v0.1.0, commit b4e8a56 | v0.1.1, lanceur et README |

Il existe seulement deux pages Releases, R1 et R2. Les correctifs sont uniquement des tags, sans page Release séparée. Leurs notes et fichiers utiles sont regroupés dans la release principale. La version pédagogique visée par R2 et son tag sont alignés sur v0.1.0.

## Normalisation autorisée des références

Le 1er décembre 2026, l'utilisateur a explicitement validé la correction de la numérotation après présentation du déplacement d'un tag publié : v0.0.2 reprend le commit 833d60e de l'ancien nom v0.0.1-docs.1 ; v0.1.0 reprend le commit b4e8a56 auparavant nommé rendu-r2. La précédente valeur a1b28ad de v0.1.0 était une préparation documentaire sans code Java et reste conservée dans la sauvegarde.

Les anciens noms v0.0.1-docs.1 et rendu-r2 sont retirés après vérification des nouveaux repères. La page Release de v0.1.1 est retirée après conservation de ses fichiers utiles dans R2 ; son tag et son commit ac9eefe sont préservés. v0.0.1 et son commit 3f51020 ne changent pas. Aucun commit n'est supprimé et les URL de commit données pour le rendu restent valides. Ce changement de référence est une exception autorisée, pas une permission générale de déplacer des tags publiés.

Chaque release joint uniquement le PDF de son rendu. Les sources, le JAR et les empreintes peuvent également être distribués. Les archives de sources contiennent les documents historiques du dépôt ; ce sont des sources, pas des PDF supplémentaires à remettre. Les fiches individuelles et les preuves restent des annexes.

Le PDF R1 courant reste la référence documentaire corrigée conservée par l'équipe. Les états des tags d'origine et du correctif restent accessibles dans Git. Ils ne sont pas déclarés identiques au PDF corrigé joint à la release.

Une modification de classement ne réécrit pas les rapports : le générateur conserve les octets du PDF R2 et de son araignée lorsque le texte, les bilans et les outils de rendu restent inchangés. Si ces entrées changent, il régénère le document avec son contrôle de pagination. R1 est copié depuis son original historique.

## Sauvegarde avant intervention

La sauvegarde immédiate avant cette normalisation correspond au commit `56d0a5aa7459e2c8e06c315f29fd51ee13c14fe3`, conservé dans `backup/avant-normalisation-20261201-095018`. Elle contient un bundle Git vérifié avec les anciens objets de tags, les sources, les trois releases et toutes leurs pièces jointes, les références brutes et l'artefact du site publié. Son chemin est indiqué dans `.tools/normalisation-tags-sauvegarde.txt`, ignoré par Git.

La sauvegarde du classement précédent, au commit ac9eefee40e0023ac91e82a458a282c41bd4317c, reste également conservée dans `backup/avant-classement-rendus-20261201-091351` et hors du dépôt.

Un retour au code précédent passe par une PR de revert, sans réécriture de main. Les anciennes références de tags et les trois releases sont restaurables depuis le bundle, les métadonnées et les fichiers sauvegardés ; des identifiants de pièces jointes recréées peuvent différer. La restauration des références doit être explicitement délimitée, sans toucher aux commits.

Ce classement, les sauvegardes, les adaptations du générateur et du site sont préparés avec Codex à la demande de l'utilisateur. Ils ne constituent pas une nouvelle feature algorithmique ni une revue humaine. Les vérifications portent sur les documents, les liens, l'affichage et les pièces de release, sans relancer les tests d'intégration ou les contrôles qualité applicatifs locaux.

## Actualisation collective du 1er décembre — v0.1.3

Les PR 26, 28, 29 et 27 actualisent respectivement D1, D2, D4 et D3. Le dossier
D5 et le commit f0eec35 de v0.1.2 sont conservés. Le rapport R2 reprend deux pages
par membre, les variables, l'autonomie et les retours personnels ; les tableaux
et l'araignée collective utilisent les cinq bilans sources sans modifier leurs taux.

La page de release R2 existante suit v0.1.3. Son repère applicatif initial reste
v0.1.0 / b4e8a56 ; les anciens tags ne sont pas déplacés. Un seul PDF collectif
actualisé et une archive de sources courantes sont proposés, avec le JAR dont
les sources applicatives restent identiques. Les pièces remplacées sont conservées
localement avant publication. Aucun nouveau rendu universitaire ni nouvelle page
Release n'est créé pour ce correctif. Le site Pages sera actualisé lors d'une
publication de main ; cette intégration concerne develop.
