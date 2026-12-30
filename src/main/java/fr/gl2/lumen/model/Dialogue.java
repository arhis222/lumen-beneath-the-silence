package fr.gl2.lumen.model;

import java.util.List;

/** A conversation advances by revealing the current line, then changing pages. */
final class Dialogue {
    enum Next { READING, EXPLORE, BATTLE }

    private String speaker = "";
    private List<String> pages = List.of();
    private int page, revealed;
    private double elapsed;
    private boolean battle;

    void start(String name, List<String> lines, boolean encounter) {
        speaker = name;
        pages = List.copyOf(lines);
        page = revealed = 0;
        elapsed = 0;
        battle = encounter;
    }

    String speaker() { return speaker; }
    String line() { return pages.isEmpty() ? "" : pages.get(page); }
    int page() { return page; }
    int size() { return pages.size(); }
    int revealed() { return revealed; }
    boolean complete() { return revealed == line().length(); }

    Next advance() {
        if (!complete()) {
            revealed = line().length();
            return Next.READING;
        }
        elapsed = 0;
        revealed = 0;
        if (++page < size()) return Next.READING;
        page = 0;
        return battle ? Next.BATTLE : Next.EXPLORE;
    }

    boolean tick(double dt) {
        if (complete()) return false;
        int before = revealed;
        elapsed += dt;
        revealed = Math.min(line().length(), (int) (elapsed * 42));
        return revealed / 3 > before / 3
                && line().substring(before, revealed).chars().anyMatch(Character::isLetterOrDigit);
    }
}
