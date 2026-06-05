package application;

public class Bullet {
    private double x, y;
    private double speed = 15.0; // Cho đạn bay nhanh hơn tý cho gắt
    private boolean active = true;

    public Bullet(double startX, double startY, double targetX, double targetY) {
        this.x = startX;
        this.y = startY;
    }

    public void update() {
        // Chỉ cần trừ Y là đạn tự động bay thẳng lên trời
        y -= speed; 

        // Bay khỏi màn hình thì biến mất
        if (y < -50) {
            active = false;
        }
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public boolean isActive() { return active; }
}