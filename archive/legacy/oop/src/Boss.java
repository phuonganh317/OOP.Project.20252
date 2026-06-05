public class Boss extends Enemy {

    public Boss(String id, int maxX, int maxY, int hp, String imagePath) {
        // Gọi hàm khởi tạo của lớp cha (Enemy)
        super(id, maxX, maxY, hp, imagePath);
    }

    @Override
    public void takeDamage(int damage) {
        super.takeDamage(damage);
        // Khi máu về 0 (isAlive = false), in ra thông báo hạ gục
        if (!this.isAlive) {
            System.out.println("BOSS " + id + " DA BI HA GUC! BAN SE SANG MAN TIEP THEO!");
        }
    }
}