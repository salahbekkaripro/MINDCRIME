"""Araignée collective issue des estimations individuelles renseignées."""

from pathlib import Path
import json
import math
from statistics import fmean

from reportlab.graphics.shapes import Circle, Drawing, Line, Polygon, Rect, String
from reportlab.lib import colors


DOC_ROOT = Path(__file__).resolve().parents[1]
AXES = ['Code', 'Tests', 'CI/CD', 'Rédaction', 'Débogage', 'Validation',
        'Algorithmique', 'Spécification', 'Conception', 'Idéation']
IA = colors.HexColor('#008f95')
TEAM = colors.HexColor('#7952c7')
INK = colors.HexColor('#18364e')
MUTED = colors.HexColor('#607187')


def collective_values(data_dir=None):
    """Moyenne non pondérée par axe ; null exclu, zéro explicite conservé."""
    if data_dir is None:
        catalog = json.loads((DOC_ROOT / 'membres/index.json').read_text())['membres']
        files = [DOC_ROOT / 'membres' / member['dossier'] / 'part-ia.json' for member in catalog]
    else:
        files = sorted(data_dir.glob('D*.json'))
        if not files:
            raise ValueError('Aucun bilan individuel dans le rendu.')
    declarations = []
    for path in files:
        data = json.loads(path.read_text(encoding='utf-8-sig'))
        member = data['membre']
        if [axis['nom'] for axis in data['axes']] != AXES:
            raise ValueError(f"{member['id']} : les dix axes communs doivent être conservés.")
        values = [axis['ia'] for axis in data['axes']]
        if any(value is not None and (type(value) not in (int, float) or not 0 <= value <= 100)
               for value in values):
            raise ValueError(f"{member['id']} : pourcentage invalide.")
        declarations.append(values)
    rows = []
    for index, name in enumerate(AXES):
        values = [member[index] for member in declarations if member[index] is not None]
        mean = fmean(values) if values else None
        rows.append({'nom': name, 'ia': mean, 'equipe': None if mean is None else 100 - mean,
                     'renseignes': len(values), 'total': len(files)})
    return rows


def collective_comparison(width=511.2756, data_dir=None):
    """Deux courbes ; effectif par axe visible et axes absents interrompus."""
    return _comparison(collective_values(data_dir), width, title="Équipe MINDCRIME — moyenne des cinq bilans")


def individual_comparison(data_path, width=511.2756):
    """Bilan individuel, avec les mêmes axes et la même échelle que le collectif."""
    data = json.loads(Path(data_path).read_text(encoding='utf-8-sig'))
    if [axis['nom'] for axis in data['axes']] != AXES:
        raise ValueError('Les dix axes communs doivent être conservés.')
    rows = []
    for axis in data['axes']:
        value = axis['ia']
        if value is not None and (type(value) not in (int, float) or not 0 <= value <= 100):
            raise ValueError('Pourcentage individuel invalide.')
        rows.append({'nom': axis['nom'], 'ia': value,
                     'equipe': None if value is None else 100 - value,
                     'renseignes': int(value is not None), 'total': 1})
    return _comparison(rows, width, individual=True,
                       title=f"{data['membre']['id']} — {data['membre']['nom']}")


def _comparison(rows, width, individual=False, title=None):
    drawing = Drawing(width, 300)
    drawing.add(Rect(1, 33, width - 2, 252, rx=12, ry=12,
                     fillColor=colors.HexColor('#f7f9fc'),
                     strokeColor=colors.HexColor('#dce5ee'), strokeWidth=.6))

    def label(x, y, text, size=8.5, color=INK, anchor='start', bold=False):
        drawing.add(String(x, y, text, fontName='Helvetica-Bold' if bold else 'Helvetica',
                           fontSize=size, fillColor=color, textAnchor=anchor))

    if title:
        label(width / 2, 289, title, size=9.5, anchor='middle', bold=True)

    cx, cy, radius = width / 2, 155, 86

    def point(index, value, r=radius):
        angle = math.pi / 2 - index * 2 * math.pi / len(AXES)
        return cx + r * value / 100 * math.cos(angle), cy + r * value / 100 * math.sin(angle)

    for level in (25, 50, 75, 100):
        points = [coordinate for i in range(len(AXES)) for coordinate in point(i, level)]
        drawing.add(Polygon(points, fillColor=None, strokeColor=colors.HexColor('#d3deea'),
                            strokeWidth=.65))
        label(cx + 4, cy + radius * level / 100 + 2, f'{level} %', size=6.3, color=MUTED)
    for i, row in enumerate(rows):
        x, y = point(i, 100)
        drawing.add(Line(cx, cy, x, y, strokeColor=colors.HexColor('#dae3ed'), strokeWidth=.5))
        lx, ly = point(i, 100, r=112)
        anchor = 'start' if lx > cx + 4 else 'end' if lx < cx - 4 else 'middle'
        detail = ('N/R' if row['ia'] is None else f"{row['ia']:g} %") if individual else f"{row['renseignes']}/{row['total']}"
        label(lx, ly - 2, f"{row['nom']} ({detail})", color=MUTED, anchor=anchor)

    for key, color in [('ia', IA), ('equipe', TEAM)]:
        team = key == 'equipe'
        values = [row[key] for row in rows]
        if all(value is not None for value in values):
            points = [coordinate for i, value in enumerate(values) for coordinate in point(i, value)]
            drawing.add(Polygon(points, fillColor=colors.Color(color.red, color.green, color.blue, alpha=.10),
                                strokeColor=None))
        for i, value in enumerate(values):
            if value is None:
                continue
            x, y = point(i, value)
            next_index = (i + 1) % len(values)
            if values[next_index] is not None:
                nx, ny = point(next_index, values[next_index])
                drawing.add(Line(x, y, nx, ny, strokeColor=color, strokeWidth=2.1,
                                 strokeDashArray=[5, 3] if team else None))
            if team:
                drawing.add(Rect(x - 3, y - 3, 6, 6, fillColor=colors.white,
                                 strokeColor=color, strokeWidth=1.3))
            else:
                drawing.add(Circle(x, y, 3, fillColor=color, strokeColor=colors.white, strokeWidth=.8))
    legends = [(43, IA, 'IA estimée' if individual else 'IA moyenne estimée'),
               (270, TEAM, 'Complément à 100 %' if individual else 'Équipe : complément à 100 %')]
    for x, color, title in legends:
        team = color == TEAM
        drawing.add(Line(x, 15, x + 23, 15, strokeColor=color, strokeWidth=2.6,
                         strokeDashArray=[5, 3] if team else None))
        if team:
            drawing.add(Rect(x + 8.5, 12, 6, 6, fillColor=colors.white, strokeColor=color, strokeWidth=1.3))
        else:
            drawing.add(Circle(x + 11.5, 15, 3, fillColor=color, strokeColor=colors.white, strokeWidth=.8))
        label(x + 30, 12, title, size=8.2, bold=True)
    return drawing
