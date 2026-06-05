import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * =====================================================
 *  Shadow Shooter
 *  Nhiệm vụ:
 *    - Thiết lập cấu trúc dự án
 *    - Quản lý vòng lặp trò chơi (Game Loop)
 *    - Khởi tạo danh sách kẻ địch
 *    - Xử lý luồng sự kiện thắng/thua
 * =====================================================
 */
public class Game {

    // ─── Hằng số cấu hình game ───
    private static final int ENEMIES_PER_ROUND = 5;
    private static final int MAX_ROUNDS        = 3;

    // ─── Trạng thái game ───
    private int       currentRound;
    private boolean   isRunning;
    private GameState gameState;

    // ─── Các đối tượng chính ───
    private Player       player;
    private List<Enemy>  enemies;
    private Shoot        shootHandler;
    private CLIInterface cliInterface;

    private final Scanner scanner;

    // ─── Enum trạng thái game ───
    public enum GameState {
        MENU, PLAYING, ROUND_END, WIN, LOSE
    }

    public Game() {
        this.scanner      = new Scanner(System.in);
        this.enemies      = new ArrayList<>();
        this.currentRound = 1;
        this.isRunning    = false;
        this.gameState    = GameState.MENU;
    }

    public void initialize() {
        System.out.println("═══════════════════════════════════════");
        System.out.println("   SHADOW SHOOTER   ");
        System.out.println("═══════════════════════════════════════");
        System.out.println("[SYSTEM] Đang khởi tạo game...");

        // Khởi tạo Player thật từ file Player.java
        // Hunter: tên người chơi
        // 3: số mạng
        // 10: số đạn tối đa trong băng
        this.player = new Player("Hunter", 3, 10);

        // Khởi tạo bộ xử lý bắn
        this.shootHandler = new Shoot(player);

        // Khởi tạo giao diện dòng lệnh
        this.cliInterface = new CLIInterface(scanner);

        System.out.println("[SYSTEM] Khởi tạo thành công!\n");
    }

    private void spawnEnemies() {
        enemies.clear();

        int count = ENEMIES_PER_ROUND + (currentRound - 1) * 2;

        System.out.println("[ROUND " + currentRound + "] Khởi tạo " + count + " kẻ địch...");

        for (int i = 0; i < count; i++) {
            enemies.add(new Enemy(i + 1));
        }

        System.out.println("[ROUND " + currentRound + "] " + count + " kẻ địch đã xuất hiện!\n");
    }

    public void run() {
        initialize();
        isRunning = true;
        gameState = GameState.MENU;

        cliInterface.showMainMenu();

        String choice = cliInterface.getInput("Nhập lựa chọn (1: Chơi / 2: Thoát): ");

        if (!choice.equals("1")) {
            System.out.println("Tạm biệt! Hẹn gặp lại.");
            isRunning = false;
        }

        while (isRunning) {
            switch (gameState) {
                case PLAYING:
                    handlePlayingState();
                    break;

                case ROUND_END:
                    handleRoundEnd();
                    break;

                case WIN:
                    handleWin();
                    isRunning = false;
                    break;

                case LOSE:
                    handleLose();
                    isRunning = false;
                    break;

                default:
                    startRound();
                    break;
            }
        }

        scanner.close();
    }

    private void startRound() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.printf ("║      MAN CHOI %d / %d           ║%n", currentRound, MAX_ROUNDS);
        System.out.println("╚══════════════════════════════╝\n");

        spawnEnemies();

