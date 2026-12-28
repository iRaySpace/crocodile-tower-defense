package crocodile.engine.graphics;

import static org.lwjgl.nanovg.NanoVG.NVG_ALIGN_LEFT;
import static org.lwjgl.nanovg.NanoVG.NVG_ALIGN_CENTER;
import static org.lwjgl.nanovg.NanoVG.NVG_ALIGN_RIGHT;

public enum Align {

    LEFT(NVG_ALIGN_LEFT),
    CENTER(NVG_ALIGN_CENTER),
    RIGHT(NVG_ALIGN_RIGHT);

    final int flag;

    Align(int flag) {
        this.flag = flag;
    }

}
