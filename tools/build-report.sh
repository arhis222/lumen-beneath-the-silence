#!/bin/sh
# Rebuild the PDF from the self-contained LaTeX source. LaTeX is optional for play.
set -eu
cd "$(dirname "$0")/.."
if ! command -v pdflatex >/dev/null 2>&1; then
  echo 'PDF rebuilding needs an existing LaTeX installation with pdflatex and TikZ.' >&2
  echo 'You can also open rapport.tex in the Codex LaTeX editor.' >&2
  exit 1
fi
mkdir -p target/latex
pdflatex -interaction=nonstopmode -halt-on-error -output-directory=target/latex rapport.tex > target/latex/build-pass-1.log
pdflatex -interaction=nonstopmode -halt-on-error -output-directory=target/latex rapport.tex > target/latex/build-pass-2.log
cp target/latex/rapport.pdf rapport.pdf
echo 'LaTeX report ready: rapport.pdf'
