# SHADOW SHOOTER

**SHADOW SHOOTER** là game bắn quái phong cách pixel, được xây dựng bằng **Java**, **LibGDX** và mô hình lập trình hướng đối tượng. Người chơi dùng chuột để ngắm bắn, tiêu diệt quái vật qua 3 level, quản lý HP, đạn và thời gian để sống sót đến màn boss cuối.

## Tính năng chính

- Giao diện **Home** với các nút Start, Instruction và Exit.
- Màn **Instruction** trực quan, có hình minh họa quái vật, boss, con tin và mục tiêu tiếp tế đạn.
- 3 level chơi với độ khó tăng dần.
- Điều kiện thắng/thua rõ ràng theo từng màn.
- Quái thường, quái đặc biệt, boss, con tin và mục tiêu tiếp tế đạn.
- Vật cản/chướng ngại vật có thể chặn đường đạn.
- Màn hình thắng/thua riêng, có hitbox nút bấm tương tác.
- File chạy duy nhất từ thư mục gốc: `RUN_SHADOW_SHOOTER.bat`.

## Cách chơi

- Di chuột để khóa mục tiêu.
- Nhấn chuột trái để bắn.
- Tiêu diệt toàn bộ quái để hoàn thành level.
- Không bắn nhầm con tin, vì người chơi sẽ bị mất HP.
- Tận dụng mục tiêu tiếp tế ở Level 2 để nhận thêm đạn.
- Chú ý vật cản vì đường đạn không thể xuyên qua chướng ngại vật.

Người chơi sẽ thua nếu một trong các điều kiện sau xảy ra:

- HP về 0.
- Hết thời gian đếm ngược của màn chơi.
- Hết đạn trong khi vẫn còn mục tiêu nguy hiểm.

## Yêu cầu hệ thống

- Windows.
- Java JDK 21 hoặc phiên bản tương thích với cấu hình Maven hiện tại.
- Internet cho lần chạy đầu tiên nếu Maven hoặc dependency chưa có sẵn.

Project đã kèm script tự chạy Maven trong thư mục `Level_3`. Nếu chưa tìm thấy Maven portable, script `Level_3/run.bat` sẽ tự tải Apache Maven 3.9.6.

## Cách chạy nhanh

Từ thư mục gốc project, bấm đúp vào file:

```bat
RUN_SHADOW_SHOOTER.bat
```

File này sẽ tự chuyển vào thư mục `Level_3`, build project và khởi động game.

## Cách chạy thủ công

Mở Command Prompt hoặc PowerShell tại thư mục gốc project, sau đó chạy:

```bat
cd Level_3
run.bat
```

Hoặc chạy trực tiếp bằng Maven:

```bat
cd Level_3
maven\apache-maven-3.9.6\bin\mvn.cmd clean compile exec:java -Dexec.mainClass="application.DesktopLauncher"
```

## Cấu trúc thư mục

```text
OOP.20252_project-main/
|-- README.md
|-- RUN_SHADOW_SHOOTER.bat
|-- Level_3/
|   |-- pom.xml
|   |-- run.bat
|   |-- maven/
|   |-- src/main/java/application/
|   |   |-- DesktopLauncher.java
|   |   |-- ShadowShooterGame.java
|   |   |-- HomeScreen.java
|   |   |-- InstructionScreen.java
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
|   |   |-- AmmoDrop.java
|   |   |-- ForegroundElement.java
|   |   |-- AssetPaths.java
|   |   |-- ScreenRenderUtils.java
|   |-- src/main/resources/
|   |   |-- ui/
|   |   |-- backgrounds/
|   |   |-- enemies/
|   |   |-- pickups/
|   |   |-- sounds/
|   |   |-- textures/
|-- archive/
```

## Mô tả các thành phần chính

- `DesktopLauncher.java`: điểm khởi động game desktop.
- `ShadowShooterGame.java`: lớp điều phối chính, chịu trách nhiệm chuyển đổi giữa Home, Instruction, Level, Win và Lose.
- `HomeScreen.java`: màn hình bắt đầu game.
- `InstructionScreen.java`: màn hình hướng dẫn chơi bằng ảnh `ui/instruction.png`.
- `Level1Screen.java`, `Level2Screen.java`, `Level3Screen.java`: logic từng màn chơi.
- `CongratulationsScreen.java`: màn hình chiến thắng level.
- `GameOverScreen.java`: màn hình thua.
- `Monster.java`, `Monster2.java`, `SplitMonster.java`, `Boss.java`: các loại kẻ địch.
- `Hostage.java`: con tin, người chơi không được bắn nhầm.
- `AmmoDrop.java`: mục tiêu tiếp tế đạn ở Level 2.
- `ForegroundElement.java`: vật cản/chướng ngại vật trong màn chơi.
- `AssetPaths.java`: nơi quản lý đường dẫn tài nguyên.
- `ScreenRenderUtils.java`: tiện ích render full màn hình cho các UI screen.

## Công nghệ sử dụng

- Java 21
- LibGDX 1.12.1
- LWJGL3 backend
- Maven
- gdx-gltf cho tài nguyên 3D

## Ghi chú phát triển

- Các asset giao diện nằm trong `Level_3/src/main/resources/ui`.
- Background từng level nằm trong `Level_3/src/main/resources/backgrounds`.
- Sprite quái mới nằm trong `Level_3/src/main/resources/enemies`.
- Mục tiêu tiếp tế đạn nằm trong `Level_3/src/main/resources/pickups`.
- Khi thêm asset mới, nên khai báo đường dẫn trong `AssetPaths.java` để code dễ bảo trì hơn.

## Tác giả

Project môn OOP - Game **SHADOW SHOOTER**.
Bùi Trần Phương Anh - 202417227
Trần Thảo Nguyên - 202417260
Phạm Ngọc Minh - 202417252
Lê Nguyễn Vĩnh Nam - 202416987
Nguyễn Sĩ Thịnh - 202417045
