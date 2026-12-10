"""Génère le rapport individuel R3 depuis son Markdown, sans toucher au R2.

Dépendance : ReportLab, déjà utilisée par les outils documentaires du projet.
Le diagramme reste vectoriel. La version PDF de partage exclut le bilan IA ;
le Markdown et le JSON complets restent conservés.
"""
from pathlib import Path
import math
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
DOC = ROOT.parents[1]
sys.path.insert(0, str(DOC / 'outils'))
import generate_pdf as commun
from ia_radars import individual_comparison
from reportlab.graphics import renderSVG
from reportlab.graphics.shapes import Drawing, Line, Polygon, Rect, String
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.utils import ImageReader
from reportlab.platypus import Image, KeepTogether, PageBreak, Paragraph, SimpleDocTemplate, Spacer, Table, TableStyle

WIDTH = A4[0] - 84
INK = colors.HexColor('#18364e')
TEAL = colors.HexColor('#008f95')
FOLDER = ROOT / 'r3'


def architecture():
    """Vue de classes correspondant au bloc Mermaid du rapport."""
    d = Drawing(WIDTH, 282)
    width, height = 152, 37
    boxes = {
        'ui': (180, 238, 'InvestigationD5', '« React » écran'),
        'api': (180, 168, 'InvestigationD5Controller', 'API REST'),
        'service': (180, 98, 'ServiceInvestigation', 'coordination'),
        'r2': (0, 98, 'MoteurDeduction', 'candidats et motifs R2'),
        'r3': (360, 98, 'ClasseurIndices', 'gain de Shannon R3'),
        'catalogue': (0, 12, 'CatalogueInvestigation', '« interface » modèle autorisé'),
        'port': (180, 12, 'PortInvestigations', '« interface » stockage'),
        'jdbc': (360, 12, 'InvestigationsJdbc', 'adaptateur de stockage'),
    }

    def arrow(x1, y1, x2, y2, interface=False):
        d.add(Line(x1, y1, x2, y2, strokeColor=INK, strokeWidth=.9,
                   strokeDashArray=[4, 3] if interface else None))
        angle = math.atan2(y2 - y1, x2 - x1)
        pts = [x2, y2, x2 - 7 * math.cos(angle - .45), y2 - 7 * math.sin(angle - .45),
               x2 - 7 * math.cos(angle + .45), y2 - 7 * math.sin(angle + .45)]
        d.add(Polygon(pts, fillColor=colors.white if interface else INK, strokeColor=INK, strokeWidth=.7))

    arrow(256, 238, 256, 205)
    arrow(256, 168, 256, 135)
    arrow(180, 116, 152, 116)
    arrow(332, 116, 360, 116)
    arrow(215, 98, 76, 49)
    arrow(256, 98, 256, 49)
    arrow(360, 30, 332, 30, interface=True)
    for x, y, name, detail in boxes.values():
        d.add(Rect(x, y, width, height, rx=5, ry=5,
                   fillColor=colors.HexColor('#edf6f6'), strokeColor=TEAL, strokeWidth=.8))
        d.add(String(x + width / 2, y + 23, name, fontName='Body-Bold', fontSize=7.8,
                     fillColor=INK, textAnchor='middle'))
        d.add(Line(x + 5, y + 18, x + width - 5, y + 18,
                   strokeColor=colors.HexColor('#c9dfdf'), strokeWidth=.6))
        d.add(String(x + width / 2, y + 6, detail, fontName='Body', fontSize=6.9,
                     fillColor=INK, textAnchor='middle'))
    return d


def table(lines):
    rows = []
    for line in lines:
        cells = [x.strip() for x in line.strip().strip('|').split('|')]
        if all(re.fullmatch(r':?-+:?', x) for x in cells):
            continue
        style = commun.header_cell if not rows else commun.cell
        rows.append([Paragraph(commun.inline(x), style) for x in cells])
    if len(rows[0]) != 2:
        raise ValueError('Le rapport R3 attend des tableaux à deux colonnes.')
    widths = [.48, .52] if 'Méthode' in lines[0] else [.40, .60]
    result = Table(rows, colWidths=[w * WIDTH for w in widths], repeatRows=1, hAlign='LEFT')
    result.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, 0), INK),
        ('ROWBACKGROUNDS', (0, 1), (-1, -1), [colors.HexColor('#edf5f6'), colors.white]),
        ('VALIGN', (0, 0), (-1, -1), 'TOP'),
        ('LINEBELOW', (0, 0), (-1, 0), 1.2, TEAL),
        ('LINEBELOW', (0, 1), (-1, -1), .3, colors.HexColor('#dce5ee')),
        ('LEFTPADDING', (0, 0), (-1, -1), 7),
        ('RIGHTPADDING', (0, 0), (-1, -1), 7),
        ('TOPPADDING', (0, 0), (-1, -1), 7),
        ('BOTTOMPADDING', (0, 0), (-1, -1), 7),
    ]))
    return result


