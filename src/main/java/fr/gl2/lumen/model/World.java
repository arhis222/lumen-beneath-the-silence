package fr.gl2.lumen.model;

import java.util.List;

/**
 * The playable world, independent of drawing or keyboard input. Units are world pixels.
 */
public final class World {
    private static final java.util.Map<Integer,List<Area>> FLOOR_CACHE=new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<Integer,List<Decoration>> SCENERY_CACHE=new java.util.concurrent.ConcurrentHashMap<>();
    public enum Kind {TORIEL, STAR, SIGN, KEY, TEA, GUARDIAN, TREASURE, DOOR, NORI, ECHO, MILO, IRIS, COOKIE, GEAR, LENS, BOOK, BELL_SUN, BELL_MOON, BELL_STAR, LAMP_LEFT, LAMP_MIDDLE, LAMP_RIGHT, MIRROR_A, MIRROR_B, MIRROR_C, ENGINE}

    public record Prop(Kind kind, double x, double y, String name, int destination) {
    }

    public record Area(int x, int y, int width, int height) {
        public boolean contains(double px, double py, int margin) {
            return px >= x + margin && px <= x + width - margin
                    && py >= y + margin && py <= y + height - margin;
        }
    }

    public enum Scenery { PILLAR, PLANT, BED, TABLE, SHELF, PIANO, FLOWERS, LEAVES, WATER, MOSAIC, RUG, PAINTING, WINDOW, ARMCHAIR, SOFA,
        POTTED_PLANT, FLOOR_LAMP, SMALL_TABLE, STOOL, COFFEE_TABLE, DINING_TABLE, TEAPOT, GOLD_RUG, GRAY_RUG, ROYAL_RUG, LIBRARY_RUG,
        LANDSCAPE, SNOW_PAINTING, PIRATE_BANNER, GOLD_FRAME, WALL_SCONCE, BLUE_SHELF, YELLOW_SHELF, GREEN_SHELF,
        BROKEN_COLUMN, BENCH, STATUE, CRYSTAL_TABLE, COMPUTER, STOVE, FRIDGE, TEA_BOXES,
        PRESENT, DUMMY, PET_BED, WOODEN_CHAIR, GRAND_PIANO, TRASH_CAN }

    /** Coordinates refer to the feet, so scenery and characters share depth ordering. */
    public record Decoration(Scenery kind, int x, int y, int width, int depth) {
        public boolean blocks(double px, double py) {
            return depth > 0 && px > x - width / 2.0 - 5 && px < x + width / 2.0 + 5
                    && py > y - depth - 3 && py < y + 4;
        }
    }

    private static Decoration d(Scenery kind, int x, int y, int width, int depth) {
        return new Decoration(kind, x, y, width, depth);
    }

    public record Room(int id, String name, String subtitle, String objective, List<Prop> props) {
        public Room {
            // Long rooms keep their entrance landmarks and extend the route beyond one screen.
            props = props.stream().map(p -> {
                if (id == 1 && p.kind() == Kind.DOOR && p.destination() == 2)
                    return new Prop(p.kind(), 930, 126, p.name(), p.destination());
                if (id == 8) {
                    if (p.kind() == Kind.DOOR && p.destination() == 6)
                        return new Prop(p.kind(), 240, 580, p.name(), p.destination());
                    if (p.kind() == Kind.DOOR && p.destination() == 9)
                        return new Prop(p.kind(), 450, 470, p.name(), p.destination());
                    int y = switch (p.kind()) {
                        case LAMP_LEFT -> 280; case LAMP_MIDDLE -> 360; case LAMP_RIGHT -> 440;
                        default -> -1;
                    };
                    if (y >= 0) return new Prop(p.kind(), 240, y, p.name(), p.destination());
                    if (p.kind() == Kind.STAR) return new Prop(p.kind(), 350, 520, p.name(), p.destination());
                }
                if (id == 10) {
                    if (p.kind() == Kind.MIRROR_B) return new Prop(p.kind(), 400, p.y(), p.name(), p.destination());
                    if (p.kind() == Kind.MIRROR_C || p.kind() == Kind.DOOR && p.destination() == 11)
                        return new Prop(p.kind(), 656, p.y(), p.name(), p.destination());
                }
                return p;
            }).toList();
        }

        public int width() { return id == 1 ? 960 : id == 10 ? 800 : 480; }
        public int height() { return id == 8 ? 600 : 240; }

        public List<Area> floors() {
            return FLOOR_CACHE.computeIfAbsent(id,ignored -> createFloors());
        }

        private List<Area> createFloors() {
            return switch (id) {
                case 1 -> List.of(new Area(20,40,440,184), new Area(440,90,500,90));
                case 8 -> List.of(new Area(20,40,440,184), new Area(180,200,120,300), new Area(20,420,440,164));
                case 10 -> List.of(new Area(20,40,440,184), new Area(440,80,220,110), new Area(620,40,160,184));
                default -> List.of(new Area(20,40,440,184));
            };
        }

