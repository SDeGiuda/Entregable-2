package Robots;

import Game.*;
import Prizes.LifePrize;

public class EvilRobot extends RobotThread {
    private final int maxTraps;
    private final int minDelay;
    private final int maxDelay;
    private int trapsPlaced = 0;

    public EvilRobot(Board board, GameEventBus eventBus, int maxTraps, int minDelay, int maxDelay) {
        super(board, eventBus);
        this.maxTraps = maxTraps;
        this.minDelay = minDelay;
        this.maxDelay = maxDelay;
    }

    @Override
    protected void doWork() throws InterruptedException {
        if (trapsPlaced >= maxTraps) {
            interrupt();
            return;
        }
        LifePrize trap = new LifePrize(-1);
        board.addTrap(trap);
        trapsPlaced++;


        Thread.sleep(minDelay + random.nextInt(maxDelay - minDelay + 1));
    }
}