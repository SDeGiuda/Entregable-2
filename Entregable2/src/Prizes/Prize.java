package Prizes;
import Player.*;
public interface Prize {
    public String getPrizeMessage();
    public void executePrize(Player player) throws PlayerDiedException;
}



