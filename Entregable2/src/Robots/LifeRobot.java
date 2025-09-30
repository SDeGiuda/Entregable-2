package Robots;

import BoardItems.PrizePiece;
import Game.*;
import Game.Events.PrizeSpawnedEvent;
import Prizes.LifePrize;
import Prizes.Prize;

public class LifeRobot extends RobotThread {
    private final int maxLives;
    private final int minDelay;
    private final int maxDelay;

    public LifeRobot(Board board, GameEventBus eventBus, int maxLives, int minDelay, int maxDelay) {
        super(board, eventBus);
        this.maxLives = maxLives;
        this.minDelay = minDelay;
        this.maxDelay = maxDelay;
    }

    @Override
    protected void doWork() throws InterruptedException {
        if (board.getLifePrizeCounter() < maxLives) {

                LifePrize prize = new LifePrize(1);
                PrizePiece piece = board.addPrize(prize);
                eventBus.publish(new PrizeSpawnedEvent(piece));

        } else {
            Thread.sleep(500);
        }
        Thread.sleep(minDelay + random.nextInt(maxDelay - minDelay + 1));
    }
}