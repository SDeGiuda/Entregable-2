package Prizes;
import Player.*;

public class LifePrize implements Prize{
    private final int prize;
    public LifePrize(int prize){
        this.prize = prize;
    }

    public String getPrizeMessage(){
        if (prize >0){
            return "You've gained " + prize + " lifes.";
        }
        return "You've lost " + prize + " lifes.";
    };
    public void executePrize(Player player)throws PlayerDiedException{

        player.gainLifes(prize);
        System.out.println(getPrizeMessage());
    };
}