        public List<Decoration> decorations() {
            return SCENERY_CACHE.computeIfAbsent(id,ignored -> createDecorations());
        }

        private List<Decoration> createDecorations() {
            var result = new java.util.ArrayList<Decoration>();
            // Each room is furnished as a distinct place, rather than sharing a template.
            switch(id) {
                case 0 -> {
                    result.add(d(Scenery.PILLAR,81,78,30,13));
                    for(int y=110;y<=150;y+=40)for(int x=159;x<=217;x+=58)result.add(d(Scenery.FLOWERS,x,y,0,0));
                    result.add(d(Scenery.BENCH,365,173,33,10));
                    result.add(d(Scenery.POTTED_PLANT,290,78,12,7));
                    result.add(d(Scenery.POTTED_PLANT,405,112,12,7));
                    result.add(d(Scenery.LEAVES,70,210,0,0));
                }
                case 1 -> {
                    result.add(d(Scenery.STATUE,82,88,30,13));
                    result.add(d(Scenery.SNOW_PAINTING,340,34,0,0));
                    for(int x=520;x<900;x+=160)result.add(d(Scenery.WALL_SCONCE,x,83,0,0));
                    result.add(d(Scenery.BROKEN_COLUMN,570,110,23,10));
                    result.add(d(Scenery.BENCH,150,206,33,10));
                    result.add(d(Scenery.STATUE,840,110,30,13));
                }
                case 2 -> {
                    result.add(d(Scenery.PLANT,402,78,28,13));
                    result.add(d(Scenery.BROKEN_COLUMN,78,78,23,10));
                    result.add(d(Scenery.FLOWERS,94,125,0,0));result.add(d(Scenery.FLOWERS,152,125,0,0));
                    result.add(d(Scenery.BENCH,365,188,33,10));
                    result.add(d(Scenery.PET_BED,90,205,32,10));
                    result.add(d(Scenery.LEAVES,410,211,0,0));
                    result.add(d(Scenery.SMALL_TABLE,155,212,21,12));result.add(d(Scenery.TEAPOT,155,194,0,0));
                }
                case 3 -> {
                    result.add(d(Scenery.STATUE,82,85,30,13));
                    result.add(d(Scenery.DUMMY,350,120,13,8));
                    result.add(d(Scenery.BENCH,350,200,33,10));
                    result.add(d(Scenery.WALL_SCONCE,160,35,0,0));result.add(d(Scenery.WALL_SCONCE,320,35,0,0));
                }
                case 4 -> {
                    result.add(d(Scenery.ROYAL_RUG,240,167,0,0));
                    result.add(d(Scenery.SNOW_PAINTING,335,34,0,0));
                    result.add(d(Scenery.PILLAR,82,78,30,13));result.add(d(Scenery.PILLAR,400,78,30,13));
                    result.add(d(Scenery.WALL_SCONCE,150,35,0,0));
                    result.add(d(Scenery.CRYSTAL_TABLE,370,170,24,10));
                    result.add(d(Scenery.FLOWERS,130,214,0,0));
                }
                case 5 -> {
                    result.add(d(Scenery.RUG,270,172,0,0));
                    result.add(d(Scenery.BED,90,168,42,40));
                    result.add(d(Scenery.SOFA,295,83,72,18));result.add(d(Scenery.ARMCHAIR,400,110,36,18));
                    result.add(d(Scenery.COFFEE_TABLE,380,164,56,22));result.add(d(Scenery.TEAPOT,380,140,0,0));
                    result.add(d(Scenery.LANDSCAPE,160,35,0,0));
                    result.add(d(Scenery.FLOOR_LAMP,230,86,12,8));
                    result.add(d(Scenery.FRIDGE,150,93,26,18));
                    result.add(d(Scenery.STOVE,195,90,18,12));
                }
                case 6 -> {
                    result.add(d(Scenery.GRAND_PIANO,240,80,31,16));
                    result.add(d(Scenery.WOODEN_CHAIR,180,170,11,8));
                    result.add(d(Scenery.WOODEN_CHAIR,260,170,11,8));
                    result.add(d(Scenery.WOODEN_CHAIR,395,191,11,8));
                    result.add(d(Scenery.PIRATE_BANNER,140,39,0,0));
                    result.add(d(Scenery.STATUE,395,79,30,13));
                }
                case 7 -> {
                    result.add(d(Scenery.COMPUTER,120,100,46,20));
                    result.add(d(Scenery.TABLE,355,128,30,25));
                    result.add(d(Scenery.TEA_BOXES,410,97,11,10));
                    result.add(d(Scenery.TEA_BOXES,425,115,11,10));
                    result.add(d(Scenery.PRESENT,90,196,15,10));
                    result.add(d(Scenery.TRASH_CAN,405,206,13,9));
                    result.add(d(Scenery.WOODEN_CHAIR,330,204,11,8));
                    result.add(d(Scenery.LANDSCAPE,310,35,0,0));
                }
                case 8 -> {
                    result.add(d(Scenery.STATUE,80,90,30,13));
                    result.add(d(Scenery.BROKEN_COLUMN,395,90,23,10));
                    result.add(d(Scenery.LEAVES,202,300,0,0));result.add(d(Scenery.LEAVES,280,460,0,0));
                    result.add(d(Scenery.BENCH,100,525,33,10));
                    result.add(d(Scenery.BENCH,385,565,33,10));
                    result.add(d(Scenery.WALL_SCONCE,120,411,0,0));
                    result.add(d(Scenery.WALL_SCONCE,370,411,0,0));
                }
                case 9 -> {
                    result.add(d(Scenery.LIBRARY_RUG,240,216,0,0));
                    result.add(d(Scenery.BLUE_SHELF,110,101,35,20));
                    result.add(d(Scenery.YELLOW_SHELF,190,101,35,20));
                    result.add(d(Scenery.SHELF,270,101,48,20));
                    result.add(d(Scenery.GREEN_SHELF,350,101,35,20));
                    result.add(d(Scenery.ARMCHAIR,95,187,36,18));
                    result.add(d(Scenery.SMALL_TABLE,145,207,21,12));
                    result.add(d(Scenery.FLOOR_LAMP,60,185,12,8));
                    result.add(d(Scenery.LANDSCAPE,255,35,0,0));
                }
                case 10 -> {
                    result.add(d(Scenery.GOLD_FRAME,330,34,0,0));
                    result.add(d(Scenery.STATUE,530,117,30,13));
                    result.add(d(Scenery.CRYSTAL_TABLE,330,197,24,10));
                    result.add(d(Scenery.WALL_SCONCE,700,35,0,0));
                }
                case 11 -> {
                    result.add(d(Scenery.WINDOW,145,40,0,0));result.add(d(Scenery.WINDOW,335,40,0,0));
                    result.add(d(Scenery.COMPUTER,370,100,46,20));
                    result.add(d(Scenery.CRYSTAL_TABLE,375,210,24,10));
                    result.add(d(Scenery.TEA_BOXES,85,110,11,10));
                    result.add(d(Scenery.BROKEN_COLUMN,410,175,23,10));
                }
                case 12 -> {
                    result.add(d(Scenery.GRAY_RUG,240,142,0,0));
                    result.add(d(Scenery.STATUE,100,130,30,13));result.add(d(Scenery.STATUE,380,130,30,13));
                    result.add(d(Scenery.PRESENT,160,191,15,10));result.add(d(Scenery.PRESENT,325,175,15,10));
                    result.add(d(Scenery.WALL_SCONCE,160,35,0,0));result.add(d(Scenery.WALL_SCONCE,320,35,0,0));
                }
                default -> { }
            }
            return List.copyOf(result);
        }

