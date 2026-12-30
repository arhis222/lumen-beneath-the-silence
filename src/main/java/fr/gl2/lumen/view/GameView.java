package fr.gl2.lumen.view;

import fr.gl2.lumen.model.*;

import javax.swing.JPanel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * Rendering only. The controller owns input; the model owns state and rules.
 */
public final class GameView extends JPanel {
    public static final int WIDTH = 960, HEIGHT = 640;
    private static final Color BG = new Color(13, 14, 24), INK = new Color(240, 234, 248),
            MUTED = new Color(162, 151, 182), GOLD = new Color(246, 203, 112), TEAL = new Color(112, 218, 191),
            PURPLE = new Color(164, 125, 201), PANEL = new Color(22, 21, 35);
    private static final Rectangle BEGIN = new Rectangle(310, 446, 340, 50);
    private static final Rectangle CONTINUE = new Rectangle(310, 510, 340, 36);
    private static final Rectangle USE = new Rectangle(548, 446, 256, 42);
    private static final Rectangle RESUME = new Rectangle(330, 310, 300, 42);
    private static final Rectangle RETRY = new Rectangle(300, 478, 360, 48);

    public enum Action { NONE, BEGIN, CONTINUE, BATTLE, OPTION, SLOT, USE, RESUME, RETRY }
    public record Hit(Action action, int index) {
        Hit(Action action) { this(action, -1); }
    }

    private static Rectangle battleButton(int i) {
        return new Rectangle(60 + i * 226, 565, 166, 66);
    }

    private static Rectangle optionRow(int i) {
        return new Rectangle(200, 360 + i * 40, 560, 36);
    }

    public Hit hitTest(Point point) {
        switch (model.mode()) {
            case TITLE -> {
                if (BEGIN.contains(point)) return new Hit(Action.BEGIN);
                if (model.canContinue() && CONTINUE.contains(point)) return new Hit(Action.CONTINUE);
            }
            case CHOICE -> {
                for (int i = 0; i < 4; i++)
                    if (battleButton(i).contains(point)) return new Hit(Action.BATTLE, i);
            }
            case INVENTORY -> {
                int slot = inventorySlotAt(point);
                if (slot >= 0) return new Hit(Action.SLOT, slot);
                if (USE.contains(point)) return new Hit(Action.USE);
            }
            case PAUSE -> { if (RESUME.contains(point)) return new Hit(Action.RESUME); }
            case VICTORY, DEFEAT -> { if (RETRY.contains(point)) return new Hit(Action.RETRY); }
            default -> {
                if (model.battleSubmenu()) {
                    int count = model.battleOptions().size();
                    for (int i = 0; i < count; i++)
                        if (optionRow(i).contains(point)) return new Hit(Action.OPTION, i);
                }
            }
        }
        return new Hit(Action.NONE);
    }

    private final GameModel model;
    private final Assets assets = new Assets();
    private final BufferedImage[] backgrounds = new BufferedImage[World.ROOMS.size()];
    private final Font mono = new Font(Font.MONOSPACED, Font.PLAIN, 15);
    private boolean sound = true;
    private final Camera camera = new Camera();

    public GameView(GameModel model) {
        this.model = model;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setMinimumSize(new Dimension(720, 480));
        setBackground(BG);
        setFocusable(true);
        getAccessibleContext().setAccessibleName("Lumen adventure game");
        getAccessibleContext().setAccessibleDescription("Arrow keys: move; E: interact; I: bag; Escape: pause; M: sound.");
        for (int i = 0; i < backgrounds.length; i++) backgrounds[i] = makeRoom(i);
    }

    public void sound(boolean enabled) {
        sound = enabled;
    }

    public Point logicalPoint(int px, int py) {
        double s = Math.min(getWidth() / (double) WIDTH, getHeight() / (double) HEIGHT);
        int ox = (int) ((getWidth() - WIDTH * s) / 2), oy = (int) ((getHeight() - HEIGHT * s) / 2);
        return new Point((int) ((px - ox) / s), (int) ((py - oy) / s));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        double scale = Math.min(getWidth() / (double) WIDTH, getHeight() / (double) HEIGHT);
        g.translate((getWidth() - WIDTH * scale) / 2, (getHeight() - HEIGHT * scale) / 2);
        g.scale(scale, scale);
        render(g);
        g.dispose();
    }

    public BufferedImage snapshot() {
        BufferedImage im = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = im.createGraphics();
        render(g);
        g.dispose();
        return im;
    }

