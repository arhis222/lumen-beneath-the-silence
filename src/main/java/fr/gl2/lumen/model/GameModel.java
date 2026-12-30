package fr.gl2.lumen.model;

import java.util.*;

import static fr.gl2.lumen.model.World.Kind.*;

/**
 * Coordinates transitions between exploration, conversations and encounters. No Swing, drawing, sound, or filesystem dependencies.
 */
public final class GameModel {
    public enum Mode {TITLE, EXPLORE, DIALOGUE, INVENTORY, PAUSE, CHOICE, TARGET, ACT_MENU, ITEM_MENU, MERCY_MENU, STRIKE, RESULT, DODGE, VICTORY, DEFEAT}

    public enum Event {SELECT, STEP, PICKUP, SAVE, HIT, BATTLE, PEACE, WIN, VOICE, BELL_LOW, BELL_MIDDLE, BELL_HIGH}

    public record SaveData(int room, double x, double y, int hp, int tea, boolean teaCollected, boolean key,
                           boolean gate,
                           boolean resolved, boolean peaceful, int kindness, double elapsed, String journey) {
        public SaveData(int room,double x,double y,int hp,int tea,boolean teaCollected,boolean key,boolean gate,boolean resolved,boolean peaceful,int kindness,double elapsed) {
            this(room,x,y,hp,tea,teaCollected,key,gate,resolved,peaceful,kindness,elapsed,"");
        }
    }

    public static final int MAX_HP = 24, ARENA_W = 420, ARENA_H = 140;
    public static final double STRIKE_DURATION = 2.8, RESULT_DURATION = 1.0;
    private int submenuSelection, lastDamage;
    private double resultTime, stoppedStrikePosition;
    private boolean strikeResult;
    public int submenuSelection(){return submenuSelection;}
    public int lastDamage(){return lastDamage;}
    public double resultTime(){return resultTime;}
    public boolean strikeResult(){return strikeResult;}
    public double stoppedStrikePosition(){return stoppedStrikePosition;}
    public boolean battleSubmenu(){return mode==Mode.TARGET||mode==Mode.ACT_MENU||mode==Mode.ITEM_MENU||mode==Mode.MERCY_MENU;}
    public java.util.List<String> battleOptions(){return switch(underlyingMode()){
        case TARGET->List.of("Froggit");
        case ACT_MENU->List.of("Check", "Talk", "Compliment");
        case ITEM_MENU -> bag.consumables().stream().map(Item::battleLabel).toList();
        case MERCY_MENU->List.of("Spare", "Flee");
        default->List.of();};}
    public void selectSubmenu(int index){if(battleSubmenu()&&index>=0&&index<battleOptions().size()){submenuSelection=index;emit(Event.SELECT);}}
    public void backBattleMenu(){if(battleSubmenu()){mode=Mode.CHOICE;emit(Event.SELECT);}}
    public static final int BAG_COLUMNS = 4, BAG_SLOTS = 8;
    public enum Item {
        EMPTY, BRASS_KEY, STAR_TEA(12), BISCUIT(8), GEAR, LENS, JOURNAL;
        final int healing;
        Item() { this(0); }
        Item(int healing) { this.healing = healing; }

        String battleLabel() {
            String name = this == STAR_TEA ? "Star tea" : "Butterscotch pie";
            return name + "  (+" + healing + " HP)";
        }
    }

    private Journey journey = new Journey();
    private Inventory bag = new Inventory(journey);
    public Journey journey() { return Journey.decode(journey.encode()); }
    public int revealedCharacters() { return conversation.revealed(); }
    public boolean dialogueComplete() { return conversation.complete(); }
    public int occupiedPockets() { return bag.occupied(); }
    public int bagSelection() { return bag.selected(); }
    public Item inventoryItem(int slot) { return bag.item(slot); }

    public void selectInventorySlot(int slot) {
        if (mode == Mode.INVENTORY && slot >= 0 && slot < BAG_SLOTS) {
            bag.select(slot);
            emit(Event.SELECT);
        }
    }
    public void moveInventory(int dx, int dy) {
        if (mode != Mode.INVENTORY) return;
        selectInventorySlot(bag.neighbor(dx, dy));
    }

