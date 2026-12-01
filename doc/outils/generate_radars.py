"""Exporte les cinq araignées individuelles et la synthèse, sans modifier les bilans."""
from pathlib import Path
import json
from reportlab.graphics import renderSVG
from ia_radars import individual_comparison, collective_comparison

ROOT = Path(__file__).resolve().parents[1]

def main():
    members = json.loads((ROOT/'membres/index.json').read_text())['membres']
    for member in members:
        folder = ROOT/'membres'/member['dossier']
        target = folder/'preuves/r2/araignee-individuelle.svg'
        target.parent.mkdir(parents=True, exist_ok=True)
        renderSVG.drawToFile(individual_comparison(folder/'part-ia.json'), str(target))
        print(f"{member['id']} : {target.relative_to(ROOT)}")
    # La synthèse canonique du rendu est régénérée par generate_rendu.py ; cet
    # export source permet aussi de réutiliser le graphique dans un document.
    target = ROOT/'equipe/rapport-collectif-r2-ia-equipe.svg'
    renderSVG.drawToFile(collective_comparison(), str(target))
    print(f'Équipe : {target.relative_to(ROOT)}')

if __name__ == '__main__':
    main()
