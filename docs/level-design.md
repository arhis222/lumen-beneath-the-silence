# Room layout and visual review

## Undertale references

The review compared the Ruins room data and door events in [fachinformatiker/undertale](https://github.com/fachinformatiker/undertale), especially `room_ruins1`, `room_ruins3`, `room_ruins7`, `obj_doorA`, and `obj_doorB`. The original room sizes include 320 × 480 vertical rooms and a 740 × 240 horizontal room, with a 320 × 240 world viewport rendered at twice its size. Door collision events start a fade and select an entrance before changing rooms.

The [open-utdr-maps viewer and extracted room previews](https://github.com/Bli-AIk/open-utdr-maps) supplied a second visual comparison for the floor silhouettes and connecting passages. Those previews are reference material; they are not shipped as game backgrounds. The demo continues to load the original sprite resources credited in `CREDITS.md`.

Lumen keeps its own story and puzzle routes. Its 480 × 240 world viewport accommodates the existing 960 × 640 interface; its room layouts are adaptations rather than copies of the original maps.

## Changes

- Whispering Hall: an entrance chamber opens onto a 960-pixel-wide room with a narrow eastward gallery.
- Lantern Walk: a 600-pixel-tall room joins two chambers with a narrow vertical passage. The three lanterns occupy successive sections of the route, while the archive branches off the lower chamber.
- Mirror Hall: an 800-pixel-wide gallery separates the three puzzle landmarks and places the north exit in the far chamber.
- Open exits trigger when the player walks over the boundary, in either direction. E remains available to inspect or use gates. Locks preserve their key, encounter and puzzle requirements.
- A 0.32-second fade covers the change of rooms. Movement and inventory input are frozen during the fade. The camera resets to the matching entrance rather than sliding across unrelated rooms.
- The camera has a dead zone, follows smoothly, and stops at world boundaries. Sampling uses whole world pixels to keep the artwork sharp.
- Scenery shares a foot-based depth sort with characters. Furniture has solid footprints, and the original water strips have a 20-pixel height rather than an empty 60-pixel canvas.
- Collectible key, gear and book images use native dimensions. The six-by-five-pixel tea sprite uses a modest twofold scale. Bag previews have their separate presentation size.
- The landing crater graphic was removed from the atrium, observatory and treasure chamber: that sprite belongs to the original fall scene. Original Ruins floor mosaics now decorate those rooms instead.
- Floor silhouettes, wall tiles, sparse vegetation and room-specific furniture replace the identical rectangular staging in every room.

## Room-specific furnishings

The final arrangement uses different groups of original assets for different locations. The unmodified source PNGs and per-file provenance are retained alongside the other game resources. All extracted furniture and decor keep their native world-pixel scale.

| Location | Furnishings and visual identity |
|---|---|
| Awakening Garden | Golden flower beds, garden bench, potted plants, one stone column |
| Whispering Hall | Original gold Home hallway rug, wall sconces, statues and broken columns |
| Moon Garden | Flower beds, vine column, pet bed, bench and tea table; no water strip |
| Guardian's Threshold | Practice dummy, bench, statue and paired wall sconces |
| Starlit Atrium | Original bordered Papyrus-room rug, pillars, landscape painting and crystal table |
| Wayfarer's Rest | The fish-pattern Undyne rug appears here only, with sofa, armchair, bed, fridge, stove and tea table |
| Bell Gallery | Undyne's piano, wooden audience chairs, pirate banner and statue |
| Clockwork Studio | Computer desk, tea boxes, work table, spare present box, stool and waste bin |
| Lantern Walk | A sparse stone corridor with broken columns, benches and sconces; no repeated carpet |
| Quiet Archive | Original checked library rug, blue/yellow/green bookshelves, reading chair and lamp |
| Mirror Hall | Original gray Home hallway rug, framed mirror, statue and crystal table |
| Observatory | Night windows, computer, supply boxes, broken column and crystal table |
| Chamber of Light | Compact gray rug, paired statues and sconces, treasure and gift boxes |

The gold and gray hallway rugs preserve their end borders and repeat only an original interior segment. The red checked library rug and bordered bedroom rug are extracted as complete rectangles. Furniture footprints keep all doors, collectibles and puzzle landmarks accessible. Tabletop objects share their supporting table's depth; rugs and wall attachments are background decorations. The old shared room template and repeated fish rugs, night windows, wall paintings and potted plants were removed.

## Verification

`./test.sh` checks both complete story routes and exports the actual renderer, including five scrolling viewpoints and `corridor-camera.gif`. Additional checks cover narrow-corridor walls, furniture footprints, all interaction landmarks, reciprocal entrance positions, automatic exits in all four directions, fade input locking, pause behavior, overshot boundaries, and camera clamps.

`./mvnw test` runs the same model, animation, combat and world regression checks through the IntelliJ-compatible Maven build.
