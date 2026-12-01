> Archive antérieure à la relecture du 1er décembre 2026. Les statuts ci-dessous sont historiques ; consulter la fiche F5 actuelle.

# Contribution D5 — Salah-Eddine BEKKARI

- Compte : [salahbekkaripro](https://github.com/salahbekkaripro)
- Domaine : recherche d’hypothèses et explications ; rendu R2 / v0.1.0.
- Statut : contribution restaurée depuis le travail sauvegardé et adaptée au socle
  commun ; publication et revue référencées après les actions réelles. Aucune revue
  par un autre membre n’est affirmée effectuée.

## Besoin, algorithme et limites

La [fiche F5](../features/v0.1.0-F5-hypotheses-expliquees.md) décrit la recherche en
profondeur avec retour arrière, élagage certain, budget et distinctions entre
scénario unique, suspect unique, absence de scénario et résultat indéterminé.
Les motifs citent seulement les indices accessibles ; une donnée inconnue ne
suffit pas à éliminer un scénario. Avec n variables d’au plus d valeurs, le pire
cas visite 1+d+…+dⁿ nœuds, multipliés par le coût des évaluateurs et des copies.
La pile explicite évite une dépendance à la profondeur de récursion Java.

## Quatre couches

| Couche | Réalisation |
| --- | --- |
| BD | Table `d5_analyse`, index partie/révision/visibilité ; migration additive `V2026113002` |
| Backend | 12 classes du moteur Java pur, service et ports ; source d’exemple remplaçable |
| API | GET/POST `/api/v1/parties/{id}/deduction`, 204 si résultat courant absent ; erreurs structurées |
| Frontend | `/deductions.html`, scénarios, motifs, incertitude et vues publiques fictives |

La démonstration utilise ses propres exemples ; les évaluateurs ne prétendent pas
être les implémentations de D2/D3 et les vues ne simulent pas une authentification
réelle. Les parcours D1 à D4 restent accessibles. Le raccordement à leurs parties
et données demande des contrats explicites de références, dates et droits.

## Origine, IA et validation

Le code du moteur et ses 19 tests proviennent du travail D5 sauvegardé, lui-même
repris du prototype MINDCRIME-demo assisté par IA. Codex restaure le travail,
adapte les interfaces Boot/Jackson et les points d’entrée, ajoute les tests de
cohabitation et d’erreur et rédige la documentation. Aucune modification manuelle
humaine nouvelle n’est inventée. Les dix axes du [bilan IA](../../../usage-ia/bilans-individuels/D5.json) sont
conservés. Le bilan individuel indique les estimations suivantes : Code
70 %, Tests 80 %, Rédaction 50 %, Débogage 60 %, Validation 40 %, Algorithmique
60 %, Spécification 60 %, Conception 70 % et Idéation 10 %. La CI/CD reste non
renseignée, car le pipeline commun est réutilisé. Ces déclarations ne sont pas
des mesures : les apports personnels Code, Tests, Rédaction et Algorithmique
restent à préciser avec des exemples réels. Aucune intervention manuelle n'est
ajoutée au bilan sans précision correspondante.

La confirmation de relecture personnelle antérieure est historique. La relecture
par un autre membre, son nom, sa date et l’approbation GitHub restent à obtenir.
Le succès automatisé ne les remplace pas. Les preuves, commandes et références
courantes sont ajoutées ci-dessous après exécution.


## Vérifications et publication préparée — 30 novembre 2026

- JDK Temurin 21.0.13.1+2 ; Node 20.19.6 / npm 10.8.2.
- `npm ci --prefix frontend`, puis `npm run build --prefix frontend` : réussis,
  TypeScript validé et quatre pages Vite produites.
- `sh backend/mvnw -B -ntp -f backend/pom.xml clean verify`, avec JAVA_HOME de
  processus : **146 tests, zéro échec/erreur/ignoré, BUILD SUCCESS**. Les 118 tests
  D1–D4 sont conservés. Les 28 contrôles supplémentaires sont les 19 tests du moteur,
  cinq tests HTTP/persistance D5, deux tests de source remplaçable, un test de
  cohabitation et un test de migration.
- Le script commun de mesures a été exécuté avant l’instruction d’arrêt des
  contrôles qualité : 146 tests, 37 fichiers D2 contrôlés, zéro violation ; périmètre
  D2 inchangé (84,97 % lignes et 74,51 % branches), pas une couverture globale D5.
- Un passage verify sans clean avait produit un rapport Checkstyle vide depuis
  son cache. Un build propre a rétabli les 37 fichiers attendus, sans assouplir le
  manifeste ni désactiver les contrôles.
- Aucun nouveau test de qualité local n’est lancé après la demande de l’utilisateur.
  Aucun nouveau parcours navigateur n’est annoncé exécuté pour cette reprise.
  Les tests HTTP automatisés ci-dessus ne remplacent pas une revue visuelle.
- Le moteur de 12 classes est identique au code sauvegardé. POM, dépendances npm,
  lock, migrations publiées et PDF R1 sont conservés. Le stash initial reste intact.
- La CI commune se déclenchera automatiquement sur le SHA publié ; ses résultats
  distants seront renseignés après observation. La revue par un autre membre reste
  nécessaire et doit porter sur la fiche et le code.
