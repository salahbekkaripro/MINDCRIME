"""Construit le site GitHub Pages et les lecteurs HTML des rendus."""

from argparse import ArgumentParser
from html import escape
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import quote, unquote, urlsplit
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile

import markdown
from markdown.extensions.toc import slugify


ROOT = Path(__file__).resolve().parents[1]
SITE = ROOT / 'site'
RENDUS = ROOT / 'doc/rendus'
REPO = 'https://github.com/salahbekkaripro/MINDCRIME'
sys.path.insert(0, str(ROOT / 'doc/outils'))
from ia_radars import collective_values


def html_target(path):
    return path.with_name('index.html') if path.name == 'README.md' else path.with_suffix('.html')


def relative(path, parent):
    return Path(os.path.relpath(path, parent)).as_posix()


def rewrite_links(text, source, target, output):
    def replace(match):
        label, link = match.groups()
        if re.match(r'(?:[a-zA-Z][a-zA-Z0-9+.-]*:|/|#)', link):
            return match.group(0)
        path, sep, fragment = link.partition('#')
        resolved = (source.parent / unquote(path)).resolve()
        if resolved.is_relative_to(RENDUS):
            mapped = output / 'rendus' / resolved.relative_to(RENDUS)
            if resolved.suffix == '.md':
                mapped = html_target(mapped)
                # Les liens GitHub peuvent conserver accents et doubles tirets.
                if fragment:
                    fragment = slugify(unquote(fragment), '-')
            elif resolved.is_dir():
                mapped /= 'index.html'
            href = relative(mapped, target.parent)
        elif resolved.is_relative_to(ROOT):
            kind = 'tree' if resolved.is_dir() else 'blob'
            href = f'{REPO}/{kind}/main/{quote(resolved.relative_to(ROOT).as_posix())}'
        else:
            raise ValueError(f'Lien hors dépôt dans {source}: {link}')
        return f'{label}({href}{sep}{fragment})'
    return re.sub(r'(\[[^\]\n]+\])\(([^()\s]+)\)', replace, text)


def reader(title, body, toc, target, output, download=None):
    home = relative(output / 'index.html', target.parent)
    css = relative(output / 'assets/site.css', target.parent)
    icon = relative(output / 'assets/favicon.svg', target.parent)
    source_link = f'<p class="source-download"><a href="{escape(download)}">Télécharger la source Markdown</a></p>' if download else ''
    return f'''<!doctype html><html lang="fr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{escape(title)} — MINDCRIME</title><meta name="description" content="Documentation du projet MINDCRIME, M1 MIAGE Paris Nanterre.">
<link rel="icon" href="{icon}" type="image/svg+xml"><link rel="stylesheet" href="{css}"></head>
<body><a class="skip-link" href="#document">Aller au document</a><header class="doc-header"><a class="brand" href="{home}">MINDCRIME</a><a href="{home}#rendus">Retour aux rendus</a></header>
<div class="doc-layout"><aside class="doc-sidebar" aria-label="Sommaire du document"><a href="{home}#rendus">Projet et rendus</a>{toc}</aside>
<main class="document" id="document">{source_link}{body}</main></div></body></html>'''


class Links(HTMLParser):
    def __init__(self):
        super().__init__()
        self.links = []
        self.ids = set()

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if 'id' in attrs:
            self.ids.add(attrs['id'])
        for key in ('href', 'src'):
            if key in attrs:
                self.links.append(attrs[key])


def check_links(output):
    pages = {}
    for path in output.rglob('*.html'):
        parser = Links()
        parser.feed(path.read_text())
        pages[path.resolve()] = parser
    errors = []
    for path, parser in pages.items():
        for link in parser.links:
            parsed = urlsplit(link)
            if parsed.scheme or parsed.netloc:
                continue
            destination = (path.parent / unquote(parsed.path)).resolve() if parsed.path else path
            if destination.is_dir():
                destination /= 'index.html'
            if not destination.is_relative_to(output) or not destination.is_file():
                errors.append(f'{path.relative_to(output)} : {link}')
            elif parsed.fragment and destination in pages and unquote(parsed.fragment) not in pages[destination].ids:
                errors.append(f'Ancre absente : {path.relative_to(output)} : {link}')
    if errors:
        raise ValueError('\n'.join(errors))
    return len(pages)


