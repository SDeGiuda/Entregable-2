package Robots;

import Game.Board;
import Game.GameEventBus;

import java.util.Random;

public abstract class RobotThread extends Thread {
    protected final Board board;
    protected final GameEventBus eventBus;
    protected final Random random = new Random();

    public RobotThread(Board board, GameEventBus eventBus) {
        this.board = board;
        this.eventBus = eventBus;
    }

    protected abstract void doWork() throws InterruptedException;

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                doWork();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}