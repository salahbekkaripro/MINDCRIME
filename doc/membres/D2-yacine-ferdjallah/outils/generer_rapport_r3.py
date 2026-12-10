"""Rapport individuel R3 depuis R3.md, avec pagination explicite et police embarquée."""
import html
import re
from pathlib import Path
from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, Image, PageBreak
)
from matplotlib import font_manager

MEMBRE = Path(__file__).resolve().parents[1]
ROOT = Path(__file__).resolve().parents[4]
DEST = ROOT / "output" / "pdf" / "MINDCRIME-D2-R3-v0.2.0.pdf"
PAGE_W, PAGE_H = A4
WIDTH = PAGE_W - 104

def normalize(s):
    for char in "\u2010\u2011\u2012\u2013\u2014\u2212":
        s = s.replace(char, "-")
    return s.replace("\u00a0", " ").replace("\u202f", " ")

def inline(s):
    s = html.escape(normalize(s))
    s = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", s)
    s = re.sub(r"`([^`]+)`", r'<font color="#007e80">\1</font>', s)
    s = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", r'<a href="\2" color="#007e80">\1</a>', s)
    return s

def styles():
    regular = font_manager.findfont(font_manager.FontProperties(family="DejaVu Sans"))
    bold = font_manager.findfont(font_manager.FontProperties(family="DejaVu Sans", weight="bold"))
    pdfmetrics.registerFont(TTFont("D2Sans", regular))
    pdfmetrics.registerFont(TTFont("D2Sans-Bold", bold))
    pdfmetrics.registerFontFamily("D2Sans", normal="D2Sans", bold="D2Sans-Bold",
                                 italic="D2Sans", boldItalic="D2Sans-Bold")
    body = ParagraphStyle("Body", fontName="D2Sans", fontSize=9.4, leading=14,
                          textColor=colors.HexColor("#253b4c"), spaceAfter=8,
                          allowWidows=0, allowOrphans=0)
    return {
        "body": body,
        "title": ParagraphStyle("Title", parent=body, fontName="D2Sans-Bold",
                               fontSize=22, leading=27, spaceAfter=12),
        "h2": ParagraphStyle("H2", parent=body, fontName="D2Sans-Bold", fontSize=16,
                            leading=21, spaceBefore=5, spaceAfter=13, keepWithNext=True),
        "h3": ParagraphStyle("H3", parent=body, fontName="D2Sans-Bold", fontSize=11,
                            leading=15, spaceBefore=10, spaceAfter=7, keepWithNext=True),
        "cell": ParagraphStyle("Cell", parent=body, fontSize=8.5, leading=12,
                              spaceAfter=0, splitLongWords=True),
        "headcell": ParagraphStyle("HeadCell", parent=body, fontName="D2Sans-Bold",
                                  fontSize=8.5, leading=12, textColor=colors.white, spaceAfter=0),
        "bullet": ParagraphStyle("Bullet", parent=body, leftIndent=11, firstLineIndent=0,
                                bulletIndent=0, spaceAfter=4),
    }

def footer(canvas, doc):
    canvas.saveState()
    canvas.setStrokeColor(colors.HexColor("#007e80"))
    canvas.setLineWidth(1)
    canvas.line(52, PAGE_H - 40, PAGE_W - 52, PAGE_H - 40)
    canvas.setFillColor(colors.HexColor("#557080"))
    canvas.setFont("D2Sans", 8)
    canvas.drawString(52, PAGE_H - 30, "MINDCRIME  /  D2 - Yacine Ferdjallah")
    canvas.drawRightString(PAGE_W - 52, PAGE_H - 30, "R3 - 8 décembre 2026")
    canvas.setStrokeColor(colors.HexColor("#d5dfe6"))
    canvas.line(52, 40, PAGE_W - 52, 40)
    canvas.drawString(52, 26, "D2-B | Noyau incompatible minimal par inclusion")
    canvas.drawRightString(PAGE_W - 52, 26, str(doc.page))
    canvas.restoreState()

def table(lines, st):
    rows = [[x.strip() for x in line.strip().strip("|").split("|")] for line in lines]
    rows = [r for r in rows if not all(re.fullmatch(r":?-+:?", x) for x in r)]
    count = len(rows[0])
    widths = ([WIDTH * .32, WIDTH * .68] if count == 2
              else [WIDTH * .30, WIDTH * .10, WIDTH * .60] if count == 3
              else [WIDTH / count] * count)
    cells = [[Paragraph(inline(x), st["headcell"] if i == 0 else st["cell"])
              for x in row] for i, row in enumerate(rows)]
    t = Table(cells, colWidths=widths, repeatRows=1, hAlign="LEFT")
    t.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#183b52")),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.HexColor("#eef4f7"), colors.white]),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 8),
        ("RIGHTPADDING", (0, 0), (-1, -1), 8),
        ("TOPPADDING", (0, 0), (-1, -1), 7),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 7),
        ("LINEBELOW", (0, -1), (-1, -1), .4, colors.HexColor("#ccd7df")),
    ]))
    return t

def main():
    st = styles()
    lines = (MEMBRE / "R3.md").read_text(encoding="utf-8").splitlines()
    flow, i = [], 0
    while i < len(lines):
        line = lines[i].strip()
        if not line:
            i += 1
            continue
        if line == "<!-- pagebreak -->":
            flow.append(PageBreak())
        elif line.startswith("|"):
            block = []
            while i < len(lines) and lines[i].strip().startswith("|"):
                block.append(lines[i].strip())
                i += 1
            flow.extend([table(block, st), Spacer(1, 10)])
            continue
        elif line.startswith("!["):
            im = Image(str(MEMBRE / "part-ia-r3.png"), width=420, height=420 * 4.8 / 7.6)
            im.hAlign = "CENTER"
            flow.append(im)
        elif line.startswith("### "):
            flow.append(Paragraph(inline(line[4:]), st["h3"]))
        elif line.startswith("## "):
            flow.append(Paragraph(inline(line[3:]), st["h2"]))
        elif line.startswith("# "):
            flow.append(Paragraph(inline(line[2:]), st["title"]))
        elif line.startswith("- "):
            flow.append(Paragraph(inline(line[2:]), st["bullet"], bulletText="•"))
        else:
            para = [line]
            while i + 1 < len(lines) and lines[i + 1].strip() and not lines[i + 1].startswith(("#", "|", "- ", "![", "<!--")):
                i += 1
                para.append(lines[i].strip())
            flow.append(Paragraph(inline(" ".join(para)), st["body"]))
        i += 1
    DEST.parent.mkdir(parents=True, exist_ok=True)
    doc = SimpleDocTemplate(str(DEST), pagesize=A4, rightMargin=52, leftMargin=52,
                            topMargin=57, bottomMargin=52,
                            title="MINDCRIME - D2-B - Rapport individuel R3",
                            author="Yacine Ferdjallah", subject="R3 / v0.2.0 - noyau minimal par inclusion")
    doc.build(flow, onFirstPage=footer, onLaterPages=footer)
    print(DEST)

if __name__ == "__main__":
    main()
