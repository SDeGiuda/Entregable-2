package Game;

import BoardItems.BoardPiece;
import BoardItems.Directions;
import BoardItems.PlayerPiece;
import BoardItems.PrizePiece;
import Game.Events.DeadPlayerEvent;
import Game.Events.MoveEvent;
import Game.Events.UpdatePlayerEvent;
import Player.*;
import Prizes.CoinPrize;
import Prizes.LifePrize;
import Prizes.Prize;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class Board {
    private final BoardPiece<?>[][] grid;
    private final ReentrantLock[][] lockGrid;
    private final GameEventBus eventBus;
    private  AtomicInteger lifePrizeCounter;
    private  AtomicInteger coinPrizeCounter;
    private Random random;


    public Board(int n, GameEventBus eventBus) {
        grid = new BoardPiece[n][n];
        lockGrid = new ReentrantLock[n][n];
        this.eventBus = eventBus;
        this.lifePrizeCounter = new AtomicInteger(0);
        this.coinPrizeCounter = new AtomicInteger(0);
        random = new Random();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                lockGrid[i][j] = new ReentrantLock();
            }
        }
    }


    public void movePiece(Directions directions, PlayerPiece piece) throws PlayerDiedException {
        int oldX = piece.getXPosition();
        int oldY = piece.getYPosition();

        piece.moveInDirection(directions);

        try {
            placePiece(piece, oldX, oldY);
            eventBus.publish(new MoveEvent(oldX, oldY, piece));
        } catch (PlayerDiedException e) {
            eventBus.publish(new DeadPlayerEvent(piece,new MoveEvent(oldX, oldY, piece)));
            throw e;
        }

    }

    public void initializePlayerPiece(PlayerPiece player){
        var freeCell = getRandomFreeCell();
        player.setPosition(freeCell.x, freeCell.y);
        lockTile(freeCell.x,freeCell.y);
        grid[freeCell.x][freeCell.y] = player;
    }

    private void placePiece(PlayerPiece piece, int oldX, int oldY) throws PlayerDiedException {
        int newX = piece.getXPosition();
        int newY = piece.getYPosition();
        try {
            if (grid[newX][newY] == null) {
                grid[newX][newY] = piece;
            } else if (grid[newX][newY] instanceof PrizePiece prize) {
                prize.getObject().executePrize(piece.getObject());
                eventBus.publish(new UpdatePlayerEvent(piece));
            }
            else{
                System.out.println("TYpe unknown:"+grid[newX][newY].getClass().getSimpleName());
            }
            grid[oldX][oldY] = null;
            unlockTile(oldX, oldY);
        }
        catch (PlayerDiedException playerDiedException) {
            unlockTile(oldX, oldY);
            unlockTile(newX, newY);
            addPrize(new CoinPrize(playerDiedException.getPlayer().getCoins()),newX,newY);
            throw playerDiedException;
        }

    }

    public BoardPiece<?> getPiece(int row, int col) {
        lockTile(row,col);
        try {
            return grid[row][col];
        } finally {
            unlockTile(row,col);
        }
    }

    public int size() {
        return grid.length;
    }

    public void lockTile(int row, int col) {
        lockGrid[row][col].lock();
    }

    public void unlockTile(int row, int col) {
        lockGrid[row][col].unlock();
    }

    public boolean tryLockTile(int row, int col) {
        return lockGrid[row][col].tryLock();
    }

    public PrizePiece addPrize(Prize prize) {
        var pos = getRandomFreeCell();
        PrizePiece prizePiece = addInteraction(prize, pos.x, pos.y);
        if (prize instanceof LifePrize) {
            lifePrizeCounter.incrementAndGet();
        }
        else if (prize instanceof CoinPrize) {
            coinPrizeCounter.incrementAndGet();
        }
        return prizePiece;

    }
    public PrizePiece addPrize(Prize prize,int row,int col) {
        PrizePiece prizePiece = addInteraction(prize, row, col);
        if (prize instanceof LifePrize) {
            lifePrizeCounter.incrementAndGet();
        }
        else if (prize instanceof CoinPrize) {
            coinPrizeCounter.incrementAndGet();
        }
        return prizePiece;

    }
    public void addTrap(LifePrize trap) {
        var pos = getRandomFreeCell();
        addInteraction(trap,pos.x,pos.y);
    }

    private PrizePiece addInteraction(Prize prize, int xPosition, int yPosition) {
        PrizePiece prizePiece = new PrizePiece(prize, xPosition, yPosition);
        grid[xPosition][yPosition]= prizePiece;
        unlockTile(xPosition, yPosition);
        return prizePiece;
    }



    public Point getRandomFreeCell() {
        while (true) {
            int x = random.nextInt(size());
            int y = random.nextInt(size());

            if (tryLockTile(x,y)) {
                if (grid[x][y]==null) {
                    return new Point(x, y);
                }
                unlockTile(x,y);
            }

        }
    }

    public void moveToNextDirection(PlayerPiece playerPiece) throws PlayerDiedException {
        int currentX = playerPiece.getXPosition();
        int currentY = playerPiece.getYPosition();

        Directions[] dirs = Directions.values();
        List<Directions> freeDirs = new ArrayList<>();
        Map<Directions, int[]> acquiredLocks = new HashMap<>();

        for (Directions dir : dirs) {
            int newX = currentX;
            int newY = currentY;

            switch (dir) {
                case UP -> newX--;
                case DOWN -> newX++;
                case LEFT -> newY--;
                case RIGHT -> newY++;
            }

            if (newX >= 0 && newX < size() && newY >= 0 && newY <size()) {
                if (tryLockTile(newX, newY)) {
                    acquiredLocks.put(dir, new int[]{newX, newY});
                    freeDirs.add(dir);
                }
            }
        }

        if (freeDirs.isEmpty()) {
            System.out.println("Out of options");
            return;
        }

        Directions chosenDir = freeDirs.get(random.nextInt(freeDirs.size()));
        for (Map.Entry<Directions, int[]> entry : acquiredLocks.entrySet()) {
            if (entry.getKey() != chosenDir) {
                int[] pos = entry.getValue();
                unlockTile(pos[0], pos[1]);
            }
        }



        movePiece(chosenDir,playerPiece);




    }




    public int getLifePrizeCounter() {
        return lifePrizeCounter.get();
    }
    public int getCoinPrizeCounter() {
        return coinPrizeCounter.get();
    }


}
