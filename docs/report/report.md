# Lumen - Beneath the Silence

Overview

Software engineering project | INFO5 | 2026-2027

Analysis, design, user manual and project review

Arhan UNAY · Adam TAWFIK · Rayyan BACHARI

# Table of contents

3 — A1. Purpose and functional specification

4 — A2. Actors and vocabulary

5 — A3. Use-case overview

6 — A4. Use cases UC01-UC03

7 — A5. Use cases UC04-UC05

8 — A6. Use case UC06 - Resolve an encounter

9 — A7. Use cases UC07-UC10

10 — A8. System sequence - key and sealed passage

11 — A9. System sequence - peaceful resolution

12 — A10. System sequence - save and resume

13 — A11. Conceptual domain model

14 — A12. From domain concepts to implementation

15 — B1. Architecture and MVC responsibilities

16 — B2. Software classes - MVC collaborators

17 — B3. Software classes - session and progress

18 — B4. Software classes - static world

19 — B5. Design sequence - input through MVC

20 — B6. Design sequence - timed attack

21 — B7. Design sequence - loading and continuing

22 — B8. Session state model

23 — B9. Encounter menu state model

24 — B10. Encounter timing and damage phases

25 — B11. Melody progression state model

26 — B12. Data, update loop and rendering decisions

27 — C1. Install, compile and launch

28 — C2. Controls and the bag

29 — C3. Route through the first rooms

30 — C4. Later rooms and the treasure

31 — C5. Encounter, pause and troubleshooting

32 — D1. Modeling and design assessment

33 — D2. Difficulties and implemented solutions

34 — D3. Validation evidence and limitations

35 — D4. Requirement-to-code traceability

36 — D5. Sources and delivery checklist

37 — D6. Lessons and next steps

# A1. Purpose and functional specification

A. Analysis

The player controls one character exploring a small underground world. Progress requires observing signs, talking to characters, obtaining and using objects, resolving a hostile encounter and opening the final treasure.

ID · Requirement · Acceptance condition

Functional Requirement 01 · Start and continue a journey · New game shows opening dialogue; Continue restores a valid checkpoint.

Functional Requirement 02 · Move and change rooms · Normalized movement respects room bounds and solid scenery; walking through an opening or pressing E at a passage changes room.

Functional Requirement 03 · Observe and interact · NPCs and signs provide paged English dialogue or contextual clues.

Functional Requirement 04 · Collect and carry objects · Collected objects disappear and their fixed bag pockets reflect possession.

Functional Requirement 05 · Use objects appropriately · Tea/pie heal; key opens one gate; gear and crystal repair the telescope; journal supplies clues.

Functional Requirement 06 · Handle hostility · FIGHT, ACT, ITEM and MERCY support timed attacks, defense, peace or retreat.

Functional Requirement 07 · Solve gates · Melody, lantern and mirror conditions control northward progression.

Functional Requirement 08 · Save and recover · Stars restore health and capture progress; restart can load the disk checkpoint.

Functional Requirement 09 · Discover a treasure · Only the repaired observatory route leads to the final chest and victory.

Functional Requirement 10 · Control the session · Pause, retry, restart, return to title and mute sound are supported.

Non-functional requirements

Non-functional Requirement 01 · Performance · An update is requested every 16 ms. A late update advances movement and timers by 50 ms at most. No frame rate has been benchmarked.

Non-functional Requirement 02 · Portability · The built JAR runs on a desktop with Java 17 or later, without database or network. Tests passed on macOS. run.bat compiles from relative paths, to support folder names with spaces; it has not been tested on Windows.

Non-functional Requirement 03 · Usability · Every action is available from the keyboard, the main controls are shown on screen and the user manual lists all of them, a resized window keeps its aspect ratio, and losing focus pauses play or closes the bag.

# A2. Actors and vocabulary

A. Analysis

System boundary

The Player is the sole functional actor. Toriel, Froggit, Napstablook, Rabbit Kid, Woshua and Echo Flowers are the characters of the game and internal domain elements.

Glossary

Room: a map area of 480 x 240 world units; the Whispering Hall, Lantern Walk and Mirror Hall are larger and scroll. Prop: an interactive NPC, item, sign, puzzle part or passage. Passage: a DOOR prop with a destination room id. Bag: eight fixed visual pockets. Checkpoint: validated progress sufficient to resume exploration. Encounter: a sequence of player choices and SOUL defense phases. Kindness: progress toward peaceful resolution. Journey: puzzle and later collectible progress.

The eight-pocket bag is a fixed presentation of supported item types. There is no general weight system, arbitrary stacking or inventory-full pickup failure. Distinguishing this from a general container prevents requirements that the implementation does not provide.

# A3. Use-case overview

![Player goals within the Lumen system boundary.](../../docs/uml/01-use-cases.png)

A. Analysis

The ten use cases describe complete player goals. Movement and confirmation are steps inside these goals, rather than independent use cases. No include/extend relation is added solely to decompose buttons.

