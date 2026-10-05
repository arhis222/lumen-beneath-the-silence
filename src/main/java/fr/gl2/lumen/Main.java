package fr.gl2.lumen;

import fr.gl2.lumen.model.*;
import fr.gl2.lumen.view.GameView;
import fr.gl2.lumen.controller.GameController;
import fr.gl2.lumen.audio.Soundscape;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.Path;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                GameModel model = new GameModel();
                GameView view = new GameView(model);
                Soundscape sound = new Soundscape();
                String defaultSave = Boolean.getBoolean("lumen.app")
                        ? Path.of(System.getProperty("user.home"), "Library", "Application Support", "Lumen", "lumen.properties").toString()
                        : "saves/lumen.properties";
                SaveStore store = new SaveStore(Path.of(System.getProperty("lumen.save", defaultSave)));
                GameController controller = new GameController(model, view, sound, store);
                JFrame frame = new JFrame("LUMEN — Beneath the Silence");
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.setContentPane(view);
                frame.pack();
                frame.setMinimumSize(new Dimension(736, 519));
                frame.setLocationRelativeTo(null);
                frame.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        controller.close();
                    }
                });
                frame.addWindowFocusListener(new WindowAdapter() {
                    @Override
                    public void windowLostFocus(WindowEvent e) {
                        controller.focusLost();
                    }
                });
                frame.setVisible(true);
                view.requestFocusInWindow();
            } catch (RuntimeException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Could not open the game: " + e.getMessage(), "Lumen", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
