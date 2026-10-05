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
    public final BufferedImage bagIcon, battleBackdrop, target, strikeCursor, soul, door, sign, chest, telescope, mirror, pond, platform, bed, table, bookshelf, piano, projectile;
    public final BufferedImage[] flies = {game("spr_flybullet_0"), game("spr_flybullet_1")};
    public final BufferedImage[] torielFaces = {game("spr_face_torieltalk_0"), game("spr_face_torieltalk_1")};
    public final BufferedImage[] saveStars = {game("spr_savepoint_0"), game("spr_savepoint_1")};
    public final BufferedImage[] chimes = {game("spr_bellblossom_0"), game("spr_bellblossom_1"), game("spr_bellblossom_2"), game("spr_bellblossom_3")};
    public final BufferedImage[] flames = {game("spr_groundtorch_off_0"), game("spr_groundtorch_on_0"), game("spr_groundtorch_on_1")};
    public final BufferedImage[] switches = {game("spr_colorswitch_0"), game("spr_colorswitch_1"), game("spr_colorswitch_2")};
    public final BufferedImage[] arrows = {game("spr_pianoarrow_3"), game("spr_pianoarrow_0"), game("spr_pianoarrow_2"), game("spr_pianoarrow_1")};
    public final BufferedImage[] battleButtons = new BufferedImage[4], selectedBattleButtons = new BufferedImage[4];
    private final Map<String, BufferedImage> characters;
    private final Map<fr.gl2.lumen.model.GameModel.Item, BufferedImage> items;
    public final BufferedImage torielIdle, frog, brick, wallBase, floor, pathFloor, openDoor, flowers, leaves, plant, pillar, arch, castle;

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
        pond = new BufferedImage(160, 60, BufferedImage.TYPE_INT_ARGB);
        var water = pond.createGraphics();
        water.drawImage(game("spr_fakewaterl_0"), 0, 0, null);
        for (int x = 20; x < 140; x += 20) water.drawImage(game("spr_fakewaterm_0"), x, 0, null);
        water.drawImage(game("spr_fakewaterr_0"), 140, 0, null);
        water.dispose();
        platform = cut(ruins, 443, 449, 162, 39, true);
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
