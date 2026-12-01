"""Génère les graphiques IA D2 depuis le seul part-ia.json (Python + Matplotlib)."""

from pathlib import Path
import json
import math

import matplotlib

matplotlib.use('Agg')
import matplotlib.pyplot as plt


ROOT = Path(__file__).resolve().parents[1]
AXES = ['Code', 'Tests', 'CI/CD', 'Rédaction', 'Débogage', 'Validation',
        'Algorithmique', 'Spécification', 'Conception', 'Idéation']


def main():
    data = json.loads((ROOT / 'part-ia.json').read_text(encoding='utf-8-sig'))
    rows = data['axes']
    if data['membre']['id'] != 'D2' or [row['nom'] for row in rows] != AXES:
        raise ValueError('Le bilan D2 doit conserver les dix axes communs dans leur ordre.')
    for row in rows:
        for key in ('ia', 'objectif', 'plafond'):
            value = row[key]
            if key == 'ia' and value is None:
                continue
            if type(value) not in (int, float) or not 0 <= value <= 100:
                raise ValueError(f'Pourcentage invalide : {row["nom"]}, {key}')

    plt.rcParams.update({'font.family': 'DejaVu Sans', 'font.size': 11,
                         'svg.fonttype': 'none', 'svg.hashsalt': 'mindcrime-d2'})
    figure = plt.figure(figsize=(14, 10), facecolor='white')
    figure.suptitle('Usage de l’IA — D2 : contradictions de témoignages',
                   fontsize=19, fontweight='bold', y=.975, color='#18364e')
    figure.text(.5, .937, f'{data["membre"]["nom"]} · {data["version"]} · bilan individuel déclaré',
                ha='center', color='#526579', fontsize=12)
    angles = [i * 2 * math.pi / len(rows) for i in range(len(rows))]
    closed = angles + angles[:1]

    def panel(bounds, title):
        ax = figure.add_axes(bounds, projection='polar')
        ax.set_theta_offset(math.pi / 2)
        ax.set_theta_direction(-1)
        ax.set_xticks(angles, AXES)
        ax.tick_params(axis='x', pad=12, labelsize=10)
        ax.set_ylim(0, 100)
        ax.set_yticks([25, 50, 75, 100], ['25 %', '50 %', '75 %', '100 %'],
                      color='#64748b', fontsize=8)
        ax.set_rlabel_position(18)
        ax.grid(color='#d6e0ea', linewidth=.8)
        ax.spines['polar'].set_color('#c6d3e1')
        ax.set_facecolor('#f8fafc')
        ax.set_title(title, fontsize=14, fontweight='bold', pad=30, color='#18364e')
        return ax

    planned = panel([.075, .43, .35, .43], 'Objectifs et plafonds prévus')
    objective = [row['objectif'] for row in rows]
    ceiling = [row['plafond'] for row in rows]
    planned.fill(closed, objective + objective[:1], color='#7953a5', alpha=.10)
    planned.plot(closed, objective + objective[:1], color='#7953a5', lw=2,
                 marker='o', ms=3, label='Objectif')
    planned.plot(closed, ceiling + ceiling[:1], color='#287853', lw=2,
                 linestyle='--', label='Plafond prévisionnel')
    planned.legend(loc='lower center', bbox_to_anchor=(.5, -.27), frameon=False, ncol=2, fontsize=10)

    actual = panel([.575, .43, .35, .43], 'Part d’IA déclarée pour D2')
    for angle, row in zip(angles, rows):
        if row['ia'] is None:
            continue  # Valeur absente : aucun marqueur, notamment pas au centre.
        actual.plot([angle, angle], [0, row['ia']], color='#b15b19', lw=2)
        actual.scatter([angle], [row['ia']], color='#b15b19', s=45, zorder=3)
    actual.plot([], [], color='#b15b19', marker='o', label='Estimation individuelle déclarée')
    actual.legend(loc='lower center', bbox_to_anchor=(.5, -.27), frameon=False, fontsize=10)

    missing = [row['nom'] for row in rows if row['ia'] is None]
    note = ('Axes non renseignés, sans point sur le bilan : ' + ', '.join(missing) + '.'
            if missing else 'Les dix axes du bilan sont renseignés.')
    figure.text(.5, .345, note,
                ha='center', fontsize=10, color='#526579')
    table_ax = figure.add_axes([.16, .055, .68, .265])
    table_ax.axis('off')

    def percentage(value):
        return 'N/R' if value is None else f'{value:g} %'

    values = [[row['nom'], percentage(row['objectif']), percentage(row['plafond']),
               percentage(row['ia'])] for row in rows]
    table = table_ax.table(cellText=values,
                          colLabels=['Compétence', 'Objectif', 'Plafond prévu', 'Parti IA'],
                          cellLoc='center', bbox=[0, 0, 1, 1], colWidths=[.34, .20, .22, .24])
    table.auto_set_font_size(False)
    table.set_fontsize(10)
    for (row, column), cell in table.get_celld().items():
        cell.set_edgecolor('#dce5ee')
        cell.set_linewidth(.5)
        if row == 0:
            cell.set_facecolor('#e9eff6')
            cell.set_text_props(weight='bold', color='#18364e')
        else:
            cell.set_facecolor('#f6f8fb' if row % 2 else 'white')
            if column == 0:
                cell.set_text_props(ha='left')
    footer = ('Source : part-ia.json · ' + ('N/R ≠ 0 % · ' if missing else '')
              + 'estimations déclarées, distinctes de la couverture des tests')
    figure.text(.5, .022, footer,
                ha='center', fontsize=10, color='#526579')
    metadata = {'Title': 'Bilan IA individuel D2 — Yacine Ferdjallah',
                'Description': 'Objectifs, plafonds prévisionnels et estimations IA déclarées dans part-ia.json. '
                               'Dix axes ; valeurs absentes non remplacées par zéro.'}
    figure.savefig(ROOT / 'part-ia.svg', metadata={**metadata, 'Date': None})
    svg_path = ROOT / 'part-ia.svg'
    svg_path.write_text('\n'.join(line.rstrip() for line in
                                 svg_path.read_text(encoding='utf-8').splitlines()) + '\n',
                        encoding='utf-8', newline='\n')
    figure.savefig(ROOT / 'part-ia.png', dpi=140, metadata={'Title': metadata['Title']})
    plt.close(figure)
    print(f'Graphiques D2 générés : part-ia.svg et part-ia.png '
          f'({len(rows)} axes ; {len(rows) - len(missing)} valeurs IA déclarées).')


if __name__ == '__main__':
    main()
