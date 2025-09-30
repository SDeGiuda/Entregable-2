package Game;

import BoardItems.PlayerPiece;
import Game.UI.*;
import Game.*;
import Player.*;
import Robots.*;

import javax.swing.*;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Game {
    private final int rows = 10;
    private final int cols = 10;

    private final int maxPlayers = 4;
    private final int zMin=2;
    private final int zMax=5;

    private final int gameDurationMs = 30_000;

    private final int maxLives = 5;
    private final int XMin = 300;
    private final int XMax = 800;

    private final int ZMin = 500;
    private final int ZMax = 1500;

    private final int YMin = 200;
    private final int Ymax = 600;

    private final Board board;
    private final GameEventBus eventBus;
    private PanelThread panelThread;

    public Game() {

        eventBus = new GameEventBus();
        board = new Board(rows,eventBus);



        EvilRobot evil = new EvilRobot(board, eventBus, (rows * cols) / 10, ZMin, ZMax);
        LifeRobot lifes = new LifeRobot(board, eventBus, maxLives, XMin, XMax);


        CoinRobot coins = new CoinRobot(board, eventBus, (rows * cols) / 10, YMin, Ymax);


         // o lo que quieras
        List<PlayerPiece> players = PlayerSetup.createPlayers(maxPlayers);
        if (players.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No se han creado jugadores. Saliendo del juego.");
            return;
        }


        GamePanelWithInfo mainPanel = new GamePanelWithInfo(rows, cols,players);

        this.panelThread = new PanelThread(eventBus, mainPanel);
        panelThread.start();

        JFrame frame = new JFrame("Concurrent Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.add(mainPanel);
        frame.setVisible(true);





        // panel.addPiece(p2);
        PlayerThread[] playerThreads = new PlayerThread[players.size()];
        for (int i = 0; i < players.size(); i++) {
            PlayerPiece player = players.get(i);
            playerThreads[i] = new PlayerThread(board, player, zMin, zMax, eventBus);
        }



        for (PlayerThread playerThread: playerThreads)
        {
            playerThread.start();
            try {
                Thread.sleep(2);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            mainPanel.getBoardPanel().addPiece(playerThread.playerPiece);
        }
        evil.start();
        lifes.start();
        coins.start();


        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.schedule(() -> {
            for (PlayerThread pt : playerThreads) {
                pt.interrupt();
            }
            evil.interrupt();
            lifes.interrupt();
            coins.interrupt();
            panelThread.interrupt();

            PlayerPiece winner = players.getFirst();
            for (PlayerPiece p : players) {
                if (p.getObject().getCoins() > winner.getObject().getCoins() && p.getObject().getLifes()>0) {
                    winner = p;
                }
            }

            JOptionPane.showMessageDialog(null,
                    "¡Tiempo terminado!\nGanador: " + winner.getObject().getName() +
                            " con " + winner.getObject().getCoins() + " monedas." );

            // Cerrar ventana
            SwingUtilities.getWindowAncestor(mainPanel).dispose();

            scheduler.shutdown();
        }, gameDurationMs, TimeUnit.MILLISECONDS);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Game::new);
    }
}
