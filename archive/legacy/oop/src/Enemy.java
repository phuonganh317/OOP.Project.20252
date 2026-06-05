import java.awt.Graphics;
import java.awt.Image;
import java.util.Random;
import javax.swing.ImageIcon;

public class Enemy {
    protected String id;
    protected int x;
    protected int y;
    protected int hp;
    protected boolean isAlive;
    protected Image sprite;

    public Enemy(String id, int maxX, int maxY, int hp, String imagePath) {
        this.id = id;
        this.hp = hp;
        this.isAlive = true; 
        setRandomPosition(maxX, maxY);
        loadImage(imagePath);
    }

    protected void setRandomPosition(int maxX, int maxY) {
        Random rand = new Random();
        this.x = rand.nextInt(maxX - 100);
        this.y = rand.nextInt(maxY - 100);
    }

    protected void loadImage(String imagePath) {
        ImageIcon ii = new ImageIcon(imagePath);
        this.sprite = ii.getImage();
    }

    public void takeDamage(int damage) {
        if (!isAlive) return;
        
        this.hp -= damage;
        System.out.println(id + " bi ban! Mau con: " + hp);
        
        if (this.hp <= 0) {
            this.isAlive = false;
            System.out.println(id + " da bi tieu diet!");
        }
    }

    public void draw(Graphics g) {
        if (isAlive && sprite != null) {
            g.drawImage(sprite, x, y, null);
        }
    }

    public String getId() { return id; }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isAlive() { return isAlive; }
}