UC09 is the overall completion goal. UC02-UC08 support it, while UC01 and UC10 handle the session. Combat and puzzle use cases enrich the required adventure without changing the main objective.

# A4. Use cases UC01-UC03

A. Analysis

UC01 - Start or continue a journey

Actor: Player. Trigger: choose Begin or Continue on the title screen. Precondition: title screen displayed. Main flow: Begin resets room, health, items, encounter and puzzle progress, establishes a session checkpoint and presents the opening pages; completing them enters exploration. Continue restores the installed checkpoint and enters exploration. Alternative: Continue is unavailable when no checkpoint exists. A missing or malformed disk file leaves a new journey available. Postcondition: the hero is at a valid position with coherent progress. New game does not automatically overwrite the disk save; a star is needed for disk persistence.

UC02 - Explore and travel

Precondition: exploration. The player presses movement keys; the system normalizes diagonal movement, checks each coordinate axis against Room.walkable and updates facing. The player walks through the opening of a passage, or approaches it and confirms. An open passage moves to its destination and places the hero near the matching return passage. Alternatives: walls stop movement; a locked passage explains its prerequisite and keeps the current room. At the moon gate, a carried key is consumed and the gate remains unlocked. Postcondition: the hero remains in a walkable position in the current or destination room.

UC03 - Observe or talk

Precondition: exploration and a visible nearby sign or character. The nearest visible prop within 31 world units is selected. Confirm starts dialogue with a speaker and pages of text. Characters appear progressively with typing sounds. Confirm first reveals an unfinished page, then advances a finished page. The final page normally returns to exploration; Froggit instead begins the encounter. Alternative: with no nearby prop, a hint requests closer positioning. Dialogue does not grant unrestricted movement.

# A5. Use cases UC04-UC05

A. Analysis

UC04 - Collect an object

Actor: Player. Precondition: exploration, object visible and within interaction distance. Main flow: the player confirms at the object; the system changes the possession flag or quantity, emits a pickup event and presents acquisition text. On returning to exploration, the world no longer displays a collected one-time object and the corresponding bag pocket is occupied. Exception: the clockwork gear cannot be collected before the melody is solved. The system explains the musical lock without changing possession. Postcondition: possession and visibility agree. Key, tea, pie, gear and crystal are pickups. The archive book supplies text; the portable journal is given by Napstablook, so the book is not falsely treated as another pickup.

UC05 - Inspect or use the bag

Precondition: exploration. Press I to open the eight-pocket bag. Arrows/WASD select a pocket, including empty pockets; selection wraps between rows and columns. The selected entry shows its original image, description and available action. Confirm or the Use button performs that item action. Tea restores up to 12 HP, pie up to 8 HP, both capped at 24. At full health they remain unconsumed during exploration. The journal opens clue dialogue. Key, gear and crystal explain their use location. I or Esc closes the bag.

Alternatives: an empty pocket displays an empty-pocket message; the bag cannot be opened during defense or an action menu, where ITEM offers available healing supplies instead. Postcondition: the hero returns to exploration or journal dialogue; consumed supplies disappear. The key is consumed at its passage and the gear/crystal are used together at the telescope, not by pressing Use in the bag.

Object invariants

Tea quantity is zero or one. A key is not available again once its gate is opened. Pie collection and current pie possession are separate flags. A restored telescope requires both parts to have been obtained; restoration removes them from the bag presentation. The journal remains available after it is given.

# A6. Use case UC06 - Resolve an encounter

A. Analysis

Trigger: finish Froggit dialogue. Preconditions: guardian unresolved; player has positive health. Main flow: the system displays four action buttons. FIGHT selects a target and starts one right-to-left timing sweep lasting 2.8 seconds. Confirm stops it; proximity to the center determines damage. A missing confirmation causes zero damage. After a one-second result, a surviving foe starts a six-second defense phase. The player moves the SOUL inside the arena; surviving restores the action menu.

Peaceful alternative

ACT offers Check, Talk and Compliment. Check provides information; Talk or Compliment increases kindness up to three. Two calming actions make Spare succeed. Each ACT action still consumes a turn and leads through the result and defense phases. MERCY then offers Spare or Flee. Successful Spare resolves the guardian peacefully and opens the path; premature Spare explains that the foe is not ready and begins another defense. Flee returns to exploration without resolving the guardian.

Healing and cancellation

ITEM lists carried tea or pie. Consuming one heals and uses the turn. With no healing item, ITEM keeps the main action menu and reports the absence. X or Esc cancels a submenu without using a turn. During combat the implementation permits consuming a supply even at full HP; this differs from exploration bag use and is documented rather than hidden.

Defeat and postconditions

