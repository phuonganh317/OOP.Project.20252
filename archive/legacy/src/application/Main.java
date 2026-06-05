package application;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Main extends Application {
    private List<Enemy> enemies = new ArrayList<>();
    private List<Bullet> bullets = new ArrayList<>();
    private double mouseX;
    private Image monsterImg, gunImg, bulletImg;
    private Player player;

    @Override
    public void start(Stage primaryStage) {
        try {
            // 1. Tải hình ảnh
            monsterImg = new Image(getClass().getResourceAsStream("monster.png"));
            gunImg = new Image(getClass().getResourceAsStream("gun.png"));
            bulletImg = new Image(getClass().getResourceAsStream("bullet.png"));

            // 2. Khởi tạo dữ liệu
            player = new Player("Hunter", 3, 100);
            enemies.add(new Enemy(200, 100));

            Canvas canvas = new Canvas(800, 600);
            GraphicsContext gc = canvas.getGraphicsContext2D();
            gc.setFont(new Font("Arial", 18));

            canvas.setOnMouseMoved(e -> mouseX = e.getX());

            canvas.setOnMouseClicked(e -> {
                if (player.getBullets() > 0) {
                    // mouseX: Vị trí súng hiện tại
                    // 480: Độ cao họng súng
                    // mouseX: Mục tiêu X trùng với súng (để đạn bay thẳng đứng)
                    // -100: Mục tiêu Y ở tít trên trời (để đạn bay hướng lên trên)
                    bullets.add(new Bullet(mouseX, 480, mouseX, -100)); 
                    player.useBullet();
                }
            });

            new AnimationTimer() {
                @Override
                public void handle(long now) {
                    gc.setFill(Color.SKYBLUE);
                    gc.fillRect(0, 0, 800, 600);

                    // Vẽ quái vật
                    for (Enemy e : enemies) {
                        if (e.isAlive()) {
                            e.update();
                            gc.drawImage(monsterImg, e.getX(), e.getY(), 60, 60);
                        }
                    }

                    // XỬ LÝ ĐẠN
                    Iterator<Bullet> bIter = bullets.iterator();
                    while (bIter.hasNext()) {
                        Bullet b = bIter.next();
                        b.update();
                        
                        // Vẽ viên đạn (Nếu ảnh lỗi thì vẽ hình tròn vàng)
                        if (bulletImg != null && !bulletImg.isError()) {
                            gc.drawImage(bulletImg, b.getX() - 10, b.getY() - 10, 20, 20);
                        } else {
                            gc.setFill(Color.YELLOW);
                            gc.fillOval(b.getX() - 5, b.getY() - 5, 10, 10);
                        }

                        // Kiểm tra va chạm
                        boolean hit = false;
                        for (Enemy e : enemies) {
                            if (e.isAlive() && b.getX() > e.getX() && b.getX() < e.getX() + 60 &&
                                b.getY() > e.getY() && b.getY() < e.getY() + 60) {
                                
                                e.setAlive(false);
                                player.addScore(100);
                                gc.setFill(Color.ORANGE);
                                gc.fillOval(e.getX(), e.getY(), 80, 80); // Hiệu ứng nổ
                                hit = true;
                                break;
                            }
                        }

                        // Xóa đạn khi trúng hoặc bay mất
                        if (hit || !b.isActive()) {
                            bIter.remove();
                        }
                    }

                    // Vẽ súng
                    gc.drawImage(gunImg, mouseX - 40, 480, 80, 80);

                    // HUD
                    gc.setFill(Color.BLACK);
                    gc.fillText("Score: " + player.getScore() + " | Bullets: " + player.getBullets(), 20, 30);
                }
            }.start();

            primaryStage.setScene(new Scene(new StackPane(canvas)));
            primaryStage.setTitle("Shadow Shooter - Final Fix");
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) { launch(args); }
}