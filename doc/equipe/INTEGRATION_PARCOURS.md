# Parcours commun avant intégration dans main

Demande utilisateur : harmoniser les contributions D1 à D5 et les intégrer dans
main via develop et des PR. Cette fiche décrit le raccordement collectif, sans
attribuer aux membres des approbations ou du code supplémentaires.

## Contrat retenu

- Une nouvelle partie reçoit un UUID commun : texte côté D1/D3/D4/D5, UUID côté
  dossier D2. Une correspondance déterministe par partie relie S1/L1 aux UUID D2.
- La date UTC de création fixe les créneaux D1 : 0 = 20 h, 1 = 21 h, 2 = 22 h.
  Le graphe D1 devient un réseau D3 propre à la partie. Une arête coûte un créneau
  (60 minutes), conformément à la règle D1 d'un déplacement adjacent par créneau.
  Le réseau MANOIR des exemples D3 reste inchangé. Il ne remplace pas ce graphe.
- Le moteur D1 reste inchangé. Un instantané privé conserve les positions générées
  pour alimenter D4 après redémarrage ; seules des projections publiques sont
  retournées. Une migration additive stocke cet instantané et la mémoire des réponses.
- D4 reçoit le scénario issu de D1 et un plan calculé par Dijkstra D3. Ses réponses
  deviennent des déclarations D2. Le choix de réponse accepte une contrainte D2
  supplémentaire pour respecter aussi les absences confirmées par les indices.
- D2 reste le moteur des contradictions. Une réponse et sa déclaration sont
  enregistrées dans la même transaction, sous verrou de partie/dossier.
- D5 reçoit les suspects D1, les indices visibles, les déclarations autorisées et
  les vrais évaluateurs D2/D3. Les conclusions sont conditionnelles aux témoignages
  retenus. Si les faits se contredisent déjà, l'analyse conserve l'incertitude.
  La révision dépend exclusivement du contenu visible ; une ancienne analyse
  n'est pas présentée comme actuelle après une nouvelle déclaration.
- Le nouveau parcours est protégé par le compte Basic/CSRF existant. Les droits
  D2 sont créés pour le lecteur serveur. Les identités ne proviennent pas du corps
  des requêtes. Le modèle reste celui d'un compte local, pas un jeu multijoueur.

## Interfaces et garanties

`/api/v1/enquetes-jeu` : créer une enquête, reprendre son état, interroger un
suspect et consulter/recalculer les déductions. Les routes D2/D3 existantes
acceptent le même identifiant et les référentiels associés. L'accueil guide ce
parcours ; les anciennes pages restent disponibles dans les parcours autonomes.

Entrées invalides : 400 ; ressource absente/inaccessible : 404 ; authentification
et CSRF : 401/403 ; panne technique : erreur structurée, jamais une élimination.
Une position cachée ou le coupable ne sont jamais retournés. Les parties anciennes
restent lisibles dans leurs parcours ; aucune position privée manquante n'est inventée.

Les moteurs sont réutilisés, sans appel à une IA. Le coût supplémentaire dépend
de la petite taille du réseau : au plus V² recherches Dijkstra pour le plan D4,
puis coût D4 existant ; D5 évalue les contraintes visibles pour chaque candidat
sous le budget existant. Aucun test d’intégration nouveau n’est ajouté ni lancé à la demande de l’utilisateur.
La CI existante reste active ; les builds locaux servent uniquement à vérifier la compilation.

## Traçabilité

Conception du raccordement, code, documentation et contrôles préparés avec Codex
sur instruction de l'utilisateur. Revue par un autre membre non revendiquée.
Les historiques et algorithmes étudiants sont conservés ; aucune migration
publiée ni aucun bilan individuel d'usage IA n'est réécrit.


## Réalisation et limites de validation

Le raccordement comprend les ports et cas d’utilisation communs, la migration
V2026113003, la projection publique de l’état et les routes protégées, ainsi qu’un
accueil unique. La mémoire privée n’est jamais renvoyée. Le moteur D4 conserve son
contrat existant avec un prédicat de contraintes optionnel ; les appels autonomes
sans prédicat gardent leur comportement. D2, D3 et le moteur D5 ne sont pas recopiés.

Les anciens tests de migration sont ajustés au nombre de migrations additives,
sans supprimer leurs assertions de conservation des données. Aucun nouveau test
d’intégration n’est ajouté ni exécuté localement, conformément à la demande de
l’utilisateur. La compilation et le packaging sont vérifiés sans exécuter les tests.
La CI existante contrôle son périmètre habituel ; elle ne prouve pas à elle seule
la validation de bout en bout du nouveau parcours. Une vérification fonctionnelle
complète du parcours commun reste à effectuer lorsque l’utilisateur la demandera.
Les revues humaines, la qualité globale et un déploiement ne sont pas inventés.


Builds locaux : `npm run build --prefix frontend` réussi (TypeScript/Vite) ;
Maven `package -DskipTests` sous Java 21 réussi. Aucun test local exécuté et aucun
nouveau test d’intégration ajouté. L’ancien fichier de tests de migrations conserve
ses scénarios avec les compteurs ajustés pour la migration additive.
