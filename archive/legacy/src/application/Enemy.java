package application;

public class Enemy {
    private double x, y;
    private double speedX = 2.5;
    private boolean alive = true;
    private double width = 60, height = 60; // Kích thước để vẽ ảnh

    public Enemy(double x, double y) {
        this.x = x; this.y = y;
    }

    public void update() {
        x += speedX;
        if (x > 740 || x < 0) speedX *= -1;
    }

    // Getters & Setters
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public boolean isAlive() { return alive; }
    public void setAlive(boolean a) { this.alive = a; }
}