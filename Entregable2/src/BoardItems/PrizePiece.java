package BoardItems;

import java.util.Arrays;
import java.util.List;

import Prizes.Prize;

public class PrizePiece implements BoardPiece<Prize> {
    private final Prize prize;
    private final int xPosition;
    private final int yPosition;

    public PrizePiece(Prize prize, int xPosition, int yPosition) {
        this.prize = prize;
        this.xPosition = xPosition;
        this.yPosition = yPosition;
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

    ;

    @Override
    public Prize getObject() {
        return prize;
    }

    ;

    @Override
    public void moveInDirection(Directions directions) {
        return;
    }

    @Override
    public String getAvatar() {
        return "";
    }
}