A projectile hit costs 3 HP and grants temporary invulnerability. At zero HP the defeat screen replaces defense. Confirm retries from the session checkpoint and resets transient encounter variables. Peaceful or forceful resolution sets resolved=true, suppresses the guardian prop and enables the north route. Forceful resolution occurs when boss HP reaches zero after the result display. Combat is a demo-specific rule set using Undertale interface artwork; it is not the original game engine.

# A7. Use cases UC07-UC10

A. Analysis

UC07 - Solve the puzzle gates

Precondition: reach the gallery after the guardian. Read a clue and activate nearby puzzle props. Melody accepts Moon, Star, Sun; a wrong note clears the prefix, except Moon immediately starts a new valid prefix. A solved melody stays solved and releases the gear. Lanterns toggle bits and require only the top and bottom lights on. Mirrors rotate cyclically through Up, Right, Down, Left and require Down, Right, Left. Each north passage checks its condition at travel time. These conditions are deterministic and retryable; no puzzle can permanently trap the hero.

UC08 - Save at a star

In exploration, interact with a star. Health becomes 24; a session checkpoint captures position, inventory and puzzle progress; a SAVE event requests disk persistence through the controller. Confirmation dialogue appears. A failed disk write displays a warning, while the session checkpoint remains usable. A later application launch validates and installs a saved checkpoint; Continue explicitly resumes it. Combat bullets and a partially completed timing sweep are never persisted.

UC09 - Open the treasure

Carry both telescope parts to the observatory and interact with its engine prop. Missing parts cause explanatory text. With both parts found, restoration sets restored=true and opens the route to the Chamber of Light. Interacting with the final chest enters VICTORY and presents an ending according to how the guardian was resolved. Confirm on the ending starts a new journey.

UC10 - Control the session

M toggles synthesized audio. Esc pauses active exploration, dialogue or timed combat; an open bag closes and a battle submenu returns to CHOICE instead. A pause retains the exact preceding mode; time does not advance while paused. Enter resumes, R begins again, and T returns to title. Focus loss clears held keys and invokes the model pause/close behavior. These restrictions avoid accidental continued movement or defense when the window loses focus.

# A8. System sequence - key and sealed passage

![UC04 pickup followed by UC02 passage interaction.](../../docs/uml/02-system-key.png)

A. Analysis

The two visible interactions connect possession to room progression. The diagram makes no assumptions about classes or storage.

The unlocked condition persists after the key is consumed. A later passage interaction therefore succeeds without another key. Failure leaves both location and possession unchanged.

# A9. System sequence - peaceful resolution

![Two calming actions followed by Spare.](../../docs/uml/03-system-encounter.png)

A. Analysis

This scenario illustrates one successful branch of UC06. The player alternates social actions and defense before requesting mercy.

This is a scenario, not every possible encounter trace. A defeat can interrupt either defense; FIGHT, ITEM and Flee are alternatives described in UC06 and modeled in the design state diagrams.

# A10. System sequence - save and resume

![UC08 persistence success and failure alternatives.](../../docs/uml/04-system-save.png)

A. Analysis

The observable contract separates saving within the running session from a successful file write and a later application restart.

The star restores health and creates a session checkpoint immediately. A write failure displays a warning. After restart, Continue uses the last valid file on disk.

# A11. Conceptual domain model

![Analysis classes, associations and multiplicities.](../../docs/uml/05-analysis-classes.png)

A. Analysis

This diagram identifies concepts needed to describe the adventure. It deliberately contains no methods or technical GUI classes, following the analysis/design distinction.

Each collectible is either available in a room, carried in the bag or consumed. The brass key leaves the bag when the sealed passage opens. An item has at most one room or one bag as its container. The bag has eight pockets and supports six item types.

# A12. From domain concepts to implementation

A. Analysis

Several domain concepts share one implementation. The table links each concept to the code that stores its state or applies its rules.

Concept · Implementation · Reason

Adventure / Hero · GameModel and Hero · GameModel tracks the room and outcome. Hero owns movement, facing and health.

Bag / Item · Inventory and GameModel.Item · Inventory maps six item types to pockets and applies healing in both exploration and combat.

Room / object description · World.Room and World.Prop records · Immutable definitions separate map content from changing progress.

Passage / lock · DOOR prop destination + GameModel.travel · One mechanism handles cardinal exits and progression guards.

Character / hostility · World.Prop, Npc and Dialogue · Npc selects lines and hostility. Dialogue signals when the last page starts a battle.

Puzzle · Journey.playNote, toggleLantern and rotateMirror · Small deterministic puzzle state is easy to save and test.

Checkpoint · GameModel.SaveData + SaveStore · Immutable transfer data separates rules from disk operations.

Treasure · TREASURE prop + VICTORY mode · The final chest is one map prop; opening it ends the journey.

Encounter · GameModel and DodgeRound · GameModel handles choices and damage results. DodgeRound moves the heart and checks hits.

The same Hero survives room changes. On loading, GameModel rebuilds Inventory with the decoded Journey so the bag and puzzle gates share the same progress.

