"""Restituer les mesures Maven réelles ; échouer si un rapport manque ou échoue."""
import argparse
import hashlib
import json
import subprocess
import xml.etree.ElementTree as ET
from datetime import datetime, timezone
from pathlib import Path
from xml.sax.saxutils import escape

ROOT = Path(__file__).resolve().parents[2]
D2_TESTS = {
    "fr.miage.mindcrime.AnalyserTemoignagesTest",
    "fr.miage.mindcrime.AnalyseurContraintesTest",
    "fr.miage.mindcrime.ContratsAnalyseTest",
    "fr.miage.mindcrime.PersistanceDisqueTest",
    "fr.miage.mindcrime.TemoignagesApiTest",
    "fr.miage.mindcrime.moteur.contraintes.ModeleContraintesTest",
    "fr.miage.mindcrime.moteur.contraintes.VerificateurCoherenceDomainesTest",
    "fr.miage.mindcrime.moteur.contraintes.ExtracteurNoyauMinimalTest",
    "fr.miage.mindcrime.d2b.ApplicationContraintesTest",
    "fr.miage.mindcrime.d2b.ContratNoyauMinimalTest",
    "fr.miage.mindcrime.d2b.MigrationContraintesTest",
    "fr.miage.mindcrime.d2b.NoyauMinimalApiTest",
    "fr.miage.mindcrime.d2b.NoyauMinimalInterrompuApiTest",
    "fr.miage.mindcrime.d2b.PersistanceContraintesTest",
    "fr.miage.mindcrime.d2b.RaccordementContraintesSpringTest",
    "fr.miage.mindcrime.d2b.RaccordementsD2BTest",
}


def counters(element):
    return {
        c.attrib["type"]: {"covered": int(c.attrib["covered"]), "missed": int(c.attrib["missed"])}
        for c in element.findall("counter")
    }


def ratio(counter):
    total = counter["covered"] + counter["missed"]
    return None if total == 0 else round(100 * counter["covered"] / total, 2)


def badge(label, value, color):
    width = 330
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="24" '
        f'role="img" aria-label="{escape(label + ": " + value)}">'
        f'<title>{escape(label + ": " + value)}</title>'
        '<rect width="330" height="24" rx="4" fill="#34434e"/>'
        f'<path d="M190 0h136a4 4 0 0 1 4 4v16a4 4 0 0 1-4 4H190z" fill="{color}"/>'
        '<g fill="white" font-family="Verdana,sans-serif" font-size="11" text-anchor="middle">'
        f'<text x="95" y="16">{escape(label)}</text>'
        f'<text x="260" y="16">{escape(value)}</text></g></svg>\n'
    )


def collect(target):
    manifest = ROOT / "config/qualite/d2-sources.txt"
    sources = [line for line in manifest.read_text(encoding="utf-8").splitlines()
               if line and not line.startswith("#")]
    expected = {p.removeprefix("backend/src/main/java/") for p in sources}
    coverage = ET.parse(target / "site/jacoco-d2/jacoco.xml").getroot()
    actual = {f'{p.attrib["name"]}/{s.attrib["name"]}' for p in coverage.findall("package")
              for s in p.findall("sourcefile")}
    if actual != expected:
        raise ValueError(f"Périmètre JaCoCo différent du manifeste D2 : {sorted(actual ^ expected)}")
    totals = counters(coverage)
    if "LINE" not in totals or ratio(totals["LINE"]) is None:
        raise ValueError("Aucune ligne Java D2 mesurée.")
    moteur = coverage.find("./package[@name='fr/miage/mindcrime/moteur/contraintes']")
    if moteur is None:
        raise ValueError("Le moteur D2 manque dans le rapport.")

    checkstyle = ET.parse(target / "checkstyle-result.xml").getroot()
    checked = set()
    violations = 0
    for f in checkstyle.findall("file"):
        checked.add(Path(f.attrib["name"]).resolve().relative_to(ROOT).as_posix())
        violations += len(f.findall("error"))
    if checked != set(sources):
        raise ValueError(f"Périmètre Checkstyle différent du manifeste D2 : {sorted(checked ^ set(sources))}")
    if violations:
        raise ValueError(f"Checkstyle signale {violations} violation(s).")

    reports = sorted((target / "surefire-reports").glob("TEST-*.xml"))
    if not reports:
        raise ValueError("Aucun résultat de tests trouvé.")
    tests, d2_tests, seen = 0, 0, set()
    for report in reports:
        suite = ET.parse(report).getroot()
        name = suite.attrib["name"]
        if any(int(suite.attrib.get(k, 0)) for k in ("failures", "errors", "skipped")):
            raise ValueError(f"Tests en échec, erreur ou ignorés : {name}")
        count = int(suite.attrib["tests"])
        tests += count
        if name in D2_TESTS:
            d2_tests += count
            seen.add(name)
    if seen != D2_TESTS or d2_tests == 0:
        raise ValueError("La suite D2 n'a pas été exécutée entièrement.")
    digest = hashlib.sha256()
    for name in sorted(sources):
        digest.update(name.encode("utf-8") + b"\0" + (ROOT / name).read_bytes().replace(b"\r\n", b"\n"))
    return {
        "measured_at_utc": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "git_head": subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT, text=True).strip(),
        "working_tree_dirty": bool(subprocess.check_output(["git", "status", "--porcelain"], cwd=ROOT)),
        "d2_sources_sha256": digest.hexdigest(),
        "sources": sources,
        "tests_total": tests,
        "tests_suites_d2": d2_tests,
        "suites_d2": sorted(seen),
        "checkstyle": {"files": len(checked), "violations": violations},
        "coverage_d2": totals,
        "coverage_moteur_d2": counters(moteur),
        "report_hashes": {name: hashlib.sha256((target / name).read_bytes()).hexdigest() for name in (
            "site/jacoco-d2/jacoco.xml", "checkstyle-result.xml")},
    }


