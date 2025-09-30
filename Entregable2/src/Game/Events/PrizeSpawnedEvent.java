package Game.Events;
import BoardItems.PrizePiece;
import Prizes.Prize;

public class PrizeSpawnedEvent {
    private final PrizePiece prizePiece;

    public PrizeSpawnedEvent(PrizePiece prize) {
        this.prizePiece = prize;

    }

    public int getXPosition() {
        return prizePiece.getXPosition();
    }

    public int getYPosition() {
        return prizePiece.getYPosition();
    }

    public PrizePiece getPrizePiece() { return prizePiece; }
    public Prize getPrize(){
        return prizePiece.getObject();
    }
}
