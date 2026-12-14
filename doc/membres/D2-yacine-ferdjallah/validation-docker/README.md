# Validation Docker de D2-B — 8 décembre 2026

**État : validation conteneur bloquée sur ce poste.** Le CLI `docker` est introuvable, aucun service Docker n'est présent et Docker Desktop n'a pas été trouvé aux emplacements usuels. `wsl --list --verbose` indique qu'aucune distribution Linux n'est installée. Aucun build, conteneur ou volume Compose n'a été créé. Ce blocage est distinct du refus de socket Linux décrit dans l'historique collectif du 1er décembre.

Les tests applicatifs ont été lancés séparément du packaging : **283 tests réussis, zéro échec, zéro erreur, zéro test ignoré**, puis zéro violation Checkstyle sur 62 sources D2. Ils utilisent des bases H2 de test, dont un fichier JUnit temporaire pour les tests de redémarrage. Cette validation ne prouve pas une persistance dans un volume Docker.

## Inspection réalisée

Le [Dockerfile commun](../../../../Dockerfile), le [compose commun](../../../../compose.yaml), le [filtre de construction](../../../../.dockerignore) et les [instructions Docker](../../../equipe/DOCKER.md) ont été lus avant de choisir les commandes.

- Le frontend est construit dans l'étape Node 22 avec `npm ci` puis `npm run build`.
- Maven 3.9.11 / Java 21 exécute `clean package -DskipTests` : il ne lance ni les tests ni la phase qualité `verify`.
- L'image finale utilise le JRE 21, l'utilisateur 10001 et une base H2 sous `/app/.data`.
- Le `pom.xml` donne actuellement `mindcrime-backend-0.1.0-SNAPSHOT.jar`, exactement le fichier copié par le Dockerfile. **Aucun renommage ni changement de version n'est nécessaire pour cet état des sources.** La version de livraison collective n'est pas modifiée ici.
- Les sources et migrations D2-B sont dans `backend/` et le parcours dans `frontend/`, inclus par le contexte de construction. Les dépendances locales, anciens JAR, données personnelles et fichiers `.tools/` sont exclus. Cette inspection n'est pas une exécution de BuildKit.
- Les appels D2 du frontend utilisent des chemins relatifs `/api/v1` : un port hôte différent ne nécessite pas de nouvelle adresse d'API dans le navigateur.

## Commandes réellement exécutées

```powershell
Get-Command docker,docker-compose,podman,nerdctl,wsl -ErrorAction SilentlyContinue
Get-Service -Name 'com.docker.service','docker','containerd' -ErrorAction SilentlyContinue
docker info
wsl --status
wsl --list --quiet
wsl --list --verbose

$env:JAVA_HOME = 'C:/Program Files/Java/jdk-23'
$env:MAVEN_OPTS = '-Djavax.net.ssl.trustStoreType=Windows-ROOT -Djavax.net.ssl.trustStore=NONE'
.\backend\mvnw.cmd -B -ntp -f backend/pom.xml clean verify
npm.cmd --prefix frontend run build
```

`docker info` échoue avant de joindre un moteur : `System.Management.Automation.CommandNotFoundException`, avec le message `The term 'docker' is not recognized as a name of a cmdlet, function, script file, or executable program.` Les sous-commandes Compose/Buildx ne peuvent donc pas être exécutées. Les emplacements Docker Desktop usuels et les entrées d'installation Docker/Podman/Rancher consultées n'ont pas fourni d'installation utilisable. Aucun logiciel, service, groupe utilisateur, droit de socket ou réglage de sécurité n'a été modifié.

Le Java système est Java 8. Pour cette exécution de Maven uniquement, JAVA_HOME a désigné le JDK 23.0.2 installé ; le compilateur cible Java 21. Il ne s'agit pas d'un essai du JRE 21 dans l'image Docker.

Le build frontend sur l'hôte réussit également : TypeScript puis Vite, 55 modules et les cinq entrées HTML. L'analyse YAML du compose et de la surcharge, effectuée avec PyYAML déjà installé, est un contrôle de syntaxe limité : elle ne remplace pas `docker compose config`, qui reste non exécuté.

Le port **127.0.0.1:18086** a été réservé brièvement par une sonde TCP, puis immédiatement libéré. Il était disponible au moment du contrôle ; il faudra le revérifier lors d'un futur lancement. Aucun serveur n'a été lancé sur ce port.

## Procédure préparée, non exécutée

Cette procédure est prête pour un poste avec Docker, Compose et Buildx utilisables. Elle ne constitue pas un résultat de test. Le fichier `compose.override.yaml` ci-joint change seulement le nom de l'image de validation ; le compose commun reste inchangé. Le nom de projet isole les conteneurs, le réseau et le volume nommé. L'image de test ne remplace pas `mindcrime:local`.

Depuis la racine du dépôt, sous PowerShell :

