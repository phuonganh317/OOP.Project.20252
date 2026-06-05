package application;

import javafx.scene.input.MouseEvent;
import java.util.List;

public class Shoot {
    private Player player;
    private double hitRadius = 30.0; // Bán kính trúng đích

    public Shoot(Player player) {
        this.player = player;
    }

    public void handleMouseClick(MouseEvent event, List<Enemy> enemies) {
        if (player.getBullets() <= 0) return;
        
        player.useBullet();
        double mx = event.getX();
        double my = event.getY();
        
        for (Enemy e : enemies) {
            if (e.isAlive()) {
                // Công thức tính khoảng cách Euclid
                double dist = Math.sqrt(Math.pow(mx - e.getX(), 2) + Math.pow(my - e.getY(), 2));
                
                if (dist <= hitRadius) {
                    e.setAlive(false);
                    player.addScore(100);
                    System.out.println("HIT! Ban trung roi!");
                }
            }
        }
    }
}