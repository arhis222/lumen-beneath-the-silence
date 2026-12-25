# Lumen - Beneath the Silence

Overview

Software engineering project | INFO5 | 2026-2027

Analysis, design, user manual and project review

![The implemented adventure: original Undertale resources in a Java desktop application.](../../docs/screenshots/garden.png)

# Reading guide and delivery scope

Overview

The report follows the four sections required by the project brief. Analysis defines what the system does, design explains how it is built, the manual enables use without reading source code, and the review discusses validation and tradeoffs.

| Part | Contents |
| --- | --- |
| A. Analysis | Scope, actors, ten use cases, three system sequences, conceptual classes and implementation mapping. |
| B. Design | MVC architecture, concrete class diagrams, three implementation sequences, session, encounter and melody state models. |
| C. User manual | Installation, controls, inventory, navigation, encounter, checkpoints and recovery. |
| D. Review | Modeling tools, difficulties and solutions, validation, limitations and requirement traceability. |

## How to read the UML

An actor represents something outside the application. Solid association lines connect classes; arrowheads express navigability or dependencies. A filled diamond denotes ownership/composition. Multiplicities describe the number of related instances. Guards are written in brackets. In state diagrams, a slash introduces an effect. Dashed return messages in sequences are responses.

System sequence diagrams contain no Java calls. Design sequences use the real method names. Conceptual classes deliberately have no operations. Software diagrams select useful members rather than reproducing every getter. A label such as Timed turn or Active session is a diagram grouping, not an additional Java Mode constant.

## Files to deliver

The source archive contains rapport.pdf, readme.txt, all build inputs, the Maven launcher, tests and editable UML sources. There is no database, so install_bd.sql is not applicable.

# A1. Purpose and functional specification

A. Analysis

The player controls one character exploring a small underground world. Progress requires observing signs, talking to characters, obtaining and using objects, resolving a hostile encounter and opening the final treasure.

| ID | Requirement | Acceptance condition |
| --- | --- | --- |
| FR01 | Start and continue a journey | New game shows opening dialogue; Continue restores a valid checkpoint. |
| FR02 | Move and change rooms | Normalized movement respects room bounds and column obstacles; E activates nearby passages. |
| FR03 | Observe and interact | NPCs and signs provide paged English dialogue or contextual clues. |
| FR04 | Collect and carry objects | Collected objects disappear and their fixed bag pockets reflect possession. |
| FR05 | Use objects appropriately | Tea/pie heal; key opens one gate; gear and crystal repair the telescope; journal supplies clues. |
| FR06 | Handle hostility | FIGHT, ACT, ITEM and MERCY support timed attacks, defense, peace or retreat. |
| FR07 | Solve gates | Melody, lantern and mirror conditions control northward progression. |
| FR08 | Save and recover | Stars restore health and capture progress; restart can load the disk checkpoint. |
| FR09 | Discover a treasure | Only the repaired observatory route leads to the final chest and victory. |
| FR10 | Control the session | Pause, retry, restart, return to title and mute sound are supported. |

This implementation chooses a graphical Swing interface and Java 17.

## Non-functional requirements

| ID | Quality | Acceptance condition and status |
| --- | --- | --- |
| NFR01 | Performance | An update is requested every 16 ms. A late update advances movement and timers by 50 ms at most. No frame rate has been benchmarked. |
| NFR02 | Portability | The built JAR runs on a desktop with Java 17 or later, without database or network. Tests pass on Linux (JDK 21). run.bat compiles from relative paths, to support folder names with spaces; it has not been tested on Windows. |
| NFR03 | Usability | Every action is available from the keyboard, the main controls are shown on screen and the user manual lists all of them, a resized window keeps its aspect ratio, and losing focus pauses play or closes the bag. |

# A2. Actors and vocabulary

A. Analysis

## System boundary

The Player is the sole functional actor. Toriel, Froggit, Napstablook, Rabbit Kid, Woshua and Echo Flowers are the characters of the game and internal domain elements.

## Glossary

<b>Room:</b> a 480 x 240 world-coordinate area. <b>Prop:</b> an interactive NPC, item, sign, puzzle part or passage. <b>Passage:</b> a DOOR prop with a destination room id. <b>Bag:</b> eight fixed visual pockets. <b>Checkpoint:</b> validated progress sufficient to resume exploration. <b>Encounter:</b> a sequence of player choices and SOUL defense phases. <b>Kindness:</b> progress toward peaceful resolution. <b>Journey:</b> puzzle and later collectible progress.

The eight-pocket bag is a fixed presentation of supported item types. There is no general weight system, arbitrary stacking or inventory-full pickup failure. It is therefore not a general-purpose container.

# A3. Use-case overview

A. Analysis

The ten use cases describe complete player goals. Movement and confirmation are steps inside these goals, rather than independent use cases. No include or extend relation is needed between them.

![Figure 1. Player goals within the Lumen system boundary.](../../docs/uml/01-use-cases.png)

