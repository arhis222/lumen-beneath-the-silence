package fr.gl2.lumen.model;

import java.util.List;

/**
 * The playable world, independent of drawing or keyboard input. Units are world pixels.
 */
public final class World {
    public enum Kind {TORIEL, STAR, SIGN, KEY, TEA, GUARDIAN, TREASURE, DOOR, NORI, ECHO, MILO, IRIS, COOKIE, GEAR, LENS, BOOK, BELL_SUN, BELL_MOON, BELL_STAR, LAMP_LEFT, LAMP_MIDDLE, LAMP_RIGHT, MIRROR_A, MIRROR_B, MIRROR_C, ENGINE}

    public record Prop(Kind kind, double x, double y, String name, int destination) {
    }

    public record Room(int id, String name, String subtitle, String objective, List<Prop> props) {
        public boolean walkable(double x, double y) {
            if (x < 26 || x > 454 || y < 24 || y > 224) return false;
            // Two stone columns leave a broad central corridor in every room.
            return !(x > 70 && x < 92 && y > 48 && y < 84)
                    && !(x > 388 && x < 410 && y > 48 && y < 84);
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
