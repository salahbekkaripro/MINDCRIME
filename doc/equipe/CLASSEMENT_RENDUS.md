# Rendus principaux et correctifs

Le [catalogue](../rendus/catalogue.json) associe chaque rendu à son PDF collectif, son commit de référence, sa release principale et ses correctifs. Il alimente la présentation du site et les métadonnées des dossiers générés.

| Rendu | Repère principal | Correctif regroupé |
| --- | --- | --- |
| R1 | v0.0.1, commit 3f51020 | v0.0.1-docs.1, documentation |
| R2 | rendu-r2, commit b4e8a56 | v0.1.1, lanceur et README |

La version pédagogique visée par R2 reste v0.1.0. Le tag de ce nom pointe cependant sur une préparation documentaire sans code Java. Il reste conservé ; le repère supplémentaire `rendu-r2` désigne la livraison intégrée, sans modifier l'historique publié.

Chaque release joint uniquement le PDF de son rendu. Les sources, le JAR et les empreintes peuvent également être distribués. Les archives de sources contiennent les documents historiques du dépôt ; ce sont des sources, pas des PDF supplémentaires à remettre. Les fiches individuelles et les preuves restent des annexes.

Le PDF R1 courant reste la référence documentaire corrigée conservée par l'équipe. Les états des tags d'origine et du correctif restent accessibles dans Git. Ils ne sont pas déclarés identiques au PDF corrigé joint à la release.

Une modification de classement ne réécrit pas les rapports : le générateur conserve les octets du PDF R2 et de son araignée lorsque le texte, les bilans et les outils de rendu restent inchangés. Si ces entrées changent, il régénère le document avec son contrôle de pagination. R1 est copié depuis son original historique.

## Sauvegarde avant intervention

Le commit précédant ce classement est `ac9eefee40e0023ac91e82a458a282c41bd4317c`, conservé dans la branche `backup/avant-classement-rendus-20261201-091351`. Une sauvegarde hors du dépôt contient un bundle Git vérifié, les sources, les métadonnées GitHub, les pièces jointes originales et l'artefact du site publié. Le dossier local est indiqué dans `.tools/classement-rendus-sauvegarde.txt`, ignoré par Git.

Un retour au code précédent passe par une PR de revert, sans réécriture de main. Les notes et pièces jointes de v0.1.1 sont restaurables depuis cette sauvegarde ; un identifiant GitHub de pièce jointe recréée peut différer. Les anciens tags ne sont ni déplacés ni supprimés.

Ce classement, les sauvegardes, les adaptations du générateur et du site sont préparés avec Codex à la demande de l'utilisateur. Ils ne constituent pas une nouvelle feature algorithmique ni une revue humaine. Les vérifications portent sur les documents, les liens, l'affichage et les pièces de release, sans relancer les tests d'intégration ou les contrôles qualité applicatifs locaux.
