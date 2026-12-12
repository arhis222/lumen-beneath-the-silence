package fr.gl2.lumen.view;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Atlas extraction at runtime; the downloaded source images remain unmodified.
 */
public final class Assets {
    private final BufferedImage frisk = load("frisk"), ruins = load("ruins"), monsters = load("monsters"), toriel = load("toriel");
    public final BufferedImage[][] player = new BufferedImage[4][4];
    private final BufferedImage menu = load("battle-menu"), attack = load("attack"), souls = load("souls"), home = load("home"), napstablook = load("napstablook"), npcs = load("npcs");
    public final BufferedImage bagIcon, battleBackdrop, target, strikeCursor, soul, door, sign, chest, telescope, mirror, pond, mosaic, bed, table, bookshelf, piano, projectile;
    public final BufferedImage rug=game("bg_undynerug"), painting=game("bg_mettpainting"), window=game("bg_mywindow"),
            armchair=game("spr_chairempty_0"), sofa=game("spr_papcouch_0"), pottedPlant=game("spr_plant_dark_0"),
            floorLamp=game("spr_convenientlamp_0"), smallTable=game("spr_minitable_0"), stool=game("spr_smallchair_0"),
            coffeeTable=game("spr_cutetable_0"), diningTable=game("spr_diningtable_0"),
            teapot=game("spr_undteapot_0");
    public final BufferedImage goldRug=cut(game("bg_torhallway"),86,88,432,36,false),
            grayRug=cut(game("bg_asgore_hallway"),86,88,432,36,false),
            royalRug=cut(game("bg_paproom"),77,103,140,73,false),
            libraryRug=cut(game("bg_library"),173,119,94,71,false),
            landscape=cut(game("bg_inn"),132,40,45,26,false),
            snowPainting=cut(game("bg_paproom"),234,34,39,28,false),
            pirateBanner=cut(game("bg_paproom"),43,34,64,38,false),
            goldFrame=cut(game("bg_torhallway"),247,27,51,26,false),
            wallSconce=cutBackdrop(game("bg_torhallway"),109,30,9,23),
            blueShelf=cut(game("bg_librarybooks"),40,0,39,60,false),
            yellowShelf=cut(game("bg_librarybooks"),80,0,39,60,false),
            greenShelf=cut(game("bg_librarybooks"),159,0,39,60,false),
            brokenColumn=cut(ruins,129,214,31,36,true), bench=game("spr_bench_0"), statue=game("spr_statue_0"),
            crystalTable=game("spr_crystaltable_0"), computer=game("spr_computer_0"), stove=game("spr_stove_0"),
            fridge=game("spr_fridge_0"), teaBoxes=game("spr_teaboxes_0"), present=game("spr_presentbox_0"),
            dummy=game("spr_dummy_0"), petBed=game("spr_dogbed_0"), woodenChair=game("spr_leftchair_0"),
            grandPiano=game("spr_undyne_piano_0"), trashCan=game("spr_trashcan_0");
    public final BufferedImage[] flies = {game("spr_flybullet_0"), game("spr_flybullet_1")};
    public final BufferedImage[] torielFaces = {game("spr_face_torieltalk_0"), game("spr_face_torieltalk_1")};
    public final BufferedImage[] saveStars = {game("spr_savepoint_0"), game("spr_savepoint_1")};
    public final BufferedImage[] chimes = {game("spr_bellblossom_0"), game("spr_bellblossom_1"), game("spr_bellblossom_2"), game("spr_bellblossom_3")};
    public final BufferedImage[] flames = {game("spr_groundtorch_off_0"), game("spr_groundtorch_on_0"), game("spr_groundtorch_on_1")};
    public final BufferedImage[] switches = {game("spr_colorswitch_0"), game("spr_colorswitch_1"), game("spr_colorswitch_2")};
    // Original atlas frames are UP, RIGHT, DOWN, LEFT, matching the puzzle state.
    public final BufferedImage[] arrows = {game("spr_pianoarrow_0"), game("spr_pianoarrow_1"), game("spr_pianoarrow_2"), game("spr_pianoarrow_3")};
    public final BufferedImage[] battleButtons = new BufferedImage[4], selectedBattleButtons = new BufferedImage[4];
    private final Map<String, BufferedImage> characters;
    private final Map<fr.gl2.lumen.model.GameModel.Item, BufferedImage> items;
    public final BufferedImage torielIdle, frog, brick, wallBase, floor, edgeFloor, pathFloor, openDoor, flowers, leaves, plant, pillar, arch, castle;

