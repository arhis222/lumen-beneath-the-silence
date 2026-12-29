package fr.gl2.lumen.model;

import java.util.*;

import static fr.gl2.lumen.model.World.Kind.*;

/**
 * All game rules live here. No Swing, drawing, sound, or filesystem dependencies.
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
        case ITEM_MENU->{List<String> options=new ArrayList<>();if(tea>0)options.add("Star tea  (+12 HP)");if(journey.cookie)options.add("Butterscotch pie  (+8 HP)");yield options;}
        case MERCY_MENU->List.of("Spare", "Flee");
        default->List.of();};}
    public void selectSubmenu(int index){if(battleSubmenu()&&index>=0&&index<battleOptions().size()){submenuSelection=index;emit(Event.SELECT);}}
    public void backBattleMenu(){if(battleSubmenu()){mode=Mode.CHOICE;emit(Event.SELECT);}}
    public static final int BAG_COLUMNS = 4, BAG_SLOTS = 8;
    public enum Item { EMPTY, BRASS_KEY, STAR_TEA, BISCUIT, GEAR, LENS, JOURNAL }
    private int bagSelection = 0;
    private Journey journey = new Journey();
    private double revealTime;
    private int revealedCharacters;
    public Journey journey() { return Journey.decode(journey.encode()); }
    public int revealedCharacters() { return revealedCharacters; }
    public boolean dialogueComplete() { return revealedCharacters >= dialogue().length(); }
    public int occupiedPockets() { int n=0;for(int i=0;i<BAG_SLOTS;i++)if(inventoryItem(i)!=Item.EMPTY)n++;return n; }

    public int bagSelection() { return bagSelection; }
    public Item inventoryItem(int slot) {
        if (slot == 0 && key) return Item.BRASS_KEY;
        if (slot == 1 && tea > 0) return Item.STAR_TEA;
        if (slot == 2 && journey.cookie) return Item.BISCUIT;
        if (slot == 3 && journey.gearFound && !journey.restored) return Item.GEAR;
        if (slot == 4 && journey.lensFound && !journey.restored) return Item.LENS;
        if (slot == 5 && journey.journal) return Item.JOURNAL;
        return Item.EMPTY;
    }
    public void selectInventorySlot(int slot) {
        if (mode == Mode.INVENTORY && slot >= 0 && slot < BAG_SLOTS) {
            bagSelection = slot;
            emit(Event.SELECT);
        }
    }
    public void moveInventory(int dx, int dy) {
        if (mode != Mode.INVENTORY) return;
        int column = Math.floorMod(bagSelection % BAG_COLUMNS + dx, BAG_COLUMNS);
        int row = Math.floorMod(bagSelection / BAG_COLUMNS + dy, BAG_SLOTS / BAG_COLUMNS);
        selectInventorySlot(row * BAG_COLUMNS + column);
    }
    public void useSelectedItem() {
        if (mode != Mode.INVENTORY) return;
        switch (inventoryItem(bagSelection)) {
            case STAR_TEA -> useTea();
            case BRASS_KEY -> notify("Use this key at the sealed door in the Whispering Hall.");
            case BISCUIT -> { if(hp==MAX_HP)notify("Your health is full. Save the pie for later.");else{journey.cookie=false;hp=Math.min(MAX_HP,hp+8);emit(Event.PICKUP);notify("You ate the butterscotch pie. Restored 8 HP.");} }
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
    private int room = 0, hp = MAX_HP, tea = 0, kindness = 0, bossHp = 65, turn = 0, selection = 0, direction = 0;
    private double x = 240, y = 195, elapsed = 0, time = 0, walkTime = 0, heartX = 210, heartY = 104,
            dodgeTime = 0, spawnTime = 0, invincible = 0, strikeTime = 0, toastTime = 0;
    private boolean key = false, gate = false, resolved = false, peaceful = false, walking = false, teaCollected = false;
    private final List<Bullet> bullets = new ArrayList<>();
    private final Deque<Event> events = new ArrayDeque<>();
    private List<String> dialogue = List.of();
    private int page = 0;
    private String speaker = "", toast = "", battleMessage = "Froggit blocks the path. Perhaps it is simply afraid.";
    private boolean battleAfterDialogue = false;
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

    public Mode mode() {
        return mode;
    }

    public World.Room room() {
        return World.ROOMS.get(room);
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public int hp() {
        return hp;
    }

    public int tea() {
        return tea;
    }

    public boolean key() {
        return key;
    }

    public boolean gate() {
        return gate;
    }

    public boolean resolved() {
        return resolved;
    }

    public boolean peaceful() {
        return peaceful;
    }

    public int kindness() {
        return kindness;
    }

    public int bossHp() {
        return bossHp;
    }

    public int turn() {
        return turn;
    }

    public int selection() {
        return selection;
    }

    public int direction() {
        return direction;
    }

    public double time() {
        return time;
    }

    public double elapsed() {
        return elapsed;
    }

    public double walkTime() {
        return walkTime;
    }

    public boolean walking() {
        return walking;
    }

    public double heartX() {
        return heartX;
    }

    public double heartY() {
        return heartY;
    }

    public double dodgeRemaining() {
        return Math.max(0, 6 - dodgeTime);
    }

    public double invincible() {
        return invincible;
    }

    public double strikePosition() {
        return Math.max(0, 1 - strikeTime / STRIKE_DURATION);
    }

    public List<Bullet> bullets() {
        return Collections.unmodifiableList(bullets);
    }

    public String speaker() {
        return speaker;
    }

    public String dialogue() {
        return dialogue.isEmpty() ? "" : dialogue.get(page);
    }

    public int page() {
        return page;
    }

    public int pageCount() {
        return dialogue.size();
    }

    public String toast() {
        return toastTime > 0 ? toast : "";
    }

    public String battleMessage() {
        return battleMessage;
    }

    public boolean canContinue() {
        return checkpoint != null;
    }

    public boolean inBattle() {
        return switch (mode) {
            case CHOICE, TARGET, ACT_MENU, ITEM_MENU, MERCY_MENU, STRIKE, RESULT, DODGE -> true;
            default -> false;
        };
    }

    public Mode underlyingMode() {
        return mode == Mode.PAUSE ? resume : mode;
    }

    public Event pollEvent() {
        return events.poll();
    }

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
        x = 240;
        y = 195;
        hp = MAX_HP;
        tea = 0;
        key = false;
        gate = false;
        resolved = false;
        peaceful = false;
        teaCollected = false;
        kindness = 0;
        bossHp = 65;
        turn = 0;
        selection = 0;
        elapsed = 0;
        walking = false;
        bullets.clear();
        battleAfterDialogue = false;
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

    public SaveData saveData() {
        return new SaveData(room, x, y, hp, tea, teaCollected, key, gate, resolved, peaceful, kindness, elapsed, journey.encode());
    }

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
            x = 240;
            y = 195;
            hp = MAX_HP;
            mode = Mode.EXPLORE;
        }
        bossHp = 65;
        kindness = 0;
        turn = 0;
        bullets.clear();
        notify("You can try again.");
    }

    private void restore(SaveData s) {
        resetTransition();
        validate(s);
        room = s.room;
        x = s.x;
        y = s.y;
        hp = s.hp;
        tea = s.tea;
        key = s.key;
        gate = s.gate;
        resolved = s.resolved;
        peaceful = s.peaceful;
        kindness = s.kindness;
        elapsed = s.elapsed;
        teaCollected = s.teaCollected;
        journey = Journey.decode(s.journey);
        mode = Mode.EXPLORE;
        selection = 0;
        bullets.clear();
        walking = false;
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
            case KEY -> !key && !gate;
            case TEA -> !teaCollected;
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
                double d = Math.hypot(x - p.x(), y - p.y());
                if (d < distance) {
                    best = p;
                    distance = d;
                }
            }
        return best;
    }

    public void move(double dx, double dy, double dt, boolean slow) {
        walking = false;
        if (transitioning() || mode != Mode.EXPLORE && mode != Mode.DODGE) return;
        double length = Math.hypot(dx, dy);
        if (length == 0) return;
        dx /= length;
        dy /= length;
        if (mode == Mode.DODGE) {
            double speed = slow ? 70 : 135;
            heartX = clamp(heartX + dx * speed * dt, 9, ARENA_W - 9);
            heartY = clamp(heartY + dy * speed * dt, 9, ARENA_H - 9);
            return;
        }
        int facing = Math.abs(dx) > Math.abs(dy) ? (dx < 0 ? 1 : 2) : (dy < 0 ? 3 : 0);
        if (direction != facing) walkTime = 0;
        direction = facing;
        double nx = x + dx * 76 * dt, ny = y + dy * 76 * dt;
        double oldX = x, oldY = y;
        if (room().walkable(nx, y)) x = nx;
        if (room().walkable(x, ny)) y = ny;
        walking = x != oldX || y != oldY;
        if (walking) walkTime += dt;
        else walkTime = 0;
        // Check the attempted step too: a slow frame may overshoot the solid boundary.
        for(World.Prop exit:room().props())if(exit.kind()==DOOR) {
            boolean crossed=exit.y()<40 ? dy<0&&ny<=26&&Math.abs(x-exit.x())<18
                    : exit.y()>room().height()-40 ? dy>0&&ny>=room().height()-16&&Math.abs(x-exit.x())<18
                    : exit.x()<50 ? dx<0&&nx<=26&&Math.abs(y-exit.y())<18
                    : dx>0&&nx>=room().width()-26&&Math.abs(y-exit.y())<18;
            if(crossed){travel(exit);break;}
        }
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
            case TORIEL -> say("Toriel", List.of("Hello, little traveler. This is the home of forgotten lights.",
                    "You will find a key in the Moon Garden. It opens the door in the Whispering Hall.",
                    "Froggit guards the first passage. It may look fierce, but it understands kindness. Listen, then speak once more.",
                    "Remember to touch the stars. Their light heals you and saves your journey."), false);
            case STAR -> {
                hp = MAX_HP;
                checkpoint = saveData();
                emit(Event.SAVE);
                say("Determination", List.of("This little light holds back the darkness. Your health is restored. Your journey is saved."), false);
            }
            case KEY -> {
                key = true;
                emit(Event.PICKUP);
                say("Brass key", List.of("You pick up a key among the leaves. A tiny moon is engraved on it."), false);
            }
            case TEA -> {
                tea = 1;
                teaCollected = true;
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
            case GUARDIAN ->
                    say("Froggit", List.of("* Ribbit... Another stranger!", "Froggit guards the passage. You can talk to it or fight."), true);
            case NORI -> {
                journey.journal=true;emit(Event.PICKUP);
                say("Napstablook",List.of("Oh! A traveler with actual feet. Mine have been missing for years. Welcome to my inn.","Take a slice of pie for the road. I wrote the old puzzle clues in this journal; it is yours now.","The bells remember the night: moon first, then star, then sun. You can read your journal from the bag anytime."),false);
            }
            case ECHO -> say("Echo Flower",journey.restored?List.of("You brought back the sky. I had forgotten how many colors silence could hold.","The north door is open now. Thank you for listening."):room==11?List.of("The telescope needs a gear and a crystal. Rabbit Kid tends the clockwork studio; Woshua keeps the archive.","You can go back for anything you missed. The stars will remember your progress."):List.of("I keep the gallery's sounds. Each bell has its own voice.","The poem tells you the order. A wrong note resets the melody, but you can always try again."),false);
            case MILO -> say("Rabbit Kid",List.of("I can fix a clock, but I cannot persuade it to enjoy Mondays.",journey.melodySolved?"You woke the bells! That means the old gear is safe to remove. Take it from my bench.":"The gear on my bench is held by the gallery's melody lock. Solve the bells first.","The observatory has been waiting for this gear. It also needs a star crystal from the archive."),false);
            case IRIS -> say("Woshua",List.of("Please walk softly. The books are dreaming.","You may borrow the star crystal. Read the astronomer's notebook for the mirror directions.","A crystal is only useful when someone chooses to look through it. The observatory is north of the Mirror Hall."),false);
            case COOKIE -> { journey.cookieFound=true;journey.cookie=true;emit(Event.PICKUP);say("Butterscotch pie",List.of("A slice of butterscotch pie goes into your bag. Restores 8 HP when eaten."),false); }
            case GEAR -> { if(!journey.melodySolved)say("Clockwork gear",List.of("A musical lock holds the gear. Finish the Bell Gallery's melody first."),false);else{journey.gearFound=true;emit(Event.PICKUP);say("Clockwork gear",List.of("You take the brass gear. It will fit the observatory's telescope."),false);} }
            case LENS -> { journey.lensFound=true;emit(Event.PICKUP);say("Star crystal",List.of("The crystal holds a tiny moving constellation. You place it carefully in your bag."),false); }
            case BOOK -> say("Astronomer's notebook",List.of("To carry the light, turn the first mirror DOWN, the second RIGHT, and the third LEFT.","A gear keeps the sky turning. A crystal lets the sky be seen. The telescope requires both."),false);
            case BELL_SUN, BELL_MOON, BELL_STAR -> ringBell(p.kind());
            case LAMP_TOP, LAMP_MIDDLE, LAMP_BOTTOM -> {
                int bit=p.kind()==LAMP_TOP?1:p.kind()==LAMP_MIDDLE?2:4;
                journey.lanterns^=bit;emit(Event.SELECT);
                notify(journey.lanternsSolved()?"The outer lanterns shine. The north door opens.":"The lantern changes. Match the keeper's verse.");
            }
            case MIRROR_A, MIRROR_B, MIRROR_C -> {
                if(p.kind()==MIRROR_A)journey.mirrorA=(journey.mirrorA+1)%4;
                if(p.kind()==MIRROR_B)journey.mirrorB=(journey.mirrorB+1)%4;
                if(p.kind()==MIRROR_C)journey.mirrorC=(journey.mirrorC+1)%4;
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
        if(journey.melodySolved){notify("The completed melody still rings through the gallery.");return;}
        if(note==journey.melodyStep){journey.melodyStep++;if(journey.melodyStep==3){journey.melodySolved=true;emit(Event.PEACE);notify("Moon, star, sun. The melody lock opens!");}else notify("A clear note. Melody: "+journey.melodyStep+" / 3");}
        else{journey.melodyStep=note==0?1:0;notify("The melody fades. Begin with the moon bell.");}
    }

    private void travel(World.Prop p) {
        if (room == 1 && p.destination() == 3 && !gate) {
            if (!key) {
                say("Sealed passage", List.of("The door is locked. Its moon symbol reminds you of the garden to the east."), false);
                return;
            }
            key = false;
            gate = true;
            notify("The brass key turns. The sealed door opens.");
            emit(Event.PICKUP);
        }
        if (room == 3 && p.destination() == 4 && !resolved) {
            say("Guardian's Threshold", List.of("Froggit still guards the passage. You must face it first."), false);
            return;
        }
        if(room==6&&p.destination()==8&&!journey.melodySolved){say("Melody lock",List.of("The north door waits for three notes. Read the bell poem and ring the melody."),false);return;}
        if(room==8&&p.destination()==10&&!journey.lanternsSolved()){say("Lantern gate",List.of("The north door waits for the lantern pattern. The keeper's verse is nearby."),false);return;}
        if(room==10&&p.destination()==11&&!journey.mirrorsSolved()){say("Light receiver",List.of("The beam is not aligned. Turn the mirrors using the diagram or the archive's notebook."),false);return;}
        if(room==11&&p.destination()==12&&!journey.restored){say("Dark bridge",List.of("The bridge is unlit. Repair the telescope with the gear and star crystal first."),false);return;}
        pendingExit=p;transitionTime=0;transitionArrived=false;walking=false;
    }

    private void arrive(World.Prop p) {
        int old = room;
        room = p.destination();
        // Enter opposite the matching return door, including side rooms.
        World.Prop back=room().props().stream().filter(q->q.kind()==DOOR&&q.destination()==old).findFirst().orElseThrow();
        if(back.x()<50){x=52;y=back.y();direction=2;}
        else if(back.x()>room().width()-50){x=room().width()-55;y=back.y();direction=1;}
        else if(back.y()<40){x=back.x();y=52;direction=0;}
        else{x=back.x();y=room().height()-43;direction=3;}
        walking = false;
        emit(Event.STEP);
    }

    private void say(String who, List<String> text, boolean battle) {
        speaker = who;
        dialogue = text;
        page = 0;
        revealedCharacters=0;revealTime=0;
        battleAfterDialogue = battle;
        mode = Mode.DIALOGUE;
        walking = false;
    }

    public void confirm() {
        emit(Event.SELECT);
        switch (mode) {
            case TITLE -> newGame();
            case DIALOGUE -> {
                if(!dialogueComplete()){revealedCharacters=dialogue().length();return;}
                revealedCharacters=0;revealTime=0;
                if (++page >= dialogue.size()) {
                    page = 0;
                    mode = battleAfterDialogue ? Mode.CHOICE : Mode.EXPLORE;
                    if (battleAfterDialogue) {
                        bossHp = 65;
                        toastTime = 0;
                        kindness = 0;
                        turn = 0;
                        selection = 0;
                        battleMessage = "Froggit blocks the path. Perhaps it is simply afraid.";
                        emit(Event.BATTLE);
                    }
                    battleAfterDialogue = false;
                }
            }
            case CHOICE -> chooseBattle(selection);
            case TARGET -> { mode=Mode.STRIKE;strikeTime=0;strikeResult=false;lastDamage=0;battleMessage="Stop the line near the center."; }
            case ACT_MENU -> {
                if(submenuSelection==0)beginResult("FROGGIT — ATK 3 / DEF 1. It understands kindness.",false);
                else{kindness=Math.min(3,kindness+1);beginResult(submenuSelection==2?"You compliment Froggit. It blushes behind its paws.":kindness==1?"You listen to Froggit. It begins to calm down.":"You speak gently. Froggit no longer wants to fight.",false);}
            }
            case ITEM_MENU -> {
                List<String> items=battleOptions();if(items.isEmpty()){backBattleMenu();return;}
                if(items.get(submenuSelection).startsWith("Star")){tea--;hp=Math.min(MAX_HP,hp+12);beginResult("You drink star tea. Restored 12 HP.",false);}
                else{journey.cookie=false;hp=Math.min(MAX_HP,hp+8);beginResult("You eat the butterscotch pie. Restored 8 HP.",false);}
                emit(Event.PICKUP);
            }
            case MERCY_MENU -> {
                if(submenuSelection==1){mode=Mode.EXPLORE;x=240;y=188;bullets.clear();notify("You retreat. Froggit still guards the passage.");}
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
            case 2->{if(tea==0&&!journey.cookie){battleMessage="You have no usable items.";return;}mode=Mode.ITEM_MENU;}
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
        battleMessage=message;mode=Mode.RESULT;resultTime=0;strikeResult=attack;bullets.clear();
    }

    private void startDodge() {
        mode = Mode.DODGE;
        dodgeTime = 0;
        spawnTime = .7;
        invincible = .8;
        heartX = 210;
        heartY = ARENA_H / 2.0;
        bullets.clear();
        turn++;
    }

    private void finishEncounter(boolean peaceful) {
        this.peaceful = peaceful;
        resolved = true;
        bullets.clear();
        emit(peaceful ? Event.PEACE : Event.HIT);
        say("Froggit", List.of(peaceful ? "* Ribbit... You listened to me. I misunderstood you. The path is yours, friend." : "Froggit is defeated and steps aside. The passage is open.",
                "The Starlit Atrium to the north is open. Your journey continues beyond the bells and lanterns."), false);
    }

    public void inventory() {
        if(transitioning())return;
        if (mode == Mode.EXPLORE) {
            mode = Mode.INVENTORY;
            bagSelection = 0;
            for(int i=0;i<BAG_SLOTS;i++)if(inventoryItem(i)!=Item.EMPTY){bagSelection=i;break;}
            walking = false;
        } else if (mode == Mode.INVENTORY) mode = Mode.EXPLORE;
    }

    public void useTea() {
        if (mode != Mode.INVENTORY) return;
        if (tea == 0) {
            notify("You have no tea to drink.");
            return;
        }
        if (hp == MAX_HP) {
            notify("Your health is already full. Save the tea for later.");
            return;
        }
        tea--;
        hp = Math.min(MAX_HP, hp + 12);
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
        walking = false;
    }

    public void title() {
        resetTransition();
        mode = Mode.TITLE;
        walking = false;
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
        if(mode==Mode.DIALOGUE&&!dialogueComplete()){
            revealTime+=dt;int before=revealedCharacters;
            revealedCharacters=Math.min(dialogue().length(),(int)(revealTime*42));
            if(revealedCharacters>before&&revealedCharacters%3<before%3)
                if(dialogue().substring(before,revealedCharacters).chars().anyMatch(Character::isLetterOrDigit))emit(Event.VOICE);
        }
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
        dodgeTime += dt;
        invincible = Math.max(0, invincible - dt);
        spawnTime -= dt;
        if (spawnTime <= 0) {
            spawnTime = kindness >= 2 ? .75 : .52;
            int n = (int) (dodgeTime * 10);
            double px = 18 + Math.floorMod(n * 61 + turn * 37, ARENA_W - 36);
            if(turn%2==1)bullets.add(new Bullet(px,-10,Math.sin(n)*12,kindness>=2?58:76,4));
            else bullets.add(new Bullet(turn%4==0?ARENA_W+8:-8,18+Math.floorMod(n*19,ARENA_H-36),turn%4==0?-72:72,Math.sin(n)*12,4));
        }
        for (Iterator<Bullet> it = bullets.iterator(); it.hasNext(); ) {
            Bullet b = it.next();
            b.x += b.vx * dt;
            b.y += b.vy * dt;
            if (b.x < -20 || b.x > ARENA_W + 20 || b.y > ARENA_H + 20) {
                it.remove();
                continue;
            }
            if (invincible == 0 && Math.hypot(b.x - heartX, b.y - heartY) < b.radius + 5) {
                hp = Math.max(0, hp - 3);
                invincible = 1;
                emit(Event.HIT);
                if (hp == 0) {
                    mode = Mode.DEFEAT;
                    return;
                }
            }
        }
        if (dodgeTime >= 6) {
            mode = Mode.CHOICE;
            bullets.clear();
            battleMessage=kindness>=2?"Froggit is ready to be spared.":turn%2==0?"Froggit hops closer, watching you carefully.":"Froggit does not seem sure why it is fighting.";
        }
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
