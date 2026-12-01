"""Génère uniquement la fiche D5 (2 pages) et ses deux illustrations vectorielles.

Dépendance : ReportLab, comme le générateur documentaire commun.
Les taux sont lus dans part-ia.json, sans estimation ni modification automatique.
"""
from pathlib import Path
import json
import math
import sys

ROOT = Path(__file__).resolve().parents[1]
DOC = ROOT.parents[1]
sys.path.insert(0, str(DOC / 'outils'))
import generate_pdf as commun
from reportlab.graphics import renderSVG
from reportlab.graphics.shapes import Drawing, Rect, Line, Polygon, String, Circle
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.platypus import SimpleDocTemplate

INK = colors.HexColor('#18364e')
TEAL = colors.HexColor('#008f95')
VIOLET = colors.HexColor('#7952c7')
PALE = colors.HexColor('#edf5f6')
WIDTH = A4[0] - 84


def text(d, x, y, value, size=8, color=INK, anchor='start', bold=False):
    d.add(String(x, y, value, fontName='Body-Bold' if bold else 'Body',
                 fontSize=size, fillColor=color, textAnchor=anchor))


def architecture():
    d = Drawing(WIDTH, 133)
    width, height = 151, 37
    boxes = [
        (0, 89, 'ServiceDeduction', 'analyser(contexte)'),
        (180, 89, 'MoteurDeduction', 'analyser(requete)'),
        (360, 89, 'EvaluateurHypothese', '« interface » evaluer(...)'),
        (0, 7, 'HistoriqueDeduction', '« interface » enregistrer(...)'),
        (180, 7, 'RequeteDeduction', 'variables, indices, budget'),
        (360, 7, 'ResultatDeduction', 'scénarios, motifs, complétude'),
    ]
    for x, y, name, detail in boxes:
        d.add(Rect(x, y, width, height, rx=5, ry=5, fillColor=PALE, strokeColor=TEAL, strokeWidth=.7))
        text(d, x + width/2, y + 23, name, size=8.2, anchor='middle', bold=True)
        d.add(Line(x+5, y+18, x+width-5, y+18, strokeColor=colors.HexColor('#bed7db'), strokeWidth=.5))
        text(d, x + width/2, y+6, detail, size=6.9, anchor='middle')
    def arrow(x1, y1, x2, y2, label, tx, ty):
        d.add(Line(x1, y1, x2, y2, strokeColor=INK, strokeWidth=.8))
        angle = math.atan2(y2-y1, x2-x1)
        points = [x2,y2, x2-5*math.cos(angle-.45),y2-5*math.sin(angle-.45),
                  x2-5*math.cos(angle+.45),y2-5*math.sin(angle+.45)]
        d.add(Polygon(points, fillColor=INK, strokeColor=None))
        text(d,tx,ty,label,size=6.5,anchor='middle')
    arrow(151,108,180,108,'appelle',165,116)
    arrow(331,108,360,108,'évalue',345,116)
    arrow(75,89,75,44,'enregistre / relit',75,64)
    arrow(255,89,255,44,'reçoit',237,64)
    arrow(290,89,405,44,'produit',368,68)
    return d