def main():
    source = FOLDER / 'rapport.md'
    commun.body.fontSize = 9
    commun.body.leading = 13
    commun.subheading.keepWithNext = True
    commun.heading.keepWithNext = True
    commun.cell.fontSize = 8
    commun.cell.leading = 11
    commun.header_cell.fontSize = 8
    commun.header_cell.leading = 11
    caption = ParagraphStyle('CaptionR3', parent=commun.body, fontSize=8, leading=11,
                             textColor=colors.HexColor('#607187'), spaceBefore=5, spaceAfter=12)
    flow, chunk = [], []

    def flush():
        if chunk:
            normalized = []
            for value in chunk:
                if value.startswith((' ', '\t')) and normalized and normalized[-1].startswith('- '):
                    normalized[-1] += ' ' + value.strip()
                else:
                    normalized.append(value)
            # Le parseur commun gère le gras mais pas l'italique Markdown.
            text = re.sub(r'(?<!\*)\*([^*\n]+)\*(?!\*)', r'\1', '\n'.join(normalized))
            flow.extend(commun.parse(text, FOLDER / 'part-ia.json', FOLDER / 'araignee.svg', FOLDER))
            chunk.clear()

    text = source.read_text(encoding='utf-8')
    # Export de partage demandé : conserver les références, sans le bilan IA.
    debut, bilan, fin = text.partition('\n## Organisation et aide de l’IA\n')
    if bilan:
        _, references, contenu = fin.partition('\nRéférences :')
        text = debut + ('\n\nRéférences :' + contenu if references else '')
    lines = text.splitlines()
    i = 0
    while i < len(lines):
        line = lines[i]
        if line.startswith('```mermaid'):
            flush()
            i += 1
            while i < len(lines) and not lines[i].startswith('```'):
                i += 1
            if i == len(lines):
                raise ValueError('Bloc Mermaid non fermé.')
            flow.append(architecture())
            flow.append(Paragraph('Dépendances entre les classes ; flèche pointillée : implémentation du port.', caption))
        elif line.startswith('|'):
            flush()
            block = []
            while i < len(lines) and lines[i].startswith('|'):
                block.append(lines[i])
                i += 1
            flow.extend([table(block), Spacer(1, 8)])
            continue
        elif line.startswith('!['):
            flush()
            match = re.fullmatch(r'!\[(.*?)\]\((.*?)\)', line)
            if not match:
                raise ValueError(f'Illustration invalide : {line}')
            label, name = match.groups()
            target = FOLDER / name
            if target.suffix == '.svg' and target.name == 'araignee.svg':
                flow.append(individual_comparison(FOLDER / 'part-ia.json', WIDTH))
                flow.append(Paragraph(commun.inline(label), caption))
            else:
                w, h = ImageReader(str(target)).getSize()
                max_height = 300 if target.name == '03-un-candidat.png' else 410
                ratio = min(WIDTH / w, max_height / h)
                image = Image(str(target), width=w * ratio, height=h * ratio)
                flow.append(KeepTogether([image, Paragraph(commun.inline(label), caption)]))
        elif line in ('## Organisation du code et raccordement', '## Ce qui fonctionne et ce qui reste limité'):
            flush()
            flow.append(PageBreak())
            chunk.append(line)
        else:
            chunk.append(line)
        i += 1
    flush()

    def decorate(canvas, doc):
        canvas.saveState()
        canvas.setFillColor(INK)
        canvas.rect(0, A4[1] - 43, A4[0], 43, fill=1, stroke=0)
        canvas.setFillColor(colors.white)
        canvas.setFont('Body-Bold', 11)
        canvas.drawString(42, A4[1] - 27, 'MINDCRIME · D5')
        canvas.setFont('Body', 8)
        canvas.drawRightString(A4[0] - 42, A4[1] - 26, 'R3 · Prochain indice')
        canvas.setStrokeColor(colors.HexColor('#dce5ee'))
        canvas.line(42, 37, A4[0] - 42, 37)
        canvas.setFillColor(INK)
        canvas.setFont('Body', 7)
        canvas.drawString(42, 25, 'Salah-Eddine BEKKARI · Rapport individuel R3')
        canvas.drawRightString(A4[0] - 42, 25, f'Page {doc.page}')
        canvas.restoreState()

    target = FOLDER / 'rapport.pdf'
    temporary = FOLDER / 'rapport.build.pdf'
    document = SimpleDocTemplate(str(temporary), pagesize=A4, leftMargin=42, rightMargin=42,
                                topMargin=60, bottomMargin=50,
                                title='MINDCRIME — D5 R3 : prochain indice',
                                author='Salah-Eddine BEKKARI · rédaction assistée par Codex')
    document.build(flow, onFirstPage=decorate, onLaterPages=decorate)
    temporary.replace(target)
    renderSVG.drawToFile(architecture(), str(FOLDER / 'architecture.svg'))
    print(target)


if __name__ == '__main__':
    main()
