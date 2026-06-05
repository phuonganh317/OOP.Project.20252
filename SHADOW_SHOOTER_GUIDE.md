# SHADOW SHOOTER

## 1. Tong quan project

**SHADOW SHOOTER** la game ban sung phong cach pixel/2.5D, viet bang Java va LibGDX. Ban chay chinh cua project nam trong thu muc `Level_3`.

Luon game hien tai:

1. Mo game vao man hinh **HOME**.
2. HOME co ten game **SHADOW SHOOTER** va 3 nut:
   - **Start**: bat dau choi tu Level 1.
   - **Instruction**: xem huong dan choi.
   - **Exit**: thoat game.
3. Instruction co nut **Back** de quay ve HOME.
4. Khi thang mot level, game hien man hinh **CONGRATULATIONS!**
   - **Play next level**: sang level tiep theo neu chua het Level 3.
   - **Exit**: quay ve HOME.
5. Khi thua, game hien man hinh **YOU LOSE**
   - **Retry**: choi lai dung level vua thua.
   - **Exit**: quay ve HOME.

## 2. Dieu kien thang va thua

Nguoi choi **thang** khi tieu diet het tat ca quai cua level. Rieng Level 3, boss se xuat hien o giai doan cuoi; nguoi choi can diet het quai thuong va boss.

Nguoi choi **thua** khi xay ra mot trong cac truong hop:

- Het dan trong khi van con quai can tieu diet.
- Het thoi gian cua wave/level.
- HP ve 0.

## 3. De xuat che do choi theo level

### Level 1 - City Ambush

- Muc tieu: lam quen voi cach ngam va ban.
- Ban do: `City1.png`.
- Quai: 10 quai thuong chia thanh 3 lop sau, giua, truoc.
- HP nguoi choi: 100.
- Dan: 35 vien.
- Thoi gian: 60 giay.
- Do kho: de, tap trung vao ky nang ban trung va quan ly dan.

### Level 2 - Park Rescue

- Muc tieu: tang ap luc bang nhieu wave va con tin.
- Ban do: `backgrounds/level2_bg.png`.
- Quai di chuyen tren 4 duong chinh cua man choi de bam theo nen moi.
- Tong wave: 3.
- Moi wave co gioi han 45 giay.
- Co quai hong nhay du roi tu tren xuong. Ban trung quai nay se duoc +10 dan, so dan co the vuot `maxAmmo`.
- Quai:
  - NORMAL: quai thuong.
  - SPLIT: quai phan than, khi chet sinh them 2 quai thuong.
  - BOSS: quai lon trong wave 3.
  - HOSTAGE: con tin, ban trung se bi tru HP.
- HP nguoi choi: 5.
- Dan: 35 vien, sau moi wave co man thuong +10 dan.
- Do kho: trung binh, yeu cau uu tien muc tieu va tranh ban nham con tin.

### Level 3 - Final Ruins

- Muc tieu: tran chien cuoi voi boss.
- Ban do: `backgrounds/final_boss_scene.png`.
- Chuong ngai vat hien thi/can dan: chi su dung `boxes_crop.png`.
- Quai: quai thuong, quai phan than, con tin va boss.
- Boss xuat hien khi so quai con lai duoi 5.
- HP nguoi choi: 100.
- Dan: 300 vien.
- Thoi gian: 120 giay.
- Do kho: cao, nhieu lop vat can, boss nhieu mau, con tin gay nhieu.

## 4. Cau truc folder

```text
OOP.20252_project-main/
|-- RUN_SHADOW_SHOOTER.bat        # File chay duy nhat tu thu muc goc
|-- SHADOW_SHOOTER_GUIDE.md       # Tai lieu huong dan nay
|-- Level_3/                      # Ban game chinh moi, da bo sung lai logic can thiet tu Level_3_old
|   |-- pom.xml                   # Cau hinh Maven + LibGDX
|   |-- run.bat                   # Script build va chay game trong Level_3
|   |-- libs/                     # Mot so thu vien jar duoc luu kem
|   |-- maven/                    # Maven portable di kem project
|   |-- src/main/java/application/
|   |   |-- DesktopLauncher.java  # Entry point desktop
|   |   |-- ShadowShooterGame.java# Lop Game chinh, mo HomeScreen
|   |   |-- HomeScreen.java       # Man hinh HOME
|   |   |-- InstructionScreen.java# Huong dan choi
|   |   |-- CongratulationsScreen.java
|   |   |-- GameOverScreen.java
|   |   |-- Level1Screen.java
|   |   |-- Level2Screen.java
|   |   |-- Level3Screen.java
|   |   |-- Monster.java
|   |   |-- Monster2.java
|   |   |-- SplitMonster.java
|   |   |-- Boss.java
|   |   |-- Hostage.java
|   |   |-- ForegroundElement.java
|   |-- src/main/resources/       # Anh nen, sprite, model sung, am thanh
|   |   |-- ui/                   # Home, win level, lose screen
|   |   |-- backgrounds/          # Background rieng tung level
|   |   |-- enemies/              # GIF goc va spritesheet quái di chuyen
|   |   |-- pickups/              # Quai nhay du cong dan Level 2
|   |   |-- sounds/
|   |   |-- textures/
|-- archive/legacy/               # Code prototype cu duoc giu lai de tham khao
|   |-- Level 1/
|   |-- src/
|   |-- oop/
|   |-- 3D Resources/
|   |-- Game.java
|   |-- Player.java
```

