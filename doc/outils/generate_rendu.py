"""Prépare les rendus documentaires R1/R2 et conserve leur provenance."""

from argparse import ArgumentParser
from datetime import datetime, timezone
from hashlib import sha256
from pathlib import Path
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile

from generate_release import source_commit, validate_member, worktree_is_dirty


ROOT = Path(__file__).resolve().parents[1]
OWNER = 'mindcrime-rendus-v1'
CONFIG = {
    'R1': ('R1-lancement', 'v0.0.1', 'dossier.md', 4),
    'R2': ('R2-premieres-fonctionnalites', 'v0.1.0', 'rapport-collectif-r2.md', 22),
}


def digest(path):
    return sha256(path.read_bytes()).hexdigest()


def check_destination(destination, update):
    if not destination.exists():
        return
    if not update:
        raise ValueError(f'Rendu déjà présent : {destination}. Utiliser --actualiser pour une préparation locale.')
    manifest_path = destination / 'manifest.json'
    if not manifest_path.is_file():
        raise ValueError(f'Dossier non reconnu, aucun remplacement : {destination}')
    manifest = json.loads(manifest_path.read_text())
    if manifest.get('generateur') != OWNER:
        raise ValueError('Ce dossier ne provient pas du générateur de rendus.')
    expected = manifest['fichiers']
    actual = {str(p.relative_to(destination)) for p in destination.rglob('*') if p.is_file()}
    if actual != set(expected) | {'manifest.json'}:
        raise ValueError('Des fichiers ont été ajoutés ou retirés du rendu ; les préserver avant actualisation.')
    for relative, fingerprint in expected.items():
        if digest(destination / relative) != fingerprint:
            raise ValueError(f'Modification manuelle détectée, fichier préservé : {relative}')


def rebase_markdown(source, source_path, target, destination, mapping):
    def replace(match):
        label, link = match.groups()
        if re.match(r'(?:[a-zA-Z][a-zA-Z0-9+.-]*:|/|#)', link):
            return match.group(0)
        path, separator, anchor = link.partition('#')
        resolved = (source_path.parent / path).resolve()
        mapped = destination / mapping[resolved] if resolved in mapping else resolved
        relative = Path(os.path.relpath(mapped, (destination / target).parent)).as_posix()
        return f'{label}({relative}{separator}{anchor})'
    rebased = re.sub(r'(\[[^\]\n]+\])\(([^()\s]+)\)', replace, source)
    return '\n'.join(line.rstrip() for line in rebased.splitlines()) + '\n'


