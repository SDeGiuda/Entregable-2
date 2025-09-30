package Game.Events;
import BoardItems.PlayerPiece;
import Player.Player;

public class UpdatePlayerEvent {
    private final PlayerPiece playerPiece;

    public UpdatePlayerEvent(PlayerPiece playerPiece) {
        this.playerPiece = playerPiece;
    }

    public int getX(){return playerPiece.getXPosition();}
    public int getY(){return playerPiece.getYPosition();}
    public Player getPlayer() { return playerPiece.getObject(); }
    public PlayerPiece getPlayerPiece() { return playerPiece; }
}
