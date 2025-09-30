package Player;

import BoardItems.PlayerPiece;
import Game.Board;
import Game.GameEventBus;

import java.util.*;

public class PlayerThread extends Thread {
    public Board board;
    public PlayerPiece playerPiece;
    private final int zMin, zMax;
    private final Random random = new Random();

    public PlayerThread(Board board, PlayerPiece playerPiece, int zMin, int zMax, GameEventBus eventBus) {
        this.board = board;
        this.playerPiece = playerPiece;;
        this.zMin = zMin;
        this.zMax = zMax;
    }

    @Override
    public void run() {
        try {
            board.initializePlayerPiece(playerPiece);
            Thread.sleep(2);
            board.tryLockTile(playerPiece.getXPosition(), playerPiece.getYPosition());
            while (!isInterrupted()) {
                int dice = rollDice();
                System.out.println(playerPiece.getObject().getName() + " tiró " + dice);

                for (int i = 0; i < dice; i++) {
                    board.moveToNextDirection(playerPiece);
                    Thread.sleep(300);
                }
                int wait = zMin + random.nextInt(zMax - zMin + 1);
                Thread.sleep(wait);
            }
        } catch (InterruptedException ignored) {
        } catch (PlayerDiedException playerDiedException) {
            System.out.println(playerDiedException.getMessage());
            this.interrupt();
        }
    }

    private int rollDice() {
        return 1 + random.nextInt(6);
    }
}
