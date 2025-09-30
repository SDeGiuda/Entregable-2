package Game.UI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import BoardItems.PlayerPiece;
import Game.Events.DeadPlayerEvent;
import Game.Events.UpdatePlayerEvent;

public class GamePanelWithInfo extends JPanel {

    private final GamePanel boardPanel;
    private final JTable playerTable;
    private final DefaultTableModel tableModel;
    private final Map<PlayerPiece, Integer> playerRowMap = new HashMap<>();


    public GamePanelWithInfo(int rows, int cols, List<PlayerPiece> players) {
        setLayout(new BorderLayout());

        // Panel del tablero
        boardPanel = new GamePanel(rows, cols);
        add(boardPanel, BorderLayout.CENTER);

        // Panel lateral con tabla de jugadores
        String[] columnNames = {"Avatar","Nombre", "Vidas", "Monedas"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        playerTable = new JTable(tableModel);
        playerTable.setFont(playerTable.getFont().deriveFont(15f));
        JScrollPane scrollPane = new JScrollPane(playerTable);
        scrollPane.setPreferredSize(new Dimension(250, rows * 40));
        add(scrollPane, BorderLayout.EAST);

        int rowIndex = 0;
        for (PlayerPiece player : players) {
            tableModel.addRow(new Object[]{player.getAvatar(),player.getObject().getName() ,player.getObject().getLifes(), player.getObject().getCoins()});
            playerRowMap.put(player, rowIndex);
            rowIndex++;
        }
    }

    // Métodos para el tablero
    public GamePanel getBoardPanel() {
        return boardPanel;
    }

    public void updatePlayer(UpdatePlayerEvent event ) {
        PlayerPiece player = event.getPlayerPiece();
        Integer index = playerRowMap.get(player);
        tableModel.setValueAt(player.getObject().getLifes(), index, 2);
        tableModel.setValueAt(player.getObject().getCoins(), index, 3);
    }
    public void killPlayer(DeadPlayerEvent event ) {
        PlayerPiece player = event.getPlayerPiece();
        Integer index = playerRowMap.get(player);
        tableModel.setValueAt(player.getObject().getLifes(), index, 2);
        tableModel.setValueAt(player.getObject().getCoins(), index, 3);
    }
}
