# Contexte partagé — MINDCRIME

Repères communs aux **cinq membres D1 à D5**, actualisés le 1er décembre 2026.
Ce fichier ne fixe ni l'identité de l'utilisateur ni la branche de sa prochaine
session. Lire [AGENTS.md](AGENTS.md), puis vérifier le code et l'état Git local.

## Le projet aujourd'hui

MINDCRIME est un jeu d'enquête universitaire de M1 MIAGE Apprentissage à
l'Université Paris Nanterre, année 2026–2027.
Dépôt : https://github.com/salahbekkaripro/MINDCRIME.

Le parcours commun permet de générer une enquête, interroger les suspects,
confronter leurs témoignages, vérifier les déplacements et analyser les
hypothèses. Les cinq domaines sont raccordés dans le code ; les anciens écrans
autonomes restent disponibles. La démonstration utilise un compte local unique.
Le mode Alibi multijoueur reste un objectif, avec des règles de droits à compléter.
Les moteurs raisonnent en Java, sans appel à une API d'IA.

| Domaine | Référent | Contribution R2 |
| --- | --- | --- |
| D1 · Génération | Mohamed BOUGHMADI · [MohamedBoughmadi](https://github.com/MohamedBoughmadi) | Enquête à solution unique, génération et backtracking. |
| D2 · Contraintes | Yacine FERDJALLAH · [yaciiine78](https://github.com/yaciiine78) | Contradictions de témoignages et provenance des faits. |
| D3 · Chronologies | Melissa BENZIDANE · [mbenzidane17](https://github.com/mbenzidane17) | Faisabilité des déplacements, graphes et Dijkstra. |
| D4 · Interrogatoires | Mohamet THIAM · [mhtthiam11](https://github.com/mhtthiam11) | Réponses cohérentes des suspects. |
| D5 · Déduction | Salah-Eddine BEKKARI · [salahbekkaripro](https://github.com/salahbekkaripro) | Hypothèses possibles, éliminations et explications. |

Chaque membre porte ses features sur BD, backend, API et frontend. Les tests,
revues, intégrations, documents et livraisons sont des activités collectives.
Une branche ou un nom de dossier ne prouve pas l'identité de la personne présente.

## Socle effectif et organisation

- Java 21, Spring Boot **3.5.0**, Maven Wrapper 3.3.4 / Maven 3.9.11.
- React 19, TypeScript et Vite ; cinq points d'entrée HTML. Le build frontend
  est copié dans le JAR, qui sert aussi l'API sous `/api/v1`.
- Profil `demo` : H2 sur disque et compte `demo / mindcrime-demo`. Flyway gère
  les migrations ; JDBC et JPA partagent le même DataSource.
- Profil PostgreSQL : variables d'environnement décrites dans
  [backend/README.md](backend/README.md). Le rapport R2 consigne des essais sur
  PostgreSQL 14 antérieurs au raccordement final ; ils ne valident ni PostgreSQL
  17 ni le parcours commun complet sur cette cible.

```text
backend/src/main/java/fr/miage/mindcrime/
├── api/              contrôleurs REST et DTO
├── application/      cas d'utilisation, ports et coordination enquetecommune
├── moteur/           modele, generation, contraintes, chronologies,
│                     interrogatoire et deduction : Java sans Spring/JPA
└── infrastructure/   adaptateurs de persistance et configuration
frontend/             accueil commun et parcours autonomes
```

[ARCHITECTURE.md](doc/equipe/ARCHITECTURE.md) explique les dépendances actuelles.
OpenAPI/Swagger, WebSocket, Codecov et SonarCloud restent des évolutions ; leur
présence dans la conception initiale ne signifie pas qu'ils sont installés.

## Raccordement D1–D5 et garanties

`ServicePartieLiee` coordonne les moteurs autour d'une partie persistée :
D1 fournit enquête et réseau ; D4 produit les réponses, enregistrées en faits D2 ;
D3 vérifie les trajets ; D5 reçoit les indices accessibles et les évaluateurs
logiques/temporels préparés par `EvaluationsPartieLiee`.

Les identifiants texte/UUID et les créneaux/instants sont adaptés explicitement.
Les positions privées restent côté serveur. Les réponses et leurs déclarations
sont enregistrées dans la même transaction. Une analyse D5 dépend du contenu
visible et n'est plus actuelle après une nouvelle déclaration.

D5 accepte plusieurs variables, mais le parcours commun ne fait varier que le
suspect, avec lieu et heure du crime fixés. Une information manquante ou une
recherche interrompue interdit de conclure artificiellement à l'unicité.
Son parcours autonome conserve une source fictive, distincte du raccordement réel.
Voir [INTEGRATION_PARCOURS.md](doc/equipe/INTEGRATION_PARCOURS.md).

**Raccordement R3 — 10 décembre 2026 :** les contributions D2-B, D1-B, D4-B et
D5-B sont assemblées dans develop pour former un parcours commun Enquête/Alibi.
Le nouveau point d’entrée API est `/api/v1/enquetes-jeu-r3`. Les examens D5 et les
réponses D4 alimentent D2-B ; les présences multi-lieux et les trajets D3 sont
pris en compte dans les hypothèses. Le calcul du prochain examen utilise les
réponses possibles sur les trajectoires publiques, pas la vérité cachée D1.
Les écrans autonomes R2/R3 sont conservés. Le [contrat R3](doc/equipe/INTEGRATION_R3.md)
décrit les modes, la progression, les migrations et les vérifications réelles.
La nouvelle migration collective est 2026121001 ; le SQL D1 non intégré reçoit
2026120902 pour préserver le numéro D5 2026120901 déjà utilisé. Un outil de reprise
D1 travaille sur une copie de base et conserve l’original. Les rapports R2 restent historiques.

**Limites à conserver dans les rapports :** la suite existante et le build ne
prouvent pas le parcours commun complet de bout en bout ; les droits multijoueurs
restent à compléter. Aucune revue humaine ne se déduit d'un succès automatisé.

## Lancer et vérifier

Depuis la racine, avec un JDK 21+ et Node.js/npm :

```bash
./lancer.sh
```

Le script construit sans tests et lance http://127.0.0.1:8080/. Les données sont
conservées dans `.data/lancement-main`, séparément de la base du lancement manuel.
Les chemins de JDK présents dans `.tools/` sont locaux et ne sont pas garantis
sur les autres postes. Les commandes manuelles sont dans le README backend.

`Dockerfile` et `compose.yaml` préparent aussi un conteneur frontend/backend avec
H2 dans un volume persistant. Compose est validé pour 8080 et 8081 ; la construction
et le démarrage restent non vérifiés, l'accès au socket Docker étant refusé sur
le poste de préparation. Voir [DOCKER.md](doc/equipe/DOCKER.md).

Lorsque les vérifications applicatives sont demandées, la commande commune est
`sh backend/mvnw -B -ntp -f backend/pom.xml clean verify`, après construction du
frontend. Elle exécute les tests et la qualité ; ne pas la lancer si la session
exclut ces contrôles. Distinguer compilation, démarrage et essai fonctionnel.

La CI applicative et le déploiement Pages ont réussi sur `f95b051` :
[CI](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46622246323),
[documentation](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46622246033).
Ces résultats ne couvrent pas les modifications locales ultérieures.

## Documentation, versions et histoire

- Sources courantes : `doc/equipe/` et `doc/membres/`. Les fiches portent les
  décisions, contrats, limites, usages IA et prochaines étapes de chaque feature.
- Le rapport R2 préparé comporte 22 pages principales et sept diagrammes en annexe
  A1 à A7. Les pages D1/D2/D4 sont reprises de leurs PDF transmis ; les autres parties
  ont été simplifiées. Le nettoyage ultérieur autorisé retire deux commentaires
  de brouillon page 6 D2, dans une copie éditée conservant l'original. Les taux IA
  D5 restent identiques ; leur ajustement manuel et la prudence nécessaire sont
  explicités sur déclaration de D5. Voir [la révision](doc/equipe/REVISION_R2.md) et
  [l'assemblage](doc/equipe/ASSEMBLAGE_R2.md). Une préparation locale ne remplace pas
  le PDF de release. Les sept sources PlantUML apportées dans la PR 30 sont retirées
  de la préparation locale, selon la consigne de l'équipe ; le PDF et les images
  restent conservés. Leur retrait distant attend la publication des changements.
- Dossiers générés : `doc/rendus/`, à actualiser par les outils, jamais à la main.
  Les pièces déjà publiées sur GitHub restent des références historiques.
- Releases : R1 / `v0.0.1` et R2 (référence initiale `v0.1.0`, page actualisée sous
  `v0.1.3`), un PDF collectif chacune. Les tags de correctifs restent rattachés
  à ces deux rendus, sans nouvelle release par patch. Le
  [catalogue](doc/rendus/catalogue.json) et la [fiche de classement](doc/equipe/CLASSEMENT_RENDUS.md)
  expliquent la normalisation autorisée et sa sauvegarde.
- Le PDF R1 original reste à quatre pages ; une correction du code ne demande pas
  de le réécrire. `make -C doc equipe` le régénère uniquement si sa source change.
- Site publié : https://salahbekkaripro.github.io/MINDCRIME/. Les nouvelles sources
  locales ne sont visibles qu'après un déploiement réussi.
- [Historique du socle](doc/equipe/HISTORIQUE_SOCLE.md) : ancien socle non web,
  cohabitation D1/D2, intégrations et preuves successives. Ces états ne décrivent
  plus le fonctionnement courant.

Les échéances R1–R5 et les fonctionnalités futures restent dans
[RELEASES.md](doc/equipe/RELEASES.md) et [PLAN_FEATURES.md](doc/equipe/PLAN_FEATURES.md).
Chaque membre dépose l'URL du commit exact de son rendu ; vérifier les consignes
et horaires du devoir, sans déduire une remise de la seule présence d'une release.

## Règles pour poursuivre

Suivre [CONTRIBUTING.md](CONTRIBUTING.md), préserver les changements locaux et
travailler sur la branche appropriée. Les agents ne committent ni ne publient sans
instruction couvrant l'action ; ne pas modifier les protections ou réécrire une
migration publiée. Les permissions GitHub doivent être relues si la tâche les concerne.

Les usages significatifs de l'IA sont tracés selon
[AI_USAGE.md](doc/equipe/AI_USAGE.md). Conserver les dix axes individuels, distinguer
objectifs, plafonds et estimations ; `null` ne signifie jamais 0 %. Respecter les
consignes pédagogiques, notamment l'interdiction lors des évaluations où elle
s'applique. Les étudiants doivent pouvoir expliquer leurs choix sans assistance.

Actualiser ce contexte après une évolution réelle, sans figer un utilisateur,
une branche de session, une revue ou un test non effectué.
