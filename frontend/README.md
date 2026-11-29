# Interface MINDCRIME — génération et témoignages

Interface React 19 / TypeScript / Vite, avec navigation entre deux parcours autonomes. « Témoignages · D2 » conserve la saisie du suspect concerné, de la présence ou l'absence, du lieu et de l'instant, puis l'affichage de l'analyse Java et de ses sources. « Génération · D1 » reprend l'écran de Mohamed : génération à partir d'une graine et d'un nombre de suspects, puis consultation de l'enquête sauvegardée. Aucun algorithme métier n'est exécuté dans l'interface.

Les deux pages sont construites séparément : `/` pour D2, `/generation.html` pour D1. Le composant, le client API, les types et le CSS D1 sont repris à l’identique de GitHub ; leur page ne charge pas les styles D2. Le client D2 conserve l’authentification Basic et le jeton CSRF. Le fichier `.env` ne contient qu’une URL publique vide pour utiliser le proxy ou la même origine, sans modifier le client D1. Les données restent distinctes ; aucune correspondance entre identifiants ou références temporelles n’est inventée. Voir la [fiche de cohabitation](../doc/equipe/INTEGRATION_D1_D2.md). Le changement de page réinitialise son état en mémoire ; les données sauvegardées restent en base.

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