UC09 is the overall completion goal. UC02-UC08 support it, while UC01 and UC10 handle the session. Combat and puzzle use cases enrich the adventure without changing its main objective.

# A4. Use cases UC01-UC03

A. Analysis

## UC01 - Start or continue a journey

<b>Actor:</b> Player. <b>Trigger:</b> choose Begin or Continue on the title screen. <b>Precondition:</b> title screen displayed. <b>Main flow:</b> Begin resets room, health, items, encounter and puzzle progress, establishes a session checkpoint and presents the opening pages; completing them enters exploration. Continue restores the installed checkpoint and enters exploration. <b>Alternative:</b> Continue is unavailable when no checkpoint exists. A missing or malformed disk file leaves a new journey available. <b>Postcondition:</b> the hero is at a valid position with coherent progress. New game does not automatically overwrite the disk save; a star is needed for disk persistence.

## UC02 - Explore and travel

<b>Precondition:</b> exploration. The player presses movement keys; the system normalizes diagonal movement, checks each coordinate axis against Room.walkable and updates facing. The player approaches a passage and confirms. An open passage moves to its destination and places the hero near the matching return passage. <b>Alternatives:</b> walls stop movement; a locked passage explains its prerequisite and keeps the current room. At the moon gate, a carried key is consumed and the gate remains unlocked. <b>Postcondition:</b> the hero remains in a walkable position in the current or destination room.

## UC03 - Observe or talk

<b>Precondition:</b> exploration and a visible nearby sign or character. The nearest visible prop within 31 world units is selected. Confirm starts dialogue with a speaker and pages of text. Characters appear progressively with typing sounds. Confirm first reveals an unfinished page, then advances a finished page. The final page normally returns to exploration; Froggit instead begins the encounter. <b>Alternative:</b> with no nearby prop, a hint requests closer positioning. The hero cannot move during dialogue.

# A5. Use cases UC04-UC05

A. Analysis

## UC04 - Collect an object

<b>Actor:</b> Player. <b>Precondition:</b> exploration, object visible and within interaction distance. <b>Main flow:</b> the player confirms at the object; the system changes the possession flag or quantity, emits a pickup event and presents acquisition text. On returning to exploration, the world no longer displays a collected one-time object and the corresponding bag pocket is occupied. <b>Exception:</b> the clockwork gear cannot be collected before the melody is solved. The system explains the musical lock without changing possession. <b>Postcondition:</b> possession and visibility agree. Key, tea, pie, gear and crystal are pickups. The archive book only supplies text; the portable journal is given by Napstablook.

## UC05 - Inspect or use the bag

<b>Precondition:</b> exploration. Press I to open the eight-pocket bag. Arrows/WASD select a pocket, including empty pockets; selection wraps between rows and columns. The selected entry shows its original image, description and available action. Confirm or the Use button performs that item action. Tea restores up to 12 HP, pie up to 8 HP, both capped at 24. At full health they remain unconsumed during exploration. The journal opens clue dialogue. Key, gear and crystal explain their use location. I or Esc closes the bag.

<b>Alternatives:</b> an empty pocket displays an empty-pocket message; the bag cannot be opened during defense or an action menu, where ITEM offers available healing supplies instead. <b>Postcondition:</b> the hero returns to exploration or journal dialogue; consumed supplies disappear. The key is consumed at its passage and the gear/crystal are used together at the telescope, not by pressing Use in the bag.

## Object invariants

Tea quantity is zero or one. A key is not available again once its gate is opened. Pie collection and current pie possession are separate flags. A restored telescope requires both parts to have been obtained; restoration removes them from the bag presentation. The journal remains available after it is given.

# A6. Use case UC06 - Resolve an encounter

A. Analysis

<b>Trigger:</b> finish Froggit dialogue. <b>Preconditions:</b> guardian unresolved; player has positive health. <b>Main flow:</b> the system displays four action buttons. FIGHT selects a target and starts one right-to-left timing sweep lasting 2.8 seconds. Confirm stops it; proximity to the center determines damage. A missing confirmation causes zero damage. After a one-second result, a surviving foe starts a six-second defense phase. The player moves the SOUL inside the arena; surviving restores the action menu.

## Peaceful alternative

ACT offers Check, Talk and Compliment. Check provides information; Talk or Compliment increases kindness up to three. Two calming actions make Spare succeed. Each ACT action still consumes a turn and leads through the result and defense phases. MERCY then offers Spare or Flee. Successful Spare resolves the guardian peacefully and opens the path; premature Spare explains that the foe is not ready and begins another defense. Flee returns to exploration without resolving the guardian.

## Healing and cancellation

ITEM lists carried tea or pie. Consuming one heals and uses the turn. With no healing item, ITEM keeps the main action menu and reports the absence. X or Esc cancels a submenu without using a turn. During combat, a supply can be consumed even at full HP, unlike in the exploration bag.

## Defeat and postconditions

