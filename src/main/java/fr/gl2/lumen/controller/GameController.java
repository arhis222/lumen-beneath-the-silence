package fr.gl2.lumen.controller;

import fr.gl2.lumen.model.*;
import fr.gl2.lumen.view.GameView;
import fr.gl2.lumen.audio.Soundscape;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * Maps keyboard/mouse events to model actions, then refreshes the view.
 */
public final class GameController implements AutoCloseable {
    private final GameModel model;
    private final GameView view;
    private final Soundscape sound;
    private final SaveStore saves;
    private final Set<Integer> held = new HashSet<>();
    private final Timer timer;
    private long previous = System.nanoTime();

    public GameController(GameModel model, GameView view, Soundscape sound, SaveStore saves) {
        this.model = model;
        this.view = view;
        this.sound = sound;
        this.saves = saves;
        try {
            saves.load().ifPresent(model::installCheckpoint);
        } catch (IOException e) {
            System.err.println(e.getMessage());
            model.notify("Could not read your save. You can start a new journey.");
        }
        int[] keys = {KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D,
                KeyEvent.VK_SHIFT, KeyEvent.VK_E, KeyEvent.VK_ENTER, KeyEvent.VK_Z, KeyEvent.VK_SPACE, KeyEvent.VK_I, KeyEvent.VK_ESCAPE, KeyEvent.VK_M,
                KeyEvent.VK_X, KeyEvent.VK_R, KeyEvent.VK_T, KeyEvent.VK_C, KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3, KeyEvent.VK_4};
        for (int key : keys) {
            bind(key, false);
            bind(key, true);
        }
        view.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Point p = view.logicalPoint(e.getX(), e.getY());
                if (model.mode() == GameModel.Mode.TITLE) {
                    if (new Rectangle(310, 446, 340, 50).contains(p)) model.newGame();
                    else if (model.canContinue() && new Rectangle(310, 510, 340, 36).contains(p)) model.continueGame();
                } else if (model.mode() == GameModel.Mode.CHOICE && p.y >= 565 && p.y <= 631) {
                    int action = (p.x - 60) / 226;
                    if (p.x >= 60 && action < 4 && p.x < 60 + action * 226 + 166) model.chooseBattle(action);
                } else if(model.battleSubmenu()) {
                    for(int i=0;i<model.battleOptions().size();i++)if(new Rectangle(200,360+i*40,560,36).contains(p)){model.selectSubmenu(i);model.confirm();break;}
                } else if (model.mode() == GameModel.Mode.INVENTORY) {
                    int slot = view.inventorySlotAt(p);
                    if (slot >= 0) {
                        model.selectInventorySlot(slot);
                        if (e.getClickCount() >= 2) model.useSelectedItem();
                    } else if (new Rectangle(548, 446, 256, 42).contains(p)) model.useSelectedItem();
                } else if (model.mode() == GameModel.Mode.PAUSE && new Rectangle(330, 310, 300, 42).contains(p))
                    model.togglePause();
                else if (model.mode() == GameModel.Mode.VICTORY || model.mode() == GameModel.Mode.DEFEAT) {
                    if (new Rectangle(300, 478, 360, 48).contains(p)) model.confirm();
                }
                view.requestFocusInWindow();
                view.repaint();
            }
        });
        timer = new Timer(16, e -> update());
        timer.setCoalesce(true);
        timer.start();
    }

    private void bind(int key, boolean release) {
        String name = key + ":" + release;
        view.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0, release), name);
        view.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, InputEvent.SHIFT_DOWN_MASK, release), name);
        view.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (release) held.remove(key);
                else if (held.add(key)) press(key);
            }
        });
    }

    private void press(int key) {
        if (key == KeyEvent.VK_M) {
            sound.toggle();
            view.sound(sound.enabled());
            return;
        }
        if (key == KeyEvent.VK_X && model.battleSubmenu()) { model.backBattleMenu(); return; }
        if (key == KeyEvent.VK_ESCAPE) {
            if(model.battleSubmenu())model.backBattleMenu();else model.togglePause();
            return;
        }
        if (key == KeyEvent.VK_I) {
            model.inventory();
            return;
        }
        if (key == KeyEvent.VK_C && model.mode() == GameModel.Mode.TITLE) {
            model.continueGame();
            return;
        }
        if (key == KeyEvent.VK_R && model.mode() == GameModel.Mode.PAUSE) {
            model.newGame();
            held.clear();
            return;
        }
        if (key == KeyEvent.VK_T && model.mode() == GameModel.Mode.PAUSE) {
            model.title();
            held.clear();
            return;
        }
        if (model.mode() == GameModel.Mode.INVENTORY) {
            switch (key) {
                case KeyEvent.VK_LEFT, KeyEvent.VK_A -> { model.moveInventory(-1, 0); return; }
                case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> { model.moveInventory(1, 0); return; }
                case KeyEvent.VK_UP, KeyEvent.VK_W -> { model.moveInventory(0, -1); return; }
                case KeyEvent.VK_DOWN, KeyEvent.VK_S -> { model.moveInventory(0, 1); return; }
            }
        }
        if(model.battleSubmenu()) {
            if(key==KeyEvent.VK_UP||key==KeyEvent.VK_LEFT||key==KeyEvent.VK_W||key==KeyEvent.VK_A){model.select(-1);return;}
            if(key==KeyEvent.VK_DOWN||key==KeyEvent.VK_RIGHT||key==KeyEvent.VK_S||key==KeyEvent.VK_D){model.select(1);return;}
        }
        if (model.mode() == GameModel.Mode.CHOICE) {
            if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
                model.select(-1);
                return;
            }
            if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
                model.select(1);
                return;
            }
            if (key >= KeyEvent.VK_1 && key <= KeyEvent.VK_4) {
                model.chooseBattle(key - KeyEvent.VK_1);
                return;
            }
        }
        if (key == KeyEvent.VK_E || key == KeyEvent.VK_ENTER || key == KeyEvent.VK_Z || key == KeyEvent.VK_SPACE) {
            if (model.mode() == GameModel.Mode.EXPLORE) model.interact();
            else model.confirm();
        }
    }

    private boolean any(int a, int b) {
        return held.contains(a) || held.contains(b);
    }

    private void update() {
        long now = System.nanoTime();
        double dt = Math.min(.05, (now - previous) / 1_000_000_000.0);
        previous = now;
        double dx = (any(KeyEvent.VK_RIGHT, KeyEvent.VK_D) ? 1 : 0) - (any(KeyEvent.VK_LEFT, KeyEvent.VK_A) ? 1 : 0);
        double dy = (any(KeyEvent.VK_DOWN, KeyEvent.VK_S) ? 1 : 0) - (any(KeyEvent.VK_UP, KeyEvent.VK_W) ? 1 : 0);
        model.move(dx, dy, dt, held.contains(KeyEvent.VK_SHIFT));
        model.tick(dt);
        GameModel.Event event;
        while ((event = model.pollEvent()) != null) {
            if(event==GameModel.Event.VOICE)sound.speech(model.speaker());else sound.play(event);
            if (event == GameModel.Event.SAVE) {
                try {
                    saves.save(model.saveData());
                } catch (IOException ex) {
                    model.notify("Could not write your save. Your session checkpoint is still available.");
                }
            }
        }
        view.repaint();
    }

    public void focusLost() {
        held.clear();
        if (model.mode() != GameModel.Mode.TITLE && model.mode() != GameModel.Mode.PAUSE) model.togglePause();
    }

    @Override
    public void close() {
        timer.stop();
        sound.close();
    }
}
