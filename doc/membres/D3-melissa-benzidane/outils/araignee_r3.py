"""Araignée D3 pour R3 : part IA de D3-B (v0.2.0), plafonds du groupe et rappel de D3-A (v0.1.0).

Adapté du script de D4 (doc/membres/D4-mohamet-thiam/outils/araignee_r3.py) pour garder la même présentation.

Usage : python3 doc/membres/D3-melissa-benzidane/outils/araignee_r3.py [r3|f3]   (r3 par défaut)
  r3 : D3-B (part-ia-r3.json) comparée à D3-A (part-ia.json) ;
  f3 : feature complémentaire Holmes & Watson (part-ia-f3.json) comparée à D3-B (part-ia-r3.json).
Produit part-ia-<rendu>.svg et .png à côté du fichier JSON (matplotlib requis).
"""
import json
import math
import sys
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

DOSSIER = Path(__file__).resolve().parents[1]
JAUNE, BLEU, GRIS, ENCRE, DISCRET = "#c99a06", "#2a6fdb", "#8a96a3", "#24374a", "#d3dae2"


def charger(nom):
    return json.loads((DOSSIER / nom).read_text(encoding="utf-8"))["axes"]


RENDUS = {
    "r3": ("part-ia-r3.json", "part-ia.json", "D3-B, v0.2.0", "D3-A, v0.1.0 (rappel)", "R3"),
    "f3": ("part-ia-f3.json", "part-ia-r3.json", "F3 Holmes & Watson, v0.2.0", "D3-B, v0.2.0 (rappel)",
           "R3 · feature complémentaire"),
}


def main():
    rendu = sys.argv[1] if len(sys.argv) > 1 else "r3"
    fichier, precedent, legende_courante, legende_rappel, titre = RENDUS[rendu]
    r3, r2 = charger(fichier), charger(precedent)
    noms = [a["nom"] for a in r3]
    assert noms == [a["nom"] for a in r2], "les dix axes doivent être identiques"
    for a in r3:
        v = a["ia"]
        assert v is None or (isinstance(v, (int, float)) and 0 <= v <= 100), f"{a['nom']} : valeur invalide {v}"
    n = len(noms)
    angles = [i * 2 * math.pi / n for i in range(n)]

    fig = plt.figure(figsize=(7.2, 5.6), dpi=200)
    ax = fig.add_subplot(projection="polar")
    ax.set_theta_offset(math.pi / 2)
    ax.set_theta_direction(-1)
    ax.set_yticks([25, 50, 75, 100], ["25 %", "50 %", "75 %", "100 %"], fontsize=6.5, color="#738397")
    ax.set_rlabel_position(360 / n / 2)
    ax.set_xticks(angles)
    ax.set_xticklabels([f"{a['nom']}\n{'N/A' if a['ia'] is None else str(a['ia']) + ' %'} (plafond {a['plafond']} %)"
                        for a in r3], fontsize=7, color=ENCRE)
    ax.tick_params(axis="x", pad=12)
    ax.grid(color=DISCRET, linewidth=0.6)
    ax.spines["polar"].set_color(DISCRET)

    def ferme(valeurs):
        return angles + angles[:1], valeurs + valeurs[:1]

    x, y = ferme([a["plafond"] for a in r3])
    ax.plot(x, y, color=BLEU, linewidth=1.6, linestyle=(0, (5, 3)), label="Plafond fixé par le groupe")

    # D3-A (v0.1.0) en rappel, D3-B (v0.2.0) en avant ; les axes N/A interrompent le tracé.
    for axes_, couleur, largeur, style, legende, marqueur in (
            (r2, GRIS, 1.2, ":", legende_rappel, False),
            (r3, JAUNE, 2.2, "-", legende_courante, True)):
        valeurs = [a["ia"] for a in axes_]
        premier = True
        for i in range(n):
            j = (i + 1) % n
            if valeurs[i] is not None and valeurs[j] is not None:
                ax.plot([angles[i], angles[j]], [valeurs[i], valeurs[j]], color=couleur,
                        linewidth=largeur, linestyle=style, label=legende if premier else None)
                premier = False
        if marqueur:
            pts = [(angles[i], v) for i, v in enumerate(valeurs) if v is not None]
            ax.scatter([p[0] for p in pts], [p[1] for p in pts], s=22, color=couleur,
                       edgecolors="white", linewidths=0.8, zorder=5)

    ax.set_ylim(0, 100)
    ax.set_title(f"D3 — Melissa BENZIDANE : part de l'IA par compétence ({titre})", fontsize=10,
                 color=ENCRE, fontweight="bold", pad=26)
    fig.legend(loc="lower center", bbox_to_anchor=(0.5, 0.045), ncol=3, fontsize=7.5, frameon=False)
    fig.text(0.5, 0.02, "Échelle 0 à 100 % · N/A = sans objet, pas 0 %", ha="center", fontsize=6.5, color="#738397")
    fig.subplots_adjust(top=0.82, bottom=0.16)
    for ext in ("svg", "png"):
        fig.savefig(DOSSIER / f"part-ia-{rendu}.{ext}", facecolor="white")
    print(f"part-ia-{rendu}.svg et part-ia-{rendu}.png générés dans", DOSSIER)


if __name__ == "__main__":
    main()