    private void render(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(BG);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        GameModel.Mode mode = model.mode();
        if (mode == GameModel.Mode.TITLE) {
            title(g);
            return;
        }
        if (mode == GameModel.Mode.VICTORY) {
            ending(g, true);
            return;
        }
        if (mode == GameModel.Mode.DEFEAT) {
            ending(g, false);
            return;
        }
        GameModel.Mode underlying = model.underlyingMode();
        boolean battleScene=switch(underlying){case CHOICE,TARGET,ACT_MENU,ITEM_MENU,MERCY_MENU,STRIKE,RESULT,DODGE->true;default->false;};
        if(battleScene)battle(g);else explore(g);
        if (mode == GameModel.Mode.DIALOGUE) dialogue(g);
        if (mode == GameModel.Mode.INVENTORY) inventory(g);
        if (mode == GameModel.Mode.PAUSE) pause(g);
        if (!model.toast().isEmpty()) toast(g);
    }

    private void title(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 960, 640);
        g.drawImage(assets.castle, 160, 246, 640, 316, null);
        g.setColor(new Color(13, 14, 24, 180));
        g.fillRect(0, 300, 960, 340);
        text(g, "A LITTLE ADVENTURE", 480, 74, 12, MUTED, true);
        text(g, "L U M E N", 480, 190, 76, INK, true);
        text(g, "B E N E A T H   T H E   S I L E N C E", 480, 231, 16, GOLD, true);
        g.setColor(new Color(230, 203, 139, 90));
        g.drawLine(357, 266, 603, 266);
        g.drawImage(assets.player[0][0], 460, 290, 40, 60, null);
        text(g, "There is a light in the darkness.", 480, 382, 18, INK, true);
        text(g, "How you reach it is up to you.", 480, 410, 14, MUTED, true);
        button(g, BEGIN, "BEGIN YOUR JOURNEY", true, GOLD);
        if (model.canContinue()) button(g, CONTINUE, "CONTINUE SAVED GAME", false, TEAL);
        text(g, "ENTER  begin     •     M  sound: " + (sound ? "on" : "off"), 480, 577, 12, MUTED, true);
        text(g, "Arhan UNAY - Adam TAWFIK - Rayyan BACHARI", 480, 616, 11, new Color(111, 102, 132), true);
        g.setColor(GOLD);
        g.fillRect(475, 26, 10, 3);
    }

    private BufferedImage makeRoom(int room) {
        World.Room layout = World.ROOMS.get(room);
        BufferedImage image = new BufferedImage(layout.width(), layout.height(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setColor(Color.BLACK);
        g.fillRect(0,0,image.getWidth(),image.getHeight());
        for (World.Area area : layout.floors()) {
            g.setClip(area.x(),area.y(),area.width(),area.height());
            for(int y=area.y();y<area.y()+area.height();y+=20)
                for(int x=area.x();x<area.x()+area.width();x+=20)g.drawImage(assets.edgeFloor,x,y,null);
        }
        // Original rooms use a darker floor rim around the walkable silhouette.
        for(World.Area area:layout.floors()) {
            g.setClip(area.x()+6,area.y(),area.width()-12,area.height()-6);
            for(int y=area.y();y<area.y()+area.height();y+=20)
                for(int x=area.x();x<area.x()+area.width();x+=20)g.drawImage(assets.floor,x,y,null);
        }
        // Fill joins so no decorative border cuts across the connected passage.
        for(World.Area a:layout.floors())for(World.Area b:layout.floors())if(a!=b) {
            var overlap=new Rectangle(a.x(),a.y(),a.width(),a.height()).intersection(new Rectangle(b.x(),b.y(),b.width(),b.height()));
            if(!overlap.isEmpty()) {
                g.setClip(overlap);
                for(int y=overlap.y;y<overlap.y+overlap.height;y+=20)
                    for(int x=overlap.x;x<overlap.x+overlap.width;x+=20)g.drawImage(assets.floor,x,y,null);
            }
        }
        g.setClip(null);
        // Wall tiles follow each alcove; overlapping floor areas leave the passage open.
        for (World.Area area : layout.floors()) {
            for(int x=area.x();x<area.x()+area.width();x+=20) {
                final int sampleX=x+10;
                if(layout.floors().stream().anyMatch(other -> other != area && other.contains(sampleX,area.y()-1,0)))continue;
                g.drawImage(assets.brick,x,area.y()-40,null);
                g.drawImage(assets.wallBase,x,area.y()-20,null);
            }
        }
        // A runner replaces the flat pink stripe in the long hall.
        if(room==1)rugRunner(g,assets.goldRug,440,117,480);
        if(room==10)rugRunner(g,assets.grayRug,440,123,200);
        for(World.Decoration decoration:layout.decorations())
            if(decoration.depth()==0 && decoration.kind()!=World.Scenery.TEAPOT)decoration(g,decoration);
        for(World.Prop p:layout.props())if(p.kind()==World.Kind.DOOR)corridor(g,p,layout);
        g.dispose();return image;
    }

    private void rugRunner(Graphics2D g,BufferedImage rug,int x,int y,int width) {
        // Keep the original end motifs and fringe intact; repeat only the woven middle.
        int cap=10,height=rug.getHeight(),middle=20;
        g.drawImage(rug,x,y,x+cap,y+height,0,0,cap,height,null);
        for(int offset=cap;offset<width-cap;offset+=middle) {
            int length=Math.min(middle,width-cap-offset);
            g.drawImage(rug,x+offset,y,x+offset+length,y+height,cap,0,cap+length,height,null);
        }
        g.drawImage(rug,x+width-cap,y,x+width,y+height,rug.getWidth()-cap,0,rug.getWidth(),height,null);
    }

    private BufferedImage scenerySprite(World.Scenery kind) {
        return switch(kind) {
            case PILLAR -> assets.pillar; case PLANT -> assets.plant; case BED -> assets.bed;
            case TABLE -> assets.table; case SHELF -> assets.bookshelf; case PIANO -> assets.piano;
            case FLOWERS -> assets.flowers; case LEAVES -> assets.leaves; case WATER -> assets.pond;
            case MOSAIC -> assets.mosaic;
            case RUG -> assets.rug; case PAINTING -> assets.painting; case WINDOW -> assets.window;
            case ARMCHAIR -> assets.armchair; case SOFA -> assets.sofa; case POTTED_PLANT -> assets.pottedPlant;
            case FLOOR_LAMP -> assets.floorLamp; case SMALL_TABLE -> assets.smallTable; case STOOL -> assets.stool;
            case COFFEE_TABLE -> assets.coffeeTable; case DINING_TABLE -> assets.diningTable;
            case TEAPOT -> assets.teapot;
            case GOLD_RUG -> assets.goldRug; case GRAY_RUG -> assets.grayRug;
            case ROYAL_RUG -> assets.royalRug; case LIBRARY_RUG -> assets.libraryRug;
            case LANDSCAPE -> assets.landscape; case SNOW_PAINTING -> assets.snowPainting; case PIRATE_BANNER -> assets.pirateBanner; case GOLD_FRAME -> assets.goldFrame; case WALL_SCONCE -> assets.wallSconce;
            case BLUE_SHELF -> assets.blueShelf; case YELLOW_SHELF -> assets.yellowShelf; case GREEN_SHELF -> assets.greenShelf;
            case BROKEN_COLUMN -> assets.brokenColumn; case BENCH -> assets.bench; case STATUE -> assets.statue;
            case CRYSTAL_TABLE -> assets.crystalTable; case COMPUTER -> assets.computer; case STOVE -> assets.stove;
            case FRIDGE -> assets.fridge; case TEA_BOXES -> assets.teaBoxes; case PRESENT -> assets.present;
            case DUMMY -> assets.dummy; case PET_BED -> assets.petBed; case WOODEN_CHAIR -> assets.woodenChair;
            case GRAND_PIANO -> assets.grandPiano; case TRASH_CAN -> assets.trashCan;
        };
    }

    private void decoration(Graphics2D g,World.Decoration d) {
        BufferedImage sprite=scenerySprite(d.kind());
        if(d.kind()==World.Scenery.GRAY_RUG)rugRunner(g,sprite,d.x()-65,d.y()-sprite.getHeight(),130);
        else if(d.kind()==World.Scenery.MOSAIC) {
            for(int y=0;y<80;y+=40)for(int x=0;x<160;x+=80)
                g.drawImage(sprite,d.x()-80+x,d.y()-80+y,null);
        } else g.drawImage(sprite,d.x()-sprite.getWidth()/2,d.y()-sprite.getHeight(),null);
    }

    private double decorationDepth(World.Decoration d) {
        if(d.kind()!=World.Scenery.TEAPOT)return d.y();
        return model.room().decorations().stream()
                .filter(surface -> (surface.kind()==World.Scenery.SMALL_TABLE || surface.kind()==World.Scenery.COFFEE_TABLE)
                        && Math.abs(surface.x()-d.x())<16 && surface.y()>d.y() && surface.y()-d.y()<40)
                .mapToInt(World.Decoration::y).min().orElse(d.y());
    }

    private void corridor(Graphics2D g, World.Prop p, World.Room room) {
        int x=(int)p.x(), y=(int)p.y();
        if(y<40)g.drawImage(assets.openDoor,x-30,0,null);
        else if(y>room.height()-40) {
            g.drawImage(assets.floor,x-20,room.height()-20,null);
            g.drawImage(assets.floor,x,room.height()-20,null);
        } else {
            int edge=x<50?0:room.width()-20;
            g.drawImage(assets.floor,edge,y-20,null);
            g.drawImage(assets.floor,edge,y,null);
        }
    }

    private void explore(Graphics2D g) {
        header(g, model.room().name(), model.room().subtitle());
        camera.follow(model.room(),model.x(),model.y(),model.time());
        Graphics2D world=(Graphics2D)g.create();
        world.clipRect(0,88,960,480);
        world.translate(0,88);
        world.scale(2,2);
        world.translate(-camera.x(),-camera.y());
        world.drawImage(backgrounds[model.room().id()],0,0,null);
        model.room().props().stream().filter(model::doorLocked)
                .forEach(p -> world.drawImage(assets.door, (int) p.x() - 20, 0, null));
        record Layer(double feet,Runnable draw) { }
        var layers=new java.util.ArrayList<Layer>();
        for(World.Decoration d:model.room().decorations())
            if(d.depth()>0 || d.kind()==World.Scenery.TEAPOT)layers.add(new Layer(decorationDepth(d),()->decoration(world,d)));
        for(World.Prop p:model.room().props())
            if(model.visible(p)&&p.kind()!=World.Kind.DOOR)layers.add(new Layer(p.y(),()->prop(world,p)));
        layers.add(new Layer(model.y(),()->drawPlayer(world)));
        layers.sort(java.util.Comparator.comparingDouble(Layer::feet));
        for(Layer layer:layers)layer.draw().run();
        World.Prop near = model.nearby();
        if (near != null) {
            int px = (int) near.x(), py = (int) near.y();
            if (near.kind() != World.Kind.DOOR) {
                world.setColor(new Color(0, 0, 0, 150));
                BufferedImage sprite = propSprite(near);
                int height = sprite == null ? 30 : sprite.getHeight() * propScale(near);
                int markerY = py - height - 17;
                if (near.kind() == World.Kind.STAR) markerY = py - 37;
                world.fillRect(px - 6, markerY, 12, 12);
                world.setFont(new Font(Font.MONOSPACED, Font.BOLD, 9));
                world.setColor(GOLD);
                world.drawString("E", px - 3, markerY + 9);
            }
        }
        world.dispose();
        if(model.transitioning()) {
            g.setColor(new Color(0,0,0,(int)(255*model.transitionOpacity())));
            g.fillRect(0,88,960,480);
        }
        if (near != null && !model.transitioning()) context(g, near.kind()==World.Kind.DOOR ? "Walk through · " + near.name() : near.name());
        footer(g, "WASD / ARROWS  move", "E  interact", "I  bag", "ESC  pause");
        if (model.mode() == GameModel.Mode.EXPLORE) {
            text(g, model.objective(), 28, 612, 13, MUTED, false);
        }
    }

    private void drawPlayer(Graphics2D g) {
        int frame = model.walking() ? (int) (model.walkTime() * 8) % 4 : 0;
        g.drawImage(assets.player[model.direction()][frame], (int) model.x() - 10, (int) model.y() - 29, 20, 30, null);
    }

    private BufferedImage propSprite(World.Prop p) {
        return switch (p.kind()) {
            case TORIEL -> assets.torielIdle;
            case STAR -> assets.saveStars[(int)(model.time() * 4) % 2];
            case SIGN -> assets.sign;
            case KEY -> assets.item(GameModel.Item.BRASS_KEY);
            case TEA -> assets.item(GameModel.Item.STAR_TEA);
            case GUARDIAN -> assets.character("Froggit");
            case TREASURE -> assets.chest;
            case NORI, ECHO, MILO, IRIS -> assets.character(p.name());
            case COOKIE -> assets.item(GameModel.Item.BISCUIT);
            case GEAR -> assets.item(GameModel.Item.GEAR);
            case LENS -> assets.item(GameModel.Item.LENS);
            case BOOK -> assets.item(GameModel.Item.JOURNAL);
            case BELL_SUN, BELL_MOON, BELL_STAR -> assets.chimes[(int)(model.time()*4) % 4];
            case LAMP_TOP, LAMP_MIDDLE, LAMP_BOTTOM -> {
                yield !model.journey().lit(p.kind()) ? assets.flames[0]:assets.flames[1+(int)(model.time()*5)%2];
            }
            case MIRROR_A, MIRROR_B, MIRROR_C -> assets.mirror;
            case ENGINE -> assets.telescope;
            default -> null;
        };
    }

    private int propScale(World.Prop p) {
        return switch (p.kind()) {
            case TEA -> 2;
            default -> 1;
        };
    }

    private void prop(Graphics2D g, World.Prop p) {
        int x = (int)p.x(), y = (int)p.y();
        BufferedImage sprite = propSprite(p);
        if (sprite != null) {
            int width = sprite.getWidth() * propScale(p), height = sprite.getHeight() * propScale(p);
            // Both save-star frames share a center even though their dimensions differ.
            int top = p.kind() == World.Kind.STAR ? y - 10 - height / 2 : y - height;
            g.drawImage(sprite, x - width / 2, top, width, height, null);
        }
        if (p.kind()==World.Kind.BELL_SUN || p.kind()==World.Kind.BELL_MOON || p.kind()==World.Kind.BELL_STAR)
            text(g, p.kind()==World.Kind.BELL_SUN?"SUN":p.kind()==World.Kind.BELL_MOON?"MOON":"STAR", x, y+13, 8, INK, true);
        if (p.kind()==World.Kind.MIRROR_A || p.kind()==World.Kind.MIRROR_B || p.kind()==World.Kind.MIRROR_C) {
            Journey j=model.journey();
            int angle=p.kind()==World.Kind.MIRROR_A?j.mirrorA():p.kind()==World.Kind.MIRROR_B?j.mirrorB():j.mirrorC();
            // Threefold sprite scale makes the original arrow readable inside the mirror.
            g.drawImage(assets.arrows[angle],x-9,y-22,18,18,null);
            text(g,new String[]{"UP","RIGHT","DOWN","LEFT"}[angle],x,y+14,9,INK,true);
        }
    }

    private void header(Graphics2D g, String title, String subtitle) {
        g.setColor(PANEL);
        g.fillRect(0, 0, 960, 88);
        g.setColor(new Color(60, 48, 77));
        g.drawLine(0, 87, 960, 87);
        text(g, "LUMEN", 28, 29, 15, GOLD, false);
        text(g, title, 28, 59, 22, INK, false);
        text(g, subtitle, 280, 29, 12, MUTED, false);
        text(g, "HP", 678, 31, 11, MUTED, false);
        g.setColor(new Color(65, 44, 62));
        g.fillRect(715, 21, 120, 8);
        g.setColor(GOLD);
        g.fillRect(715, 21, (int) (120 * model.hp() / (double) GameModel.MAX_HP), 8);
        text(g, model.hp() + " / " + GameModel.MAX_HP, 848, 31, 12, INK, false);
        String items = (model.key() ? "KEY  " : "") + (model.tea() > 0 ? "TEA ×" + model.tea() : "BAG");
        text(g, items, 680, 61, 12, MUTED, false);
        for (int i = 0; i < World.ROOMS.size(); i++) {
            g.setColor(i == model.room().id() ? GOLD : new Color(72, 58, 91));
            g.fillRect(858 + i * 6, 53, 4, 4);
        }
    }

    private void context(Graphics2D g, String label) {
        int w = 280;
        g.setColor(new Color(12, 13, 22, 230));
        g.fillRoundRect((WIDTH - w) / 2, 513, w, 34, 6, 6);
        text(g, "[ E ]  " + label, 480, 535, 13, GOLD, true);
    }

    private void footer(Graphics2D g, String... parts) {
        g.setColor(PANEL);
        g.fillRect(0, 568, 960, 72);
        g.setColor(new Color(57, 45, 71));
        g.drawLine(0, 568, 960, 568);
        String line = String.join("    ·    ", parts);
        text(g, line, 28, 591, 11, new Color(154, 144, 174), false);
        text(g, "M  SOUND " + (sound ? "ON" : "OFF"), 887, 591, 11, MUTED, true);
    }

    private void dialogue(Graphics2D g) {
        String content = model.dialogue();
        panel(g, 42, 396, 876, 158);
        g.setColor(GOLD);
        g.fillRect(42, 396, 3, 158);
        int textX = 72;
        if (model.speaker().equals("Toriel")) {
            g.drawImage(assets.torielFaces[(int)(model.time()*6)%2], 62, 420, 70, 76, null);
            textX = 143;
        } else if (model.speaker().equals("Froggit")) {
            g.drawImage(assets.frog, 62, 419, 82, 82, null);
            textX = 164;
        }
        else if (assets.character(model.speaker()) != null) {
            BufferedImage portrait = assets.character(model.speaker());
            int scale = Math.max(1, Math.min(56 / portrait.getWidth(), 76 / portrait.getHeight()));
            int width = portrait.getWidth() * scale, height = portrait.getHeight() * scale;
            g.drawImage(portrait, 69 + (56 - width) / 2, 414 + (76 - height) / 2, width, height, null);
            textX = 143;
        }
        text(g, model.speaker().toUpperCase(java.util.Locale.ROOT), textX, 427, 12, GOLD, false);
        int count = model.revealedCharacters();
        wrap(g, content.substring(0, count), textX, 456, 886 - textX, 17, 25, INK);
        text(g, (model.page() + 1) + " / " + model.pageCount() + "    E / ENTER  next", 773, 533, 11, MUTED, true);
    }

    private void battle(Graphics2D g) {
        Color white=new Color(244,244,244), orange=new Color(239,148,48), red=new Color(255,55,65);
        g.setColor(Color.BLACK);g.fillRect(0,0,WIDTH,HEIGHT);
        GameModel.Mode mode=model.underlyingMode();
        g.drawImage(assets.battleBackdrop,80,10,800,280,null);
        text(g,"FROGGIT",480,49,17,white,true);
        text(g,model.kindness()>=2?"READY TO SPARE":"ENCOUNTER",480,76,11,model.kindness()>=2?GOLD:MUTED,true);
        int shake=mode==GameModel.Mode.RESULT&&model.strikeResult()&&model.lastDamage()>0&&model.resultTime()<.45?(int)(Math.sin(model.resultTime()*65)*6):0;
        g.drawImage(assets.frog,428+shake,113,104,105,null);
        if(mode==GameModel.Mode.RESULT&&model.strikeResult()) {
            text(g,model.lastDamage()==0?"MISS":""+model.lastDamage(),480,122-(int)(model.resultTime()*18),28,model.lastDamage()==0?white:red,true);
            g.setColor(new Color(85,25,28));g.fillRect(405,236,150,9);
            g.setColor(new Color(91,214,105));g.fillRect(405,236,150*model.bossHp()/65,9);
        }
        String message=mode==GameModel.Mode.TARGET?"Choose a target.":mode==GameModel.Mode.ACT_MENU?"How will you approach Froggit?":mode==GameModel.Mode.ITEM_MENU?"Choose an item.":mode==GameModel.Mode.MERCY_MENU?"Show mercy, or leave the encounter.":model.battleMessage();
        wrapCentered(g,"* "+message,480,288,810,16,white);
        boolean defense=mode==GameModel.Mode.DODGE;
        int bx=defense?270:160,by=defense?348:330,bw=defense?GameModel.ARENA_W:640,bh=defense?GameModel.ARENA_H:176;
        g.setColor(Color.BLACK);g.fillRect(bx,by,bw,bh);g.setColor(white);g.setStroke(new BasicStroke(3));g.drawRect(bx,by,bw,bh);g.setStroke(new BasicStroke(1));
        if(mode==GameModel.Mode.STRIKE || mode==GameModel.Mode.RESULT&&model.strikeResult()) {
            int tx=180,ty=350,tw=600,th=137;
            g.drawImage(assets.target,tx,ty,tw,th,null);
            double position=mode==GameModel.Mode.STRIKE?model.strikePosition():model.stoppedStrikePosition();
            int cursor=tx+(int)(tw*position);
            g.drawImage(assets.strikeCursor,cursor-7,ty,14,th,null);
            text(g,mode==GameModel.Mode.STRIKE?"Z / E / ENTER  stop":model.lastDamage()==0?"MISS":"HIT CONFIRMED",480,321,12,white,true);
        }else if(defense) {
            Graphics2D arena=(Graphics2D)g.create();arena.clipRect(272,350,GameModel.ARENA_W-4,GameModel.ARENA_H-4);
            for(GameModel.Bullet bullet:model.bullets()){
                int x=270+(int)bullet.x,y=348+(int)bullet.y;
                arena.drawImage(assets.flies[(int)(model.time()*8)%2],x-bullet.radius,y-bullet.radius,bullet.radius*2,bullet.radius*2,null);
            }
            if(model.invincible()==0||(int)(model.time()*12)%2==0)heart(arena,270+(int)model.heartX(),348+(int)model.heartY(),7,red);
            arena.dispose();
            text(g,"ARROWS / WASD  dodge    SHIFT  slow",480,505,10,MUTED,true);
        }else if(mode==GameModel.Mode.TARGET||mode==GameModel.Mode.ACT_MENU||mode==GameModel.Mode.ITEM_MENU||mode==GameModel.Mode.MERCY_MENU) {
            java.util.List<String> options=model.battleOptions();
            for(int i=0;i<options.size();i++){
                Rectangle row = optionRow(i);
                int y = row.y + 23;
                boolean selected=i==model.submenuSelection();
                if(selected)heart(g,row.x+5,y-6,6,red);
                Color color=(mode==GameModel.Mode.MERCY_MENU||mode==GameModel.Mode.TARGET)&&i==0&&model.kindness()>=2?GOLD:white;
                text(g,"* "+options.get(i),row.x+32,y,20,color,false);
            }
        }else {
            wrap(g,"* "+(mode==GameModel.Mode.RESULT?model.battleMessage():"Froggit watches you. What will you do?"),188,378,580,19,30,white);
        }
        text(g,"LUMEN  LV 1",60,543,19,white,false);text(g,"HP",337,543,16,white,false);
        g.setColor(new Color(157,32,40));g.fillRect(379,527,120,18);g.setColor(new Color(255,230,52));g.fillRect(379,527,120*model.hp()/GameModel.MAX_HP,18);
        text(g,model.hp()+" / "+GameModel.MAX_HP,518,543,18,white,false);
        for(int i=0;i<4;i++) {
            Rectangle r = battleButton(i);
            boolean selected=model.selection()==i && mode==GameModel.Mode.CHOICE;
            g.drawImage(selected?assets.selectedBattleButtons[i]:assets.battleButtons[i],r.x,r.y,r.width,r.height,null);
            if(selected) heart(g,r.x+24,r.y+31,8,red);
        }
    }

    public int inventorySlotAt(Point point) {
        for (int slot = 0; slot < GameModel.BAG_SLOTS; slot++)
            if (bagSlot(slot).contains(point)) return slot;
        return -1;
    }

    private Rectangle bagSlot(int slot) {
        return new Rectangle(154 + slot % GameModel.BAG_COLUMNS * 86,
                218 + slot / GameModel.BAG_COLUMNS * 86, 72, 72);
    }

    private void inventory(Graphics2D g) {
        dim(g);
        panel(g, 120, 100, 720, 448);
        g.drawImage(assets.bagIcon,154,123,38,52,null);
        text(g, "YOUR BAG", 208, 155, 25, INK, false);
        text(g, "Little hopes you carry with you.", 154, 190, 13, MUTED, false);
        int occupied = model.occupiedPockets();
        text(g, occupied + " / " + GameModel.BAG_SLOTS + " POCKETS", 728, 155, 12, MUTED, true);
        for (int slot = 0; slot < GameModel.BAG_SLOTS; slot++) {
            Rectangle r = bagSlot(slot);
            boolean selected = slot == model.bagSelection();
            GameModel.Item item = model.inventoryItem(slot);
            g.setColor(selected ? new Color(49, 39, 57) : new Color(17, 17, 28));
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(selected ? GOLD : new Color(66, 53, 82));
            g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
            if (selected) g.drawRect(r.x + 2, r.y + 2, r.width - 5, r.height - 5);
            text(g, "" + (slot + 1), r.x + 7, r.y + 14, 10, selected ? GOLD : MUTED, false);
            if (item != GameModel.Item.EMPTY) {
                itemIcon(g, item, r.x + 36, r.y + 39, 2);
                text(g, "×1", r.x + 50, r.y + 63, 10, INK, false);
            }
        }
        GameModel.Item item = model.inventoryItem(model.bagSelection());
        g.setColor(new Color(13, 14, 24)); g.fillRect(620, 208, 112, 112);
        g.setColor(new Color(66, 53, 82)); g.drawRect(620, 208, 111, 111);
        String name, description, action;
        if (item == GameModel.Item.BRASS_KEY) {
            itemIcon(g, item, 676, 264, 4);
            name = "BRASS KEY";
            description = "A small key from the ruins. Opens the sealed door in the Whispering Hall.";
            action = "USED AT THE DOOR";
        } else if (item == GameModel.Item.STAR_TEA) {
            itemIcon(g, item, 676, 264, 4);
            name = "STAR TEA";
            description = "A little warmth for the road. Restores 12 HP. One use.";
            action = "E / ENTER  DRINK TEA";
        } else if(item != GameModel.Item.EMPTY) {
            itemIcon(g,item,676,264,4);
            name=switch(item){case BISCUIT->"BUTTERSCOTCH PIE";case GEAR->"CLOCKWORK GEAR";case LENS->"STAR CRYSTAL";case JOURNAL->"TRAVEL JOURNAL";default->"ITEM";};
            description=switch(item){case BISCUIT->"A slice of butterscotch pie. Restores 8 HP. One use.";case GEAR->"Rabbit Kid's brass gear. Repairs the observatory telescope.";case LENS->"Woshua's borrowed constellation. Fits the observatory telescope.";case JOURNAL->"Napstablook's notes on bells, lanterns, mirrors, and the missing telescope pieces.";default->"";};
            action=item==GameModel.Item.BISCUIT?"E / ENTER  EAT PIE":item==GameModel.Item.JOURNAL?"E / ENTER  READ NOTES":"USED AT THE TELESCOPE";
        } else {
            text(g, "·", 676, 279, 36, MUTED, true);
            name = "EMPTY POCKET";
            description = "Items you collect appear in these pockets. Select one to see it up close.";
            action = "NO ITEM SELECTED";
        }
        text(g, name, 676, 348, 16, item == GameModel.Item.STAR_TEA ? TEAL : GOLD, true);
        wrap(g, description, 548, 377, 256, 12, 19, MUTED);
        g.setColor(new Color(66, 53, 82)); g.drawLine(154, 429, 804, 429);
        text(g, "HP  " + model.hp() + " / " + GameModel.MAX_HP, 154, 464, 15, GOLD, false);
        button(g, USE, action, item == GameModel.Item.STAR_TEA || item == GameModel.Item.BISCUIT || item == GameModel.Item.JOURNAL, TEAL);
        text(g, "ARROWS / WASD  select", 154, 493, 11, MUTED, false);
        text(g, "CLICK  preview · DOUBLE-CLICK  use", 154, 516, 11, MUTED, false);
        text(g, "I / ESC  close", 728, 523, 12, MUTED, true);
    }

    private void itemIcon(Graphics2D g, GameModel.Item item, int x, int y, int scale) {
        BufferedImage sprite = assets.item(item);
        if (sprite == null) return;
        double zoom=20.0/Math.max(sprite.getWidth(),sprite.getHeight())*scale;
        int w=(int)(sprite.getWidth()*zoom),h=(int)(sprite.getHeight()*zoom);
        g.drawImage(sprite,x-w/2,y-h/2,w,h,null);
    }

    private void pause(Graphics2D g) {
        dim(g);
        panel(g, 285, 189, 390, 252);
        text(g, "TAKE A BREATH.", 480, 249, 25, INK, true);
        text(g, "The light will wait for you.", 480, 285, 14, MUTED, true);
        button(g, RESUME, "ESC / ENTER  RESUME", true, GOLD);
        text(g, "R  new journey     T  title", 480, 389, 12, MUTED, true);
        text(g, "M  sound: " + (sound ? "on" : "off"), 480, 416, 12, MUTED, true);
    }

    private void ending(Graphics2D g, boolean win) {
        g.setPaint(new GradientPaint(0, 0, new Color(22, 20, 39), 0, 640, BG));
        g.fillRect(0, 0, 960, 640);
        Color accent = win ? GOLD : new Color(237, 113, 148);
        glow(g, 480, 178, 120, accent);
        if (win) star(g, 480, 178, 24, accent);
        else heart(g, 480, 178, 22, accent);
        text(g, win ? "THE LIGHT IS WITH YOU." : "THE LIGHT STILL SHINES.", 480, 290, 36, INK, true);
        String line = win ? (model.peaceful() ? "You made a friend and found the lost treasure." : "You crossed the passage and found the lost treasure.") : "Every attempt opens a new path.";
        text(g, line, 480, 339, 17, MUTED, true);
        if (win) {
            text(g, "YOUR PATH: " + (model.peaceful() ? "COMPASSION" : "STRUGGLE") + "    ·    TIME: " + (int) (model.elapsed() / 60) + " min " + (int) (model.elapsed() % 60) + " s", 480, 390, 13, accent, true);
            text(g, "LUMEN / END OF DEMO", 480, 435, 12, MUTED, true);
        }
        button(g, RETRY, win ? "ENTER  PLAY AGAIN" : "ENTER  TRY AGAIN", true, accent);
        text(g, "Original demo code • Undertale artwork: Toby Fox / The Spriters Resource", 480, 604, 11, MUTED, true);
    }

    private void toast(Graphics2D g) {
        int w = Math.min(900, model.toast().length() * 8 + 32);
        g.setColor(new Color(18, 19, 30, 240));
        g.fillRoundRect((960 - w) / 2, 94, w, 37, 6, 6);
        text(g, model.toast(), 480, 118, 13, GOLD, true);
    }

    private void panel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(PANEL);
        g.fillRect(x, y, w, h);
        g.setColor(new Color(99, 79, 122));
        g.drawRect(x, y, w - 1, h - 1);
        g.setColor(new Color(45, 36, 58));
        g.drawRect(x + 4, y + 4, w - 9, h - 9);
    }

    private void button(Graphics2D g, Rectangle r, String label, boolean active, Color accent) {
        int x = r.x, y = r.y, w = r.width, h = r.height;
        g.setColor(active ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 24) : new Color(16, 16, 26));
        g.fillRect(x, y, w, h);
        g.setColor(active ? accent : new Color(72, 57, 90));
        g.drawRect(x, y, w - 1, h - 1);
        if (active) {
            g.fillRect(x, y, 3, h);
            g.fillRect(x + w - 3, y, 3, h);
        }
        text(g, label, x + w / 2, y + h / 2 + 5, 13, active ? accent : MUTED, true);
    }

    private void dim(Graphics2D g) {
        g.setColor(new Color(5, 5, 11, 195));
        g.fillRect(0, 0, 960, 640);
    }

    private void text(Graphics2D g, String s, int x, int y, int size, Color color, boolean center) {
        g.setFont(mono.deriveFont((float) size));
        g.setColor(color);
        if (center) x -= g.getFontMetrics().stringWidth(s) / 2;
        g.drawString(s, x, y);
    }

    private void wrap(Graphics2D g, String s, int x, int y, int width, int size, int lineHeight, Color color) {
        g.setFont(mono.deriveFont((float) size));
        g.setColor(color);
        String line = "";
        int yy = y;
        for (String word : s.split(" ")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (g.getFontMetrics().stringWidth(next) > width && !line.isEmpty()) {
                g.drawString(line, x, yy);
                yy += lineHeight;
                line = word;
            } else line = next;
        }
        g.drawString(line, x, yy);
    }

    private void wrapCentered(Graphics2D g, String s, int x, int y, int width, int size, Color color) {
        g.setFont(mono.deriveFont((float) size));
        if (g.getFontMetrics().stringWidth(s) <= width) text(g, s, x, y, size, color, true);
        else wrap(g, s, x - width / 2, y, width, size, 20, color);
    }

    private void glow(Graphics2D g, int x, int y, int radius, Color c) {
        for (int i = radius; i > 2; i -= 4) {
            int a = (int) (12 * (1 - i / (double) radius)) + 2;
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), a));
            g.fillOval(x - i, y - i, i * 2, i * 2);
        }
    }

    private void star(Graphics2D g, int x, int y, int r, Color c) {
        g.drawImage(assets.saveStars[1], x-r, y-r, r*2, r*2, null);
    }

    private void heart(Graphics2D g, int x, int y, int r, Color c) {
        g.drawImage(assets.soul,x-r,y-r,r*2,r*2,null);
    }
}
