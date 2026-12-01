# Historique du socle et repères de lecture

Cette chronologie distingue les étapes passées de
[l'architecture actuelle](ARCHITECTURE.md). Elle rassemble les informations que
les anciennes introductions de `CONTEXTE.md` et `CONTRIBUTING.md` présentaient
encore comme des travaux futurs.

| Étape | Ce qui était vrai à ce moment | Où retrouver les détails |
| --- | --- | --- |
| Lancement R1, 20 octobre 2026 | Concept, répartition D1–D5, architecture cible, protocole IA ; application et CI encore à construire. | [Dossier R1 historique](dossier.md), [planning initial](RELEASES.md). |
| Premier socle D5 | L'ancien contexte décrivait Java 21 / Boot 4.0.8, un JAR non web et aucun serveur REST. Cet état ne décrit plus le backend actuel. | [Ancien contexte au commit f95b051](https://github.com/salahbekkaripro/MINDCRIME/blob/f95b051b556c4fb0caa7c2e8e44d1dc8b0b4fd15/CONTEXTE.md). |
| Contribution D2 | Moteur Java pur, JDBC, Flyway, API, écran et référentiels locaux ; métriques propres à D2. | [Bilan D2](../membres/D2-yacine-ferdjallah/R2.md). |
| Cohabitation D1/D2, 29 novembre | Boot 3.5 et React 19 communs ; JPA et JDBC dans le même serveur, 70 tests ; pas encore de passerelle entre les deux parcours. | [Fiche de cohabitation](INTEGRATION_D1_D2.md). |
| Intégrations D3 puis D4 | Les suites successives comptent 99 puis 118 tests. Ce sont des comptes cumulatifs, pas des groupes à additionner. | [Bilan d'intégration](INTEGRATION_PR_2026-11-30.md), [rapport R2](rapport-collectif-r2.md). |
| Reprise D5, 30 novembre | Moteur et 19 tests repris du prototype assisté, adaptation Boot/Jackson, source autonome, stockage et écran ; suite commune à 146 tests. | [Journal D5 conservé](../membres/D5-salah-eddine-bekkari/annexes/dossier-r2-avant-relecture.md). |
| Raccordement collectif | Partie partagée, réponses D4 vers D2, réseau D1 vers D3, évaluateurs réels pour D5 ; build local sans tests. Le parcours commun complet reste à vérifier. | [Contrat d'intégration](INTEGRATION_PARCOURS.md). |
| Publications et classement | Site Pages et releases R1/R2 publiés ; correctifs rattachés, normalisation des noms de tags explicitement autorisée après sauvegarde. | [Classement des rendus](CLASSEMENT_RENDUS.md), [catalogue](../rendus/catalogue.json). |
| Préparation Docker, 1er décembre | Image et Compose décrits pour la démonstration H2 ; configuration validée, build/démarrage non exécutés faute d'accès au socket. | [Instructions Docker](DOCKER.md). |

Les notes originales conservent leurs dates, environnements et limites. En
particulier, les 70 tests de cohabitation, les 146 tests communs et les essais
PostgreSQL 14 consignés dans R2 ne prouvent pas le parcours final complet ni la
compatibilité avec toutes les cibles PostgreSQL. Aucun de ces essais n'a été
relancé pour la présente harmonisation.

## Sources initiales et états publiés

L'[architecture initiale conservée dans Git](https://github.com/salahbekkaripro/MINDCRIME/blob/f95b051b556c4fb0caa7c2e8e44d1dc8b0b4fd15/doc/equipe/ARCHITECTURE.md)
présentait notamment Boot 4, OpenAPI, WebSocket et des packages `parties`/`agents`
comme cibles. Le code courant utilise Boot 3.5 et `moteur/interrogatoire` pour D4.
Une cible n'est pas une fonctionnalité livrée.

Le [guide du cours](https://github.com/pascalpoizat/template-projet-m1-miage/blob/main/documentation.md)
et les consignes transmises à l'équipe ont servi au cadrage pédagogique ; le
modèle technique du professeur était facultatif. Leur référence est conservée
sans reprendre sa structure comme description du code MINDCRIME.

Au 1er décembre 2026, la [CI applicative](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46622246323)
et le [déploiement documentaire](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46622246033)
ont réussi pour `f95b051`. Le site public affiche cette source. Les modifications
locales suivantes, notamment Docker et la fiche D5 révisée, ne sont pas couvertes
par ces exécutions et ne sont pas déclarées publiées.

R1 et les PDF joints aux releases gardent leurs états historiques. Les anciens
dossiers individuels ne sont pas réécrits pour y inventer des validations faites
plus tard. Cette chronologie a été rédigée avec Codex à partir des sources du dépôt.
