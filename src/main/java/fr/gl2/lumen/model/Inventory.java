package fr.gl2.lumen.model;

import java.util.ArrayList;
import java.util.List;
import static fr.gl2.lumen.model.GameModel.*;

final class Inventory {
    private final Journey journey;
    private boolean key, teaCollected;
    private int tea, selected;

    Inventory(Journey journey) { this.journey = journey; }

    void restore(SaveData data) {
        key = data.key();
        tea = data.tea();
        teaCollected = data.teaCollected();
        selected = 0;
    }

    int selected() { return selected; }
    void select(int slot) { selected = slot; }
    int tea() { return tea; }
    boolean teaCollected() { return teaCollected; }
    boolean key() { return key; }
    void takeKey() { key = true; }
    void useKey() { key = false; }
    void takeTea() { tea = 1; teaCollected = true; }

    Item item(int slot) {
        return switch (slot) {
            case 0 -> key ? Item.BRASS_KEY : Item.EMPTY;
            case 1 -> tea > 0 ? Item.STAR_TEA : Item.EMPTY;
            case 2 -> journey.cookie ? Item.BISCUIT : Item.EMPTY;
            case 3 -> journey.gearFound && !journey.restored ? Item.GEAR : Item.EMPTY;
            case 4 -> journey.lensFound && !journey.restored ? Item.LENS : Item.EMPTY;
            case 5 -> journey.journal ? Item.JOURNAL : Item.EMPTY;
            default -> Item.EMPTY;
        };
    }

    int occupied() {
        int count = 0;
        for (int i = 0; i < BAG_SLOTS; i++) if (item(i) != Item.EMPTY) count++;
        return count;
    }

    void open() {
        selected = 0;
        while (selected < BAG_SLOTS && item(selected) == Item.EMPTY) selected++;
        if (selected == BAG_SLOTS) selected = 0;
    }

    int neighbor(int dx, int dy) {
        int column = Math.floorMod(selected % BAG_COLUMNS + dx, BAG_COLUMNS);
        int row = Math.floorMod(selected / BAG_COLUMNS + dy, BAG_SLOTS / BAG_COLUMNS);
        return row * BAG_COLUMNS + column;
    }

    List<Item> consumables() {
        List<Item> items = new ArrayList<>();
        if (tea > 0) items.add(Item.STAR_TEA);
        if (journey.cookie) items.add(Item.BISCUIT);
        return items;
    }

    void consume(Item item, Hero hero) {
        if (!consumables().contains(item)) throw new IllegalStateException("Item unavailable");
        if (item == Item.STAR_TEA) tea--;
        else journey.cookie = false;
        hero.heal(item.healing);
    }
}