A projectile hit costs 3 HP and grants temporary invulnerability. At zero HP the defeat screen replaces defense. Confirm retries from the session checkpoint and resets transient encounter variables. Peaceful or forceful resolution sets resolved=true, suppresses the guardian prop and enables the north route. Forceful resolution occurs when boss HP reaches zero after the result display. Combat is a demo-specific rule set using Undertale interface artwork; it is not the original game engine.

# A7. Use cases UC07-UC10

A. Analysis

## UC07 - Solve the puzzle gates

<b>Precondition:</b> reach the gallery after the guardian. Read a clue and activate nearby puzzle props. Melody accepts Moon, Star, Sun; a wrong note clears the prefix, except Moon immediately starts a new valid prefix. A solved melody stays solved and releases the gear. Lanterns toggle bits and require only left and right lit. Mirrors rotate cyclically through Up, Right, Down, Left and require Down, Right, Left. Each north passage checks its condition at travel time. These conditions are deterministic and retryable; no puzzle can permanently trap the hero.

## UC08 - Save at a star

In exploration, interact with a star. Health becomes 24; a session checkpoint captures position, inventory and puzzle progress; a SAVE event requests disk persistence through the controller. Confirmation dialogue appears. A failed disk write displays a warning, while the session checkpoint remains usable. A later application launch validates and installs a saved checkpoint; Continue explicitly resumes it. Combat bullets and a partially completed timing sweep are never persisted.

## UC09 - Open the treasure

Carry both telescope parts to the observatory and interact with its engine prop. Missing parts cause explanatory text. With both parts found, restoration sets restored=true and opens the route to the Chamber of Light. Interacting with the final chest enters VICTORY and presents an ending according to how the guardian was resolved. Confirm on the ending starts a new journey.

## UC10 - Control the session

M toggles synthesized audio. Esc pauses active exploration, dialogue or timed combat; an open bag closes and a battle submenu returns to CHOICE instead. A pause retains the exact preceding mode; time does not advance while paused. Enter resumes, R begins again, and T returns to title. Focus loss clears held keys and invokes the model pause/close behavior. These restrictions avoid accidental continued movement or defense when the window loses focus.

# A8. System sequence - key and sealed passage

A. Analysis

The two visible interactions connect possession to room progression. The diagram makes no assumptions about classes or storage.

![Figure 2. UC04 pickup followed by UC02 passage interaction.](../../docs/uml/02-system-key.png)

The unlocked condition persists after the key is consumed. A later passage interaction therefore succeeds without another key. Failure leaves both location and possession unchanged.

# A9. System sequence - peaceful resolution

A. Analysis

This scenario illustrates one successful branch of UC06. The player alternates social actions and defense before requesting mercy.

![Figure 3. Two calming actions followed by Spare.](../../docs/uml/03-system-encounter.png)

This is a scenario, not every possible encounter trace. A defeat can interrupt either defense; FIGHT, ITEM and Flee are alternatives described in UC06 and modeled in the design state diagrams.

# A10. System sequence - save and resume

A. Analysis

The observable contract separates saving within the running session from a successful file write and a later application restart.

![Figure 4. UC08 persistence success and failure alternatives.](../../docs/uml/04-system-save.png)

A save confirmation reflects the restored health and session checkpoint. Disk success is not a second interactive step; the system records it through the SAVE event. If file loading fails on restart, a new game is still possible.

# A11. Conceptual domain model

A. Analysis

This diagram identifies concepts needed to describe the adventure. It deliberately contains no methods or technical GUI classes, following the analysis/design distinction.

![Figure 5. Analysis classes, associations and multiplicities.](../../docs/uml/05-analysis-classes.png)

Item means an item type in the limited demo. A room may offer an object while the bag carries that type; acquisition visibility is progress-dependent. Passage conditions and Puzzle progress are conceptual. The implementation has no Java class named Passage, Hero, Bag, Treasure or Encounter.

# A12. From domain concepts to implementation

A. Analysis

The domain model does not have one Java class per concept. The following table shows how each concept is implemented and why.

| Concept | Implementation | Reason |
| --- | --- | --- |
| Adventure / Hero | GameModel fields and operations | One current session stores room id, position, health and outcome. |
| Bag / Item | GameModel.Item, inventoryItem(slot), flags and quantity | Six supported types use fixed pockets; a generic container would add unused machinery. |
| Room / object description | World.Room and World.Prop records | Immutable definitions separate map content from changing progress. |
| Passage / lock | DOOR prop destination + GameModel.travel | One mechanism handles cardinal exits and progression guards. |
| Character / hostility | Prop kind + interact; guardian encounter state | NPC dialogue and Froggit hostility are behavior branches rather than inheritance trees. |
| Puzzle | Journey fields and predicates; ringBell and interact | Small deterministic puzzle state is easy to save and test. |
| Checkpoint | GameModel.SaveData + SaveStore | Immutable transfer data separates rules from disk operations. |
| Treasure | TREASURE prop + VICTORY mode | The final chest is one map prop; opening it ends the journey. |
| Encounter | GameModel bossHp, kindness, turn and combat modes | One guardian needs no separate Java class. |