```powershell
docker info
docker compose version
docker buildx version

$projetD2 = 'mindcrime-d2b-r3-20261208'
$env:MINDCRIME_PORT = '18086'
$argumentsD2 = @('-p', $projetD2, '-f', 'compose.yaml', '-f', 'doc/membres/D2-yacine-ferdjallah/validation-docker/compose.override.yaml')

# Contrôler que ce nom désigne bien un projet de test distinct :
docker compose @argumentsD2 ps -a
docker volume ls --filter "label=com.docker.compose.project=$projetD2"
# S'il existe déjà et doit être préservé, choisir un autre nom de projet de test.

docker compose @argumentsD2 config
docker compose @argumentsD2 build app
docker compose @argumentsD2 up -d --no-build app
docker compose @argumentsD2 ps
docker compose @argumentsD2 logs --tail 100 app

$conteneurD2 = docker compose @argumentsD2 ps -q app
docker inspect $conteneurD2 --format '{{json .Mounts}}'
```

Vérifier la publication sur `127.0.0.1:18086` et le montage du volume **`mindcrime-d2b-r3-20261208_mindcrime-data`** sur `/app/.data`. Attendre que le serveur soit prêt, puis ouvrir `http://127.0.0.1:18086/temoignages.html`.

Suivre le [parcours utilisateur D2-B](../api/parcours-D2-B.md) : présence parmi Cuisine/Jardin, absence de Cuisine, absence de Jardin au même instant, puis **Expliquer la contradiction**. Vérifier le noyau de trois, ses références, son motif et sa garantie. Le packaging Docker avec `-DskipTests` ne remplace pas les tests applicatifs.

### Capturer le contenu visible avant l'arrêt

Ces requêtes utilisent le compte de démonstration et le même projet de test. La fonction rafraîchit le cookie et le jeton CSRF à chaque lecture ; elle ne crée pas de déclaration.

```powershell
$baseD2 = 'http://127.0.0.1:18086'
$authD2 = @{ Authorization = 'Basic ' + [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes('demo:mindcrime-demo')) }

function LireEtatD2Docker {
    $sessionD2 = Invoke-RestMethod "$baseD2/api/v1/session" -Headers $authD2 -SessionVariable cookiesD2
    $urlD2 = "$baseD2/api/v1/parties/$($sessionD2.partieId)"
    $listeD2 = Invoke-RestMethod "$urlD2/contraintes" -Headers $authD2 -WebSession $cookiesD2
    $entetesD2 = @{ Authorization = $authD2.Authorization; 'X-XSRF-TOKEN' = $sessionD2.csrfToken }
    $noyauD2 = Invoke-RestMethod "$urlD2/explications/noyau-minimal" -Method Post -Headers $entetesD2 -WebSession $cookiesD2 -ContentType 'application/json' -Body (@{revisionAttendue=$listeD2.revision} | ConvertTo-Json)
    [pscustomobject]@{ liste=$listeD2; noyau=$noyauD2 }
}

$avantD2 = LireEtatD2Docker
if ($avantD2.noyau.statut -ne 'NOYAU_TROUVE' -or $avantD2.noyau.references.Count -ne 3) { throw 'Le scénario de trois déclarations doit être vérifié avant le redémarrage.' }
```

### Recréer le conteneur en conservant le même volume

```powershell
docker compose @argumentsD2 down
# Aucun --volumes : le volume de test doit rester présent.
docker volume inspect "${projetD2}_mindcrime-data"
docker compose @argumentsD2 up -d --no-build app
docker compose @argumentsD2 logs --tail 100 app
# Attendre à nouveau que l'API soit prête, puis :
$apresD2 = LireEtatD2Docker

if (($avantD2.liste | ConvertTo-Json -Depth 12 -Compress) -ne ($apresD2.liste | ConvertTo-Json -Depth 12 -Compress)) { throw 'Les déclarations ou leur révision ont changé.' }
if (($avantD2.noyau | ConvertTo-Json -Depth 12 -Compress) -ne ($apresD2.noyau | ConvertTo-Json -Depth 12 -Compress)) { throw 'Le noyau, ses références ou sa garantie ont changé.' }

# Terminer uniquement ce projet de test, en conservant ses données :
docker compose @argumentsD2 down
```

La preuve attendue porte sur les **mêmes UUID**, les lieux multi-valués, la partie, la révision, le périmètre et le même résultat après recréation du conteneur. Un simple `stop/start` n'établirait pas aussi clairement que les données viennent du volume. Aucune commande de suppression de volume n'est incluse.

## Ce qui reste à établir

La configuration effective de cette surcharge n'a pas été contrôlée par `docker compose config`, faute de CLI. Le téléchargement des images figées, le build Linux/Java 21, l'utilisateur non privilégié, les permissions du volume, le démarrage et le redémarrage avec persistance restent **non vérifiés dans Docker**. Les tests de migration et de réouverture H2 réussis sur l'hôte ne lèvent pas ce blocage.

Les commandes et limites effectivement constatées sont consignées dans la [fiche D2-B, section 19](../features/v0.2.0-F2-noyau-minimal.md) et la [preuve locale](../preuves/r3/docker-20261208.json). Aucune validation complète du parcours commun D1–D5 n'est ajoutée par cette inspection.
