package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;

public class ShadowShooterGame extends Game {
    private boolean transitionPending;

    @Override
    public void create() {
        setScreen(new HomeScreen(this));
    }

    public void showHome() {
        if (transitionPending) return;
        changeScreen(new HomeScreen(this));
    }

    public void showInstructions() {
        if (transitionPending) return;
        changeScreen(new InstructionScreen(this));
    }

    public void startLevel(int level) {
        if (transitionPending) return;
        switch (level) {
            case 1:
                changeScreen(new Level1Screen(this));
                break;
            case 2:
                changeScreen(new Level2Screen(this));
                break;
            case 3:
                changeScreen(new Level3Screen(this));
                break;
            default:
                showHome();
                break;
        }
    }

    public void completeLevel(int level) {
        if (transitionPending) return;
        changeScreen(new CongratulationsScreen(this, level));
    }

    public void gameOver(int level) {
        if (transitionPending) return;
        changeScreen(new GameOverScreen(this, level));
    }

    private void changeScreen(Screen nextScreen) {
        if (transitionPending) {
            return;
        }

        transitionPending = true;
        Gdx.app.postRunnable(() -> {
            Screen previousScreen = getScreen();
            setScreen(nextScreen);
            if (previousScreen != null) {
                previousScreen.dispose();
            }
            transitionPending = false;
        });
    }
}