This implementation is intentionally compact. GameModel has broad responsibility for several related rule systems, which is a maintenance tradeoff. Future growth could introduce Encounter and Inventory objects.

# B1. Architecture and MVC responsibilities

B. Design

Main is the composition root. It constructs a model, view, audio service, save store and controller on Swing's event-dispatch thread, then displays the window.

![Figure 6. Package responsibilities and dependency direction.](../../docs/uml/06-mvc-packages.png)

GameModel, World and Journey form the domain model. SaveStore lives in the model package but is a persistence adapter; domain rules never invoke it. GameView is one JPanel with several mode-dependent screens; Assets is its image-resource helper. GameController binds keyboard/mouse input, updates rules, consumes events and requests repaint. Soundscape is an output service driven by controller events. There is no registered model observer: the controller triggers repaint and the view reads the model.

# B2. Software classes - MVC collaborators

B. Design

The diagram shows actual classes and field relationships. Method parameters are abbreviated where types are evident; only selected operations are shown, for readability.

![Figure 7. Concrete MVC classes and collaborators.](../../docs/uml/07-software-classes.png)

The controller references externally constructed services; it does not own the model or view through a composition diamond. The view constructs and retains its Assets helper and its Camera. Timer, held keys and mode-aware press dispatch belong to input orchestration. Rendering and screen-to-logical coordinate conversion remain in the view.

# B3. Software classes - session and progress

B. Design

GameModel owns mutable Journey progress and holds at most one immutable SaveData checkpoint. UI code receives a defensive Journey copy rather than the mutable internal instance.

![Figure 8. Selected session and persistence-transfer members.](../../docs/uml/08-model-classes.png)

Mode, Event and Item are nested GameModel enums. The model also owns a list of Bullet instances with mutable x/y, final vx/vy and radius. SaveData contains full validated exploration progress; its journey field is encoded text. Journey also records cookie collection/possession and journal acquisition, omitted here for visual clarity. SaveData is not the live session and does not include bullets or transient combat timing.

# B4. Software classes - static world

B. Design

World declares thirteen immutable room descriptions. Each Room contains named Prop records, including DOOR entries with a destination room id.

![Figure 9. World definitions and navigation descriptions.](../../docs/uml/09-world-classes.png)

Room.walkable evaluates the room bounds, the floor areas, door thresholds and the footprints of solid scenery such as columns and furniture. Room also exposes width, height, floors and decorations, which are omitted from the figure. Prop does not draw, perform IO or mutate itself. GameModel.visible derives collectible availability from progress. GameModel.nearby searches visible descriptions and chooses the closest within 31 units. Travel looks up the opposite return passage and determines entry coordinates and facing.

# B5. Design sequence - input through MVC

B. Design

This sequence follows one press of the E key through view input binding, controller dispatch, model rules, persistence and a refreshed view.

![Figure 10. Save-star interaction through the implemented MVC structure.](../../docs/uml/10-mvc-save.png)

Swing InputMap/ActionMap bindings are installed by the controller on the view. interact mutates rules and queues SAVE. At the next timer update the controller drains the queue, obtains SaveData and calls SaveStore. Soundscape receives the event as a parallel output concern. repaint schedules rendering; the view queries state and never calls a rule-mutating method. A write failure becomes a model toast.

# B6. Design sequence - timed attack

B. Design

The controller forwards input and elapsed-time ticks; GameModel determines phase transitions and damage. GameView only reads normalized cursor position and result information.

![Figure 11. Target selection, timing, result and defense.](../../docs/uml/11-mvc-combat.png)

The cursor position is max(0, 1 - strikeTime/2.8). A center offset at most 0.07 yields 35 damage; otherwise damage falls toward the edges with a minimum of 1 for a confirmed hit. Timeout yields zero. RESULT lasts one second, after which a defeated foe resolves or a surviving foe starts DODGE. The renderer does not decide when a hit succeeds.

# B7. Design sequence - loading and continuing

B. Design

SaveStore loads data during controller construction. A valid file installs a checkpoint; it does not automatically bypass the title screen.

![Figure 12. Validation, checkpoint installation and explicit Continue.](../../docs/uml/12-mvc-resume.png)

SaveStore reports absent files as Optional.empty and malformed/unreadable data as IOException. Validation checks room id, walkable position, finite elapsed time, health, quantities and encoded Journey constraints. Continue calls restore and enters EXPLORE. The default path depends on script/JAR versus packaged Mac launch, as stated in the manual.

# B8. Session state model

B. Design

The state diagram groups active modes to keep the lifecycle readable. Active session and Encounter are explanatory composite states, not additional Mode constants.

![Figure 13. Session modes and completion/recovery transitions.](../../docs/uml/13-session-states.png)

