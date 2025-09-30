package Player;

public class PlayerDiedException extends Exception {
    private final Player player;

    public PlayerDiedException(Player player) {
        super(player.getName() + " ha muerto.");
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }
}