        public boolean walkable(double x, double y) {
            if (x < 26 || x > width()-26 || y < 24 || y > height()-16) return false;
            boolean floor = floors().stream().anyMatch(a -> a.contains(x,y,0));
            // Door thresholds extend through the north wall and out to the room edge.
            boolean threshold = props.stream().filter(p -> p.kind()==Kind.DOOR).anyMatch(p ->
                    Math.abs(x-p.x())<19 && Math.abs(y-p.y())<22);
            if (!floor && !threshold) return false;
            return decorations().stream().noneMatch(d -> d.blocks(x,y));
        }
    }

    private static Prop p(Kind k, int x, int y, String name) {
        return new Prop(k, x, y, name, -1);
    }

    private static Prop door(int x, int y, String name, int to) {
        return new Prop(Kind.DOOR, x, y, name, to);
    }

    public static final List<Room> ROOMS = List.of(
            new Room(0, "Awakening Garden", "01 / Among golden flowers", "Talk to Toriel. Head through the north door.", List.of(
                    p(Kind.TORIEL, 328, 110, "Toriel"), p(Kind.STAR, 110, 144, "Resting star"),
                    p(Kind.SIGN, 190, 150, "Old sign"), door(240, 28, "Whispering Hall", 1))),
            new Room(1, "Whispering Hall", "02 / A forgotten path", "Find the brass key in the garden to the east.", List.of(
                    p(Kind.STAR, 110, 142, "Resting star"), p(Kind.SIGN, 310, 156, "Door inscription"),
                    door(240, 28, "Sealed passage", 3), door(240, 220, "Awakening Garden", 0), door(450, 126, "Moon Garden", 2))),
            new Room(2, "Moon Garden", "03 / Things that grow in silence", "Take the key. Return to the sealed door in the hall.", List.of(
                    p(Kind.KEY, 350, 96, "Brass key"), p(Kind.TEA, 132, 166, "Star tea"),
                    p(Kind.SIGN, 240, 146, "Gardener's note"), door(30, 126, "Whispering Hall", 1))),
            new Room(3, "Guardian's Threshold", "04 / An obstacle need not be an enemy", "Meet the guardian. Find a way through.", List.of(
                    p(Kind.GUARDIAN, 240, 102, "Froggit"), p(Kind.STAR, 112, 174, "Resting star"),
                    door(240, 28, "Starlit Atrium", 4), door(240, 220, "Whispering Hall", 1))),
            new Room(4, "Starlit Atrium", "05 / The journey opens", "Visit the inn to the east, then follow the north passage.", List.of(
                    p(Kind.STAR,110,152,"Resting star"),p(Kind.SIGN,310,132,"Traveler's map"),
                    door(240,220,"Guardian's Threshold",3),door(450,126,"Wayfarer's Rest",5),door(240,28,"Bell Gallery",6))),
            new Room(5, "Wayfarer's Rest", "06 / A warm little stop", "Talk to Napstablook. Take a snack and a travel journal.", List.of(
                    p(Kind.NORI,290,108,"Napstablook"),p(Kind.COOKIE,170,148,"Butterscotch pie"),p(Kind.STAR,350,184,"Resting star"),
                    door(30,126,"Starlit Atrium",4))),
            new Room(6, "Bell Gallery", "07 / A remembered melody", "Read the poem. Ring the three bells in order.", List.of(
                    p(Kind.ECHO,330,184,"Echo Flower"),p(Kind.BELL_SUN,144,104,"Sun bell"),p(Kind.BELL_MOON,240,104,"Moon bell"),p(Kind.BELL_STAR,336,104,"Star bell"),
                    p(Kind.SIGN,110,184,"Bell poem"),door(240,220,"Starlit Atrium",4),door(450,126,"Clockwork Studio",7),door(240,28,"Lantern Walk",8))),
            new Room(7, "Clockwork Studio", "08 / The missing piece", "Help Rabbit Kid and collect the clockwork gear.", List.of(
                    p(Kind.MILO,280,108,"Rabbit Kid"),p(Kind.GEAR,156,142,"Clockwork gear"),p(Kind.SIGN,340,178,"Repair sketch"),door(30,126,"Bell Gallery",6))),
            new Room(8, "Lantern Walk", "09 / A pattern in the dark", "Find the keeper's verse. Match the lantern pattern.", List.of(
                    p(Kind.LAMP_LEFT,144,108,"Left lantern"),p(Kind.LAMP_MIDDLE,240,108,"Middle lantern"),p(Kind.LAMP_RIGHT,336,108,"Right lantern"),
                    p(Kind.SIGN,110,182,"Keeper's verse"),p(Kind.STAR,360,184,"Resting star"),
                    door(240,220,"Bell Gallery",6),door(450,126,"Quiet Archive",9),door(240,28,"Mirror Hall",10))),
            new Room(9, "Quiet Archive", "10 / A borrowed piece of sky", "Speak to Woshua. Read the book and collect the star crystal.", List.of(
                    p(Kind.IRIS,310,114,"Woshua"),p(Kind.LENS,164,142,"Star crystal"),p(Kind.BOOK,240,180,"Astronomer's notebook"),door(30,126,"Lantern Walk",8))),
            new Room(10, "Mirror Hall", "11 / Turn toward the light", "Read the diagram or the archive notebook. Align the mirrors.", List.of(
                    p(Kind.MIRROR_A,144,108,"First mirror"),p(Kind.MIRROR_B,240,108,"Second mirror"),p(Kind.MIRROR_C,336,108,"Third mirror"),
                    p(Kind.SIGN,110,184,"Mirror diagram"),door(240,220,"Lantern Walk",8),door(240,28,"Observatory",11))),
            new Room(11, "Observatory", "12 / Repair the sky", "Bring the gear and star crystal to the telescope.", List.of(
                    p(Kind.ENGINE,240,110,"Broken telescope"),p(Kind.STAR,110,180,"Resting star"),p(Kind.ECHO,350,170,"Echo Flower"),
                    door(240,220,"Mirror Hall",10),door(240,28,"Chamber of Light",12))),
            new Room(12, "Chamber of Light", "13 / The heart of the lost light", "Open the chest. Your long journey has led here.", List.of(
                    p(Kind.TREASURE,240,100,"Chest of light"),door(240,220,"Observatory",11)))
    );

    private World() {
    }
}
