package BoardItems;

public interface BoardPiece<T> {
    int getXPosition();
    int getYPosition();
    String getType();
    T getObject();
    public void moveInDirection(Directions direction);
    public String getAvatar();
}