PAUSE saves resume and restores that exact mode. Eligible pause requests exclude title, victory and defeat; Esc in a bag closes it, and Esc in a combat submenu cancels the submenu. Focus loss invokes togglePause directly after clearing held keys, so a bag closes while a combat submenu pauses. R from pause calls newGame, including opening DIALOGUE. Journal dialogue returns to EXPLORE when completed.

# B9. Encounter menu state model

B. Design

Explicit submenu modes keep cancellation separate from committing an action. The Timed turn grouping is expanded on the next page.

![Figure 14. Action selection, cancellation, Spare and Flee.](../../docs/uml/14-combat-states.png)

CHOICE, TARGET, ACT_MENU, ITEM_MENU and MERCY_MENU are actual Mode values. ITEM is guarded by available supplies; without them CHOICE remains active. Submenu cancellation calls backBattleMenu and does not advance a turn. Check, calming actions, healing and unsuccessful Spare all enter RESULT. Successful Spare bypasses timed defense and produces resolution dialogue.

# B10. Encounter timing and damage phases

B. Design

Time-driven transitions are model rules advanced by tick(dt). Pause prevents tick from progressing the active phase.

![Figure 15. STRIKE, RESULT, DODGE and their exit conditions.](../../docs/uml/15-timed-turn-states.png)

STRIKE has one sweep. RESULT presents the action response for one second. DODGE lasts six seconds, unless health reaches zero earlier. Defense movement is clamped to the 420 x 140 arena; speed is 135 units/s normally and 70 with Shift. Projectile hits cost 3 HP. Invulnerability starts at 0.8 seconds on defense entry and lasts one second after a hit. Kindness slows spawning and vertical projectile motion.

# B11. Melody progression state model

B. Design

Melody prefixes are state values in Journey, not objects or Java Mode constants. The diagram shows both wrong-note cases and irreversible completion.

![Figure 16. Moon, Star, Sun prefix recognition.](../../docs/uml/16-melody-states.png)

ringBell emits the corresponding note even after completion. A wrong Moon preserves melodyStep=1 as a fresh valid prefix; another wrong note resets to zero. Reaching step 3 sets melodySolved=true, emits PEACE and releases both the gallery passage and studio gear. Lanterns and mirrors use simple predicates: lanterns==5 and mirrorA==2, mirrorB==1, mirrorC==3.

# B12. Data, update loop and rendering decisions

B. Design

## Update and event flow

A coalescing Swing Timer requests updates every 16 ms. GameController computes real elapsed time, caps dt at 0.05 seconds, forwards held-key movement, calls tick, consumes all queued events and requests repaint. GameModel uses a Deque of Event values rather than referencing audio or storage. SELECT, STEP, PICKUP, SAVE, HIT, BATTLE, PEACE, WIN, VOICE and three bell events are output requests.

## Checkpoint persistence

SaveStore uses Java Properties. It validates SaveData before writing or returning it. save creates a temporary file in the same directory, writes the properties, then tries an atomic replacement and falls back to ordinary replacement if unsupported. Temporary files are cleaned in finally. The optional journey property defaults to an empty string for older saves. Journey.decode validates field counts, numeric ranges, boolean spelling and consistency such as restoration requiring both parts.

## Room transition

Walking into an open passage, or pressing E next to it, starts a 0.32-second fade. The room view darkens for 0.16 s, the model changes room at the darkest point, then the view brightens for 0.16 s. The fade blocks movement, interaction and the bag. It does not block Esc, which pauses and freezes the fade, or M, which toggles sound. A movement key still held takes effect again when the fade ends. Loading, retrying and fleeing do not fade.

## Visual rules

The logical screen is 960 x 640. Exploration maps a 480 x 240 world to a 2x viewport below an 88-pixel header. Resize handling preserves the full screen aspect ratio and centers it; logicalPoint applies the inverse transform for input. Original art is loaded or extracted once and uses nearest-neighbor interpolation. Backgrounds are cached per room. Props and the hero are ordered by foot position; foreground columns are redrawn when the hero passes behind them.

The original wall interior tile is distinct from its outer edge. Room edges use black negative space with floor passages. Open north exits use the original frame; currently blocked exits overlay the original closed door. Golden flowers and water use standalone original images. Small carried objects use selected integer enlargement; characters retain coherent native proportions.

# C1. Install, compile and launch

C. User manual

No account, password, database or downloaded save file is required. A desktop environment and a JDK 17 or later are needed to compile. After compilation, the JAR runs with Java 17+ and its bundled resources; no network connection is required for gameplay.

## Command line - macOS or Linux

<font name="Courier">./build.sh<br/>java -jar target/lumen-1.0.0.jar</font>

Run these commands from the project directory. The first command compiles sources, copies resources and creates the executable JAR. The second launches the game.

## Maven option

<font name="Courier">./mvnw test<br/>./mvnw package<br/>./mvnw exec:java</font>

The launcher downloads the official Maven distribution on first use and checks its SHA-512 checksum. Maven may also download its declared build plugins. A Windows machine can use an installed Maven with the same goals, or run run.bat from the project directory.

