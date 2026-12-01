"""Insère les pages PDF transmises par les membres, sans les recomposer."""

from hashlib import sha256
from pathlib import Path
import json
import re

from pypdf import PdfReader, PdfWriter


def assemble(base, specification, root, markdown):
    config = json.loads(specification.read_text())
    sections = markdown.split('<!-- pagebreak -->')
    reader = PdfReader(base)
    if config['version'] != 1 or len(reader.pages) != config['pages'] or len(sections) != config['pages']:
        raise ValueError('Pagination incompatible avec les pages PDF transmises.')
    replacements = {}
    expected_markers = set()
    members = set()
    for item in config['remplacements']:
        member = item['membre']
        if not re.fullmatch(r'D[1-5]', member) or member in members:
            raise ValueError(f'Membre invalide ou répété : {member}')
        members.add(member)
        source = (root / item['fichier']).resolve()
        if not source.is_relative_to(root.resolve()):
            raise ValueError('PDF transmis situé hors du dossier de rendu.')
        if sha256(source.read_bytes()).hexdigest() != item['sha256']:
            raise ValueError(f'Empreinte du PDF transmis incorrecte : {member}')
        excerpt = PdfReader(source)
        destinations = item['pages_destination']
        if len(excerpt.pages) != len(destinations):
            raise ValueError(f'Nombre de pages incorrect pour {member}.')
        for index, destination in enumerate(destinations):
            if not isinstance(destination, int) or not 1 <= destination <= len(reader.pages):
                raise ValueError(f'Page de destination invalide : {destination}')
            marker = f'<!-- page-pdf {member}:{index + 1} -->'
            if destination in replacements or sections[destination - 1].count(marker) != 1:
                raise ValueError(f'Emplacement absent ou ambigu pour {member}, page {destination}.')
            expected_markers.add(marker)
            page = excerpt.pages[index]
            current = reader.pages[destination - 1]
            if (page.rotation != current.rotation or
                    any(abs(float(a) - float(b)) > 0.1
                        for box in ('mediabox', 'cropbox')
                        for a, b in zip(getattr(page, box), getattr(current, box)))):
                raise ValueError(f'Format de page incompatible : {member}, page {destination}.')
            replacements[destination] = page
    actual_markers = re.findall(r'<!-- page-pdf [^>]+ -->', markdown)
    if set(actual_markers) != expected_markers or len(actual_markers) != len(expected_markers):
        raise ValueError('Des pages PDF annoncées dans le Markdown ne sont pas assemblées.')
    if not replacements:
        raise ValueError('Aucune page PDF transmise à assembler.')
    writer = PdfWriter()
    for number, page in enumerate(reader.pages, 1):
        writer.add_page(replacements.get(number, page))
    if config.get('annexe'):
        annex = config['annexe']
        source = (root / annex['fichier']).resolve()
        if not source.is_relative_to(root.resolve()):
            raise ValueError('Annexe PDF située hors du dossier de rendu.')
        if sha256(source.read_bytes()).hexdigest() != annex['sha256']:
            raise ValueError('Empreinte de l’annexe PDF incorrecte.')
        appendix = PdfReader(source)
        if len(appendix.pages) != annex['pages']:
            raise ValueError('Nombre de pages incorrect pour l’annexe.')
        for page in appendix.pages:
            writer.add_page(page)
    if reader.metadata:
        writer.add_metadata({key: value for key, value in reader.metadata.items() if isinstance(value, str)})
    temporary = base.with_suffix('.assemble.pdf')
    try:
        with temporary.open('wb') as stream:
            writer.write(stream)
        temporary.replace(base)
    finally:
        temporary.unlink(missing_ok=True)
    print('Pages PDF transmises insérées sans recomposition : ' + ', '.join(map(str, sorted(replacements))))
    if config.get('annexe'):
        print(f"Annexe ajoutée : {config['annexe']['pages']} pages ; {len(writer.pages)} pages au total.")
