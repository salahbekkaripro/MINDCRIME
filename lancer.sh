#!/usr/bin/env bash
# Lance la démonstration locale complète, sans exécuter les tests.
set -euo pipefail

project_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
launch_port=8080
build_application=true

usage() {
  cat <<'HELP'
Usage : ./lancer.sh [--no-build] [--port NUMERO]

Sans option : prépare les dépendances, construit l'application sans tests et la lance.
  --no-build    Réutilise le JAR déjà construit.
  --port 8081   Choisit un autre port (8080 par défaut).

Compte local : demo / mindcrime-demo
Arrêt : Ctrl+C. Les données sont conservées dans .data/lancement-main.
Pour choisir un JDK : MINDCRIME_JAVA_HOME=/chemin/du/jdk-21 ./lancer.sh
HELP
}

while (($#)); do
  case "$1" in
    --no-build) build_application=false; shift ;;
    --port)
      [[ $# -ge 2 ]] || { echo 'Il manque le numéro de port.' >&2; exit 1; }
      launch_port="$2"; shift 2 ;;
    --help|-h) usage; exit 0 ;;
    *) echo "Option inconnue : $1" >&2; usage; exit 1 ;;
  esac
done

[[ "$launch_port" =~ ^[0-9]{1,5}$ ]] || { echo 'Port invalide.' >&2; exit 1; }
launch_port=$((10#$launch_port))
((launch_port >= 1 && launch_port <= 65535)) || { echo 'Port invalide.' >&2; exit 1; }
if command -v ss >/dev/null 2>&1 && [[ -n "$(ss -H -ltn "sport = :$launch_port" 2>/dev/null)" ]]; then
  echo "Le port $launch_port est occupé. Utilise par exemple : ./lancer.sh --port 8081" >&2
  exit 1
fi

jdk_candidates=()
if [[ -n "${MINDCRIME_JAVA_HOME:-}" ]]; then
  jdk_candidates+=("$MINDCRIME_JAVA_HOME")
else
  [[ -z "${JAVA_HOME:-}" ]] || jdk_candidates+=("$JAVA_HOME")
  jdk_candidates+=("$project_root/.tools/jdk-21")
  if command -v javac >/dev/null 2>&1 && command -v readlink >/dev/null 2>&1; then
    jdk_candidates+=("$(dirname -- "$(dirname -- "$(readlink -f -- "$(command -v javac)")")")")
  fi
  shopt -s nullglob
  jdk_candidates+=(/usr/lib/jvm/* /opt/java/*)
fi

selected_jdk=''
for jdk_candidate in "${jdk_candidates[@]}"; do
  [[ -x "$jdk_candidate/bin/java" && -x "$jdk_candidate/bin/javac" ]] || continue
  compiler_version=$("$jdk_candidate/bin/javac" -version 2>&1) || continue
  compiler_version=${compiler_version#javac }
  compiler_major=${compiler_version%%.*}
  if [[ "$compiler_major" =~ ^[0-9]+$ ]] && ((compiler_major >= 21)); then
    selected_jdk="$jdk_candidate"; break
  fi
done
if [[ -z "$selected_jdk" ]]; then
  echo 'Un JDK 21 ou plus récent est nécessaire. Définis MINDCRIME_JAVA_HOME vers ton JDK.' >&2
  exit 1
fi
export JAVA_HOME="$selected_jdk"
cd -- "$project_root"

application_jar="$project_root/backend/target/mindcrime-backend-0.1.0-SNAPSHOT.jar"
if "$build_application"; then
  command -v node >/dev/null 2>&1 && command -v npm >/dev/null 2>&1 || {
    echo 'Node.js et npm sont nécessaires pour construire le frontend.' >&2; exit 1;
  }
  lock_snapshot="$project_root/frontend/node_modules/.cache/mindcrime-package-lock.json"
  if [[ ! -x frontend/node_modules/.bin/vite || ! -x frontend/node_modules/.bin/tsc ]] ||
      ! cmp -s frontend/package-lock.json "$lock_snapshot"; then
    echo 'Installation des dépendances frontend…'
    npm ci --prefix frontend --no-audit --no-fund
    mkdir -p -- "$(dirname -- "$lock_snapshot")"
    cp -- frontend/package-lock.json "$lock_snapshot"
  fi
  echo 'Construction du frontend…'
  npm run build --prefix frontend
  echo 'Reconstruction propre du backend, sans exécuter les tests…'
  sh backend/mvnw -B -ntp -f backend/pom.xml -DskipTests clean package
fi

[[ -f "$application_jar" ]] || { echo 'JAR absent : relance ./lancer.sh sans --no-build.' >&2; exit 1; }
mkdir -p -- "$project_root/.data"
printf '\nJDK : %s\nApplication : http://127.0.0.1:%s/\nCompte : demo / mindcrime-demo\nArrêt : Ctrl+C\n\n' "$JAVA_HOME" "$launch_port"
exec "$JAVA_HOME/bin/java" -jar "$application_jar" \
  --spring.profiles.active=demo \
  --server.address=127.0.0.1 \
  --server.port="$launch_port" \
  "--spring.datasource.url=jdbc:h2:file:$project_root/.data/lancement-main;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