## IntelliJ IDEA

Open the project folder or pom.xml. Select a JDK 17+ and wait for the Maven import. Choose the shared Lumen run configuration and press the green Run button. The checked-in configuration is .run/Lumen.run.xml.

## macOS app

Double-click Play.command to build and run with the installed JDK. Alternatively build a standalone application with ./package-mac.sh and open dist/Lumen.app. Packaging requires macOS iconutil and a JDK that includes jpackage. The packaged application contains its own runtime. If dist/Lumen.app already exists, move the previous app before packaging again.

# C2. Controls and the bag

C. User manual

| Input | Action |
| --- | --- |
| Arrows / WASD | Move in exploration; select menu/bag entries; move the SOUL during defense. |
| E / Enter / Z / Space | Interact or confirm; reveal the current dialogue page before advancing it. |
| I | Open/close the bag during exploration. |
| X | Cancel a battle submenu. |
| Esc | Pause, close the bag, or cancel a battle submenu according to the current screen. |
| Shift | Slow SOUL movement during defense. |
| M | Toggle music and effects. |
| C on title | Continue a checkpoint if one is available. |
| 1 / 2 / 3 / 4 in CHOICE | Select FIGHT / ACT / ITEM / MERCY directly. |
| R / T while paused | Start a new journey / return to title. |

Approach an object until its E marker or bottom context label appears. Dialogue may need one confirmation to reveal a page and another to advance. The objective at the bottom gives the next exploration goal.

## Bag pockets

The bag has two rows of four pockets. Collected items show a preview; empty pockets remain visible. Fixed slots are key, tea, pie, gear, crystal and journal; two slots remain spare. Arrows/WASD move selection. Click a pocket to inspect it; double-click or choose Use to perform its action. During an encounter, use ITEM for healing rather than opening the bag.

Tea heals up to 12 HP and pie up to 8 HP; maximum health is 24. In exploration, full health prevents wasting these items. Key, gear and crystal are applied by interacting with the corresponding passage or telescope. Reading the journal opens several clue pages.

# C3. Route through the first rooms

C. User manual

The following walkthrough contains puzzle and progression spoilers. You can instead follow each room objective and read nearby inscriptions.

| Room | What to do |
| --- | --- |
| 01 Awakening Garden | Read the opening pages, talk to Toriel, touch a save star and use the north exit. |
| 02 Whispering Hall | The north gate is sealed. Take the east passage to the Moon Garden. |
| 03 Moon Garden | Collect the brass key and optional star tea. Return west. |
| 02 Whispering Hall | Use the north gate. The key is consumed and the gate stays open. |
| 04 Guardian's Threshold | Interact with Froggit, finish its pages, then resolve the encounter peacefully or by attacking. |
| 05 Starlit Atrium | The east side room is optional for clues and healing; the main route continues north. |
| 06 Wayfarer's Rest | Talk to Napstablook to receive the journal; collect the pie. Return west. |
| 07 Bell Gallery | Read the poem. Ring Moon, then Star, then Sun. A wrong note is retryable. Take the east room for a telescope part. |

A passage is taken by walking through its opening or by pressing E/Enter when you are close. The original door graphic indicates a blocked north exit. After satisfying its condition, the open frame replaces it. Side rooms remain reachable for backtracking. Save stars heal as well as recording progress.

![Figure 17. Room 01, Awakening Garden.](../../docs/screenshots/garden.png)

![Figure 18. Room 02, Whispering Hall.](../../docs/screenshots/corridor.png)

![Figure 19. Room 03, Moon Garden.](../../docs/screenshots/moon-garden.png)

![Figure 20. Room 05, Starlit Atrium.](../../docs/screenshots/atrium.png)