    public Assets() {
        // The side-facing row has two left frames, then two right frames.
        // Columns starting at x=94 are shaded variants, not walking frames.
        int[] down = {2, 25, 48, 71}, left = {2, 25, 2, 25}, right = {48, 71, 48, 71}, up = {2, 25, 48, 71};
        for (int i = 0; i < 4; i++) {
            player[0][i] = cut(frisk, down[i], 2, 20, 30, true);
            player[1][i] = cut(frisk, left[i], 35, 20, 30, true);
            player[2][i] = cut(frisk, right[i], 35, 20, 30, true);
            player[3][i] = cut(frisk, up[i], 68, 20, 30, true);
        }
        battleBackdrop = cut(load("battle-background"), 24, 302, 609, 236, true);
        bagIcon = cut(menu, 15, 218, 22, 30, true);
        target = cut(attack, 5, 23, 562, 128, false);
        strikeCursor = cut(attack, 1139, 23, 14, 128, false);
        soul = cut(souls, 5, 35, 8, 8, true);
        int[] buttonY = {110, 8, 211, 312};
        int[] selectedY = {157, 55, 258, 359};
        for (int i = 0; i < 4; i++) {
            battleButtons[i] = cut(menu, 7, buttonY[i], 111, 44, true);
            selectedBattleButtons[i] = cut(menu, 7, selectedY[i], 111, 44, true);
        }
        door = game("spr_ruinsdoor1_0"); sign = game("spr_npc_sign_0"); chest = game("spr_chestbox_0");
        telescope = game("spr_telescope_0"); bed = game("spr_bed_dark_0"); table = game("spr_table_0");
        bookshelf = game("spr_bookshelf_0"); piano = game("spr_uprightpiano_0");
        projectile = cut(monsters, 5, 431, 8, 12, true);
        mirror = cut(home, 1296, 38, 52, 27, false);
        // Join the original water strips without importing sprite-sheet dividers.
        pond = new BufferedImage(160, 20, BufferedImage.TYPE_INT_ARGB);
        var water = pond.createGraphics();
        water.drawImage(game("spr_fakewaterl_0"), 0, 0, null);
        for (int x = 20; x < 140; x += 20) water.drawImage(game("spr_fakewaterm_0"), x, 0, null);
        water.drawImage(game("spr_fakewaterr_0"), 140, 0, null);
        water.dispose();
        mosaic = cut(game("bg_ruinseasynam1"), 0, 60, 80, 40, false);
        characters = Map.of("Froggit", cut(npcs, 5, 18, 20, 23, true), "Napstablook", cut(napstablook, 0, 0, 18, 35, true),
                "Echo Flower", cut(npcs, 1042, 287, 20, 28, true),
                "Rabbit Kid", game("spr_npc_rabbitkid_0"), "Woshua", game("spr_woshuanpc_0"));
        items = Map.of(fr.gl2.lumen.model.GameModel.Item.BRASS_KEY, game("spr_smallkey_0"),
                fr.gl2.lumen.model.GameModel.Item.STAR_TEA, game("spr_undteacup_0"),
                fr.gl2.lumen.model.GameModel.Item.BISCUIT, game("spr_pieslice_0"),
                fr.gl2.lumen.model.GameModel.Item.GEAR, game("spr_cogsmall_e_0"),
                fr.gl2.lumen.model.GameModel.Item.LENS, game("spr_magicalcrystal_0"),
                fr.gl2.lumen.model.GameModel.Item.JOURNAL, game("spr_book_0"));
        torielIdle = game("spr_toriel_d_0");
        frog = cut(monsters, 124, 148, 111, 112, true);
        BufferedImage tiles = game("bg_ruinseasynam1");
        // Use the middle wall column, not its vertical outer border.
        brick = cut(tiles, 40, 0, 20, 20, false);
        wallBase = cut(tiles, 40, 20, 20, 20, false);
        floor = cut(tiles, 0, 40, 20, 20, false);
        edgeFloor = cut(tiles, 0, 0, 20, 20, false);
        pathFloor = cut(tiles, 0, 20, 20, 20, false);
        openDoor = cut(tiles, 100, 0, 60, 60, false);
        flowers = game("bg_loneflowers");
        leaves = cut(game("bg_ruinseasynam3"), 16, 236, 26, 28, false);
        plant = cut(ruins, 89, 190, 37, 60, true);
        pillar = cut(ruins, 42, 190, 43, 60, true);
        arch = cut(ruins, 471, 232, 104, 83, true);
        castle = cut(ruins, 0, 751, 320, 158, true);
        for (int y = 0; y < castle.getHeight(); y++)
            for (int x = 0; x < castle.getWidth(); x++)
                if ((castle.getRGB(x, y) & 0xffffff) == 0) castle.setRGB(x, y, 0);
    }

    public BufferedImage character(String name) { return characters.get(name); }
    public BufferedImage item(fr.gl2.lumen.model.GameModel.Item item) { return items.get(item); }
    private static BufferedImage game(String name) { return load("game/" + name); }

    private static BufferedImage load(String name) {
        try (var stream = Assets.class.getResourceAsStream("/assets/original/" + name + ".png")) {
            if (stream == null) throw new IOException("Missing asset: " + name);
            BufferedImage image = ImageIO.read(stream);
            if (image == null) throw new IOException("Unreadable asset: " + name);
            return image;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static BufferedImage cutBackdrop(BufferedImage source,int x,int y,int width,int height) {
        BufferedImage result=cut(source,x,y,width,height,false);
        int backdrop=source.getRGB(0,0)&0xffffff;
        for(int row=0;row<height;row++)for(int column=0;column<width;column++)
            if((result.getRGB(column,row)&0xffffff)==backdrop)result.setRGB(column,row,0);
        return result;
    }

    private static BufferedImage cut(BufferedImage src, int x, int y, int w, int h, boolean transparent) {
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int j = 0; j < h; j++)
            for (int i = 0; i < w; i++) {
                int c = src.getRGB(x + i, y + j), rgb = c & 0xffffff;
                // Two atlas background colors used by The Spriters Resource.
                if (transparent && (rgb == 0x8a5a9d || rgb == 0xc386ff || rgb == 0x993399 || rgb == 0xff66ff)) c = 0;
                result.setRGB(i, j, c);
            }
        return result;
    }
}
