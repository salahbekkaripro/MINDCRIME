# Site documentaire MINDCRIME

Le site présente le projet, les contributions D1 à D5, les rendus R1/R2 et l'araignée collective. Les rapports et annexes disposent d'une lecture HTML et de leurs fichiers téléchargeables. Il ne lance pas le backend Java.

## Construire et consulter localement

Depuis la racine du dépôt, avec Python 3.10 ou plus récent :

```bash
python3 -m venv .tools/site-docs
.tools/site-docs/bin/python -m pip install -r site/requirements.txt
.tools/site-docs/bin/python -B site/build.py
python3 -m http.server 8000 --bind 127.0.0.1 --directory site/dist
```

Ouvrir http://127.0.0.1:8000/. Le répertoire `site/dist/` est généré et ignoré par Git. La construction régénère les dossiers documentaires depuis leurs sources, avec leurs protections contre l'écrasement de modifications manuelles. Elle contrôle les liens locaux, les ressources et les ancres des pages HTML ; elle ne lance aucun test applicatif Java/React.

Les dépendances Python sont isolées dans `.tools/`. Les polices DejaVu doivent être disponibles pour reproduire la pagination du rapport ; le workflow les installe explicitement.

Les sections D1, D2 et D4 du R2 sont assemblées à partir des pages PDF transmises par
leurs auteurs, avec pypdf. La lecture HTML affiche leurs aperçus et propose les
PDF sources. Le [guide d'assemblage](../doc/equipe/ASSEMBLAGE_R2.md) précise comment
actualiser ces sections sans les reformuler.
Le rapport R2 conserve 22 pages principales, suivies de sept pages de diagrammes
en annexe A1 à A7. Les vues d'architecture et les courbes IA D1/D3/D5 et collective
sont aussi reprises dans les lecteurs HTML. Les originaux D1/D2/D4 sont préservés ;
le collectif utilise une copie D2 éditée pour retirer deux commentaires de brouillon page 6.

## Modifier le contenu

- Présentation et structure : `site/index.html`.
- Résumés des contributions : `site/content.json` ; identités lues dans `doc/membres/index.json`.
- Rendus principaux et correctifs : `doc/rendus/catalogue.json` ; deux cartes principales, un lien PDF par rendu et les patchs listés dans leur carte.
- Apparence et menu accessible : `site/site.css`, `site/site.js`.
- Rapports et bilans IA : sources de `doc/equipe/` et `doc/membres/`, assemblées par les outils documentaires.
- Construction : `site/build.py`. Les liens relatifs fonctionnent aussi sous le préfixe `/MINDCRIME/` de GitHub Pages.

## Publication GitHub Pages

Le workflow `.github/workflows/pages.yml` construit un aperçu lors des PR concernées. Après intégration sur `main`, il prépare les documents et publie sur GitHub Pages. Il peut aussi être déclenché manuellement depuis `main`.

GitHub Pages est activé avec **GitHub Actions** comme source. Le site est accessible à https://salahbekkaripro.github.io/MINDCRIME/. État vérifié le 1er décembre 2026 : le [déploiement du commit f95b051](https://github.com/salahbekkaripro/MINDCRIME/actions/runs/46622246033) a réussi et la page publique affiche cette source. Les changements locaux ne sont pas publiés par la seule construction du site. Les jobs déclarent les permissions Pages/OIDC nécessaires ; le workflow applicatif reste séparé.

L'activation distante, le commit, le push et la fusion suivent les autorisations de l'utilisateur et les règles Git du dépôt. Aucun contournement de protection n'est nécessaire à la construction locale.

## Traçabilité

Site, conversion documentaire et workflow préparés avec Codex à la demande de l'utilisateur, à partir des contributions du dépôt. Les données et limites sont reprises des bilans existants ; aucune revue humaine ou validation fonctionnelle supplémentaire n'est déduite de la construction du site.
