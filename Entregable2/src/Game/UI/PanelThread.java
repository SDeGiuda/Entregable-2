package Game.UI;

import Game.Events.DeadPlayerEvent;
import Game.Events.MoveEvent;
import Game.Events.PrizeSpawnedEvent;
import Game.Events.UpdatePlayerEvent;
import Game.GameEventBus;

import javax.swing.*;

public class PanelThread extends Thread {
    private final GameEventBus eventBus;
    private final GamePanel panel;
    private final GamePanelWithInfo bigPanel;

    public PanelThread(GameEventBus eventBus, GamePanelWithInfo bigPanel) {
        this.eventBus = eventBus;
        this.panel = bigPanel.getBoardPanel();
        this.bigPanel = bigPanel;
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                Object event = eventBus.take(); // toma el evento

                SwingUtilities.invokeLater(() -> {
                    switch (event) {
                        case MoveEvent move -> panel.applyMove(move);
                        case DeadPlayerEvent dead -> {
                            panel.applyDeath(dead);
                            bigPanel.killPlayer(dead);
                        }
                        case PrizeSpawnedEvent prize -> panel.applyPrize(prize);
                        case UpdatePlayerEvent playerEvent ->bigPanel.updatePlayer(playerEvent);
                        default -> System.out.println("Error Unknown event");
                    }
                });
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