def write(result, directory):
    directory.mkdir(parents=True, exist_ok=True)
    (directory / "r2-d2.json").write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    rows = []
    for label, key in (("D2 complet", "coverage_d2"), ("Moteur D2", "coverage_moteur_d2")):
        for kind in ("LINE", "BRANCH"):
            c = result[key][kind]
            total = c["covered"] + c["missed"]
            rows.append(f'| {label} | {kind} | {c["covered"]}/{total} | {ratio(c)} % |')
    content = (
        "# Mesures D2 — sources courantes R2 et R3\n\n"
        f'Mesure UTC : {result["measured_at_utc"]}. HEAD : `{result["git_head"]}`. '
        f'Arbre modifié : {result["working_tree_dirty"]}. Cette mesure décrit les sources locales, pas un succès GitHub Actions.\n\n'
        f'Empreinte SHA-256 des sources D2 : `{result["d2_sources_sha256"]}`.\n\n'
        f'{result["tests_total"]} tests réussis au total, dont {result["tests_suites_d2"]} dans '
        f'{len(result["suites_d2"])} suites D2 (R2 et D2-B/R3). Zéro échec, erreur ou test ignoré.\n\n'
        'Les noms de fichiers r2-d2.* sont conservés pour les appels CI existants ; les mesures portent sur les sources courantes.\n\n'
        '| Périmètre | Compteur JaCoCo | Couvert/total | Taux |\n| --- | --- | --- | --- |\n'
        + "\n".join(rows)
        + f'\n\nCheckstyle : {result["checkstyle"]["files"]} fichiers D2, zéro violation des règles configurées. '
        'Ce résultat ne constitue pas une note de qualité globale, une certification de sécurité ou une mesure frontend.\n\n'
        'Périmètre : toutes les sources Java D2 listées dans `config/qualite/d2-sources.txt`, y compris API, '
        'persistance, configuration et adaptateurs de démonstration. Le démarrage commun et les sources des autres membres sont exclus '
        'du bilan individuel. Le rapport JaCoCo commun reste disponible séparément. Aucun seuil de couverture collectif n’est inventé.\n\n'
        'Reproduire : construire le frontend, puis `sh backend/mvnw -B -ntp -f backend/pom.xml clean verify` '
        'et `python scripts/qualite/rapport_r2.py`. Les rapports HTML/XML complets sont dans `backend/target/site/` ; '
        'les empreintes des rapports sources figurent dans le JSON associé.\n'
    )
    (directory / "r2-d2.md").write_text(content, encoding="utf-8")
    (directory / "couverture-d2.svg").write_text(badge(
        "JaCoCo D2 · mesure locale", f'{ratio(result["coverage_d2"]["LINE"])} % lignes', "#286851"), encoding="utf-8")
    (directory / "qualite-d2.svg").write_text(badge(
        "Checkstyle D2 · local", "0 violation", "#286851"), encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--target", type=Path, default=ROOT / "backend/target")
    parser.add_argument("--evidence-dir", type=Path)
    args = parser.parse_args()
    try:
        result = collect(args.target)
        write(result, args.target)
        if args.evidence_dir:
            write(result, args.evidence_dir)
        print(f'{result["tests_total"]} tests ; D2 : {ratio(result["coverage_d2"]["LINE"])} % lignes, '
              f'{ratio(result["coverage_d2"]["BRANCH"])} % branches ; Checkstyle : 0 violation.')
    except (OSError, ValueError, ET.ParseError, KeyError) as error:
        parser.exit(1, f"Mesure D2 refusée : {error}\n")


if __name__ == "__main__":
    main()
