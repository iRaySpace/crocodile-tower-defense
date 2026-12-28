package crocodile;

import crocodile.engine.Engine;
import crocodile.engine.scene.Scene;
import crocodile.engine.window.WindowConfig;
import crocodile.game.GameScene;

final class Main {

    static final String title = "Crocodile Tower Defense";
    static final int width = GameScene.WIDTH;
    static final int height = GameScene.HEIGHT;

    void main() {
        WindowConfig config = new WindowConfig(title, width, height);
        Scene scene = new GameScene();
        try (Engine engine = new Engine(config, scene)) {
            engine.readFont(GameScene.TITLE_FONT);
            engine.readFont(GameScene.TEXT_FONT);
            engine.init();
            engine.run();
        }
    }
}
