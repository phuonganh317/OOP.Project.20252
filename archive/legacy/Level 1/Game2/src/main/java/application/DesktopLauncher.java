package application;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class DesktopLauncher {
	public static void main(String[] arg) {
		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
		config.setTitle("Game 2.5D OOP - LibGDX 3D Core");
		config.setWindowedMode(960, 540); // Khớp kích thước ảnh nền của bạn
		config.useVsync(true);
		config.setForegroundFPS(60);

		new Lwjgl3Application(new MyGdxGame(), config);
	}
}