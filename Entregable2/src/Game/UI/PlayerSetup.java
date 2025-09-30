package Game.UI;

import BoardItems.PlayerPiece;
import Player.Player;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerSetup {

    // Lista de avatares predefinidos según orden
    private static final String[] AVATARS = {"😁", "🤢", "🤖", "👻", "🦊", "🐵", "🦄", "🐸"};

    public static List<PlayerPiece> createPlayers(int maxPlayers) {
        List<PlayerPiece> players = new ArrayList<>();

        for (int i = 0; i < maxPlayers; i++) {
            String avatar = AVATARS[i % AVATARS.length];

            JTextField nameField = new JTextField(10);
            nameField.setFont(nameField.getFont().deriveFont(20f)); // tamaño del input
            JLabel label = new JLabel("Jugador " + (i + 1) + ": " + avatar);
            label.setFont(label.getFont().deriveFont(28f)); // tamaño del texto + emoji

            JPanel panel = new JPanel();
            panel.setLayout(new BorderLayout(5, 5));
            panel.add(label, BorderLayout.NORTH);
            panel.add(nameField, BorderLayout.CENTER);

            int result = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    "Ingrese nombre",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION || nameField.getText().trim().isEmpty()) break;

            players.add(new PlayerPiece(new Player(nameField.getText().trim()), avatar));
        }
        return players;
    }

    // Para mostrar los avatares en un panel
    public static JPanel createAvatarPanel(List<PlayerPiece> players) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        for (PlayerPiece player : players) {
            JLabel label = new JLabel(player.getAvatar());
            label.setFont(label.getFont().deriveFont(30f)); // tamaño más grande
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(label);
        }
        return panel;
    }
}
