package Game.Events;
import BoardItems.PlayerPiece;
import Player.Player;

public class MoveEvent {
    private final int oldX;
    private final int oldY;
    private final PlayerPiece playerPiece;

    public MoveEvent(int oldX, int oldY, PlayerPiece playerPiece) {
        this.oldX = oldX;
        this.oldY = oldY;
        this.playerPiece = playerPiece;
    }

    public int getOldX() { return oldX; }
    public int getOldY() { return oldY; }
    public int getNewX(){return playerPiece.getXPosition();}
    public int getNewY(){return playerPiece.getYPosition();}
    public Player getPlayer() { return playerPiece.getObject(); }
    public PlayerPiece getPlayerPiece() { return playerPiece; }
}
