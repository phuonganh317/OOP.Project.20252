package application;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

/**
 * Quái Phân Thân – Level 3
 * Khi bị bắn trúng lần đầu, tách thành 2 quái thường.
 * Sử dụng lại texture của Monster (south-east / south-west).
 */
public class SplitMonster extends Monster {

    private boolean hasSplit = false;

    // Danh sách quái con được sinh ra sau khi phân thân
    private Array<Monster> spawnedChildren = new Array<>();

    public SplitMonster(float startX, float startY) {
        super(startX, startY);
        // Phân thân trông khác: màu thanh máu cam, máu ít hơn
        this.maxHp   = 5f;
        this.hp      = 5f;
        this.hpColor = Color.ORANGE;
        // Nhanh hơn quái thường một chút để gây áp lực
        this.speed   = MathUtils.random(110f, 220f);
        // Kích thước hơi lớn hơn để dễ nhận ra
        this.width   = 115f;
        this.height  = 125f;
        this.bounds.setSize(width, height);
    }

    /** 
     * Gọi sau mỗi lần hit() để kiểm tra xem có nên phân thân không.
     * Trả về danh sách quái con (rỗng nếu chưa phân thân).
     */
    public Array<Monster> getSpawnedChildren() {
        return spawnedChildren;
    }

    @Override
    public boolean hit(float bulletX, float bulletY) {
        if (!alive) return false;
        if (bounds.contains(bulletX, bulletY)) {
            hp -= 1f;
            if (hp <= 0) {
                alive = false;
                // Phân thân: sinh 2 quái con ở vị trí xấp xỉ
                if (!hasSplit) {
                    hasSplit = true;
                    Monster child1 = new Monster(x - 20f, y);
                    Monster child2 = new Monster(x + 40f, y);
                    spawnedChildren.add(child1);
                    spawnedChildren.add(child2);
                }
            }
            return true;
        }
        return false;
    }
}