# B1. Architecture and MVC responsibilities

![Package responsibilities and dependency direction.](../../docs/uml/06-mvc-packages.png)

B. Design

Main is the composition root. It constructs a model, view, audio service, save store and controller on Swing's event-dispatch thread, then displays the window.

Figure 6 shows the package dependencies. Figure 8 details the objects inside the model. SaveStore lives in the model package but is a persistence adapter; domain rules never invoke it. GameView is one JPanel with several mode-dependent screens; Assets loads images and Camera follows the player within the room bounds. GameController binds keyboard/mouse input, updates rules, consumes events and requests repaint. Soundscape is an output service driven by controller events. The controller requests a repaint after each update. The view then reads the model.

# B2. Software classes - MVC collaborators

![Concrete MVC classes and collaborators.](../../docs/uml/07-software-classes.png)

B. Design

The diagram shows actual classes and field relationships. Method parameters are abbreviated where types are evident; selected operations are shown to keep A4 legible.

The controller references externally constructed services; it does not own the model or view through a composition diamond. The view constructs and retains its Assets helper. Timer, held keys and mode-aware press dispatch belong to input orchestration. GameView.hitTest uses the same bounds as rendering and returns an action and index. GameController dispatches that action without storing pixel coordinates.

# B3. Software classes - session and progress

![Selected session and persistence-transfer members.](../../docs/uml/08-model-classes.png)

B. Design

GameModel owns mutable Journey progress and holds at most one immutable SaveData checkpoint. UI code receives a defensive Journey copy rather than the mutable internal instance.

Mode, Event and Item are nested GameModel enums. DodgeRound owns the bullets and checks collisions. GameModel applies a hit to Hero and selects the next mode. SaveData contains full validated exploration progress; its journey field is encoded text. Journey also records cookie collection/possession and journal acquisition, omitted here for visual clarity. SaveData is not the live session and does not include bullets or transient combat timing.

# B4. Software classes - static world

![World definitions and navigation descriptions.](../../docs/uml/09-world-classes.png)

B. Design

World declares thirteen immutable room descriptions. Each Room contains named Prop records, including DOOR entries with a destination room id.

Room.walkable evaluates the room bounds, the floor areas, door thresholds and the footprints of solid scenery such as columns and furniture. The camera uses the room dimensions to stop at its edges. Prop does not draw, perform IO or mutate itself. GameModel.visible derives collectible availability from progress. GameModel.nearby searches visible descriptions and chooses the closest within 31 units. travel checks the gate and starts a 0.32-second fade. At its midpoint, arrive positions the player at the return passage.

# B5. Design sequence - input through MVC

![Save-star interaction through the implemented MVC structure.](../../docs/uml/10-mvc-save.png)

B. Design

This sequence follows one real E action through view input binding, controller dispatch, model rules, persistence and a refreshed view.

Swing InputMap/ActionMap bindings are installed by the controller on the view. interact mutates rules and queues SAVE. At the next timer update the controller drains the queue, obtains SaveData and calls SaveStore. Soundscape receives the event as a parallel output concern. repaint schedules rendering; the view queries state and never calls a rule-mutating method. A write failure becomes a model toast.

# B6. Design sequence - timed attack

![Target selection, timing, result and defense.](../../docs/uml/11-mvc-combat.png)

B. Design

The controller forwards input and elapsed-time ticks; GameModel determines phase transitions and damage. GameView only reads normalized cursor position and result information.

The cursor position is max(0, 1 - strikeTime/2.8). A center offset at most 0.07 yields 35 damage; otherwise damage falls toward the edges with a minimum of 1 for a confirmed hit. Timeout yields zero. RESULT lasts one second, after which a defeated foe resolves or a surviving foe starts DODGE. The renderer does not decide when a hit succeeds.

# B7. Design sequence - loading and continuing

![Validation, checkpoint installation and explicit Continue.](../../docs/uml/12-mvc-resume.png)

B. Design

SaveStore loads data during controller construction. A valid file installs a checkpoint; it does not automatically bypass the title screen.

SaveStore reports absent files as Optional.empty and malformed/unreadable data as IOException. Validation checks room id, walkable position, finite elapsed time, health, quantities and encoded Journey constraints. Continue calls restore and enters EXPLORE. The default path depends on script/JAR versus packaged Mac launch, as stated in the manual.

# B8. Session state model

![Session modes and completion/recovery transitions.](../../docs/uml/13-session-states.png)

B. Design

The state diagram groups active modes to keep the lifecycle readable. Active session and Encounter are explanatory composite states, not additional Mode constants.

PAUSE saves resume and restores that exact mode. Eligible pause requests exclude title, victory and defeat; Esc in a bag closes it, and Esc in a combat submenu cancels the submenu. Focus loss invokes togglePause directly after clearing held keys, so a bag closes while a combat submenu pauses. R from pause calls newGame, including opening DIALOGUE. Journal dialogue returns to EXPLORE when completed.

