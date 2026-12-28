package crocodile.engine.input;

import java.util.List;

/// What the player did since the last frame. The mouse is in scene units,
/// whatever the window size.
public final record Input(double x, double y, boolean click, boolean rightClick, List<Key> keys) {
    public boolean isOver(double left, double top, double width, double height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }
}
