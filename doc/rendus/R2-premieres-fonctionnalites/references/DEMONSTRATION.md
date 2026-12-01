# Présenter MINDCRIME en cinq minutes

**Parcours guidé à exécuter.** Les actions et libellés sont tirés de l'interface
actuelle ; ce guide ne constitue pas un compte rendu de test. Aucune nouvelle
démonstration complète n'a été exécutée pour sa rédaction.

## Avant la présentation

Depuis la racine, lancer `./lancer.sh`, puis ouvrir http://127.0.0.1:8080/.
Utiliser `demo / mindcrime-demo`. Les prérequis et l'alternative Docker sont
expliqués dans le [README](../../../../README.md).

Créer un dossier neuf pour la présentation : graine **42**, **5 suspects**.
La graine fixe les choix de génération pour une même version du moteur ;
les identifiants de partie et la date peuvent changer entre deux créations.

## Le parcours

| Temps | Action dans l'interface | Élément à observer et expliquer |
| --- | --- | --- |
| 0–1 min | Ouvrir la session, conserver 42 et 5 suspects, cliquer sur **Nouvelle enquête**. | D1 prépare crime, suspects et indices. L'onglet **Enquête** affiche les informations accessibles, sans révéler directement le coupable. |
| 1–2 min | Dans **Interrogatoires**, choisir un suspect et un horaire proposés, puis envoyer la question. | D4 choisit une réponse. Dans **Témoignages**, retrouver la déclaration correspondante : les deux écrans partagent le même dossier. |
| 2–3 min | Dans **Déplacements**, ouvrir **Voir les liaisons du plan**. Choisir deux lieux reliés, départ 20:00 et arrivée 21:00, puis **Vérifier le trajet**. | D3 calcule la faisabilité et fournit un motif. Le réseau commun associe une liaison D1 à 60 minutes ; le résultat réel reste à vérifier à l'exécution. |
| 3–4 min | Dans **Déductions**, cliquer sur **Analyser le dossier**. | D5 affiche les suspects compatibles, les éliminations et les incertitudes. Montrer les références d'indices d'un motif disponible ; plusieurs suspects possibles ne sont pas une panne. |
| 4–5 min | Dans **Témoignages**, saisir deux présences du même suspect dans deux lieux distincts, exactement à la même date/heure UTC. | D2 doit signaler l'incompatibilité. Revenir aux déductions et recalculer : des témoignages contradictoires doivent conserver l'incertitude plutôt que produire une accusation certaine. |

Le dernier point ajoute volontairement des faits contradictoires au dossier.
Pour reprendre une enquête sans ces saisies, en créer une nouvelle. Le lien
`/?partie=...` permet de reprendre le dossier existant après connexion.

## Ce qu'il faut savoir expliquer

Les cinq modules utilisent les mêmes références de partie, mais gardent leurs
algorithmes : D1 génère, D4 répond, D2 contrôle les faits, D3 vérifie les trajets
et D5 explore les hypothèses. Le frontend affiche les résultats calculés en Java.

La démonstration reste locale et à compte unique. D5 fait varier le suspect,
avec un crime fixé ; une analyse interrompue ou des informations manquantes ne
prouvent pas l'unicité. Ce guide n'annonce pas un multijoueur ni une validation
complète de bout en bout.

Si une étape échoue, noter l'action, le message et l'identifiant du dossier.
Ne pas présenter la suite comme vérifiée. Le
[contrat d'intégration](INTEGRATION_PARCOURS.md) et les dossiers individuels
permettent de retrouver le module et les garanties concernés.

Guide rédigé avec Codex à partir du code et des consignes de l'utilisateur,
sans exécuter le parcours ni ajouter de test applicatif.
