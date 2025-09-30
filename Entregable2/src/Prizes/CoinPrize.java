package Prizes;
import Player.*;

public class CoinPrize implements Prize{
    private final int prize;
    public CoinPrize(int prize){
        this.prize = prize;
    }
    
    @Override
    public String getPrizeMessage(){
        if (prize >0){
            return "You've gained " + prize + " coins.";
        }
        return "You've lost " + prize + " coins.";
    }

    @Override
    public void executePrize(Player player) throws PlayerDiedException {
        if (prize >0){
            player.gainCoins(prize);
        }
        else{
            player.takeCoins(prize);
        }
    };
}
