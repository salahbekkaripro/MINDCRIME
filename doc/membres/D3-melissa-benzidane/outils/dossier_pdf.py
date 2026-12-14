"""Produit le dossier D3 en PDF : dossier.md, puis en annexe les fiches D3-B et Holmes & Watson.

Usage (depuis la racine du dépôt ; nécessite le module Python « markdown » et Google Chrome) :
    python3 doc/membres/D3-melissa-benzidane/outils/dossier_pdf.py
Résultat : doc/membres/D3-melissa-benzidane/dossier.pdf
"""
import sys, pathlib, re, markdown
import subprocess, tempfile
dossier = pathlib.Path(__file__).resolve().parents[1]
sortie = pathlib.Path(tempfile.gettempdir()) / "dossier-d3.html"
parties = [("dossier.md", None),
           ("features/v0.2.0-F2-suite-deplacements.md", "Annexe A — Fiche D3-B"),
           ("features/v0.2.0-F3-enquete-cooperative.md", "Annexe B — Fiche Holmes & Watson")]
corps = []
for fichier, annexe in parties:
    texte = (dossier / fichier).read_text(encoding="utf-8")
    # Markdown standard exige une ligne vide avant une liste : on l'ajoute après un paragraphe.
    lignes, precedente = [], ""
    for ligne in texte.splitlines():
        ligne = re.sub(r"^(  )+(?=([-*]|\d+\.) )", lambda m: "    " * (len(m.group(0)) // 2), ligne)
        est_liste = re.match(r"^(\s*)([-*]|\d+\.) ", ligne)
        if est_liste and precedente.strip() and not re.match(r"^(\s*)([-*]|\d+\.) ", precedente) and not precedente.lstrip().startswith("|"):
            lignes.append("")
        lignes.append(ligne); precedente = ligne
    texte = "\n".join(lignes)
    html = markdown.markdown(texte, extensions=["tables", "fenced_code", "sane_lists"])
    base = (dossier / fichier).parent.resolve().as_uri() + "/"
    html = re.sub(r'src="(?!https?:|file:)([^"]+)"', lambda m: f'src="{base}{m.group(1)}"', html)
    if annexe:
        corps.append(f'<div class="annexe"><p class="etiquette">{annexe}</p>{html}</div>')
    else:
        corps.append(html)
css = """
@page { size: A4; margin: 16mm 15mm 18mm 15mm; }
body { font-family: -apple-system, 'Helvetica Neue', Arial, sans-serif; font-size: 10pt; line-height: 1.45; color: #1d2733; }
h1 { font-size: 17pt; color: #1F2A44; border-bottom: 2px solid #1F2A44; padding-bottom: 4px; margin-top: 22px; }
h2 { font-size: 12.5pt; color: #1F2A44; margin-top: 16px; }
h3 { font-size: 11pt; }
table { border-collapse: collapse; width: 100%; margin: 8px 0; font-size: 8.8pt; page-break-inside: avoid; }
th, td { border: 1px solid #c5ccd6; padding: 4px 6px; vertical-align: top; text-align: left; }
th { background: #1F2A44; color: white; }
code { font-family: Menlo, monospace; font-size: 8.5pt; background: #f1f3f6; padding: 0 3px; border-radius: 3px; word-break: break-word; }
pre { background: #f1f3f6; padding: 8px; border-radius: 4px; font-size: 8.3pt; white-space: pre-wrap; page-break-inside: avoid; }
pre code { background: none; padding: 0; }
img { max-width: 78%; display: block; margin: 8px auto; }
blockquote { border-left: 3px solid #c5ccd6; margin: 8px 0; padding-left: 10px; color: #4a5563; }
.annexe { page-break-before: always; }
.etiquette { font-size: 9pt; text-transform: uppercase; letter-spacing: .08em; color: #6b7685; margin: 0; }
"""
sortie.write_text(f'<!doctype html><html lang="fr"><head><meta charset="utf-8"><title>Contribution D3 — Melissa BENZIDANE</title><style>{css}</style></head><body>{"".join(corps)}</body></html>', encoding="utf-8")

CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
pdf = dossier / "dossier.pdf"
subprocess.run([CHROME, "--headless=new", "--disable-gpu", "--no-pdf-header-footer", "--allow-file-access-from-files",
                f"--print-to-pdf={pdf}", sortie.as_uri()], check=True, capture_output=True)
print("PDF généré :", pdf)
