# Site documentaire et GitHub Pages

Le site utilise les sources de `site/` et les rendus documentaires générés. Il présente les cinq domaines, leurs contributions, les rapports PDF et HTML et l'araignée collective IA/équipe. Les bilans proviennent des JSON individuels ; une valeur absente n'est pas remplacée par zéro.

La documentation du [site](../../../../site/README.md) donne les commandes de construction, d'aperçu et le fonctionnement de GitHub Pages. La page de projet ne remplace pas l'application Java : les deux usages sont explicités dans l'interface.

Le workflow documentaire construit les rapports et contrôle les liens du site sans lancer de tests applicatifs. Il prépare un aperçu sur PR ; la publication est réservée à `main` après activation de GitHub Pages. Un fichier de workflow présent dans le dépôt ne prouve pas une publication réussie.

La présentation, le générateur HTML, les styles, le menu et le workflow sont préparés avec Codex sur instruction de l'utilisateur. Aucune revue humaine, exécution de CI distante ou validation supplémentaire du jeu n'est revendiquée pour cette préparation. L'origine et les limites des contributions sont conservées dans les documents sources.

## Vérifications locales du 30 novembre 2026

La construction avec les dépendances isolées a produit 45 pages HTML ; les liens internes, ressources et ancres sont contrôlés. Les PDF conservent quatre pages pour R1 et onze pour R2. Le lecteur HTML adapte les ancres GitHub contenant accents et doubles tirets sans modifier les contributions sources.

Un aperçu Chromium a été inspecté à 1440 pixels et à 390 pixels : ouverture d'une contribution, lecture du rapport, réponse HTTP 200 du PDF et ouverture/fermeture du menu mobile vérifiées. Aucun débordement horizontal de l'accueil mobile, aucune exception JavaScript et aucune réponse HTTP en erreur dans ces parcours. Ces vérifications portent sur le site documentaire, pas sur les scénarios du jeu Java.

La branche de préparation est `docs/site-github-pages`. Au terme de ces contrôles, aucun commit, push, activation GitHub Pages ni déploiement distant n'a été effectué. L'URL cible ne sera annoncée active qu'après publication et vérification réelles.
