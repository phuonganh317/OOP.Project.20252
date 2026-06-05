/**
 * =====================================================
 * Class Player
 * -----------------------------------------------------
 * Nhiệm vụ:
 *  - Quản lý thông tin người chơi
 *  - Quản lý điểm số
 *  - Quản lý số mạng
 *  - Quản lý số đạn
 *  - Xử lý cơ chế nạp đạn bằng luồng đếm ngược
 * =====================================================
 */
public class Player {

    // =========================
    // 1. Các thuộc tính
    // =========================

    // Tên người chơi
    private String name;

    // Số mạng còn lại của người chơi
    private int lives;

    // Điểm số hiện tại của người chơi
    private int score;

    // Số đạn hiện tại trong băng đạn
    private int bullets;

    // Số đạn tối đa trong một băng
    private int maxBullets;

    // Số đạn dự trữ dùng để nạp lại
    private int reserveBullets;

    // Thời gian nạp đạn, tính bằng giây
    private int reloadTime;

    // Biến kiểm tra xem người chơi có đang nạp đạn hay không
    private boolean isReloading;

    // =========================
    // 2. Constructor
    // =========================

    /**
     * Constructor này dùng để khớp với code Game hiện tại:
     * this.player = new Player("Hunter", 3, 10);
     *
     * @param name tên người chơi
     * @param lives số mạng ban đầu
     * @param bullets số đạn ban đầu trong băng
     */
    public Player(String name, int lives, int bullets) {
        this.name = name;
        this.lives = lives;
        this.score = 0;

        this.maxBullets = bullets;
        this.bullets = bullets;

        // Có thể hiểu đây là số đạn còn trong túi để nạp thêm
        this.reserveBullets = 20;

        // Mặc định thời gian nạp đạn là 3 giây
        this.reloadTime = 3;

        // Ban đầu người chơi chưa nạp đạn
        this.isReloading = false;
    }

    /**
     * Constructor mở rộng.
     * Dùng khi muốn tùy chỉnh đầy đủ hơn:
     * tên, mạng, băng đạn tối đa, đạn dự trữ, thời gian nạp.
     *
     * Ví dụ:
     * Player p = new Player("Hunter", 3, 10, 30, 3);
     */
    public Player(String name, int lives, int maxBullets, int reserveBullets, int reloadTime) {
        this.name = name;
        this.lives = lives;
        this.score = 0;

        this.maxBullets = maxBullets;
        this.bullets = maxBullets;

        this.reserveBullets = reserveBullets;
        this.reloadTime = reloadTime;

        this.isReloading = false;
    }

    // =========================
    // 3. Quản lý mạng sống
    // =========================

    /**
     * Hàm trừ 1 mạng của người chơi.
     * Hàm này sẽ được gọi khi:
     *  - Người chơi bắn trượt
     *  - Người chơi bị kẻ địch tấn công
     */
    public void loseLife() {
        if (lives > 0) {
            lives--;
        }

        if (lives <= 0) {
            lives = 0;
            System.out.println("[PLAYER] Người chơi đã hết mạng!");
        }
    }

    /**
     * Hàm cộng thêm mạng.
     * Có thể dùng khi người chơi nhận vật phẩm hồi mạng.
     */
    public void addLife() {
        lives++;
        System.out.println("[PLAYER] Được cộng thêm 1 mạng. Mạng hiện tại: " + lives);
    }

    /**
     * Kiểm tra người chơi còn sống hay không.
     *
     * @return true nếu còn mạng, false nếu hết mạng
     */
    public boolean isAlive() {
        return lives > 0;
    }

    // =========================
    // 4. Quản lý điểm số
    // =========================

    /**
     * Cộng điểm cho người chơi.
     * Hàm này được gọi khi người chơi tiêu diệt kẻ địch.
     *
     * @param points số điểm được cộng
     */
    public void addScore(int points) {
        if (points > 0) {
            score += points;
            System.out.println("[SCORE] +" + points + " điểm. Tổng điểm: " + score);
        }
    }

    /**
     * Đặt lại điểm số về 0.
     * Có thể dùng khi chơi lại game.
     */
    public void resetScore() {
        score = 0;
    }

    // =========================
    // 5. Quản lý đạn
    // =========================

    /**
     * Dùng 1 viên đạn sau mỗi lần bắn.
     * Hàm này đang được Game gọi sau khi xử lý lượt bắn.
     */
    public void useBullet() {
        // Nếu đang nạp đạn thì không cho bắn
        if (isReloading) {
            System.out.println("[AMMO] Đang nạp đạn, không thể bắn!");
            return;
        }

        // Nếu còn đạn trong băng thì trừ 1 viên
        if (bullets > 0) {
            bullets--;
            System.out.println("[AMMO] Đã bắn 1 viên. Đạn còn lại: " + bullets + "/" + maxBullets);
        } else {
            System.out.println("[AMMO] Hết đạn trong băng!");
        }

        // Nếu vừa bắn xong và hết đạn thì thông báo
        if (bullets == 0) {
            System.out.println("[AMMO] Băng đạn đã hết. Nhập 'r' để nạp đạn.");
        }
    }

    /**
     * Hàm thêm đạn.
     * Trong Game hiện tại, sau mỗi màn chơi sẽ gọi:
     * player.addBullets(bonus);
     *
     * Ở phiên bản này, đạn thưởng sẽ được cộng vào đạn dự trữ,
     * chứ không cộng thẳng vào băng đạn.
     *
     * @param amount số đạn được cộng thêm
     */
    public void addBullets(int amount) {
        if (amount > 0) {
            reserveBullets += amount;
            System.out.println("[AMMO] Nhận thêm " + amount + " viên đạn dự trữ.");
            System.out.println("[AMMO] Đạn dự trữ hiện tại: " + reserveBullets);
        }
    }