# B9. Encounter menu state model

![Action selection, cancellation, Spare and Flee.](../../docs/uml/14-combat-states.png)

B. Design

Explicit submenu modes keep cancellation separate from committing an action. The Timed turn grouping is expanded on the next page.

CHOICE, TARGET, ACT_MENU, ITEM_MENU and MERCY_MENU are actual Mode values. ITEM is guarded by available supplies; without them CHOICE remains active. Submenu cancellation calls backBattleMenu and does not advance a turn. Check, calming actions, healing and unsuccessful Spare all enter RESULT. Successful Spare bypasses timed defense and produces resolution dialogue.

# B10. Encounter timing and damage phases

![STRIKE, RESULT, DODGE and their exit conditions.](../../docs/uml/15-timed-turn-states.png)

B. Design

Time-driven transitions are model rules advanced by tick(dt). Pause prevents tick from progressing the active phase.

STRIKE has one sweep. RESULT presents the action response for one second. DODGE lasts six seconds, unless health reaches zero earlier. Defense movement is clamped to the 420 x 140 arena; speed is 135 units/s normally and 70 with Shift. Projectile hits cost 3 HP. Invulnerability starts at 0.8 seconds on defense entry and lasts one second after a hit. Kindness slows spawning and vertical projectile motion.

# B11. Melody progression state model

![Moon, Star, Sun prefix recognition.](../../docs/uml/16-melody-states.png)

B. Design

Melody prefixes are state values in Journey, not objects or Java Mode constants. The diagram precisely captures both wrong-note cases and irreversible completion.

ringBell emits the corresponding note even after completion. A wrong Moon preserves melodyStep=1 as a fresh valid prefix; another wrong note resets to zero. Reaching step 3 sets melodySolved=true, emits PEACE and releases both the gallery passage and studio gear. Lanterns and mirrors use simple predicates: lanterns==5 and mirrorA==2, mirrorB==1, mirrorC==3.

# B12. Data, update loop and rendering decisions

B. Design

Update and event flow

A coalescing Swing Timer requests updates every 16 ms. GameController computes real elapsed time, caps dt at 0.05 seconds, forwards held-key movement, calls tick, consumes all queued events and requests repaint. GameModel uses a Deque of Event values rather than referencing audio or storage. SELECT, STEP, PICKUP, SAVE, HIT, BATTLE, PEACE, WIN, VOICE and three bell events are output requests.

Checkpoint persistence

SaveStore uses Java Properties. It validates SaveData before writing or returning it. save creates a temporary file in the same directory, writes the properties, then tries an atomic replacement and falls back to ordinary replacement if unsupported. Temporary files are cleaned in finally. The optional journey property defaults to an empty string for older saves. Journey.decode validates field counts, numeric ranges, boolean spelling and consistency such as restoration requiring both parts.

Visual rules

The logical screen is 960 x 640. Exploration shows a 480 x 240 viewport at 2x below an 88-pixel header; a smooth camera follows the hero in the three larger rooms. Resize handling preserves the full screen aspect ratio and centers it; logicalPoint applies the inverse transform for input. Original art is loaded or extracted once and uses nearest-neighbor interpolation. Backgrounds are cached per room. Props and the hero are ordered by foot position; columns and furniture use the same depth ordering.

Room edges use black negative space with floor passages. Open north exits use the original frame; currently blocked exits overlay the original closed door. The garden uses a separate flower image to avoid atlas borders. Small carried objects use selected integer enlargement; characters retain coherent native proportions.

# C1. Install, compile and launch

C. User manual

No account, password, database or downloaded save file is required. A desktop environment and a JDK 17 or later are needed to compile. After compilation, the JAR runs with Java 17+ and its bundled resources; no network connection is required for gameplay.

Command line - macOS or Linux

~~~sh
./build.sh
java -jar target/lumen-1.0.0.jar
~~~

Run these commands from the project directory. The first command compiles sources, copies resources and creates the executable JAR. The second launches the game.

Maven option

~~~sh
./mvnw test
./mvnw package
./mvnw exec:java
~~~

The launcher downloads Maven 3.9.9 from Maven Central using curl and tar on first use and checks its SHA-512 checksum with shasum. Maven may also download its declared build plugins. A Windows machine can use an installed Maven with the same goals, or run run.bat from the project directory.

IntelliJ IDEA

Open the project folder or pom.xml. Select a JDK 17+ and wait for the Maven import. Choose the shared Lumen run configuration and press the green Run button. The checked-in configuration is .run/Lumen.run.xml.

macOS app

Double-click Play.command to build and run with the installed JDK. Alternatively build a standalone application with ./package-mac.sh and open dist/Lumen.app. Packaging requires macOS iconutil and a JDK that includes jpackage. The packaged application contains its own runtime. If dist/Lumen.app already exists, move the previous app before packaging again.

