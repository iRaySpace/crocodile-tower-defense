package crocodile.engine.scene;

import crocodile.engine.graphics.Renderer;
import crocodile.engine.input.Input;

public interface Scene {
    public void render(Renderer renderer, Input input, double deltaTime);
    public int getBackgroundArgb();
}
