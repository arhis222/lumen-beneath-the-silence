package fr.gl2.lumen;

import fr.gl2.lumen.model.*;

import java.nio.file.*;
import java.awt.Point;
import fr.gl2.lumen.view.GameView;
import fr.gl2.lumen.view.GameView.Action;

import static fr.gl2.lumen.model.GameModel.Mode.*;

/**
 * End-to-end rule checks, with no third-party test dependency.
 */
public final class ModelChecks {
    private static int checks = 0;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    public static void dismiss(GameModel m) {
        for (int i = 0; i < 10 && m.mode() == DIALOGUE; i++) m.confirm();
    }

    public static void walk(GameModel m, double x, double y) {
        // Navigate the actual collision map rather than walking through furniture.
        final int step=4, columns=m.room().width()/step+1, rows=m.room().height()/step+1;
        int startX=(int)Math.round(m.x()/step),startY=(int)Math.round(m.y()/step);
        int endX=(int)Math.round(x/step),endY=(int)Math.round(y/step);
        int start=startY*columns+startX,end=endY*columns+endX;
        int[] parent=new int[columns*rows];java.util.Arrays.fill(parent,-1);
        var queue=new java.util.ArrayDeque<Integer>();queue.add(start);parent[start]=start;
        int[] dx={1,-1,0,0},dy={0,0,1,-1};
        while(!queue.isEmpty()&&parent[end]<0) {
            int current=queue.remove(),cx=current%columns,cy=current/columns;
            for(int k=0;k<4;k++) {
                int nx=cx+dx[k],ny=cy+dy[k];
                if(nx<0||ny<0||nx>=columns||ny>=rows)continue;
                int next=ny*columns+nx;
                if(parent[next]<0&&m.room().walkable(nx*step,ny*step)) {parent[next]=current;queue.add(next);}
            }
        }
        if(parent[end]<0)throw new AssertionError("No walking route to "+x+","+y+" in "+m.room().name());
        var route=new java.util.ArrayList<Integer>();
        for(int cell=end;cell!=start;cell=parent[cell])route.add(cell);
        java.util.Collections.reverse(route);
        for(int cell:route)moveTo(m,cell%columns*step,cell/columns*step);
        moveTo(m,x,y);
    }

    private static void moveTo(GameModel m,double x,double y) {
        for(int i=0;i<100&&Math.hypot(m.x()-x,m.y()-y)>.5;i++) {
            double distance=Math.hypot(m.x()-x,m.y()-y);
            m.move(x-m.x(),y-m.y(),Math.min(.02,distance/76),false);
        }
        if(Math.hypot(m.x()-x,m.y()-y)>2)throw new AssertionError("Cannot reach "+x+","+y+" from "+m.x()+","+m.y());
    }

    public static void open(GameModel m, double x, double y) {
        walk(m, x, y);
        m.interact();
        for(int i=0;i<10&&m.transitioning();i++)m.tick(.05);
        dismiss(m);
    }

    public static GameModel toGuardian() {
        GameModel m = new GameModel();
        m.newGame();
        dismiss(m);
        open(m, 240, 28);
        open(m, 930, 126);
        open(m, 350, 96);
        open(m, 132, 166);
        open(m, 30, 126);
        open(m, 240, 28);
        open(m, 112, 174);
        open(m, 240, 102);
        return m;
    }

    public static void talk(GameModel m) {
        m.chooseBattle(1);m.selectSubmenu(1);m.confirm();
        for(int i=0;i<25&&m.mode()==RESULT;i++)m.tick(.05);
    }
    public static void spare(GameModel m) {m.chooseBattle(3);m.confirm();}
    public static void strikeCenter(GameModel m) {
        m.chooseBattle(0);m.confirm();
        for(int i=0;i<28;i++)m.tick(.05);
        m.confirm();
        for(int i=0;i<25&&m.mode()==RESULT;i++)m.tick(.05);
    }

    public static void survive(GameModel m) {
        for (int i = 0; i < 150 && m.mode() == DODGE; i++) m.tick(.05);
        check(m.mode() == CHOICE, "Defence phase must complete");
    }

