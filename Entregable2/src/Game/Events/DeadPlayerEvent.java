package Game.Events;

import BoardItems.PlayerPiece;

public class DeadPlayerEvent {
    private final PlayerPiece playerPiece;
    private final MoveEvent moveEvent;

    public DeadPlayerEvent(PlayerPiece playerPiece, MoveEvent moveEvent) {
        this.playerPiece = playerPiece;
        this.moveEvent = moveEvent;
    }

    public MoveEvent getMoveEvent() {
        return moveEvent;
    }

    public PlayerPiece getPlayerPiece() { return playerPiece; }
}
