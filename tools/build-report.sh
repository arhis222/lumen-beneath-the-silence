#!/bin/sh
# Rebuild the PDF from rapport.tex and the images in docs/screenshots/. LaTeX is optional for play.
set -eu
cd "$(dirname "$0")/.."
if ! command -v pdflatex >/dev/null 2>&1; then
  echo 'PDF rebuilding needs an existing LaTeX installation with pdflatex and TikZ.' >&2
  exit 1
fi
mkdir -p target/latex
pdflatex -interaction=nonstopmode -halt-on-error -output-directory=target/latex rapport.tex > target/latex/build-pass-1.log
pdflatex -interaction=nonstopmode -halt-on-error -output-directory=target/latex rapport.tex > target/latex/build-pass-2.log
cp target/latex/rapport.pdf rapport.pdf
echo 'LaTeX report ready: rapport.pdf'
