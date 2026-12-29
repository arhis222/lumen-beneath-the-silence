# Lumen UML models

Sixteen editable PlantUML diagrams document the implemented adventure. Analysis uses a single system boundary and conceptual classes without methods; design uses real Java classes, method calls and guarded state transitions.

Sources are `.puml`. PNG and SVG files are standalone previews. The PDF embeds TikZ vectors. Figures retain the numbers in their source filenames. Figure 9 describes room geometry. Figure 10 traces the save action through MVC. Figures 13 to 16 cover session, combat and melody states.

To regenerate with PlantUML 1.2025.10 and Java:

```sh
java -Djava.awt.headless=true -jar /path/to/plantuml.jar -failfast2 -tpng docs/uml/*.puml
java -Djava.awt.headless=true -jar /path/to/plantuml.jar -failfast2 -tsvg docs/uml/*.puml
./tools/build-report.sh
```

Run these commands from the project root. PDF rebuilding uses an existing LaTeX installation with pdflatex and TikZ; it is not required for the game. PlantUML's Smetana engine is selected in each source. Syntax references: [use cases](https://plantuml.com/use-case-diagram), [classes](https://plantuml.com/class-diagram), [sequences](https://plantuml.com/sequence-diagram), [states](https://plantuml.com/state-diagram).

Edit `rapport.tex` to change report content. Screenshots are loaded from docs/screenshots/. Diagrams are embedded as TikZ vectors corresponding to the supplied PlantUML models; regenerate the matching embedded macro when revising a UML source. `docs/report/` preserves the text outline and reading copy. Grouping states such as Active session and Timed turn are explained in the report and are not Java enum constants. Selected members are abbreviated for readability; source code is authoritative for complete signatures.
