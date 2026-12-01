# Révision de lisibilité du rapport R2
Le rapport est restructuré à partir de la page 1 pour expliquer d'abord le jeu,
le besoin du joueur et les résultats. Les détails Git et les avertissements
répétés sont regroupés dans les références et le bilan de vérification.

## Corrections prises en compte

- D1 : les pages 2 à 4 reprennent désormais le PDF corrigé transmis par Mohamed.
  Il expose les variables, la sélection O(N × P), la vérification O(N²), les cinq
  tests unitaires, les routes, les références et le scénario autonome. Sa borne
  mémoire et le coût par nœud s'entendent dans le cadre annoncé de six lieux
  fixes ; la fiche technique conserve aussi la borne générale lorsque L varie.
- D3 : exemple autonome MANOIR et routes complètes ; capture navigateur dédiée,
  neuf minutes de trajet pour cinq disponibles. Aucun changement de code métier.
- D5 : le bilan personnel est distingué des détails d'interventions manuelles
  encore à étayer. Le choix du backtracking et l'absence de comparaison mesurée
  avec un solveur restent explicites.
- Docker : fichiers livrés et validation antérieure de Compose distingués du
  build et du démarrage, non vérifiés. La phrase affirmant leur absence est retirée.
- IA : mêmes dix axes et mêmes valeurs ; les estimations ne sont pas des mesures
  de temps. Le biais entre volume généré et temps humain est expliqué. Les courbes
  D3/D5 et collective se distinguent sans dépendre de la couleur. D1 conserve
  son graphique transmis, avec les plafonds en troisième courbe.
- Diagrammes : deux vues dans les explications communes et les sept pages fournies
  par Melissa en annexe A1 à A7. Les sept sources PlantUML de la PR 30 ont été
  retirées de la préparation locale, sur demande de l'utilisateur. Le PDF et les
  diagrammes rendus sont conservés ; la suppression distante attend la publication.
- Provenance des captures corrigée : preuve fournie D1, PDF transmis D4, vues
  locales communes et autonomes. La capture D3 ne valide qu'un cas illustratif.
- R3 : pistes algorithmiques nommées, sans les présenter comme des réalisations.

## Parties préservées

Les pages D2 (5 à 7) et D4 (11 à 13), leurs PDF sources, captures, araignées et
fichiers individuels sont préservés. Le corps reste à 22 pages ; l'annexe porte
le PDF complet à 29 pages, sans changer leur numérotation. Les valeurs des cinq
bilans IA et les PDF historiques R1 sont préservés. La méthode et les justifications
D5 sont actualisées selon la déclaration de l'utilisateur, sans changer ses taux.
Les autres pages des sources collectives
sont révisables ; les copies de rendu sont uniquement produites par le générateur.

## Vérification et limites

Contrôles effectués : 29 pages au total, 75 pages HTML avec liens, ressources et
ancres vérifiés, inspection visuelle des nouvelles sections et des araignées.
Le texte et le rendu des six pages D2/D4 sont identiques aux PDF transmis
(comparaison pixel par pixel à 120 dpi). Les sept images de diagrammes sont
identiques aux originaux. Les empreintes de tous les fichiers individuels D2/D4
et des deux PDF R1 sont conservées ; les dix valeurs, objectifs et plafonds IA
restent inchangés pour chaque membre. Aucun test
Java/React, contrôle qualité ou test d'intégration n'est relancé pour cette révision.
La construction documentaire et l'observation navigateur restent distinctes de
la validation complète du jeu. L'utilisateur a confirmé sa relecture du rapport
avant l'arrivée du PDF D1 corrigé ; sa dernière intégration ne présume pas une
nouvelle validation humaine de tout le document.

Après réception du PDF corrigé D1, ses trois pages ont aussi été comparées au
document reçu : texte et rendu identiques, avec contrôle pixel par pixel à
120 dpi. Les pages D3/D5, D2/D4 et les sept pages d'annexe sont conservées ; les
pages communes 1 et 22 signalent seulement cette nouvelle source et la portée
de la relecture confirmée.

Une dernière révision retire ensuite les formulations de brouillon et les
commentaires de publication du corps du rapport, ainsi que la demande de relecture
devenue obsolète. L'origine assistée du travail reste déclarée dans la méthode IA.
Sous l'araignée D5, la déclaration d'une estimation automatique antérieure non
récupérée et de l'ajustement manuel des taux est explicitée, avec une réserve sur
leur précision. Cette déclaration est attribuée à D5 ; aucune estimation
automatique mesurée n'est reconstituée ni affirmée comme vérifiée.

L'utilisateur autorise également le nettoyage des pages auparavant préservées.
Dans la seule page 6 D2, les commentaires demandant la date/les observations de
relecture et parlant de la synthèse sont retirés. Les chiffres, la relecture
déclarée, les autres textes et les pages 5/7 sont conservés. L'extrait transmis
reste intact ; une copie éditée et son empreinte sont déclarées dans l'assemblage.

La révision prépare le PDF final ; elle ne publie ni commit, tag, release, ni site.
Le remplacement de la pièce jointe R2 et la publication du retrait des fichiers
de génération doivent être effectués dans une étape de publication autorisée.
