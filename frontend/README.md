# Interface MINDCRIME — parcours D1 à D5

Interface React 19 / TypeScript / Vite, avec navigation entre les cinq parcours autonomes. « Témoignages · D2 » conserve la saisie du suspect concerné, de la présence ou l'absence, du lieu et de l'instant, puis l'affichage de l'analyse Java et de ses sources. « Génération · D1 » reprend l'écran de Mohamed : génération à partir d'une graine et d'un nombre de suspects, puis consultation de l'enquête sauvegardée. Aucun algorithme métier n'est exécuté dans l'interface.

Cinq pages sont construites séparément : `/` pour l’enquête commune, `/temoignages.html` pour D2, `/generation.html` pour D1 et D4, `/chronologies.html` pour D3 et `/deductions.html` pour D5. Le lien « Interrogatoire · D4 » rejoint la section `#interrogatoire`. D4 conserve son scénario écrit à la main et sa propre partie ; il ne questionne pas les suspects de l’enquête générée D1. D3 affiche les trois statuts de faisabilité et l’historique des déplacements. Une preuve D4 transmise reste révélée côté serveur pour toute la partie, même si une requête ultérieure l’omet. Le composant, le client API, les types et le CSS D1 sont repris à l’identique de GitHub ; leur page ne charge pas les styles D2. Le client D2 conserve l’authentification Basic et le jeton CSRF. Le fichier `.env` ne contient qu’une URL publique vide pour utiliser le proxy ou la même origine, sans modifier le client D1. Les données restent distinctes ; aucune correspondance entre identifiants ou références temporelles n’est inventée. Voir la [fiche de cohabitation](../doc/equipe/INTEGRATION_D1_D2.md). Le changement de page réinitialise son état en mémoire ; les données sauvegardées restent en base.

## Développement local

Depuis `frontend/`, avec Node 22.12+ et npm :

```powershell
npm.cmd ci
npm.cmd run dev
```

Le serveur Vite affiche son URL locale et relaie `/api` vers `http://127.0.0.1:8080`. Le backend doit donc être lancé séparément. Le compte du profil `demo` est `demo / mindcrime-demo`. Les identifiants d'accès sont utilisés en mémoire, sans enregistrement dans localStorage. Ne pas réutiliser ce compte fictif pour un service partagé.

Pour construire l'interface :

```powershell
npm.cmd run build
```

Cette commande vérifie TypeScript et produit `dist/`, ignoré par Git. Construire ensuite le JAR backend pour y embarquer ces fichiers. Le parcours complet, les commandes depuis la racine et les limites de la démonstration sont décrits dans le [README backend](../backend/README.md).

L'écran distingue erreur de requête, indisponibilité, analyse incomplète et incompatibilité métier. Une déclaration enregistrée reste conservée si l'analyse révèle un conflit. Les faits répétés sont regroupés dans les conflits, avec leurs références. La grille et les contrôles disposent de règles CSS pour petits écrans ; la validation réelle en navigateur est consignée dans la fiche F2, sans prétendre qu'un test mobile automatisé a été exécuté.

La simulation d’intégration du 30 novembre est détaillée dans le [rapport commun](../doc/equipe/INTEGRATION_PR_2026-11-30.md). Ses résultats locaux ne constituent pas une publication ni une approbation humaine.


L’écran « Hypothèses · D5 » conserve les scénarios encore possibles, les raisons
publiques d’incertitude et les éliminations avec leurs références d’indices.
Il consomme les analyses Java enregistrées par révision et visibilité. Dans le
profil de démonstration, il utilise des parties fictives clairement indiquées,
indépendantes des identifiants D1–D4. La sélection « Horaire inconnu » et les trois
vues d’interrogatoire permettent de vérifier que l’absence d’information ne fait
pas disparaître Bruno. Le calcul et la décision d’unicité restent côté Java.


## Accueil commun

L’accueil `/` relie les cinq domaines sur un même dossier. Après connexion, créer
une enquête puis utiliser les onglets Enquête, Interrogatoires, Témoignages,
Déplacements et Déductions. Le lien contenant `?partie=<uuid>` permet de reprendre
ce dossier après reconnexion ; les identifiants du compte restent en mémoire.
Les exemples autonomes restent accessibles, dont D2 via `/temoignages.html`.
Le frontend ne calcule ni trajet, ni contradiction, ni solution.