    public static void finishJourney(GameModel m) throws Exception {
        open(m,240,28); // Atrium
        open(m,450,126);open(m,290,108);open(m,170,148);
        check(m.journey().journal() && m.journey().cookie(), "Napstablook gives a readable journal and the inn has a slice of pie");
        open(m,30,126);open(m,240,28); // Bell Gallery
        open(m,240,28);check(m.room().id()==6,"Melody lock blocks an unsolved gallery");
        open(m,144,104);check(m.journey().melodyStep()==0,"Wrong first bell resets melody");
        open(m,240,104);open(m,336,104);open(m,144,104);
        check(m.journey().melodySolved(),"Moon-star-sun completes the melody");
        open(m,450,126);open(m,280,108);open(m,156,142);
        check(m.inventoryItem(3)==GameModel.Item.GEAR,"Solved melody releases the gear into the bag");
        open(m,30,126);open(m,240,28); // Lantern Walk
        open(m,240,28);check(m.room().id()==8,"Wrong lantern pattern blocks the mirror hall");
        open(m,240,360);open(m,240,280);open(m,240,440);
        check(!m.journey().lanternsSolved(),"All three lanterns lit is not the solution");
        open(m,240,360);check(m.journey().lanternsSolved(),"Outer lanterns unlock the passage");
        open(m,450,470);open(m,310,114);open(m,240,180);open(m,164,142);
        check(m.inventoryItem(4)==GameModel.Item.LENS,"Archive lens enters the bag");
        open(m,30,126);open(m,240,28); // Mirror Hall
        open(m,656,28);check(m.room().id()==10,"Unaligned mirrors block the observatory");
        open(m,144,108);open(m,144,108);open(m,400,108);
        open(m,656,108);open(m,656,108);open(m,656,108);
        check(m.journey().mirrorsSolved(),"Down-right-left aligns the mirror beam");
        open(m,656,28);open(m,240,28);
        check(m.room().id()==11,"The unlit bridge blocks the treasure chamber");
        open(m,240,110);
        check(m.journey().restored() && m.inventoryItem(3)==GameModel.Item.EMPTY && m.inventoryItem(4)==GameModel.Item.EMPTY,"Telescope consumes gear and lens and opens the bridge");
        open(m,110,180);GameModel.SaveData progress=m.saveData();
        Path file=Files.createTempDirectory("lumen-journey").resolve("save.properties");SaveStore store=new SaveStore(file);store.save(progress);
        check(store.load().orElseThrow().equals(progress),"All new puzzle and item progress survives saving");
        GameModel restored=new GameModel();restored.installCheckpoint(store.load().orElseThrow());restored.continueGame();
        check(restored.journey().restored() && restored.journey().mirrorsSolved() && restored.journey().journal(),"Loading restores the expanded journey");
        open(m,240,28);open(m,240,100);
    }