def generate(rendu, destination, update=False):
    folder, version, report_name, pages = CONFIG[rendu]
    check_destination(destination, update)
    dirty = worktree_is_dirty()
    catalogue = json.loads((ROOT / 'rendus/catalogue.json').read_text())
    livraison = next(item for item in catalogue['rendus'] if item['id'] == rendu)
    render_sources = {name: digest(ROOT / 'outils' / name)
                      for name in ('generate_pdf.py', 'ia_radars.py', 'assemble_pdf.py')}
    source = ROOT / 'equipe' / report_name
    if not source.is_file():
        raise FileNotFoundError(source)
    mapping = {source.resolve(): Path('rapport.md')}
    catalog = json.loads((ROOT / 'membres/index.json').read_text())['membres']
    if rendu == 'R1':
        for name in ('part-ia.json', 'part-ia.svg'):
            mapping[(ROOT / 'equipe' / name).resolve()] = Path('usage-ia') / name
        mapping[(ROOT / 'equipe/dossier.pdf').resolve()] = Path('rapport.pdf')
    else:
        for member in catalog:
            member_root = ROOT / 'membres' / member['dossier']
            data = json.loads((member_root / 'part-ia.json').read_text(encoding='utf-8-sig'))
            validate_member(member, data, version)
            for path in member_root.rglob('*'):
                if not path.is_file():
                    continue
                relative = path.relative_to(member_root)
                if relative == Path('part-ia.json'):
                    target = Path('usage-ia/bilans-individuels') / f"{member['id']}.json"
                elif relative.parts[0] == 'preuves':
                    target = Path('preuves') / member['id'] / Path(*relative.parts[1:])
                else:
                    target = Path('contributions') / member['id'] / relative
                mapping[path.resolve()] = target
        for path in (ROOT / 'equipe').glob('*.md'):
            if path.name not in ('dossier.md', report_name):
                mapping[path.resolve()] = Path('references') / path.name
        for path in (ROOT / 'equipe/preuves').rglob('*'):
            if path.is_file():
                mapping[path.resolve()] = Path('preuves/equipe') / path.relative_to(ROOT / 'equipe/preuves')

    capture_manifest = ROOT / 'equipe/CAPTURES_R2.json'
    if rendu == 'R2' and capture_manifest.is_file():
        mapping[capture_manifest.resolve()] = Path('references/CAPTURES_R2.json')
    assembly_source = ROOT / 'equipe/assemblage-r2.json'
    assembly = None
    if rendu == 'R2' and assembly_source.is_file():
        assembly = json.loads(assembly_source.read_text())
        for item in assembly['remplacements']:
            item['fichier'] = mapping[(ROOT / item['fichier']).resolve()].as_posix()
        if assembly.get('annexe'):
            annex = assembly['annexe']
            annex['fichier'] = mapping[(ROOT / annex['fichier']).resolve()].as_posix()
        mapping[assembly_source.resolve()] = Path('references/assemblage-r2.json')

    destination.parent.mkdir(parents=True, exist_ok=True)
    temporary = Path(tempfile.mkdtemp(prefix=f'.{folder}-', dir=destination.parent))
    commit = source_commit()
    source_hashes = {}
    try:
        for path, target in mapping.items():
            output = temporary / target
            output.parent.mkdir(parents=True, exist_ok=True)
            if assembly is not None and path == assembly_source.resolve():
                output.write_text(json.dumps(assembly, ensure_ascii=False, indent=2) + '\n')
            elif path.suffix == '.md':
                output.write_text(rebase_markdown(path.read_text(encoding='utf-8-sig'), path,
                                                 target, destination, mapping), encoding='utf-8')
            else:
                shutil.copy2(path, output)
            source_hashes[str(path.relative_to(ROOT))] = digest(path)
        if rendu == 'R2':
            report = temporary / 'rapport.md'
            text = report.read_text().replace(
                '![Répartition collective IA et équipe](../../equipe/rapport-collectif-r2-ia-equipe.svg)',
                '![Répartition collective IA et équipe](usage-ia/araignee-collective.svg)',
            )
            report.write_text(text)
            if '<!-- page-pdf ' in text and assembly is None:
                raise ValueError('Des pages PDF sont annoncées sans configuration d’assemblage.')
            inputs = [Path('rapport.md'), *[path.relative_to(temporary) for path in
                      sorted((temporary / 'usage-ia/bilans-individuels').glob('*.json'))]]
            if assembly is not None:
                inputs += [Path('references/assemblage-r2.json')]
                inputs += [Path(item['fichier']) for item in assembly['remplacements']]
                if assembly.get('annexe'):
                    inputs.append(Path(assembly['annexe']['fichier']))
            for link in re.findall(r'!\[[^\]\n]*\]\(([^()\s]+)\)', text):
                if re.match(r'(?:[a-zA-Z][a-zA-Z0-9+.-]*:|/)', link):
                    continue
                asset = (temporary / link).resolve()
                if asset.is_relative_to(temporary.resolve()) and asset.is_file():
                    inputs.append(asset.relative_to(temporary))
            previous = json.loads((destination / 'manifest.json').read_text()) if destination.exists() else {}
            unchanged = (destination.is_dir() and
                         all((destination / path).is_file() and
                             digest(temporary / path) == digest(destination / path) for path in inputs) and
                         previous.get('rendu_pdf_outils', render_sources) == render_sources)
            if unchanged:
                shutil.copy2(destination / 'rapport.pdf', temporary / 'rapport.pdf')
                shutil.copy2(destination / 'usage-ia/araignee-collective.svg',
                             temporary / 'usage-ia/araignee-collective.svg')
                print('PDF R2 de référence conservé : contenu et données inchangés.')
            else:
                subprocess.run([
                    sys.executable, '-B', str(ROOT / 'outils/generate_pdf.py'),
                    '--source', str(report), '--output', str(temporary / 'rapport.pdf'),
                    '--expected-pages', str(pages), '--label', 'RAPPORT COLLECTIF R2 / 1 DECEMBRE 2026',
                    '--title', 'MINDCRIME — Rapport collectif R2',
                ], check=True)
                if assembly is not None:
                    from assemble_pdf import assemble
                    assemble(temporary / 'rapport.pdf', temporary / 'references/assemblage-r2.json',
                             temporary, text)
        readme = [f'# {rendu} — {"Lancement" if rendu == "R1" else "Premières fonctionnalités"}', '',
                  '[Rapport PDF](rapport.pdf) · [Rapport Markdown](rapport.md)', '',
                  f'Version pédagogique visée : `{version}`. Repère de livraison : `{livraison["tag"]}`.', '',
                  f'[Release principale]({livraison["release_url"]}) · [Commit du rendu](https://github.com/salahbekkaripro/MINDCRIME/commit/{livraison["commit"]})', '',
                  f'Commit de base de cet assemblage documentaire : `{commit}`.', '',
                  'Dossier documentaire préparé localement. Aucun dépôt de devoir, tag, release GitHub ou déploiement ne résulte de sa génération.', '']
        readme += ['Un seul PDF collectif est le document de référence de ce rendu.', '', '## Correctifs rattachés', '']
        if livraison.get('dernier_correctif'):
            readme += [f"Correctif documentaire courant : `{livraison['dernier_correctif']}`.", '']
        readme += [f'- [{patch["tag"]} — {patch["titre"]}]({patch["url"]})' for patch in livraison['patchs']]
        readme += ['', 'Ces correctifs ne constituent pas de nouveaux rendus universitaires.', '', '## Contenu', '']
        if rendu == 'R1':
            readme += ['Copie du PDF R1 historique de quatre pages, conservée octet pour octet. Les liens de la copie Markdown sont adaptés au rangement.', '',
                       '[Bilan IA historique](usage-ia/part-ia.json) · [Araignée R1](usage-ia/part-ia.svg)', '',
                       'Les originaux restent dans `doc/equipe/` ; aucun tag historique n’est déplacé.']
        else:
            readme += ['- [Araignée collective IA/équipe](usage-ia/araignee-collective.svg)',
                       '- [Bilans individuels IA](usage-ia/bilans-individuels/)',
                       '- [Preuves disponibles](preuves/README.md)',
                       '- [Documents de référence](references/)', '']
            readme += [f"- [{member['id']} — {member['nom']}](contributions/{member['id']}/dossier.md)" for member in catalog]
            readme += ['', 'Les contributions individuelles sont des copies de leurs dossiers sources, avec leurs états historiques. Le rapport collectif distingue les raccordements ultérieurs et leurs limites.']
            if assembly is not None:
                readme += ['', 'Les pages D1 (2 à 4), D2 (5 à 7) et D4 (11 à 13) proviennent des PDF transmis. '
                           'La page 6 de D2 retire deux commentaires de brouillon sur demande de l’utilisateur ; les originaux sont conservés. '
                           'Le Markdown les présente en aperçus avec un lien vers leurs PDF sources. '
                           '[Provenance et assemblage](references/ASSEMBLAGE_R2.md).']
                if assembly.get('annexe'):
                    readme += ['', 'Le PDF comprend 22 pages principales et les sept diagrammes de classes '
                               'de Melissa en annexe A1 à A7, soit 29 pages. '
                               '[Lire les diagrammes](references/DIAGRAMMES_R2.md).']
            proof_readme = temporary / 'preuves/README.md'
            proof_readme.parent.mkdir(parents=True, exist_ok=True)
            proofs = sorted(p.relative_to(proof_readme.parent) for p in proof_readme.parent.rglob('*') if p.is_file())
            proof_readme.write_text('# Preuves disponibles\n\nCopies des pièces déjà présentes dans les contributions ; aucun test relancé pour cet assemblage.\n\n' +
                                    '\n'.join(f'- [{path.as_posix()}]({path.as_posix()})' for path in proofs) + '\n')
        readme += ['', '## Régénération', '',
                   f'Corriger les sources dans `doc/equipe/` ou `doc/membres/`, puis exécuter `make -C doc rendu-{rendu.lower()}`.', '',
                   'Ne pas modifier cette copie à la main. Une actualisation refuse d’écraser des fichiers générés qui auraient été modifiés ou complétés manuellement.', '',
                   'La génération et le rangement sont réalisés avec Codex sur demande de l’utilisateur. Le manifeste conserve les empreintes des sources et des copies ; il ne constitue pas une revue humaine.']
        (temporary / 'README.md').write_text('\n'.join(readme) + '\n')
        source_hashes['rendus/catalogue.json'] = digest(ROOT / 'rendus/catalogue.json')
        manifest = {
            'generateur': OWNER, 'rendu': rendu, 'version': version, 'commit_base': commit,
            'repere_livraison': livraison['tag'], 'commit_rendu': livraison['commit'],
            'patchs': [item['tag'] for item in livraison['patchs']],
            'rendu_pdf_outils': render_sources if rendu == 'R2' else {},
            **({'assemblage_pdf': assembly} if assembly is not None else {}),
            'modifications_locales': dirty, 'genere_le': datetime.now(timezone.utc).isoformat(),
            'sources_sha256': source_hashes,
            'fichiers': {str(path.relative_to(temporary)): digest(path)
                         for path in sorted(temporary.rglob('*')) if path.is_file()},
        }
        (temporary / 'manifest.json').write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + '\n')
        if destination.exists():
            check_destination(destination, update)
            backup = temporary.with_name(temporary.name + '-precedent')
            destination.rename(backup)
            try:
                temporary.rename(destination)
            except Exception:
                backup.rename(destination)
                raise
            shutil.rmtree(backup)
        else:
            temporary.rename(destination)
    finally:
        if temporary.exists():
            shutil.rmtree(temporary)
    print(f'{rendu} préparé : {destination}')


def main():
    parser = ArgumentParser(description='Regroupe les rapports et annexes par rendu, sans publication.')
    parser.add_argument('rendu', choices=CONFIG)
    parser.add_argument('--actualiser', action='store_true', help='Actualiser uniquement une copie générée intacte.')
    parser.add_argument('--output', type=Path)
    args = parser.parse_args()
    destination = args.output or ROOT / 'rendus' / CONFIG[args.rendu][0]
    generate(args.rendu, destination.resolve(), args.actualiser)


if __name__ == '__main__':
    main()