    /**
     * Kiểm tra người chơi còn đạn để tiếp tục chơi hay không.
     * Còn đạn nếu:
     *  - Trong băng còn đạn
     *  - Hoặc trong kho dự trữ còn đạn
     *
     * @return true nếu còn đạn, false nếu hết sạch đạn
     */
    public boolean hasAnyBullet() {
        return bullets > 0 || reserveBullets > 0;
    }

    // =========================
    // 6. Cơ chế nạp đạn bằng Thread
    // =========================

    /**
     * Hàm nạp đạn.
     *
     * Cơ chế:
     *  - Nếu đang nạp thì không cho nạp tiếp
     *  - Nếu băng đạn đã đầy thì không cần nạp
     *  - Nếu không còn đạn dự trữ thì không thể nạp
     *  - Nếu hợp lệ, tạo một Thread riêng để đếm ngược thời gian nạp
     */
    public void reload() {
        // Nếu đang nạp đạn rồi thì không làm gì nữa
        if (isReloading) {
            System.out.println("[RELOAD] Đang nạp đạn rồi!");
            return;
        }

        // Nếu băng đạn đã đầy
        if (bullets == maxBullets) {
            System.out.println("[RELOAD] Băng đạn đã đầy, không cần nạp.");
            return;
        }

        // Nếu không còn đạn dự trữ
        if (reserveBullets <= 0) {
            System.out.println("[RELOAD] Không còn đạn dự trữ để nạp.");
            return;
        }

        // Tạo luồng nạp đạn riêng
        Thread reloadThread = new Thread(() -> {
            try {
                // Đánh dấu trạng thái đang nạp đạn
                isReloading = true;

                System.out.println("[RELOAD] Bắt đầu nạp đạn...");

                // Đếm ngược thời gian nạp đạn
                for (int i = reloadTime; i > 0; i--) {
                    System.out.println("[RELOAD] Còn " + i + " giây...");
                    Thread.sleep(1000);
                }

                // Tính số viên cần nạp để đầy băng
                int neededBullets = maxBullets - bullets;

                // Nếu đạn dự trữ đủ để nạp đầy băng
                if (reserveBullets >= neededBullets) {
                    bullets += neededBullets;
                    reserveBullets -= neededBullets;
                }
                // Nếu đạn dự trữ không đủ thì nạp hết phần còn lại
                else {
                    bullets += reserveBullets;
                    reserveBullets = 0;
                }

                System.out.println("[RELOAD] Nạp đạn hoàn tất!");
                System.out.println("[AMMO] Đạn trong băng: " + bullets + "/" + maxBullets);
                System.out.println("[AMMO] Đạn dự trữ: " + reserveBullets);

            } catch (InterruptedException e) {
                System.out.println("[RELOAD] Quá trình nạp đạn bị gián đoạn.");
            } finally {
                // Dù nạp thành công hay bị lỗi thì cũng phải tắt trạng thái nạp
                isReloading = false;
            }
        });

        // Bắt đầu chạy luồng nạp đạn
        reloadThread.start();
    }

    // =========================
    // 7. Hiển thị thông tin Player
    // =========================

    /**
     * Hiển thị chi tiết trạng thái người chơi.
     */
    public void showStatus() {
        System.out.println("========== PLAYER STATUS ==========");
        System.out.println("Tên người chơi: " + name);
        System.out.println("Số mạng: " + lives);
        System.out.println("Điểm số: " + score);
        System.out.println("Đạn trong băng: " + bullets + "/" + maxBullets);
        System.out.println("Đạn dự trữ: " + reserveBullets);
        System.out.println("Đang nạp đạn: " + isReloading);
        System.out.println("===================================");
    }

    /**
     * Hàm toString dùng để in nhanh thông tin người chơi.
     * Trong Game.java hiện tại, hàm showHUD đang in trực tiếp player,
     * nên bắt buộc nên có toString().
     */
    @Override
    public String toString() {
        return String.format(
            "[%s] Mạng: %d | Đạn: %d/%d | Dự trữ: %d | Điểm: %d",
            name, lives, bullets, maxBullets, reserveBullets, score
        );
    }

    // =========================
    // 8. Getter
    // =========================

    public String getName() {
        return name;
    }

    public int getLives() {
        return lives;
    }

    public int getScore() {
        return score;
    }

    public int getBullets() {
        return bullets;
    }

    public int getMaxBullets() {
        return maxBullets;
    }

    public int getReserveBullets() {
        return reserveBullets;
    }

    public int getReloadTime() {
        return reloadTime;
    }

    public boolean isReloading() {
        return isReloading;
    }

    // =========================
    // 9. Setter nếu cần nâng cấp sau này
    // =========================

    public void setReloadTime(int reloadTime) {
        if (reloadTime > 0) {
            this.reloadTime = reloadTime;
        }
    }

    public void setMaxBullets(int maxBullets) {
        if (maxBullets > 0) {
            this.maxBullets = maxBullets;

            // Nếu số đạn hiện tại vượt quá giới hạn mới thì chỉnh lại
            if (this.bullets > maxBullets) {
                this.bullets = maxBullets;
            }
        }
    }
}