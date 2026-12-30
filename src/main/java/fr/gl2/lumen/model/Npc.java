package fr.gl2.lumen.model;

import java.util.List;

/** Lines are chosen at the time of the meeting so they reflect current progress. */
record Npc(String name, boolean hostile, List<String> lines) {
    static Npc meet(World.Kind kind, int room, Journey journey) {
        return switch (kind) {
            case TORIEL -> new Npc("Toriel", false, List.of("Hello, little traveler. This is the home of forgotten lights.",
                    "You will find a key in the Moon Garden. It opens the door in the Whispering Hall.",
                    "Froggit guards the first passage. It may look fierce, but it understands kindness. Listen, then speak once more.",
                    "Remember to touch the stars. Their light heals you and saves your journey."));
            case GUARDIAN -> new Npc("Froggit", true, List.of("* Ribbit... Another stranger!",
                    "Froggit guards the passage. You can talk to it or fight."));
            case NORI -> new Npc("Napstablook", false, List.of("Oh! A traveler with actual feet. Mine have been missing for years. Welcome to my inn.",
                    "Take a slice of pie for the road. I wrote the old puzzle clues in this journal; it is yours now.",
                    "The bells remember the night: moon first, then star, then sun. You can read your journal from the bag anytime."));
            case ECHO -> new Npc("Echo Flower", false, journey.restored()
                    ? List.of("You brought back the sky. I had forgotten how many colors silence could hold.",
                    "The north door is open now. Thank you for listening.")
                    : room == 11 ? List.of("The telescope needs a gear and a crystal. Rabbit Kid tends the clockwork studio; Woshua keeps the archive.",
                    "You can go back for anything you missed. The stars will remember your progress.")
                    : List.of("I keep the gallery's sounds. Each bell has its own voice.",
                    "The poem tells you the order. A wrong note resets the melody, but you can always try again."));
            case MILO -> new Npc("Rabbit Kid", false, List.of("I can fix a clock, but I cannot persuade it to enjoy Mondays.",journey.melodySolved()?"You woke the bells! That means the old gear is safe to remove. Take it from my bench.":"The gear on my bench is held by the gallery's melody lock. Solve the bells first.",
                    "The observatory has been waiting for this gear. It also needs a star crystal from the archive."));
            case IRIS -> new Npc("Woshua", false, List.of("Please walk softly. The books are dreaming.",
                    "You may borrow the star crystal. Read the astronomer's notebook for the mirror directions.",
                    "A crystal is only useful when someone chooses to look through it. The observatory is north of the Mirror Hall."));
            default -> throw new IllegalArgumentException("Expected a character");
        };
    }
}