def radar():
    data = json.loads((ROOT/'part-ia.json').read_text())
    axes = data['axes']
    expected = ['Code','Tests','CI/CD','Rédaction','Débogage','Validation',
                'Algorithmique','Spécification','Conception','Idéation']
    if [a['nom'] for a in axes] != expected:
        raise ValueError('Les dix axes doivent être conservés dans leur ordre.')
    for axis in axes:
        v = axis['ia']
        if v is not None and (type(v) not in (int,float) or not 0 <= v <= 100):
            raise ValueError('Pourcentage invalide.')
    d = Drawing(WIDTH, 180)
    d.add(Rect(0,0,WIDTH,180,rx=8,ry=8,fillColor=colors.HexColor('#f7f9fc'),strokeColor=colors.HexColor('#dce5ee'),strokeWidth=.5))
    cx,cy,radius = 136,88,53
    def point(i,value,r=radius):
        angle=math.pi/2-i*2*math.pi/10
        return cx+r*value/100*math.cos(angle),cy+r*value/100*math.sin(angle)
    for level in [25,50,75,100]:
        pts=[v for i in range(10) for v in point(i,level)]
        d.add(Polygon(pts,fillColor=None,strokeColor=colors.HexColor('#cedae5'),strokeWidth=.5))
        text(d,cx+3,cy+radius*level/100,str(level),size=5.5,color=colors.HexColor('#607187'))
    for i,axis in enumerate(axes):
        x,y=point(i,100); d.add(Line(cx,cy,x,y,strokeColor=colors.HexColor('#dae3ed'),strokeWidth=.4))
        x,y=point(i,100,75)
        text(d,x,y-2,axis['nom'],size=7.1,anchor='start' if x>cx+4 else 'end' if x<cx-4 else 'middle')
    for complement,color in [(False,TEAL),(True,VIOLET)]:
        values=[None if a['ia'] is None else 100-a['ia'] if complement else a['ia'] for a in axes]
        for i,v in enumerate(values):
            if v is None: continue
            x,y=point(i,v); nxt=(i+1)%10
            if values[nxt] is not None:
                xx,yy=point(nxt,values[nxt]);d.add(Line(x,y,xx,yy,strokeColor=color,strokeWidth=1.5))
            d.add(Circle(x,y,2,fillColor=color,strokeColor=colors.white,strokeWidth=.4))
    text(d,286,162,'Compétence',size=8,bold=True)
    text(d,426,162,'IA estimée',size=7.5,color=TEAL,anchor='end',bold=True)
    text(d,497,162,'Complément',size=7.5,color=VIOLET,anchor='end',bold=True)
    for i,a in enumerate(axes):
        y=146-i*13
        text(d,286,y,a['nom'],size=7.7)
        v=a['ia']
        text(d,426,y,'N/R' if v is None else f'{v:g} %',size=7.7,color=TEAL,anchor='end')
        text(d,497,y,'N/R' if v is None else f'{100-v:g} %',size=7.7,color=VIOLET,anchor='end')
    text(d,286,9,'N/R : non renseigné ; aucun zéro substitué.',size=6.5)
    return d


def main():
    folder = ROOT/'features'
    source = folder/'v0.1.0-F5-hypotheses-expliquees.md'
    drawings = {'architecture-d5.svg':architecture(), 'part-ia-d5.svg':radar()}
    for name,drawing in drawings.items(): renderSVG.drawToFile(drawing,str(folder/name))
    content=source.read_text()
    if content.count('<!-- pagebreak -->') != 1: raise ValueError('Deux pages explicites attendues.')
    # Réutilise les polices et le sous-ensemble Markdown du générateur commun.
    flow=[]; chunk=[]
    for line in content.splitlines():
        name=next((n for n in drawings if line.startswith('![') and line.endswith(']('+n+')')),None)
        if name:
            flow.extend(commun.parse('\n'.join(chunk),ROOT/'part-ia.json',folder/'part-ia-d5.svg',folder))
            chunk=[];flow.append(drawings[name])
        else: chunk.append(line)
    flow.extend(commun.parse('\n'.join(chunk),ROOT/'part-ia.json',folder/'part-ia-d5.svg',folder))
    pages=[]
    def footer(canvas,document):
        pages.append(document.page)
        canvas.saveState()
        canvas.setFillColor(INK);canvas.rect(0,A4[1]-43,A4[0],43,fill=1,stroke=0)
        canvas.setFillColor(colors.white);canvas.setFont('Body-Bold',11)
        canvas.drawString(42,A4[1]-27,'MINDCRIME · D5')
        canvas.setFont('Body',7);canvas.drawRightString(A4[0]-42,A4[1]-26,'F5 / R2 · 1er décembre 2026')
        canvas.setFillColor(TEAL);canvas.setFont('Body',7)
        canvas.drawString(42,25,'Salah-Eddine BEKKARI · Hypothèses et explications')
        canvas.drawRightString(A4[0]-42,25,f'{document.page} / 2')
        canvas.restoreState()
    target=source.with_suffix('.pdf'); temporary=target.with_suffix('.build.pdf')
    document=SimpleDocTemplate(str(temporary),pagesize=A4,leftMargin=42,rightMargin=42,
                              topMargin=60,bottomMargin=45,title='MINDCRIME — Fiche F5 D5',author='Salah-Eddine BEKKARI · assistance Codex')
    document.build(flow,onFirstPage=footer,onLaterPages=footer)
    if len(pages)!=2: raise ValueError(f'{len(pages)} pages produites au lieu de 2 ; ajuster le contenu. Brouillon : {temporary}')
    temporary.replace(target)
    print(f'Fiche D5 générée : {target} — 2 pages A4, diagramme et araignée inclus.')


if __name__=='__main__': main()
