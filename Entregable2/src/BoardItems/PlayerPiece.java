package BoardItems;

import Player.Player;

import java.util.Arrays;
import java.util.List;

public class PlayerPiece implements BoardPiece<Player> {

    private final Player player;
    private int xPosition;
    private int yPosition;
    private String avatar;

    public PlayerPiece(Player player,String avatar) {
        this.player = player;
        this.avatar = avatar;
    }

    @Override
    public int getXPosition() {
        return xPosition;
    }

    @Override
    public int getYPosition() {
        return yPosition;
    }

    @Override
    public String getType() {
        return getObject().getClass().getSimpleName();
    }

    @Override
    public Player getObject() {
        return this.player;
    }

    @Override
    public void moveInDirection(Directions direction) {
        switch (direction) {
            case Directions.UP -> xPosition -= 1;
            case Directions.DOWN -> xPosition += 1;
            case Directions.LEFT -> yPosition -= 1;
            case Directions.RIGHT -> yPosition += 1;
        }
    }

    @Override
    public String getAvatar() {
        return this.avatar;
    }

    public void setPosition(int xPosition,int yPosition) {
        this.xPosition = xPosition;
        this.yPosition = yPosition;
    }
}
