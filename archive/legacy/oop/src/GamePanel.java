import javax.swing.JPanel;
import javax.swing.JFrame;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel {
    
    private List<Enemy> enemyList;

    public GamePanel() {
        enemyList = new ArrayList<>();
        
        // --- KHỞI TẠO CÁC MỤC TIÊU ---
        // Tham số truyền vào: ID, X tối đa, Y tối đa, lượng máu (int), đường dẫn file ảnh
        // LƯU Ý: Sửa tên file ảnh (skeleton.png, bat.png, boss.png) cho khớp với ảnh bạn đã cắt
        enemyList.add(new Enemy("Quai_Xuong_01", 800, 600, 2, "images/ghost.png"));
        enemyList.add(new Enemy("Doi_Bay_01", 800, 600, 1, "images/bat.png"));
        enemyList.add(new Enemy("Quai_Xuong_02", 800, 600, 2, "images/zombie.png"));
        // Tạo Boss
        enemyList.add(new Boss("Boss_AcQuy", 800, 600, 50, "images/boss.png"));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Vẽ toàn bộ kẻ địch còn sống lên màn hình
        for (Enemy enemy : enemyList) {
            enemy.draw(g);
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Shadow Shooter - Alpha Test");
        GamePanel gamePanel = new GamePanel();
        
        frame.add(gamePanel);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}