## 5. Cach chay game

Yeu cau:

- May co Java JDK phu hop voi Maven config hien tai. Project dang dat `maven.compiler.source` va `target` la **21**.
- Lan dau build co the can internet de Maven tai dependency/plugin con thieu.

Chay nhanh:

1. Mo thu muc `OOP.20252_project-main`.
2. Bam dup vao file:

```text
RUN_SHADOW_SHOOTER.bat
```

Hoac chay trong terminal:

```bat
cd /d C:\Users\admin\Desktop\OOP.20252_project-main
RUN_SHADOW_SHOOTER.bat
```

Script nay se tu chuyen vao `Level_3` va goi `Level_3\run.bat`.

## 6. Cach build thu cong

Neu muon build/chay truc tiep tu `Level_3`:

```bat
cd /d C:\Users\admin\Desktop\OOP.20252_project-main\Level_3
maven\apache-maven-3.9.6\bin\mvn.cmd compile
maven\apache-maven-3.9.6\bin\mvn.cmd exec:java -Dexec.mainClass="application.DesktopLauncher"
```

## 7. Cac file da duoc hoan thien

- `HomeScreen.java`: doi nut Play thanh Start.
- `Level1Screen.java`: them timer 60 giay, het gio se thua.
- `Level3Screen.java`: them timer 120 giay, het gio se thua.
- `ShadowShooterGame.java`: gom dieu huong man hinh vao mot controller trung tam va tri hoan dispose screen cu bang `Gdx.app.postRunnable`, tranh crash native khi het dan/thang/thua.
- `HomeScreen.java`, `CongratulationsScreen.java`, `GameOverScreen.java`: dung anh UI moi lam background va dat hitbox vo hinh tren cac nut co san trong anh.
- `Monster.java`: giu core visual goc cua folder `Level_3` moi; constructor Level 1 van dung sprite goc `south-east.png` / `south-west.png`.
- `Monster2.java`: quái thường Level 2 dung spritesheet moi tao tu `enemies/mgo_left.gif` va `enemies/mgo_right.gif`.
- `Level2Screen.java`: dung background moi `backgrounds/level2_bg.png`.
- `RUN_SHADOW_SHOOTER.bat`: file chay duy nhat tu thu muc goc.
- `SHADOW_SHOOTER_GUIDE.md`: tai lieu mo ta cau truc va cach chay.
- `archive/legacy`: luu cac prototype cu de root folder gon hon.
- `Level_3_old`: ban backup cu da duoc port cac component can thiet sang `Level_3`; co the xoa sau khi ban chay kiem tra.

## 8. Ghi chu ve to chuc OOP

Ban chinh nen tiep tuc phat trien trong `Level_3/src/main/java/application`. Cac thanh phan hien tai da duoc chia theo vai tro:

- Lop khoi dong: `DesktopLauncher`.
- Lop dieu phoi game: `ShadowShooterGame`. Lop nay la noi duy nhat tao/chuyen screen, vi vay cac screen con khong can biet cach khoi tao screen khac.
- Lop man hinh: `HomeScreen`, `InstructionScreen`, `Level1Screen`, `Level2Screen`, `Level3Screen`, `GameOverScreen`, `CongratulationsScreen`.
- Lop doi tuong game: `Monster`, `Monster2`, `SplitMonster`, `Boss`, `Hostage`, `ForegroundElement`.
- Tai nguyen game: `Level_3/src/main/resources`.

Thu muc goc da duoc don lai. Cac folder prototype (`Level 1`, `src`, `oop`, `3D Resources`) va file Java cu o root da duoc chuyen vao `archive/legacy` de khong lam lan voi ban game chinh.

## 9. Ghi chu ve loi crash khi het dan

Loi trong CMD co dang `EXCEPTION_ACCESS_VIOLATION` la loi native cua JVM/LWJGL, khong phai loi logic Java thong thuong. Nguyen nhan co kha nang cao la screen cu dang render tai nguyen OpenGL/GLTF nhung code lai goi `setScreen(...)` va `dispose()` ngay trong cung frame.

Cach sua hien tai:

- Cac screen khong goi truc tiep `game.setScreen(...)` nua.
- Cac screen khong tu `dispose()` sau khi doi man hinh nua.
- Tat ca dieu huong di qua `ShadowShooterGame`.
- `ShadowShooterGame` dung `Gdx.app.postRunnable(...)` de doi screen va dispose screen cu sau khi frame hien tai ket thuc.