        gameState = GameState.PLAYING;
    }

    private void handlePlayingState() {
        cliInterface.showHUD(player, currentRound, MAX_ROUNDS);

        List<Enemy> aliveEnemies = getAliveEnemies();
        cliInterface.showEnemyList(aliveEnemies);

        /*
         * Sửa chỗ này:
         * Trước đây chỉ kiểm tra player.getBullets() <= 0.
         * Như vậy nếu hết đạn trong băng nhưng còn đạn dự trữ,
         * game vẫn cho thua luôn, khiến reload không có tác dụng.
         *
         * Bây giờ kiểm tra hasAnyBullet():
         * - Nếu hết cả đạn trong băng
         * - Và hết cả đạn dự trữ
         * thì mới thua.
         */
        if (!player.hasAnyBullet()) {
            System.out.println("\n[!] Het sach dan! Ban da thua...");
            gameState = GameState.LOSE;
            return;
        }

        /*
         * Cho phép người chơi:
         * - Nhập ID để bắn kẻ địch
         * - Nhập r để nạp đạn
         * - Nhập q để đầu hàng
         */
        String input = cliInterface.getInput(
            "\nNhap ID ke dich muon ban, 'r' de nap dan, hoac 'q' de dau hang: "
        );

        if (input.equalsIgnoreCase("q")) {
            gameState = GameState.LOSE;
            return;
        }

        /*
         * Nếu người chơi nhập r thì gọi hàm reload() của Player.
         * Sau đó return để kết thúc lượt hiện tại.
         */
        if (input.equalsIgnoreCase("r")) {
            player.reload();
            return;
        }

        processShot(input, aliveEnemies);

        if (player.getLives() <= 0) {
            gameState = GameState.LOSE;
        } else if (getAliveEnemies().isEmpty()) {
            gameState = GameState.ROUND_END;
        }
    }

    private void processShot(String input, List<Enemy> aliveEnemies) {
        try {
            int targetId = Integer.parseInt(input.trim());
            boolean hit = false;

            for (Enemy enemy : aliveEnemies) {
                if (enemy.getId() == targetId) {
                    enemy.setAlive(false);
                    hit = true;

                    System.out.println("[HIT!] Tieu diet ke dich #" + targetId + "!");

                    player.addScore(100 * currentRound);
                    break;
                }
            }

            if (!hit) {
                System.out.println("[MISS] Ban truot! Ke dich #" + targetId + " phan cong!");

                player.loseLife();

                System.out.println("[!] Ban con " + player.getLives() + " mang.");
            }

            player.useBullet();

        } catch (NumberFormatException e) {
            System.out.println("[!] ID khong hop le. Bo luot!");

            player.useBullet();
        }
    }

    private void handleRoundEnd() {
        int bonus = 3;

        System.out.println("\n[OK] HOAN THANH MAN CHOI " + currentRound + "!");
        System.out.println("Diem hien tai: " + player.getScore());
        System.out.println("Phan thuong: +" + bonus + " vien dan\n");

        /*
         * Đạn thưởng sẽ được cộng vào đạn dự trữ trong Player.java.
         */
        player.addBullets(bonus);

        if (currentRound >= MAX_ROUNDS) {
            gameState = GameState.WIN;
        } else {
            currentRound++;

            String cont = cliInterface.getInput("Tiep tuc man " + currentRound + "? (y/n): ");

            if (cont.equalsIgnoreCase("y")) {
                startRound();
            } else {
                gameState = GameState.LOSE;
            }
        }
    }

    private void handleWin() {
        System.out.println("\n===================================");
        System.out.println("   CHUC MUNG! BAN DA THANG!  ");
        System.out.println("===================================");
        System.out.println("Tong diem: " + player.getScore());

        offerReplay();
    }

    private void handleLose() {
        System.out.println("\n===================================");
        System.out.println("      GAME OVER - BAN DA THUA!    ");
        System.out.println("===================================");
        System.out.println("Tong diem: " + player.getScore());

        offerReplay();
    }

    private void offerReplay() {
        String replay = cliInterface.getInput("\nChoi lai? (y/n): ");

        if (replay.equalsIgnoreCase("y")) {
            resetGame();
            run();
        } else {
            System.out.println("Hen gap lai, Tho San!");
        }
    }

    private void resetGame() {
        this.currentRound = 1;
        this.isRunning    = false;
        this.gameState    = GameState.MENU;

        this.enemies.clear();
    }

    private List<Enemy> getAliveEnemies() {
        List<Enemy> alive = new ArrayList<>();

        for (Enemy e : enemies) {
            if (e.isAlive()) {
                alive.add(e);
            }
        }

        return alive;
    }

    public int getCurrentRound() {
        return currentRound;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public GameState getGameState() {
        return gameState;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public static void main(String[] args) {
        Game game = new Game();
        game.run();
    }
}

/**
 * =====================================================
 * Class Enemy
 * -----------------------------------------------------
 * Quản lý thông tin kẻ địch:
 *  - ID
 *  - Tọa độ x, y
 *  - Trạng thái sống/chết
 * =====================================================
 */
class Enemy {
    private int     id;
    private int     x;
    private int     y;
    private boolean alive;

    public Enemy(int id) {
        Random rand = new Random();

        this.id    = id;
        this.x     = rand.nextInt(10);
        this.y     = rand.nextInt(10);
        this.alive = true;
    }

    public int getId() {
        return id;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean b) {
        alive = b;
    }

    @Override
    public String toString() {
        return String.format("Ke dich #%d tai (%d, %d)", id, x, y);
    }
}

/**
 * =====================================================
 * Class Shoot
 * -----------------------------------------------------
 * Xử lý logic bắn.
 * Hiện tại mới có hàm checkHit theo tọa độ.
 * =====================================================
 */
class Shoot {
    private Player player;

    public Shoot(Player player) {
        this.player = player;
    }

    public boolean checkHit(int inputX, int inputY, Enemy enemy) {
        return inputX == enemy.getX() && inputY == enemy.getY();
    }
}

/**
 * =====================================================
 * Class CLIInterface
 * -----------------------------------------------------
 * Xử lý giao diện dòng lệnh:
 *  - Hiển thị menu
 *  - Hiển thị HUD
 *  - Hiển thị danh sách kẻ địch
 *  - Nhận input từ người chơi
 * =====================================================
 */
class CLIInterface {
    private Scanner scanner;

    public CLIInterface(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMainMenu() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║      SHADOW SHOOTER - CLI v1.0       ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. Bat dau choi                     ║");
        System.out.println("║  2. Thoat                            ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    public void showHUD(Player player, int currentRound, int maxRounds) {
        System.out.println("\n──────────────────────────────────────");
        System.out.printf("  Man: %d/%d   %s%n", currentRound, maxRounds, player);
        System.out.println("──────────────────────────────────────");
    }

    public void showEnemyList(List<Enemy> enemies) {
        System.out.println("Ke dich con lai (" + enemies.size() + "):");

        for (Enemy e : enemies) {
            System.out.println("  -> " + e);
        }
    }

    public String getInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}