    public static void main(String[] args) throws Exception {
        Path corrupt = Files.createTempFile("lumen-corrupt", ".properties");
        try {
            SaveStore store = new SaveStore(corrupt);
            for (String invalid : new String[]{"key=" + (char)92 + "uZZZZ", "key=maybe", "journey=3,0,0,0,0,false,false,false,false,false,false,false"}) {
                GameModel session = new GameModel();
                session.newGame();
                store.save(session.saveData());
                Files.writeString(corrupt, "\n" + invalid, StandardOpenOption.APPEND);
                boolean rejected = false;
                try { store.load(); }
                catch (java.io.IOException expected) { rejected = true; }
                check(rejected, "Invalid save must reach the controller as an IOException");
            }
        } finally {
            Files.deleteIfExists(corrupt);
        }
        AnimationChecks.verify();
        WorldChecks.verify();
        CombatChecks.verify();
        GameModel ui = new GameModel();
        GameView view = new GameView(ui);
        check(view.hitTest(new Point(480, 470)).action() == Action.BEGIN, "Begin button");
        check(view.hitTest(new Point(480, 525)).action() == Action.NONE, "Hidden Continue is inactive");
        ui.newGame();
        ui.confirm();
        check(ui.page() == 0 && ui.dialogueComplete(), "First confirm reveals the current page");
        ui.confirm();
        check(ui.page() == 1 && ui.revealedCharacters() == 0, "New page starts hidden");
        dismiss(ui);
        ui.inventory();
        check(view.hitTest(new Point(155, 219)).index() == 0, "First inventory slot");
        check(view.hitTest(new Point(230, 219)).action() == Action.NONE, "Inventory gap");
        check(view.hitTest(new Point(700, 460)).action() == Action.USE, "Use button");
        GameModel encounter = toGuardian();
        GameView battle = new GameView(encounter);
        check(battle.hitTest(new Point(760, 580)).index() == 3, "Mercy button");
        check(battle.hitTest(new Point(250, 580)).action() == Action.NONE, "Battle button gap");
        encounter.chooseBattle(1);
        check(battle.hitTest(new Point(250, 410)).index() == 1, "Second action row");
        GameModel m = new GameModel();
        m.newGame();
        dismiss(m);
        for (int i = 0; i < 200; i++) m.move(-1, 0, .05, false);
        check(m.x() >= 26, "Cannot cross room wall");
        open(m, 240, 28);
        check(m.room().id() == 1, "North door leads to hallway");
        World.Prop sealed = m.room().props().stream()
                .filter(p -> p.kind() == World.Kind.DOOR && p.destination() == 3).findFirst().orElseThrow();
        check(m.doorLocked(sealed), "Gate appears locked before the key is found");
        check(m.room().props().stream().filter(m::doorLocked).count() == 1, "Side passages remain open");
        open(m, 240, 28);
        check(m.room().id() == 1 && !m.gate(), "Locked gate rejects missing key");
        open(m, 930, 126);
        check(m.room().id() == 2, "East door leads to garden");
        open(m, 350, 96);
        check(m.key(), "Key enters inventory");
        m.interact();
        dismiss(m);
        check(m.key(), "Collectible cannot duplicate");
        open(m, 132, 166);
        check(m.tea() == 1, "Tea enters inventory");
        open(m, 30, 126);
        open(m, 240, 28);
        check(m.room().id() == 3 && m.gate() && !m.key(), "Key opens gate and is consumed");
        open(m, 240, 28);
        check(m.room().id() == 3, "Guardian blocks treasure room");
        open(m, 112, 174);
        check(m.hp() == GameModel.MAX_HP, "Star restores HP");
        GameModel.SaveData checkpoint = m.saveData();
        Path file = Files.createTempDirectory("lumen-test").resolve("save.properties");
        SaveStore store = new SaveStore(file);
        store.save(checkpoint);
        check(store.load().orElseThrow().equals(checkpoint), "Save round-trip preserves game state");
        open(m, 240, 102);
        check(m.mode() == CHOICE, "Guardian starts encounter");
        talk(m);
        check(m.mode() == DODGE && m.kindness() == 1, "Conversation begins defence phase");
        m.togglePause();
        double remaining = m.dodgeRemaining();
        int health = m.hp();
        m.tick(.05);
        check(m.mode() == PAUSE && m.dodgeRemaining() == remaining && m.hp() == health, "Pause freezes attacks and time");
        m.togglePause();
        survive(m);
        talk(m);
        survive(m);
        spare(m);
        dismiss(m);
        check(m.resolved() && m.peaceful(), "Two conversations unlock peaceful resolution");
        finishJourney(m);
        check(m.mode() == VICTORY, "Pacifist route reaches treasure ending");
        m = toGuardian();
        for (int i = 0; i < 5 && !m.resolved(); i++) {
            strikeCenter(m);
            if (m.mode() == DODGE) survive(m);
            else dismiss(m);
        }
        check(m.resolved() && !m.peaceful(), "Combat route resolves guardian");
        finishJourney(m);
        check(m.mode() == VICTORY, "Combat route reaches treasure ending");
        m = toGuardian();
        for (int i = 0; i < 12 && m.mode() != DEFEAT; i++) {
            spare(m);
            for (int j = 0; j < 175 && (m.mode() == DODGE || m.mode() == RESULT); j++) m.tick(.05);
        }
        check(m.mode() == DEFEAT && m.hp() == 0, "Repeated hits trigger defeat");
        m.confirm();
        check(m.mode() == EXPLORE && m.hp() == GameModel.MAX_HP && m.room().id() == 3, "Retry restores star checkpoint");
        GameModel n = new GameModel();
        n.installCheckpoint(checkpoint);
        n.continueGame();
        check(n.room().id() == 3 && n.gate(), "Continue loads checkpoint");
        boolean invalid = false;
        try {
            GameModel.validate(new GameModel.SaveData(World.ROOMS.size(), 50, 50, 24, 0, false, false, false, false, false, 0, 0));
        } catch (IllegalArgumentException e) {
            invalid = true;
        }
        check(invalid, "Invalid save is rejected");
        GameModel bag = new GameModel();
        bag.installCheckpoint(new GameModel.SaveData(2,240,180,12,1,true,true,false,false,false,0,0));
        bag.continueGame();bag.inventory();
        bag.confirm();
        check(bag.key() && bag.tea()==1 && bag.hp()==12, "Inspecting a key cannot consume tea");
        bag.selectInventorySlot(7);bag.confirm();
        check(bag.inventoryItem(7)==GameModel.Item.EMPTY && bag.tea()==1 && bag.hp()==12, "Empty pockets cannot use another item");
        bag.selectInventorySlot(1);bag.confirm();
        check(bag.tea()==0 && bag.hp()==24 && bag.inventoryItem(1)==GameModel.Item.EMPTY, "Drinking selected tea clears its pocket and heals");
        bag.moveInventory(-1,1);
        check(bag.bagSelection()==4, "Bag navigation moves between grid rows and columns");
        GameModel speech=new GameModel();speech.newGame();
        while(speech.pollEvent()!=null){}
        for(int i=0;i<5;i++)speech.tick(.05);
        boolean voice=false;GameModel.Event event;
        while((event=speech.pollEvent())!=null)if(event==GameModel.Event.VOICE)voice=true;
        check(voice && speech.revealedCharacters()>0,"Typing emits voice syllables as characters appear");
        speech.togglePause();int letters=speech.revealedCharacters();speech.tick(.05);
        check(speech.revealedCharacters()==letters,"Pausing freezes dialogue typing");
        speech.togglePause();speech.confirm();speech.tick(.05);
        check(speech.dialogueComplete() && speech.page()==0,"First confirmation reveals text without skipping the page");
        speech.confirm();check(speech.page()==1 && speech.revealedCharacters()==0,"Second confirmation advances the dialogue");
        check(!java.util.Arrays.equals(fr.gl2.lumen.audio.Soundscape.voicePcm("Napstablook"),fr.gl2.lumen.audio.Soundscape.voicePcm("Rabbit Kid")),"Characters have distinct synthesized voice timbres");
        java.util.Properties legacy=new java.util.Properties();
        try(var in=Files.newInputStream(file)){legacy.load(in);}legacy.remove("journey");
        try(var out=Files.newOutputStream(file)){legacy.store(out,"Legacy save");}
        check(store.load().orElseThrow().journey().isEmpty(),"Original save files without expanded progress still load");
        GameModel snack=new GameModel();Journey snackProgress=Journey.decode("0,0,0,0,0,false,false,false,true,true,false,false");
        snack.installCheckpoint(new GameModel.SaveData(5,240,190,10,0,false,false,false,false,false,0,0,snackProgress.encode()));snack.continueGame();snack.inventory();snack.selectInventorySlot(2);snack.confirm();
        check(snack.hp()==18 && !snack.journey().cookie(),"The butterscotch pie heals and cannot be used twice");
        snack.confirm();check(snack.hp()==18,"An emptied biscuit pocket cannot heal again");
        System.out.println("PASS: " + checks + " game-rule checks (both endings, defeat, collisions, inventory, save, pause)");
    }
}