![Figure 21. Room 06, Wayfarer's Rest.](../../docs/screenshots/inn.png)

![Figure 22. Room 07, Bell Gallery.](../../docs/screenshots/gallery.png)

# C4. Later rooms and the treasure

C. User manual

| Room | What to do |
| --- | --- |
| 08 Clockwork Studio | After the melody is complete, take the gear near the bench. Rabbit Kid explains its purpose. Return west. |
| 09 Lantern Walk | Set left and right lanterns on and the middle off. This pattern opens the north door. The east room contains another part. |
| 10 Quiet Archive | Speak to Woshua, collect the star crystal and read the notebook. Return west. |
| 11 Mirror Hall | Set the first mirror Down, the second Right, the third Left. Each E rotates one quarter-turn. |
| 12 Observatory | Interact with the telescope while both gear and crystal are carried. Restoration uses the parts and opens the north route. |
| 13 Chamber of Light | Interact with the chest to finish. Confirm on the ending starts another journey. |

## If you are blocked

Check the nearby inscription or read the journal. Gear collection requires the melody; reaching the observatory requires correctly aligned mirrors; opening the final chamber additionally requires repairing the telescope. You can return to the studio and archive for missed parts. No wrong puzzle input is irreversible.

## Where progress is saved

Script and JAR launches use saves/lumen.properties relative to the working directory. The Mac app uses ~/Library/Application Support/Lumen/lumen.properties. For a custom path, launch with:<br/><font name="Courier">java -Dlumen.save=/full/path/save.properties -jar target/lumen-1.0.0.jar</font>

Disk saves are manual: touch a star before quitting. Starting a new game creates a session retry point but does not replace the disk file until you save. A damaged save displays a warning and a new journey remains available. Keep a backup before removing or replacing an existing save.

![Figure 23. Room 08, Clockwork Studio.](../../docs/screenshots/workshop.png)

![Figure 24. Room 10, Quiet Archive.](../../docs/screenshots/archive.png)

# C5. Encounter, pause and troubleshooting

C. User manual

## A peaceful route

Choose ACT and Talk or Compliment. Survive the defense phase. Repeat a calming action and survive again. Then choose MERCY and Spare. Two successful calming choices are sufficient. Check supplies information but does not raise kindness. Flee returns to the room and leaves the guardian unresolved.

## An attack route

Choose FIGHT, confirm Froggit as the target, and stop the white cursor near the middle of the original timing board. The sweep lasts 2.8 seconds; missing it does no damage. Strong centered hits do 35 damage against 65 initial boss HP, so two perfect hits can resolve the encounter. After an unsuccessful finishing blow or a social/item action, move the SOUL for six seconds to avoid projectiles. Shift makes precise defense movement slower.

## Pause and recovery

Esc during timed combat pauses it. X/Esc inside a submenu returns to the action buttons without spending a turn. At defeat, confirm to retry the session checkpoint; health and collected progress revert to that checkpoint. At pause, Enter resumes, R resets the journey, and T opens the title screen. Losing focus clears held movement and applies pause behavior. Use M to silence audio at any time.

| Problem | Resolution |
| --- | --- |
| Java missing / version error | Install or select JDK 17+; verify java -version and javac -version. |
| Maven initial download fails | Check internet access or use build.sh, which needs no Maven download. |
| Save warning | Check folder write permissions; use a writable custom lumen.save path. Session retry can still work. |
| No sound | Press M and check system output. If the audio device is unavailable, the game remains playable silently. |
| Run button unavailable | Open the project folder/pom.xml, set the JDK, finish import, then choose Lumen. |

![Figure 25. Timing the FIGHT attack against Froggit.](../../docs/screenshots/battle.png)

# D1. Modeling and design assessment

D. Project review

## Tools and modeling decisions

PlantUML 1.2025.10 produces the diagrams from editable .puml files. The Smetana layout engine avoids a separate Graphviz requirement for these diagrams. LaTeX typesets the A4 report, with self-contained TikZ vector diagrams. The UML sources are supplied with their rendered versions.

Analysis follows the course distinction between user goals and conceptual classes without operations. System sequences keep the application as a single participant. Design introduces selected software operations and collaborators, an explicit MVC input-to-output trace, and state models for behaviors where order matters. A domain-to-code mapping explains why Hero, Bag and Passage are concepts rather than extra Java classes.

## Responsibility and coupling

GameModel is the rule expert because it owns health, possessions and progression. World is the stable content description. SaveStore owns file encoding and replacement. GameController coordinates user events and output requests. Assets isolates resource extraction; GameView renders state. Main creates collaborators and closes controller/audio resources with the window. The model dependency boundary permits headless tests and another presentation without moving game rules.

## Tradeoffs

A switch-based Mode state machine is appropriate for the finite demo. It is not a polymorphic State-pattern implementation. An event queue decouples rules from audio and persistence. Fixed bag pockets simplify consistency but limit extensibility. GameModel combines inventory, dialogue, puzzles and combat, so adding many future features would justify separating these responsibilities.

# D2. Difficulties and implemented solutions

D. Project review

| Observed problem | Implemented solution |
| --- | --- |
| Walking frames changed facing or used shaded variants | Direction-specific atlas columns and dedicated animation regression checks. Facing remains stable when stopping and animation stops against walls. |
| Small objects and drifting save-star frames | Selected integer prop scales and frame-independent star centers; interaction prompts account for sprite height. |
| Front-facing sprites placed at side exits | Side exits use original Ruins floor exits bounded by black space; north exits use original open/closed graphics and current gate state. |
| Wall strips looked like repeated vertical borders | The middle wall tile is extracted separately from the wall base, and the original floor colors are used. |
| Water, flowers and leaves contained atlas grid lines | Flowers and water strips use standalone original images; leaves use the unmarked original Ruins tileset. |
| NPCs overlapped furniture / portraits stretched | The inn table was moved away from Napstablook, and dialogue portraits are fitted with proportional integer scaling. |
| Attack sweep too fast and menu behavior unclear | The sweep lasts 2.8 seconds, submenus have separate states, the result is displayed, and cancellation is covered by the combat checks. |
| Partial/corrupt saves or write interruption | Checkpoints are validated, older saves receive default values, and files are written through a temporary replacement file. |

# D3. Validation evidence and limitations

D. Project review

The tests are run with ./test.sh (JDK 21, Linux). The script compiles the production code and headless checks, verifies rules and exports snapshots from GameView itself.

| Validation | Evidence / coverage |
| --- | --- |
| ModelChecks | 67 game-rule checks: both endings, defeat, collisions, possessions, puzzle gates, checkpoints, save compatibility and pause. |
| AnimationChecks | Walking direction, unshaded frame selection, idle facing and blocked movement. |
| CombatChecks | Submenus, 2.8-second timing, misses, damage results, healing cancellation and fleeing. |
| RenderPreviews | 19 scenario screens plus all thirteen rooms, including exploration, bag, dialogue, combat and endings. |
| Mac package | Application image rebuilt with bundled runtime; signing integrity checked with codesign verification. |
| UML / PDF | Diagrams rendered with PlantUML; names and transition guards checked against the Java sources. |

## Practical limitations

There is one live session and one save slot. Checkpoints resume exploration, not an interrupted encounter. Room collisions cover room bounds, floor areas and the footprints of solid scenery such as columns and furniture; flat decorations such as rugs and flowers are not solid. The map is hand-authored and rendering uses one panel with multiple screens. Assets retain original resource proportions where possible, while a few small pickup icons are enlarged for readability. Music and typing voices are synthesized rather than original game recordings.

Portability relies on the Java platform. The 16 ms timer is a scheduling target; the frame rate has not been measured. Gameplay artwork remains third-party material and its use is credited. There is no external database or account configuration.

# D4. Requirement-to-code traceability

D. Project review

| Goal | Design / code anchors | Verification |
| --- | --- | --- |
| FR01 Start/continue | Figures 12-13; newGame, continueGame, SaveStore.load | Start/reset and checkpoint checks |
| FR02 Rooms/movement | Figure 9; Room.walkable, move, travel | Collision and return-door checks |
| FR03 Text/NPCs | Figures 3,13; interact, say, confirm, tick | Dialogue and encounter entry checks |
| FR04 Pickup/bag | Figure 5; visible, inventoryItem, useSelectedItem | Collection, consumption and bag checks |
| FR05 Object use | Figures 2,8; travel, ENGINE branch, useTea | Key consumption, repair and healing |
| FR06 Encounter | Figures 3,11,14,15; chooseBattle, resolveStrike, tick | CombatChecks and both encounter outcomes |
| FR07 Puzzles | Figure 16; Journey, ringBell, travel guards | Melody, lantern, mirror and repair checks |
| FR08 Checkpoints | Figures 4,10,12; saveData, validate, SaveStore | Save round trip, invalid and older saves |
| FR09 Treasure | Figure 13; TREASURE branch, VICTORY | Peaceful and forceful complete journeys |
| FR10 Session | Figure 13; togglePause, retry; controller press | Pause, resume, defeat and restart checks |

The implementation is the final reference for precise member names and constants. Diagrams omit getters and temporary values. Selected UML grouping states are explained alongside the corresponding mode lists. The project is a complete playable adventure, not a reusable Undertale engine.

# D5. Sources and delivery checklist

D. Project review

## Project and modeling references

The provided Projet de Genie Logiciel 2026-2027 brief defines the deliverable structure. Course chapters on analysis and design motivate actor boundaries, conceptual models without operations, responsibility assignment, low coupling and diagram/code consistency. Course exercise examples motivate explicit event, guard and time-transition notation.

PlantUML syntax documentation: https://plantuml.com/use-case-diagram ; https://plantuml.com/sequence-diagram ; https://plantuml.com/class-diagram ; https://plantuml.com/state-diagram . PlantUML is used as an authoring tool, not as a game dependency.

## Artwork and other material

Undertale was created by Toby Fox, with artwork by Toby Fox, Temmie Chang and credited contributors. Original images come from The Spriters Resource Undertale collection and fachinformatiker/undertale resource archive. Per-sheet credits and per-file URLs are preserved in CREDITS.md and assets/original/game/sources.json. Wiki Undertale FR Ressources supplies additional reference links. No decompiled GameMaker gameplay code is included. Artwork remains the property of its rights holders.

## Delivery contents

<b>rapport.pdf:</b> this single report containing the four required parts.<br/><b>readme.txt:</b> precise build and launch instructions.<br/><b>src/:</b> production Java, image resources and headless validation sources.<br/><b>pom.xml, mvnw, build.sh, test.sh:</b> build and verification entry points.<br/><b>Play.command, run.bat, .run/:</b> launchers and IntelliJ run configuration.<br/><b>docs/uml/:</b> editable diagram sources and rendered diagrams.<br/><b>docs/report/:</b> editable report content and requirements mapping.<br/><b>CREDITS.md and README.md:</b> attribution and repository guide.

The source archive excludes .git, local saves, temporary files, cached tools, IDE personal settings and generated target/dist outputs. No install_bd.sql is supplied because there is no database.
