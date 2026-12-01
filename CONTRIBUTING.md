# Contribuer à MINDCRIME

L'application assemble déjà les cinq domaines D1–D5. Les nouvelles contributions
font évoluer ce socle Java 21 / Spring Boot 3.5 et React/TypeScript.
Lire le [contexte commun](CONTEXTE.md), les [consignes aux agents](AGENTS.md)
et la fiche du domaine concerné avant de modifier le code.

## Préparer une contribution

1. Vérifier la branche et les changements locaux ; préserver le travail en cours.
2. Pour une nouvelle feature, créer une fiche depuis le
   [modèle](doc/modeles/feature.md) : besoin, exemple, algorithme, complexité,
   alternatives, invariants, contrats et critères d'acceptation. Prévoir une
   relecture de conception par un autre membre, sans l'annoncer accomplie sans preuve.
3. Développer le backend et les tests pertinents, puis l'API et le frontend.
   Chaque feature majeure doit avoir un effet sur les quatre couches : BD,
   backend, API et interface. Le [plan des features](doc/equipe/PLAN_FEATURES.md)
   distingue les objectifs des fonctionnalités réellement livrées.
4. Documenter les résultats, limites et usages de l'IA dans la fiche et la PR.

Une correction documentaire ou de configuration garde un périmètre adapté :
elle ne justifie pas une nouvelle feature métier ni une refonte générale.

## Branches et pull requests

- Créer une branche de travail explicite, par exemple `feature/<issue>-<nom>`
  ou `docs/<sujet>`, depuis la base appropriée.
- Proposer les contributions communes vers **`develop`**, branche d'intégration.
  La publication de `develop` vers **`main`** passe par une PR dédiée.
- Avant un commit, vérifier `git config user.name` et `git config user.email` ;
  ne pas changer l'identité pour faire correspondre artificiellement un étudiant.
- Préserver les commits des contributeurs et les tags publiés. Pas de force push,
  de réécriture silencieuse d'historique ou de migration publiée.
- Les agents ne committent, ne taguent, ne poussent ni ne fusionnent sans une
  demande explicite ou une autorisation couvrant cette action.

Une PR décrit le problème, le comportement obtenu, les vérifications réellement
exécutées et les limites restantes. Les contributions de domaines différents
peuvent nécessiter des contrats d'identifiants, de temps et de visibilité :
les rendre explicites plutôt que coupler directement leurs tables.

## Code, migrations et contrats

Garder les moteurs en Java pur, sans Spring, JPA ni calcul métier dans React.
Les cas d'utilisation appellent les moteurs et les ports ; l'infrastructure
fournit les adaptateurs. Voir [l'architecture actuelle](doc/equipe/ARCHITECTURE.md).

Coordonner les versions Flyway et ajouter de nouvelles migrations pour les
évolutions. Ne pas modifier le SQL déjà publié. Le mode `out-of-order` existant
sert à reprendre d'anciennes bases D1/D2, pas à réécrire leur historique.

Les API doivent valider les entrées, documenter leurs échanges et ne retourner
que les données autorisées. Une information inconnue ne suffit pas à éliminer
une hypothèse ; une recherche interrompue ne prouve pas l'unicité.

## Vérifications disponibles

Avec les outils requis, les commandes communes sont :

```bash
npm ci --prefix frontend
npm run build --prefix frontend
sh backend/mvnw -B -ntp -f backend/pom.xml clean verify
```

`verify` exécute les tests backend, JaCoCo et Checkstyle ciblé D2. Le script
`scripts/qualite/rapport_r2.py` résume ce périmètre lorsqu'il a été réellement
exécuté. Une mesure D2 ne devient pas une mesure des cinq domaines.

Adapter les contrôles au changement et aux consignes de la session. Si les tests
sont exclus ou impossibles, le préciser ; ne pas désactiver la CI pour obtenir
un succès. Un packaging avec tests ignorés ne valide pas les règles métier.
Pour la documentation, vérifier les liens et ne régénérer les PDF affectés que
si nécessaire. L'original R1 doit rester à quatre pages.

Le workflow [CI applicative](.github/workflows/ci.yml) construit les interfaces,
exécute les tests et produit les rapports. Le workflow
[documentation](.github/workflows/pages.yml) prépare le site et le publie depuis
`main` lorsque ses conditions sont réunies. Aucun de ces workflows ne publie
actuellement une release avec ses pièces jointes.

## Rendus et publication

Les sources vivent dans `doc/equipe/` et `doc/membres/`. Les copies sous
`doc/rendus/` sont générées et ne s'éditent pas à la main :

```bash
make -C doc rendu-r1
make -C doc rendu-r2
```

Ces commandes préparent des documents locaux ; elles ne publient rien sur GitHub.
Les pièces déjà jointes à une release restent figées tant qu'une modification
n'a pas été explicitement autorisée. Actualiser les sources peut produire un
nouvel état à relire, sans modifier la release existante.

La convention actuelle est **une release principale et un PDF collectif par
rendu**. R1 utilise `v0.0.1`, R2 `v0.1.0` ; les correctifs `v0.0.2` et `v0.1.1`
restent des tags. La page R2 suit son correctif courant `v0.1.3` sans créer un autre rendu. Les dates, objectifs, dépôts individuels et consignes de fin de
séance sont conservés dans le [planning](doc/equipe/RELEASES.md). La publication
manuelle vérifie les pièces, leurs empreintes et le SHA exact du rendu.

## Protections GitHub

État relu le **1er décembre 2026** : la règle
[`protect-main`](https://github.com/salahbekkaripro/MINDCRIME/rules/25460017)
couvre `main` et `develop`. Elle impose une PR avec une approbation, annule les
approbations après de nouveaux commits, exige les discussions résolues et bloque
les suppressions et mises à jour non linéaires hors exception autorisée.

Un droit de contournement administrateur existe. Sa disponibilité ne constitue
pas une autorisation de l'utiliser : une exception demandée doit rester limitée
à l'opération explicitement validée, sans modifier les protections.
La règle ne liste actuellement aucun statut CI obligatoire ; les workflows
existent néanmoins et leurs résultats doivent être examinés avant livraison.
Les réglages peuvent évoluer : les relire sur GitHub avant une action concernée.

## Transparence sur l'assistance IA

Chaque PR concernée précise outil, demande, éléments générés ou repris,
corrections humaines connues, vérifications et revue réellement effectuée.
Le membre maintient son `part-ia.json` avec les dix axes, sans confondre objectifs,
plafonds et estimations. Une valeur absente reste `null`.

Le [protocole commun](doc/equipe/AI_USAGE.md) encadre cette traçabilité et les
limites pédagogiques. Une relecture IA ne remplace pas une revue humaine.
Cette harmonisation documentaire est réalisée avec Codex à la demande de
l'utilisateur ; elle n'atteste aucune nouvelle revue ni vérification applicative.
