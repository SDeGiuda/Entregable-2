package Player;

public class Player{

    private final String name;
    private int coins;
    private int lifes;


    public Player(String name) {
        this.name = name;
        this.coins = 0;
        this.lifes = 2;
    }

    public int getCoins() {
        return coins;
    }
    public int getLifes() {
        return lifes;
    }
    public void gainCoins(int coin_prize) {
        coins += coin_prize;
    }
    public void gainLifes(int life_prize) throws PlayerDiedException {
        lifes += life_prize;
        if (lifes ==0){
            throw new PlayerDiedException(this);
        }

    }
    public void takeCoins(int coin_penalty) {
        coins -= coin_penalty;
    }
    public String getName() {
        return name;
    }

}
