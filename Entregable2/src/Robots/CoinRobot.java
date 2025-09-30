package Robots;
import BoardItems.PrizePiece;
import Game.*;
import Game.Events.PrizeSpawnedEvent;
import Prizes.CoinPrize;

public class CoinRobot extends RobotThread {
    private final int maxCells; // 10% del total de casillas
    private final int minDelay; // Ymin
    private final int maxDelay; // Ymax

    public CoinRobot(Board board, GameEventBus eventBus, int maxCells, int minDelay, int maxDelay) {
        super(board, eventBus);
        this.maxCells = maxCells;
        this.minDelay = minDelay;
        this.maxDelay = maxDelay;
    }

    @Override
    protected void doWork() throws InterruptedException {
        if (board.getCoinPrizeCounter() < maxCells) {

            int amount = switch (random.nextInt(4)) {
                case 0 -> 1;
                case 1 -> 2;
                case 2 -> 5;
                default -> 10;
            };
            CoinPrize prize = new CoinPrize(amount);
            PrizePiece piece = board.addPrize(prize);
            eventBus.publish(new PrizeSpawnedEvent(piece));
        } else {
            Thread.sleep(500);
        }
        Thread.sleep(minDelay + random.nextInt(maxDelay - minDelay + 1));
    }
}