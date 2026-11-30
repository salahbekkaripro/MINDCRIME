.PHONY: all equipe rapport-r2 rendu-r1 rendu-r2 rendus release

PYTHON ?= python3
export VERSION

all: equipe

equipe:
	$(PYTHON) outils/generate_pdf.py

rapport-r2: rendu-r2

rendu-r1:
	$(PYTHON) -B outils/generate_rendu.py R1 --actualiser

rendu-r2:
	$(PYTHON) -B outils/generate_rendu.py R2 --actualiser

rendus: rendu-r1 rendu-r2

release:
	@test -n "$$VERSION" || (echo "VERSION est obligatoire, par exemple VERSION=v0.1.0" >&2; exit 2)
	$(PYTHON) -B outils/generate_release.py "$$VERSION"
