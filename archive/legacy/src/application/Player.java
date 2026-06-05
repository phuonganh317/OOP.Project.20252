package application;

public class Player {
    private String name;
    private int lives, bullets, score;

    public Player(String name, int lives, int bullets) {
        this.name = name;
        this.lives = lives;
        this.bullets = bullets;
        this.score = 0;
    }

    public void useBullet() { if (bullets > 0) bullets--; }
    public void addScore(int points) { this.score += points; }
    
    public int getScore() { return score; }
    public int getBullets() { return bullets; }
    public int getLives() { return lives; }
    public String getName() { return name; }
}