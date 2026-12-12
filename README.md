# Lumen — Beneath the Silence

A small pixel-art adventure through forgotten ruins. Explore quiet rooms, meet familiar faces, uncover a lost melody, and choose how to face the monster guarding your path.

Built in Java, Lumen combines exploration, dialogue, inventory puzzles, and turn-based encounters with Undertale artwork and a compact, self-contained story.

![Battle timing and original action buttons](docs/screenshots/battle.png)

## The adventure

- **Thirteen connected rooms** with long horizontal galleries, a vertical lantern corridor, side rooms, backtracking, and a final treasure.
- **Scrolling exploration:** a smooth camera follows within room bounds, and walking through an open exit fades into the matching entrance.
- **Distinct room decor:** gold corridor runners, a bordered atrium rug, a checked library carpet, colorful shelves, a piano gallery, computer workstations, stone statues, garden benches, and a furnished inn.
- **Consistent sprite scale and depth:** original furniture, smaller collectibles, solid furniture footprints, and correct foreground layering.
- **Familiar characters:** Frisk, Toriel, Froggit, Napstablook, Rabbit Kid, Woshua, and Echo Flowers.
- **Three puzzle gates:** a melody sequence, a lantern pattern, and rotating mirrors.
- **An eight-pocket bag** with item previews, healing supplies, and a journal of clues.
- **FIGHT, ACT, ITEM, and MERCY:** time your attack, dodge projectiles, make peace, or flee.
- **Manual checkpoints** that restore health and preserve puzzle and inventory progress.
- **Dialogue typing sounds**, background music, and a sound toggle.

![The Bell Gallery](docs/screenshots/gallery.png)

## Play

### IntelliJ IDEA

1. Open this folder or `pom.xml` as a project.
2. Choose a **JDK 17 or later** and allow Maven to finish importing.
3. Select **Lumen** in the run configuration menu and press the green **Run** button.

The shared configuration is included in `.run/Lumen.run.xml`.

### macOS

Double-click **Play.command** with Java 17 or later installed. To build a standalone app with its own runtime:

```sh
./package-mac.sh
```

Then open `dist/Lumen.app`. Building the Mac package requires a JDK with `jpackage` and macOS `iconutil`.

### Command line

```sh
./build.sh
java -jar target/lumen-1.0.0.jar
```

On Windows, use `run.bat`, or launch the JAR with Java 17 or later. Maven is optional:

```sh
./mvnw test
./mvnw package
./mvnw exec:java
```

The Maven launcher downloads the official Apache Maven distribution on first use and verifies its checksum. After building, the game runs offline.

## Controls

| Key | Action |
|---|---|
| Arrow keys / WASD | Move, select options, or move the SOUL during defense |
| E / Enter / Z / Space | Interact or confirm; reveal a dialogue page, then advance it |
| I | Open or close the bag |
| X | Return from a battle submenu |
| Shift | Move the SOUL more slowly |
| Esc | Pause, close the bag, or return from a battle submenu |
| M | Toggle music and sound effects |
| C on the title screen | Continue a saved journey |

The mouse also supports menus and bag pockets. The attack bar makes one right-to-left sweep in **2.8 seconds**; stopping near the center gives the strongest hit.

## Saves

Interact with a glowing star to save and restore health. Saving is manual.

- Script and JAR launches: `saves/lumen.properties` in the working directory.
- Packaged Mac app: `~/Library/Application Support/Lumen/lumen.properties`.

A custom save location can be supplied with `-Dlumen.save=/full/path/save.properties`. Older save files remain supported.

## Development

The project follows a model–view–controller structure:

| Package | Responsibility |
|---|---|
| `model` | Game states, rooms, puzzles, inventory, combat, and saves |
| `view` | Atlas extraction, sprite placement, and interface rendering |
| `controller` | Input, frame updates, checkpoints, and audio events |
| `audio` | Synthesized music, effects, and dialogue typing voices |

Original source images are kept in `src/main/resources/assets/original/`. Character and object graphics are extracted or loaded from Undertale resources; pixel art uses nearest-neighbor scaling.

Run the checks and render sample screens with:

```sh
./test.sh
```

The checks cover room geometry, automatic exits, fade timing, camera bounds, furniture collisions, both endings, puzzle gates, collectibles, inventory use, save compatibility, animation directions, combat timing, submenu cancellation, defeat, and retry. Nineteen scenario screens, all thirteen rooms, five scrolling viewpoints, and a camera animation are written to `target/previews/`.

## Project documentation

[Project report](rapport.pdf) contains analysis, design, a user manual, and a project review in one A4 document. [Build and run instructions](readme.txt) provide the exact commands required for the course delivery.

Sixteen editable [UML models](docs/uml/README.md) cover use cases, system sequences, conceptual and software classes, MVC interactions, and state transitions. The editable LaTeX source is `rapport.tex`, with all UML diagrams embedded as TikZ vectors. Rebuild the PDF with `tools/build-report.sh`; the game does not require LaTeX.

## Credits

Lumen is an independent, noncommercial fan demo. Undertale characters and artwork belong to Toby Fox and their respective rights holders. See [CREDITS.md](CREDITS.md) for the sprite sources and contributors. The Java gameplay and story are specific to this demo; no Undertale GameMaker gameplay code is included.