# C2. Controls and the bag

C. User manual

Input · Action

Arrows / WASD · Move in exploration; select menu/bag entries; move the SOUL during defense.

E / Enter / Z / Space · Interact or confirm; reveal the current dialogue page before advancing it.

I · Open/close the bag during exploration.

X · Cancel a battle submenu.

Esc · Pause, close the bag, or cancel a battle submenu according to the current screen.

Shift · Slow SOUL movement during defense.

M · Toggle music and effects.

C on title · Continue a checkpoint if one is available.

1 / 2 / 3 / 4 in CHOICE · Select FIGHT / ACT / ITEM / MERCY directly.

R / T while paused · Start a new journey / return to title.

Approach an object until its E marker or bottom context label appears. Dialogue may need one confirmation to reveal a page and another to advance. The objective at the bottom gives the next exploration goal.

Bag pockets

The bag has two rows of four pockets. Collected items show a preview; empty pockets remain visible. Fixed slots are key, tea, pie, gear, crystal and journal; two slots remain spare. Arrows/WASD move selection. Click a pocket to inspect it; double-click or choose Use to perform its action. During an encounter, use ITEM for healing rather than opening the bag.

Tea heals up to 12 HP and pie up to 8 HP; maximum health is 24. In exploration, full health prevents wasting these items. Key, gear and crystal are applied by interacting with the corresponding passage or telescope. Reading the journal opens several clue pages.

# C3. Route through the first rooms

C. User manual

The following walkthrough contains puzzle and progression spoilers. You can instead follow each room objective and read nearby inscriptions.

Room · What to do

01 Awakening Garden · Read the opening pages, talk to Toriel, interact with a save star and use the north exit.

02 Whispering Hall · The north gate is sealed. Take the east passage to the Moon Garden.

03 Moon Garden · Collect the brass key and optional star tea. Return west.

02 Whispering Hall · Use the north gate. The key is consumed and the gate stays open.

04 Guardian's Threshold · Interact with Froggit, finish its pages, then resolve the encounter peacefully or by attacking.

05 Starlit Atrium · The east side room is optional for clues and healing; the main route continues north.

06 Wayfarer's Rest · Talk to Napstablook to receive the journal; collect the pie. Return west.

07 Bell Gallery · Read the poem. Ring Moon, then Star, then Sun. A wrong note is retryable. Take the east room for a telescope part.

A passage is taken by walking through its opening or by pressing E/Enter when you are close. The original door graphic indicates a blocked north exit. After satisfying its condition, the open frame replaces it. Side rooms remain reachable for backtracking. Save stars heal as well as recording progress.

![Figure 17. Room 01, Awakening Garden.](../../docs/screenshots/garden.png)

![Figure 18. Room 02, Whispering Hall.](../../docs/screenshots/corridor.png)

![Figure 19. Room 03, Moon Garden.](../../docs/screenshots/moon-garden.png)

![Figure 20. Room 05, Starlit Atrium.](../../docs/screenshots/atrium.png)

