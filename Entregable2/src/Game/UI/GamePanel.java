package Game.UI;

import javax.swing.*;
import java.awt.*;
import Game.Events.*;
import BoardItems.*;
import Prizes.CoinPrize;
import Prizes.LifePrize;

public class GamePanel extends JPanel {

    private final int rows;
    private final int cols;
    private final JLabel[][] cells;

    public GamePanel(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new JLabel[rows][cols];

        setLayout(new GridLayout(rows, cols));
        initializeGrid();
    }

    private void initializeGrid() {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                JLabel label = new JLabel("", SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
                label.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                cells[y][x] = label;
                add(label);
            }
        }
    }


    public void applyMove(MoveEvent event) {
        int oldX = event.getOldX();
        int oldY = event.getOldY();
        int newX = event.getPlayerPiece().getXPosition();
        int newY = event.getPlayerPiece().getYPosition();
        String avatar = event.getPlayerPiece().getAvatar();

        if (isInside(oldX, oldY)) {
            cells[oldY][oldX].setText("");
        }

        if (isInside(newX, newY)) {
            cells[newY][newX].setText(avatar);
        }
    }


    public void applyDeath(DeadPlayerEvent event){
        applyMove(event.getMoveEvent());
        int x = event.getPlayerPiece().getXPosition();
        int y = event.getPlayerPiece().getYPosition();

        if (isInside(x, y)) {
            cells[y][x].setText("☠");
        }
    }

    public void applyPrize(PrizeSpawnedEvent event) {
        int x = event.getXPosition();
        int y = event.getYPosition();

        if (!isInside(x, y)) return;

        String symbol;

        if (event.getPrize() instanceof LifePrize) {
            symbol = "🩷";
        } else if (event.getPrize() instanceof CoinPrize) {
            symbol = "💰";
        } else {
            symbol = "❓";
        }

        cells[y][x].setText(symbol);
    }

    public void addPiece(BoardPiece<?> piece) {
        int x = piece.getXPosition();
        int y = piece.getYPosition();
        if (isInside(x, y)) {
            cells[y][x].setText(piece.getAvatar());
        }
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && y >= 0 && x < cols && y < rows;
    }

}