    public void useSelectedItem() {
        if (mode != Mode.INVENTORY) return;
        switch (inventoryItem(bagSelection())) {
            case STAR_TEA -> useTea();
            case BRASS_KEY -> notify("Use this key at the sealed door in the Whispering Hall.");
            case BISCUIT -> { if(hp()==MAX_HP)notify("Your health is full. Save the pie for later.");else{bag.consume(Item.BISCUIT, hero);emit(Event.PICKUP);notify("You ate the butterscotch pie. Restored 8 HP.");} }
            case GEAR -> notify("The clockwork gear belongs in the observatory telescope.");
            case LENS -> notify("The star crystal belongs in the observatory telescope.");
            case JOURNAL -> say("Travel journal",List.of("Bell poem: moon, then star, then sun. Lanterns: the two edges shine; the middle sleeps.","Mirrors point down, right, left. Find a gear in Rabbit Kid's studio and a crystal in Woshua's archive.","Bring both pieces to the observatory. The restored telescope opens the final chamber."),false);
            case EMPTY -> notify("This pocket is empty.");
        }
    }

    public static final class Bullet {
        public double x, y;
        public final double vx, vy;
        public final int radius;

        Bullet(double x, double y, double vx, double vy, int r) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            radius = r;
        }
    }

    private Mode mode = Mode.TITLE, resume = Mode.EXPLORE;
    private final Hero hero = new Hero();
    private final DodgeRound dodge = new DodgeRound();
    private final Dialogue conversation = new Dialogue();
    private int room, kindness, turn, selection;
    private int bossHp = 65;
    private double elapsed, time, strikeTime, toastTime;
    private boolean gate, resolved, peaceful;
    private final Deque<Event> events = new ArrayDeque<>();
    private String toast = "", battleMessage = "Froggit blocks the path. Perhaps it is simply afraid.";
    private SaveData checkpoint = null;
    private World.Prop pendingExit;
    private double transitionTime;
    private boolean transitionArrived;

    public boolean transitioning() { return pendingExit != null; }
    public double transitionOpacity() {
        if(pendingExit==null)return 0;
        return Math.max(0,1-Math.abs(transitionTime-.16)/.16);
    }

    private void resetTransition() { pendingExit=null;transitionTime=0;transitionArrived=false; }

    public Mode mode() { return mode; }

    public World.Room room() {
        return World.ROOMS.get(room);
    }

    public double x() { return hero.x(); }

    public double y() { return hero.y(); }

    public int hp() { return hero.hp(); }

    public int tea() { return bag.tea(); }

    public boolean key() { return bag.key(); }

    public boolean gate() { return gate; }

    public boolean resolved() { return resolved; }

    public boolean peaceful() { return peaceful; }

    public int kindness() { return kindness; }

    public int bossHp() { return bossHp; }

    public int turn() { return turn; }

    public int selection() { return selection; }

    public int direction() { return hero.direction(); }

    public double time() { return time; }

    public double elapsed() { return elapsed; }

    public double walkTime() { return hero.walkTime(); }

    public boolean walking() { return hero.walking(); }

    public double heartX() { return dodge.heartX(); }

    public double heartY() { return dodge.heartY(); }

    public double dodgeRemaining() { return dodge.remaining(); }

    public double invincible() { return dodge.invincible(); }

    public double strikePosition() { return Math.max(0, 1 - strikeTime / STRIKE_DURATION); }

    public List<Bullet> bullets() { return dodge.bullets(); }

    public String speaker() { return conversation.speaker(); }

    public String dialogue() { return conversation.line(); }

    public int page() { return conversation.page(); }

    public int pageCount() { return conversation.size(); }

    public String toast() { return toastTime > 0 ? toast : ""; }

    public String battleMessage() { return battleMessage; }

    public boolean canContinue() { return checkpoint != null; }

    public boolean inBattle() {
        return switch (mode) {
            case CHOICE, TARGET, ACT_MENU, ITEM_MENU, MERCY_MENU, STRIKE, RESULT, DODGE -> true;
            default -> false;
        };
    }

    public Mode underlyingMode() { return mode == Mode.PAUSE ? resume : mode; }

    public Event pollEvent() { return events.poll(); }

    private void emit(Event e) {
        events.add(e);
    }

    public void notify(String text) {
        toast = text;
        toastTime = 3.5;
    }

    public void newGame() {
        resetTransition();
        journey = new Journey();
        room = 0;
        hero.restore(240, 195, MAX_HP);
        bag = new Inventory(journey);
        gate = false;
        resolved = false;
        peaceful = false;
        kindness = 0;
        bossHp = 65;
        turn = 0;
        selection = 0;
        elapsed = 0;
        hero.stop();
        dodge.clear();
        events.clear();
        mode = Mode.EXPLORE;
        checkpoint = saveData();
        say("A voice", List.of("You wake among golden flowers. The light from above is far away now.",
                "A light lies hidden at the heart of these ruins. You do not always have to fight to reach it.",
                "Move with the arrow keys or WASD. Approach someone or something, then press E or Enter to interact."), false);
    }

    public void installCheckpoint(SaveData s) {
        validate(s);
        checkpoint = s;
    }

    public SaveData saveData() { return new SaveData(room, x(), y(), hp(), tea(), bag.teaCollected(), key(), gate, resolved, peaceful, kindness, elapsed, journey.encode()); }

    public void continueGame() {
        if (checkpoint != null) {
            restore(checkpoint);
            notify("You return to the star's light.");
        }
    }

    public void retry() {
        if (checkpoint != null) restore(checkpoint);
        else {
            room = 3;
            hero.restore(240, 195, MAX_HP);
            mode = Mode.EXPLORE;
        }
        bossHp = 65;
        kindness = 0;
        turn = 0;
        dodge.clear();
        notify("You can try again.");
    }

    private void restore(SaveData s) {
        resetTransition();
        validate(s);
        room = s.room;
        hero.restore(s.x, s.y, s.hp);
        gate = s.gate;
        resolved = s.resolved;
        peaceful = s.peaceful;
        kindness = s.kindness;
        elapsed = s.elapsed;
        journey = Journey.decode(s.journey);
        bag = new Inventory(journey);
        bag.restore(s);
        mode = Mode.EXPLORE;
        selection = 0;
        dodge.clear();
        hero.stop();
    }

    public static void validate(SaveData s) {
        if (s == null || s.room < 0 || s.room >= World.ROOMS.size() || s.hp < 1 || s.hp > MAX_HP || s.tea < 0 || s.tea > 1 || s.kindness < 0 || s.kindness > 3
                || !Double.isFinite(s.x) || !Double.isFinite(s.y) || !Double.isFinite(s.elapsed) || s.elapsed < 0
                || !World.ROOMS.get(s.room).walkable(s.x, s.y) || s.peaceful && !s.resolved)
            throw new IllegalArgumentException("Invalid checkpoint");
        Journey.decode(s.journey);
    }

    public boolean visible(World.Prop p) {
        return switch (p.kind()) {
            case KEY -> !key() && !gate;
            case TEA -> !bag.teaCollected();
            case GUARDIAN -> !resolved;
            case COOKIE -> !journey.cookieFound;
            case GEAR -> !journey.gearFound;
            case LENS -> !journey.lensFound;
            default -> true;
        };
    }

    public World.Prop nearby() {
        World.Prop best = null;
        double distance = 31;
        for (World.Prop p : room().props())
            if (visible(p)) {
                double d = Math.hypot(x() - p.x(), y() - p.y());
                if (d < distance) {
                    best = p;
                    distance = d;
                }
            }
        return best;
    }

    public void move(double dx, double dy, double dt, boolean slow) {
        hero.stop();
        if (transitioning() || mode != Mode.EXPLORE && mode != Mode.DODGE) return;
        double length = Math.hypot(dx, dy);
        if (length == 0) return;
        dx /= length;
        dy /= length;
        if (mode == Mode.DODGE) {
            dodge.move(dx, dy, dt, slow);
            return;
        }
        World.Prop exit = hero.step(room(), dx, dy, dt);
        if (exit != null) travel(exit);
    }

    public void interact() {
        if(transitioning())return;
        if (mode == Mode.DIALOGUE) {
            confirm();
            return;
        }
        if (mode != Mode.EXPLORE) return;
        World.Prop p = nearby();
        if (p == null) {
            notify("Move a little closer to a character, object, or door.");
            return;
        }
        emit(Event.SELECT);
        switch (p.kind()) {
            case TORIEL, GUARDIAN, NORI, ECHO, MILO, IRIS -> {
                Npc npc = Npc.meet(p.kind(), room, journey);
                if (p.kind() == NORI && !journey.journal) {
                    journey.journal = true;
                    emit(Event.PICKUP);
                }
                say(npc.name(), npc.lines(), npc.hostile());
            }
            case STAR -> {
                hero.heal(MAX_HP);
                checkpoint = saveData();
                emit(Event.SAVE);
                say("Determination", List.of("This little light holds back the darkness. Your health is restored. Your journey is saved."), false);
            }
            case KEY -> {
                bag.takeKey();
                emit(Event.PICKUP);
                say("Brass key", List.of("You pick up a key among the leaves. A tiny moon is engraved on it."), false);
            }
            case TEA -> {
                bag.takeTea();
                emit(Event.PICKUP);
                say("Star tea", List.of("You found a cup of star tea. Use it from your bag or during an encounter to restore 12 HP."), false);
            }
            case SIGN -> {
                String text = switch (room) {
                    case 0 -> "A path above, a hope within. Walk through open passages; press E to examine a gate.";
                    case 1 -> "The brass door opens only to the moon's key. Look in the eastern garden.";
                    case 4 -> "North: Bell Gallery. East: Napstablook's inn. Beyond the gallery lie the lanterns, mirrors, and observatory.";
                    case 6 -> "First comes the MOON. Then a STAR keeps watch. Finally the SUN welcomes the morning.";
                    case 7 -> "Repair sketch: one clockwork gear + one star crystal. Install both in the observatory telescope.";
                    case 8 -> "Two lights stand guard at the edges. The one between them sleeps. Light the TOP and BOTTOM lanterns only.";
                    case 10 -> "First mirror: DOWN. Second mirror: RIGHT. Third mirror: LEFT. Press E to rotate a mirror.";
                    default -> "To pick something up, first move closer. Sometimes a gift is worth more than a weapon.";
                };
                say("Inscription", List.of(text), false);
            }
            case COOKIE -> { journey.cookieFound=true;journey.cookie=true;emit(Event.PICKUP);say("Butterscotch pie",List.of("A slice of butterscotch pie goes into your bag. Restores 8 HP when eaten."),false); }
            case GEAR -> { if(!journey.melodySolved())say("Clockwork gear",List.of("A musical lock holds the gear. Finish the Bell Gallery's melody first."),false);else{journey.gearFound=true;emit(Event.PICKUP);say("Clockwork gear",List.of("You take the brass gear. It will fit the observatory's telescope."),false);} }
            case LENS -> { journey.lensFound=true;emit(Event.PICKUP);say("Star crystal",List.of("The crystal holds a tiny moving constellation. You place it carefully in your bag."),false); }
            case BOOK -> say("Astronomer's notebook",List.of("To carry the light, turn the first mirror DOWN, the second RIGHT, and the third LEFT.","A gear keeps the sky turning. A crystal lets the sky be seen. The telescope requires both."),false);
            case BELL_SUN, BELL_MOON, BELL_STAR -> ringBell(p.kind());
            case LAMP_TOP, LAMP_MIDDLE, LAMP_BOTTOM -> {
                journey.toggleLantern(p.kind());
                emit(Event.SELECT);
                notify(journey.lanternsSolved()?"The outer lanterns shine. The north door opens.":"The lantern changes. Match the keeper's verse.");
            }
            case MIRROR_A, MIRROR_B, MIRROR_C -> {
                journey.rotateMirror(p.kind());
                emit(Event.SELECT);notify(journey.mirrorsSolved()?"The beam reaches the receiver. The north door opens.":"The mirror turns a quarter circle.");
            }
            case ENGINE -> {
                if(journey.restored)say("Telescope",List.of("The sky turns again. A bridge of light reaches the final chamber."),false);
                else if(!journey.gearFound||!journey.lensFound)say("Broken telescope",List.of("Two pieces are missing: a clockwork gear and a star crystal.","Look in Rabbit Kid's studio and Woshua's archive. Both pieces must be in your bag."),false);
                else{journey.restored=true;emit(Event.PEACE);say("The sky awakens",List.of("You fit the gear into its socket and slide the crystal into place. The telescope begins to turn.","Constellations ripple across the ceiling. A northward bridge of light appears.","The lost light is close now. Follow the bridge to the final chamber."),false);}
            }
            case TREASURE -> {
                mode = Mode.VICTORY;
                emit(Event.WIN);
            }
            case DOOR -> travel(p);
        }
    }

    private void ringBell(World.Kind kind) {
        int note=kind==BELL_MOON?0:kind==BELL_STAR?1:2;
        emit(note==0?Event.BELL_LOW:note==1?Event.BELL_MIDDLE:Event.BELL_HIGH);
        switch (journey.playNote(note)) {
            case COMPLETE -> notify("The completed melody still rings through the gallery.");
            case SOLVED -> {
                emit(Event.PEACE);
                notify("Moon, star, sun. The melody lock opens!");
            }
            case ADVANCED -> notify("A clear note. Melody: " + journey.melodyStep() + " / 3");
            case WRONG -> notify("The melody fades. Begin with the moon bell.");
        }
    }

    private enum Lock { OPEN, BRASS, GUARDIAN, MELODY, LANTERNS, MIRRORS, BRIDGE }

    private Lock lock(World.Prop exit) {
        if (exit.kind() != DOOR) return Lock.OPEN;
        int to = exit.destination();
        if (room == 1 && to == 3 && !gate) return Lock.BRASS;
        if (room == 3 && to == 4 && !resolved) return Lock.GUARDIAN;
        if (room == 6 && to == 8 && !journey.melodySolved()) return Lock.MELODY;
        if (room == 8 && to == 10 && !journey.lanternsSolved()) return Lock.LANTERNS;
        if (room == 10 && to == 11 && !journey.mirrorsSolved()) return Lock.MIRRORS;
        if (room == 11 && to == 12 && !journey.restored()) return Lock.BRIDGE;
        return Lock.OPEN;
    }

    public String objective() {
        if (room == 1 && key()) return "You have the key. Open the sealed door to the north.";
        if (room == 3 && resolved) return "Head north into the Starlit Atrium.";
        return room().objective();
    }

    public boolean doorLocked(World.Prop exit) {
        return lock(exit) != Lock.OPEN;
    }

    private void travel(World.Prop p) {
        Lock barrier = lock(p);
        if (barrier == Lock.BRASS && bag.key()) {
            bag.useKey();
            gate = true;
            notify("The brass key turns. The sealed door opens.");
            emit(Event.PICKUP);
        } else if (barrier != Lock.OPEN) {
            switch (barrier) {
                case BRASS -> say("Sealed passage", List.of("The door is locked. Its moon symbol reminds you of the garden to the east."), false);
                case GUARDIAN -> say("Guardian's Threshold", List.of("Froggit still guards the passage. You must face it first."), false);
                case MELODY -> say("Melody lock",List.of("The north door waits for three notes. Read the bell poem and ring the melody."), false);
                case LANTERNS -> say("Lantern gate",List.of("The north door waits for the lantern pattern. The keeper's verse is nearby."), false);
                case MIRRORS -> say("Light receiver",List.of("The beam is not aligned. Turn the mirrors using the diagram or the archive's notebook."), false);
                case BRIDGE -> say("Dark bridge",List.of("The bridge is unlit. Repair the telescope with the gear and star crystal first."), false);
                case OPEN -> throw new IllegalStateException();
            }
            return;
        }
        pendingExit=p;transitionTime=0;transitionArrived=false;hero.stop();
    }

    private void arrive(World.Prop p) {
        int old = room;
        room = p.destination();
        // Enter opposite the matching return door, including side rooms.
        World.Prop back=room().props().stream().filter(q->q.kind()==DOOR&&q.destination()==old).findFirst().orElseThrow();
        hero.arrive(room(), back);
        emit(Event.STEP);
    }

    private void say(String who, List<String> text, boolean battle) {
        conversation.start(who, text, battle);
        mode = Mode.DIALOGUE;
        hero.stop();
    }

    public void confirm() {
        emit(Event.SELECT);
        switch (mode) {
            case TITLE -> newGame();
            case DIALOGUE -> {
                Dialogue.Next next = conversation.advance();
                if (next == Dialogue.Next.READING) return;
                mode = next == Dialogue.Next.BATTLE ? Mode.CHOICE : Mode.EXPLORE;
                if (mode == Mode.CHOICE) {
                    bossHp = 65;
                    toastTime = 0;
                    kindness = turn = selection = 0;
                    battleMessage = "Froggit blocks the path. Perhaps it is simply afraid.";
                    emit(Event.BATTLE);
                }
            }
            case CHOICE -> chooseBattle(selection);
            case TARGET -> { mode=Mode.STRIKE;strikeTime=0;strikeResult=false;lastDamage=0;battleMessage="Stop the line near the center."; }
            case ACT_MENU -> {
                if(submenuSelection==0)beginResult("FROGGIT — ATK 3 / DEF 1. It understands kindness.",false);
                else{kindness=Math.min(3,kindness+1);beginResult(submenuSelection==2?"You compliment Froggit. It blushes behind its paws.":kindness==1?"You listen to Froggit. It begins to calm down.":"You speak gently. Froggit no longer wants to fight.",false);}
            }
            case ITEM_MENU -> {
                Item item = bag.consumables().get(submenuSelection);
                bag.consume(item, hero);
                beginResult(item == Item.STAR_TEA ? "You drink star tea. Restored 12 HP."
                        : "You eat the butterscotch pie. Restored 8 HP.", false);
                emit(Event.PICKUP);
            }
            case MERCY_MENU -> {
                if(submenuSelection==1){mode=Mode.EXPLORE;hero.restore(240, 188, hp());dodge.clear();notify("You retreat. Froggit still guards the passage.");}
                else if(kindness>=2)finishEncounter(true);
                else beginResult("You offer mercy. Froggit is not ready yet.",false);
            }
            case STRIKE -> resolveStrike(true);
            case INVENTORY -> useSelectedItem();
            case PAUSE -> togglePause();
            case DEFEAT -> retry();
            case VICTORY -> newGame();
            default -> {
            }
        }
    }

    public void select(int delta) {
        if (mode == Mode.CHOICE) {
            selection = Math.floorMod(selection + delta, 4);
            emit(Event.SELECT);
        } else if(battleSubmenu()) selectSubmenu(Math.floorMod(submenuSelection+delta,battleOptions().size()));
    }

    public void chooseBattle(int action) {
        if (mode != Mode.CHOICE || action < 0 || action > 3) return;
        selection = action;
        submenuSelection=0;
        switch(action){
            case 0->mode=Mode.TARGET;
            case 1->mode=Mode.ACT_MENU;
            case 2->{if(bag.consumables().isEmpty()){battleMessage="You have no usable items.";return;}mode=Mode.ITEM_MENU;}
            case 3->mode=Mode.MERCY_MENU;
        }
        emit(Event.SELECT);
    }

    private void resolveStrike(boolean pressed){
        stoppedStrikePosition=strikePosition();
        double offset=Math.abs(stoppedStrikePosition-.5);
        lastDamage=pressed?(offset<=.07?35:Math.max(1,(int)Math.round(35*(1-offset*2)))):0;
        bossHp=Math.max(0,bossHp-lastDamage);
        if(lastDamage>0)emit(Event.HIT);
        beginResult(lastDamage==0?"MISS — Froggit waits for your next move.":"You strike Froggit for "+lastDamage+" damage.",true);
    }
    private void beginResult(String message,boolean attack){
        battleMessage=message;mode=Mode.RESULT;resultTime=0;strikeResult=attack;dodge.clear();
    }

    private void startDodge() {
        mode = Mode.DODGE;
        dodge.start();
        turn++;
    }

    private void finishEncounter(boolean peaceful) {
        this.peaceful = peaceful;
        resolved = true;
        dodge.clear();
        emit(peaceful ? Event.PEACE : Event.HIT);
        say("Froggit", List.of(peaceful ? "* Ribbit... You listened to me. I misunderstood you. The path is yours, friend." : "Froggit is defeated and steps aside. The passage is open.",
                "The Starlit Atrium to the north is open. Your journey continues beyond the bells and lanterns."), false);
    }

    public void inventory() {
        if(transitioning())return;
        if (mode == Mode.EXPLORE) {
            mode = Mode.INVENTORY;
            bag.open();
            hero.stop();
        } else if (mode == Mode.INVENTORY) mode = Mode.EXPLORE;
    }

    public void useTea() {
        if (mode != Mode.INVENTORY) return;
        if (tea() == 0) {
            notify("You have no tea to drink.");
            return;
        }
        if (hp() == MAX_HP) {
            notify("Your health is already full. Save the tea for later.");
            return;
        }
        bag.consume(Item.STAR_TEA, hero);
        emit(Event.PICKUP);
        notify("You drank star tea. Restored 12 HP.");
    }

    public void togglePause() {
        if (mode == Mode.PAUSE) {
            mode = resume;
            return;
        }
        if (mode == Mode.INVENTORY) {
            mode = Mode.EXPLORE;
            return;
        }
        if (mode == Mode.TITLE || mode == Mode.VICTORY || mode == Mode.DEFEAT) return;
        resume = mode;
        mode = Mode.PAUSE;
        hero.stop();
    }

    public void title() {
        resetTransition();
        mode = Mode.TITLE;
        hero.stop();
    }

    public void tick(double dt) {
        dt = clamp(dt, 0, .05);
        if (mode == Mode.PAUSE) return;
        time += dt;
        if(transitioning()) {
            transitionTime+=dt;
            if(transitionTime>=.16&&!transitionArrived) {arrive(pendingExit);transitionArrived=true;}
            if(transitionTime>=.32)resetTransition();
            return;
        }
        if (mode == Mode.DIALOGUE && conversation.tick(dt)) emit(Event.VOICE);
        toastTime = Math.max(0, toastTime - dt);
        if (mode != Mode.TITLE && mode != Mode.VICTORY && mode != Mode.DEFEAT) elapsed += dt;
        if (mode == Mode.STRIKE) {
            strikeTime += dt;
            if (strikeTime >= STRIKE_DURATION) resolveStrike(false);
        }
        if(mode==Mode.RESULT){
            resultTime+=dt;
            if(resultTime>=RESULT_DURATION){if(bossHp==0)finishEncounter(false);else startDodge();}
            return;
        }
        if (mode != Mode.DODGE) return;
        if (dodge.tick(dt, turn, kindness)) {
            hero.hit();
            emit(Event.HIT);
            if (hp() == 0) {
                mode = Mode.DEFEAT;
                return;
            }
        }
        if (dodge.remaining() == 0) {
            mode = Mode.CHOICE;
            dodge.clear();
            battleMessage=kindness>=2?"Froggit is ready to be spared.":turn%2==0?"Froggit hops closer, watching you carefully.":"Froggit does not seem sure why it is fighting.";
        }
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