![Figure 21. Room 06, Wayfarer's Rest.](../../docs/screenshots/inn.png)

![Figure 22. Room 07, Bell Gallery.](../../docs/screenshots/gallery.png)

# C4. Later rooms and the treasure

C. User manual

Room · What to do

08 Clockwork Studio · After the melody is complete, take the gear below the computer. Rabbit Kid explains its purpose. Return west.

09 Lantern Walk · Light the top and bottom lanterns. Leave the middle one off. The east room contains another part.

10 Quiet Archive · Speak to Woshua, collect the star crystal and read the notebook. Return west.

11 Mirror Hall · Set the first mirror Down, the second Right, the third Left. Each E rotates one quarter-turn.

12 Observatory · Interact with the telescope while both gear and crystal are carried. Restoration uses the parts and opens the north route.

13 Chamber of Light · Interact with the chest to finish. Confirm on the ending starts another journey.

If you are blocked

Check the nearby inscription or read the journal. Gear collection requires the melody; reaching the observatory requires correctly aligned mirrors; opening the final chamber additionally requires repairing the telescope. You can return to the studio and archive for missed parts. No irreversible incorrect puzzle input exists.

Where progress is saved

Script and JAR launches use saves/lumen.properties relative to the working directory. The Mac app uses ~/Library/Application Support/Lumen/lumen.properties. For a custom path, launch with:  java -Dlumen.save=/full/path/save.properties -jar target/lumen-1.0.0.jar

Disk saves are manual: touch a star before quitting. Starting a new game creates a session retry point but does not replace the disk file until you save. A damaged save displays a warning and a new journey remains available. Keep a backup before removing or replacing an existing save.

![Figure 23. Room 08, Clockwork Studio.](../../docs/screenshots/workshop.png)

![Figure 24. Room 10, Quiet Archive.](../../docs/screenshots/archive.png)

# C5. Encounter, pause and troubleshooting

C. User manual

A peaceful route

Choose ACT and Talk or Compliment. Survive the defense phase. Repeat a calming action and survive again. Then choose MERCY and Spare. Two successful calming choices are sufficient. Check supplies information but does not raise kindness. Flee returns to the room and leaves the guardian unresolved.

An attack route

Choose FIGHT, confirm Froggit as the target, and stop the white cursor near the middle of the original timing board. The sweep lasts 2.8 seconds; missing it does no damage. Strong centered hits do 35 damage against 65 initial boss HP, so two perfect hits can resolve the encounter. After an unsuccessful finishing blow or a social/item action, move the SOUL for six seconds to avoid projectiles. Shift makes precise defense movement slower.

Pause and recovery

Esc during timed combat pauses it. X/Esc inside a submenu returns to the action buttons without spending a turn. At defeat, confirm to retry the session checkpoint; health and collected progress revert to that checkpoint. At pause, Enter resumes, R resets the journey, and T opens the title screen. Losing focus clears held movement and applies pause behavior. Use M to silence audio at any time.

Problem · Resolution

Java missing / version error · Install or select JDK 17+; verify java -version and javac -version.

Maven initial download fails · Check internet access or use build.sh, which needs no Maven download.

Save warning · Check folder write permissions; use a writable custom lumen.save path. Session retry can still work.

No sound · Press M and check system output. If the audio device is unavailable, the game remains playable silently.

Run button unavailable · Open the project folder/pom.xml, set the JDK, finish import, then choose Lumen.

![Figure 25. Timing the FIGHT attack against Froggit.](../../docs/screenshots/battle.png)

# D1. Modeling and design assessment

D. Project review

Tools and modeling decisions

PlantUML 1.2025.10 produces the diagrams from editable .puml files. The Smetana layout engine avoids a separate Graphviz requirement for these diagrams. LaTeX typesets the A4 report, using numbered PNG exports from docs/uml. Each figure uses the same file as the reading copy. UML sources and rendered versions are supplied so labels and explanations can be revised together.

Analysis follows the course distinction between user goals and conceptual classes without operations. System sequences keep the application as a single participant. Design introduces selected software operations and collaborators, an explicit MVC input-to-output trace, and state models for behaviors where order matters. The mapping links Hero to movement, Bag to Inventory and Passage to a door prop with a destination.

Responsibility and coupling

GameModel coordinates Hero, Inventory, Journey, Dialogue and DodgeRound. The door drawing and the travel action consult the same lock rule. World is the stable content description. SaveStore owns file encoding and replacement. GameController coordinates user events and output requests. Assets isolates resource extraction; GameView renders state. Main creates collaborators and closes controller/audio resources with the window. The model dependency boundary permits headless tests and another presentation without moving game rules.

Tradeoffs

GameModel dispatches actions through a switch on Mode. An event queue decouples rules from audio and persistence. Fixed bag pockets simplify consistency but limit extensibility. GameModel still coordinates attack timing and encounter menus. A second opponent would justify extracting those rules into an encounter object.

# D2. Difficulties and implemented solutions

D. Project review

Observed problem · Implemented solution

Walking frames changed facing or used shaded variants · Direction-specific atlas columns and dedicated animation regression checks. Facing remains stable when stopping and animation stops against walls.

Small objects and drifting save-star frames · Selected integer prop scales and frame-independent star centers; interaction prompts account for sprite height.

Front-facing sprites placed at side exits · Use original Ruins floor exits bounded by black space; north exits use original open/closed graphics and current gate state.

Wall strips looked like repeated vertical borders · Extract the middle wall tile separately from the wall base; use original floor colors.

Flower and leaf crops showed grid lines · Load the flower image separately and crop leaves inside the tile boundaries.

NPCs overlapped furniture / portraits stretched · Move the inn table away from Napstablook and fit dialogue portraits using proportional integer scaling.

Attack sweep too fast and menu behavior unclear · Use a 2.8-second sweep, separate submenu states, result presentation and submenu cancellation tests.

Partial/corrupt saves or write interruption · Validate checkpoints, preserve old-save defaults and write through a temporary replacement file.

# D3. Validation evidence and limitations

D. Project review

The checks ran on macOS with JDK 25 targeting Java 17. Run ./test.sh to compile the game, exercise both routes and capture the screens drawn by GameView.

Validation · Evidence / coverage

ModelChecks · 82 checks covering both endings, defeat, collisions, items, gates, saves, pause, dialogue and mouse targets.

AnimationChecks · Walking direction, unshaded frame selection, idle facing and blocked movement.

CombatChecks · Submenus, 2.8-second timing, misses, damage results, healing cancellation and fleeing.

RenderPreviews · 19 scenarios, 13 rooms, 4 mirror directions and 5 camera positions.

WorldChecks · Tests camera limits, furniture collisions, entrance positions and transitions in all four directions.

UML / PDF · PlantUML syntax rendered; report page layout inspected; source names and transition guards checked against Java.

Practical limitations

There is one live session and one save slot. Checkpoints resume exploration, not an interrupted encounter. Room collisions cover room bounds, floor areas and the footprints of solid scenery such as columns and furniture; flat decorations such as rugs and flowers are not solid. The map is hand-authored and rendering uses one panel with multiple screens. Assets retain original resource proportions where possible, while a few small pickup icons are enlarged for readability. Music and typing voices are synthesized rather than original game recordings.

The Swing timer requests a refresh every 16 ms. If a frame is delayed, the controller limits the simulation step to 50 ms.

# D4. Requirement-to-code traceability

D. Project review

Goal · Design / code anchors · Verification

Functional Requirement 01: Start/continue · Figures 12-13; newGame, continueGame, SaveStore.load · Start/reset and checkpoint checks

Functional Requirement 02: Rooms/movement · Figure 9; Room.walkable, move, travel · Collision and return-door checks

Functional Requirement 03: Text/NPCs · Figures 3,13; interact, say, confirm, tick · Dialogue and encounter entry checks

Functional Requirement 04: Pickup/bag · Figure 5; visible, inventoryItem, useSelectedItem · Collection, consumption and bag checks

Functional Requirement 05: Object use · Figures 2,8; travel, ENGINE branch, useTea · Key consumption, repair and healing

Functional Requirement 06: Encounter · Figures 3,11,14,15; chooseBattle, resolveStrike, tick · CombatChecks and both encounter outcomes

Functional Requirement 07: Puzzles · Figure 16; Journey, ringBell, travel guards · Melody, lantern, mirror and repair checks

Functional Requirement 08: Checkpoints · Figures 4,10,12; saveData, validate, SaveStore · Save round trip, invalid and older saves

Functional Requirement 09: Treasure · Figure 13; TREASURE branch, VICTORY · Peaceful and forceful complete journeys

Functional Requirement 10: Session · Figure 13; togglePause, retry; controller press · Pause, resume, defeat and restart checks

# D5. Sources and delivery checklist

D. Project review

Project and modeling references

The provided Projet de Genie Logiciel 2026-2027 brief defines the deliverable structure. Course chapters on analysis and design motivate actor boundaries, conceptual models without operations, responsibility assignment, low coupling and diagram/code consistency. Course exercise examples motivate explicit event, guard and time-transition notation.

PlantUML syntax documentation:  https://plantuml.com/use-case-diagram  https://plantuml.com/sequence-diagram  https://plantuml.com/class-diagram  https://plantuml.com/state-diagram. PlantUML is used as an authoring tool, not as a game dependency.

Artwork and other material

Undertale was created by Toby Fox, with artwork by Toby Fox, Temmie Chang and credited contributors. Original images come from The Spriters Resource Undertale collection and fachinformatiker/undertale resource archive. Per-sheet credits and per-file URLs are preserved in CREDITS.md and assets/original/game/sources.json. Wiki Undertale FR Ressources supplies additional reference links. No decompiled GameMaker gameplay code is included. The source links document attribution. No explicit redistribution licence for the original sprites was verified.

Delivery contents

rapport.pdf: this single report containing the four required parts.  rapport.tex: LaTeX source using docs/uml/ and docs/screenshots/.  readme.txt: precise build and launch instructions.  src/: production Java, image resources and headless validation sources.  pom.xml, mvnw, build.sh, test.sh: build and verification entry points.  Play.command, run.bat, .run/: launchers and IntelliJ run configuration.  docs/uml/: editable diagram sources and rendered diagrams.  docs/report/: a reading copy and structured outline.  CREDITS.md and README.md: attribution and repository guide.

The game stores a local properties file. No database setup is required.

# D6. Lessons and next steps

D. Project review

Both routes cross the same thirteen rooms. At the guardian, the player can end the encounter by calming the opponent or by attacking. The ending reflects this choice.

Technical difficulties

Reusing original sprite sheets was the first obstacle: walking frames were mixed with shaded variants, some flower images included atlas grid lines, and small objects were hard to read, so frames had to be extracted individually and scaled by whole numbers. The world then grew from single-screen rooms into larger scrolling rooms, which forced a rework of collisions, door thresholds and exit detection, including the case where a long frame overshoots a doorway. Combat needed careful timing: the attack sweep was too fast at first, and cancelling a submenu had to be kept separate from committing a turn. Finally, persistence had to survive missing, partial or corrupt files, which led to validation before writing and loading and to writing through a temporary file.

Organization and consistency

Moving the lanterns into a vertical corridor exposed a mismatch between the map and its clues. The sign, interaction labels and manual now refer to the top, middle and bottom positions. The save format still uses the same three bits.

Lessons and next steps

DodgeRound isolates projectile movement and hit detection. Attack timing and menu choices still share GameModel with session transitions. A second opponent would provide a concrete test for which combat rules can be shared.