def build(destination):
    if destination.exists() and not (destination / '.mindcrime-build').is_file():
        raise ValueError(f'Dossier non reconnu, aucun écrasement : {destination}')
    destination.parent.mkdir(parents=True, exist_ok=True)
    output = Path(tempfile.mkdtemp(prefix='.mindcrime-site-', dir=destination.parent))
    try:
        shutil.copytree(RENDUS, output / 'rendus')
        (output / 'assets').mkdir()
        for name in ('site.css', 'site.js', 'favicon.svg'):
            shutil.copy2(SITE / name, output / 'assets' / name)
        catalog = json.loads((ROOT / 'doc/membres/index.json').read_text())['membres']
        content = json.loads((SITE / 'content.json').read_text())
        members = []
        for member in catalog:
            entry = content[member['id']]
            members.append(f'''<details class="member"><summary><span class="member-id">{escape(member['id'])}</span><span class="member-name">{escape(member['nom'])}</span><span class="member-domain">{escape(entry['domaine'])}</span><span class="member-chevron" aria-hidden="true"></span></summary>
<div class="member-body"><h3>{escape(entry['titre'])}</h3><span class="algorithm">{escape(entry['algorithme'])}</span><p>{escape(entry['description'])}</p><p>{escape(entry['livraison'])}</p>
<div class="member-links"><a href="rendus/R2-premieres-fonctionnalites/contributions/{member['id']}/dossier.html">Lire la contribution</a><a href="https://github.com/{escape(member['github'])}">Profil GitHub</a></div></div></details>''')
        rows = []
        values = collective_values(RENDUS / 'R2-premieres-fonctionnalites/usage-ia/bilans-individuels')
        def percentage(value):
            return 'NR' if value is None else f"{value:.2f}".rstrip('0').rstrip('.').replace('.', ',') + ' %'
        for row in values:
            rows.append(f"<tr><th scope=\"row\">{escape(row['nom'])}</th><td>{percentage(row['ia'])}</td><td>{percentage(row['equipe'])}</td><td>{row['renseignes']}/{row['total']}</td></tr>")
        releases = []
        delivery_catalog = json.loads((RENDUS / 'catalogue.json').read_text())
        latest = delivery_catalog['rendus'][-1]
        for item in delivery_catalog['rendus']:
            pdf_path = 'rendus/' + item['pdf']
            folder = 'rendus/' + item['dossier']
            source_pdf = item.get('pdf_source')
            read_link = f'<a class="text-link" href="{escape(folder)}/rapport.html">Lire en ligne</a>'
            if source_pdf:
                pdf_destination = output / pdf_path
                pdf_destination.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(ROOT / source_pdf, pdf_destination)
                read_link = ''
            patches = ''.join(f'<li><a href="{escape(patch["url"])}">{escape(patch["tag"])} — {escape(patch["titre"])}</a></li>'
                              for patch in item['patchs'])
            featured = ' featured' if item is latest else ''
            patch_list = f'<div class="release-patches"><strong>Correctifs de ce rendu</strong><ul>{patches}</ul></div>' if patches else ''
            releases.append(f'''<article class="release-card{featured}" data-rendu="{escape(item['id'])}">
<span class="release-label">{escape(item['id'])} · Release principale</span><h3>{escape(item['titre'])}</h3>
<p>{escape(item['resume'])}</p><p class="release-meta">{escape(item['date_document'])} · {item['pages']} pages · repère {escape(item['tag'])}</p>
<div class="actions"><a class="button primary" href="{escape(pdf_path)}">Rapport PDF</a>{read_link}</div>
<p class="release-main-link"><a href="{escape(item['release_url'])}">Release principale et téléchargements</a></p>
{patch_list}</article>''')
        commit = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip()
        home = (SITE / 'index.html').read_text()
        for key, value in {'MEMBERS': '\n'.join(members), 'RADAR_ROWS': '\n'.join(rows),
                           'RENDUS': '\n'.join(releases), 'BUILD_SHA': commit[:7],
                           'LATEST_PDF': escape('rendus/' + latest['pdf'])}.items():
            home = home.replace('{{' + key + '}}', value)
        if re.search(r'\{\{\w+\}\}', home):
            raise ValueError('Variable non remplacée dans la page principale.')
        (output / 'index.html').write_text(home)
        for source in RENDUS.rglob('*.md'):
            target = html_target(output / 'rendus' / source.relative_to(RENDUS))
            engine = markdown.Markdown(extensions=['tables', 'fenced_code', 'toc', 'sane_lists'])
            body = engine.convert(rewrite_links(source.read_text(encoding='utf-8-sig'), source, target, output))
            title = next((line.lstrip('# ').strip() for line in source.read_text(encoding='utf-8-sig').splitlines() if line.startswith('# ')), source.stem)
            target.write_text(reader(title, body, engine.toc, target, output, source.name))
        for folder in [output / 'rendus', *sorted((output / 'rendus').rglob('*'))]:
            if not folder.is_dir() or (folder / 'index.html').exists():
                continue
            files = sorted(folder.iterdir(), key=lambda p: (not p.is_dir(), p.name))
            items = ''.join(f'<li><a href="{quote(p.name) + "/index.html" if p.is_dir() else quote(p.name)}">{escape(p.name)}</a></li>' for p in files if p.suffix != '.md')
            target = folder / 'index.html'
            target.write_text(reader(folder.name, f'<h1>{escape(folder.name)}</h1><ul>{items}</ul>', '', target, output))
        (output / '.nojekyll').touch()
        (output / '.mindcrime-build').write_text('Généré par site/build.py\n')
        count = check_links(output.resolve())
        if destination.exists():
            shutil.rmtree(destination)
        output.rename(destination)
    finally:
        if output.exists():
            shutil.rmtree(output)
    print(f'Site construit : {destination} — {count} pages HTML ; liens, ressources et ancres vérifiés.')


if __name__ == '__main__':
    parser = ArgumentParser(description='Construit la documentation statique pour GitHub Pages.')
    parser.add_argument('--output', type=Path, default=SITE / 'dist')
    args = parser.parse_args()
    build(args.output.resolve())
