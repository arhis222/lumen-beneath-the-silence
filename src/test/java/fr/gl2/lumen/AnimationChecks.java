package fr.gl2.lumen;

import fr.gl2.lumen.model.GameModel;
import fr.gl2.lumen.view.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Regression checks for mixed-facing frames and accidental shaded atlas variants.
 */
public final class AnimationChecks {
    public static void verify() {
        Assets assets = new Assets();
        for (int direction = 0; direction < 4; direction++)
            for (BufferedImage frame : assets.player[direction]) {
                int skinCount = 0, blackCount = 0;
                double skinX = 0;
                for (int y = 0; y < frame.getHeight(); y++)
                    for (int x = 0; x < frame.getWidth(); x++) {
                        int pixel = frame.getRGB(x, y);
                        if ((pixel >>> 24) == 0) continue;
                        int rgb = pixel & 0xffffff;
                        if (rgb == 0) blackCount++;
                        if (((rgb >> 16) & 255) > 220 && ((rgb >> 8) & 255) > 160 && (rgb & 255) < 60 && y < 18) {
                            skinCount++;
                            skinX += x;
                        }
                    }
                // Normal eye pixels are black; shaded variants black out half the body.
                if (blackCount > 20) throw new AssertionError("A shaded atlas variant entered the walk cycle");
                if (direction == 1 && (skinCount == 0 || skinX / skinCount >= 9.5))
                    throw new AssertionError("Left walk frame faces the wrong way");
                if (direction == 2 && (skinCount == 0 || skinX / skinCount <= 9.5))
                    throw new AssertionError("Right walk frame faces the wrong way");
            }
        // Identify the direction from the original arrow silhouette, independently of frame names.
        for(int direction=0;direction<4;direction++) {
            BufferedImage arrow=assets.arrows[direction];
            int top=0,bottom=0,left=0,right=0;
            for(int y=0;y<arrow.getHeight();y++)for(int x=0;x<arrow.getWidth();x++) {
                int pixel=arrow.getRGB(x,y);
                if((pixel>>>24)==0 || (pixel&0xffffff)==0)continue;
                if(y<arrow.getHeight()/2)top++;else bottom++;
                if(x<arrow.getWidth()/2)left++;else right++;
            }
            boolean matches=switch(direction) {
                case 0 -> top>bottom && left==right;
                case 1 -> right>left && top==bottom;
                case 2 -> bottom>top && left==right;
                default -> left>right && top==bottom;
            };
            if(!matches)throw new AssertionError("Mirror arrow does not match its direction label: "+direction);
        }
        double[][] movement = {{0, 1}, {-1, 0}, {1, 0}, {0, -1}};
        for (int direction = 0; direction < 4; direction++) {
            GameModel model = new GameModel();
            model.newGame();
            ModelChecks.dismiss(model);
            model.installCheckpoint(new GameModel.SaveData(0, 240, 160, 24, 0, false, false, false, false, false, 0, 0));
            model.continueGame();
            for (int step = 0; step < 24; step++) {
                model.move(movement[direction][0], movement[direction][1], .025, false);
                if (model.direction() != direction || !model.walking())
                    throw new AssertionError("Facing changed during a walk");
            }
            model.move(0, 0, .025, false);
            if (model.direction() != direction || model.walking())
                throw new AssertionError("Stopping changed the facing direction");
        }
        GameModel blocked = new GameModel();
        blocked.newGame();
        ModelChecks.dismiss(blocked);
        for (int i = 0; i < 200; i++) blocked.move(-1, 0, .05, false);
        if (blocked.walking()) throw new AssertionError("Walk animation continues against a wall");
        System.out.println("PASS: animation direction, mirror arrow silhouettes, unshaded frames, idle facing, and blocked movement");
    }

    public static BufferedImage contactSheet(Assets assets) {
        BufferedImage image = new BufferedImage(660, 540, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(new Color(22, 21, 35));
        g.fillRect(0, 0, 660, 540);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        String[] labels = {"DOWN", "LEFT", "RIGHT", "UP"};
        for (int direction = 0; direction < 4; direction++) {
            g.setColor(new Color(246, 203, 112));
            g.drawString(labels[direction], 18, 70 + direction * 130);
            for (int frame = 0; frame < 4; frame++)
                g.drawImage(assets.player[direction][frame], 140 + frame * 125, 12 + direction * 130, 80, 120, null);
        }
        g.dispose();
        return image;
    }
}
