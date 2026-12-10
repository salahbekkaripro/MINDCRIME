"""Générer uniquement l'araignée R3 ; ne modifie aucun artefact R2."""
import json
from pathlib import Path
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np

MEMBRE = Path(__file__).resolve().parents[1]

def main():
    source = MEMBRE / "part-ia-r3.json"
    data = json.loads(source.read_text(encoding="utf-8"))
    axes = data["axes"]
    expected = ["Code", "Tests", "CI/CD", "Rédaction", "Débogage", "Validation",
                "Algorithmique", "Spécification", "Conception", "Idéation"]
    if [a["nom"] for a in axes] != expected:
        raise ValueError("Les dix axes doivent être conservés dans l'ordre prévu.")
    values = [a["ia"] for a in axes]
    if any(type(x) not in (int, float) or not 0 <= x <= 100 for x in values):
        raise ValueError("Une estimation absente ne peut pas être représentée comme zéro.")
    plt.rcParams.update({"font.family": "DejaVu Sans", "font.size": 10})
    angles = np.linspace(0, 2 * np.pi, len(axes), endpoint=False).tolist()
    fig, ax = plt.subplots(figsize=(7.6, 4.8), subplot_kw={"projection": "polar"})
    fig.patch.set_facecolor("white")
    ax.set_theta_offset(np.pi / 2)
    ax.set_theta_direction(-1)
    ax.set_ylim(0, 100)
    ax.set_yticks([20, 40, 60, 80, 100])
    ax.set_yticklabels(["20", "40", "60", "80", "100 %"], color="#667788", fontsize=7)
    ax.set_rlabel_position(18)
    ax.set_xticks(angles)
    ax.set_xticklabels([f"{a['nom']}\n{a['ia']} %" for a in axes], fontsize=9, color="#18324a")
    ax.tick_params(axis="x", pad=12)
    ax.grid(color="#ccd7df", linewidth=.7)
    ax.spines["polar"].set_color("#bccbd7")
    ax.plot(angles + angles[:1], values + values[:1], color="#007e80", linewidth=2)
    ax.fill(angles + angles[:1], values + values[:1], color="#007e80", alpha=.16)
    ax.scatter(angles, values, color="#007e80", s=18, zorder=3)
    fig.subplots_adjust(left=.20, right=.80, top=.86, bottom=.13)
    for ext in ("png", "svg"):
        target = MEMBRE / f"part-ia-r3.{ext}"
        fig.savefig(target, dpi=220, facecolor="white")
        if ext == "svg":
            # Matplotlib termine les commandes des tracés par des espaces inutiles.
            target.write_text("\n".join(line.rstrip() for line in target.read_text(
                encoding="utf-8").splitlines()) + "\n", encoding="utf-8")
    plt.close(fig)
    print("Araignée R3 : 10 estimations déclarées ; historique R2 inchangé.")

if __name__ == "__main__":
    main()
