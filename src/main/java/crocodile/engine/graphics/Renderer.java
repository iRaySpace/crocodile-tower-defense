package crocodile.engine.graphics;

import static org.lwjgl.nanovg.NanoVG.NVG_ALIGN_MIDDLE;
import static org.lwjgl.nanovg.NanoVG.NVG_ALIGN_TOP;
import static org.lwjgl.nanovg.NanoVG.NVG_CW;
import static org.lwjgl.nanovg.NanoVG.NVG_ROUND;
import static org.lwjgl.nanovg.NanoVG.nvgArc;
import static org.lwjgl.nanovg.NanoVG.nvgBeginFrame;
import static org.lwjgl.nanovg.NanoVG.nvgBeginPath;
import static org.lwjgl.nanovg.NanoVG.nvgCircle;
import static org.lwjgl.nanovg.NanoVG.nvgClosePath;
import static org.lwjgl.nanovg.NanoVG.nvgCreateFontMem;
import static org.lwjgl.nanovg.NanoVG.nvgEllipse;
import static org.lwjgl.nanovg.NanoVG.nvgEndFrame;
import static org.lwjgl.nanovg.NanoVG.nvgFill;
import static org.lwjgl.nanovg.NanoVG.nvgFillColor;
import static org.lwjgl.nanovg.NanoVG.nvgFillPaint;
import static org.lwjgl.nanovg.NanoVG.nvgFindFont;
import static org.lwjgl.nanovg.NanoVG.nvgFontFaceId;
import static org.lwjgl.nanovg.NanoVG.nvgFontSize;
import static org.lwjgl.nanovg.NanoVG.nvgGlobalAlpha;
import static org.lwjgl.nanovg.NanoVG.nvgIntersectScissor;
import static org.lwjgl.nanovg.NanoVG.nvgLineCap;
import static org.lwjgl.nanovg.NanoVG.nvgLineJoin;
import static org.lwjgl.nanovg.NanoVG.nvgLineTo;
import static org.lwjgl.nanovg.NanoVG.nvgLinearGradient;
import static org.lwjgl.nanovg.NanoVG.nvgMoveTo;
import static org.lwjgl.nanovg.NanoVG.nvgQuadTo;
import static org.lwjgl.nanovg.NanoVG.nvgRGBA;
import static org.lwjgl.nanovg.NanoVG.nvgRadialGradient;
import static org.lwjgl.nanovg.NanoVG.nvgRestore;
import static org.lwjgl.nanovg.NanoVG.nvgRotate;
import static org.lwjgl.nanovg.NanoVG.nvgRoundedRect;
import static org.lwjgl.nanovg.NanoVG.nvgSave;
import static org.lwjgl.nanovg.NanoVG.nvgScale;
import static org.lwjgl.nanovg.NanoVG.nvgStroke;
import static org.lwjgl.nanovg.NanoVG.nvgStrokeColor;
import static org.lwjgl.nanovg.NanoVG.nvgStrokeWidth;
import static org.lwjgl.nanovg.NanoVG.nvgText;
import static org.lwjgl.nanovg.NanoVG.nvgTextAlign;
import static org.lwjgl.nanovg.NanoVG.nvgTextBox;
import static org.lwjgl.nanovg.NanoVG.nvgTextLineHeight;
import static org.lwjgl.nanovg.NanoVG.nvgTranslate;
import static org.lwjgl.nanovg.NanoVGGL3.NVG_ANTIALIAS;
import static org.lwjgl.nanovg.NanoVGGL3.nvgCreate;
import static org.lwjgl.nanovg.NanoVGGL3.nvgDelete;

import java.nio.ByteBuffer;
import java.util.Map;

import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;

/// A small chainable layer over NanoVG. Colours are 0xAARRGGBB.
///
/// `path()` starts a path, shapes add to it, and `fill` and `stroke` paint it:
/// `renderer.path().circle(x, y, r).fill(GREEN).stroke(DARK, 2)`.
public final class Renderer implements AutoCloseable {

    private long vg;

    private NVGColor colour;
    private NVGColor secondColour;
    private NVGPaint paint;

    public Renderer() {
    }

    public void init(Map<Font, ByteBuffer> fonts) {
        this.vg = nvgCreate(NVG_ANTIALIAS);
        if (this.vg == 0) {
            throw new IllegalStateException("Could not start NanoVG");
        }

        fonts.forEach(this::createFont);

        this.colour = NVGColor.create();
        this.secondColour = NVGColor.create();
        this.paint = NVGPaint.create();
    }

    @Override
    public void close() {
        if (this.vg != 0) {
            nvgDelete(this.vg);
        }
    }

    // --- Frame and transforms ---

    public void begin(double width, double height, double pixelRatio) {
        nvgBeginFrame(this.vg, (float) width, (float) height, (float) pixelRatio);
        nvgLineCap(this.vg, NVG_ROUND);
        nvgLineJoin(this.vg, NVG_ROUND);
    }

    public void end() {
        nvgEndFrame(this.vg);
    }

    /// Runs the painter with its origin at (x, y), turned by `angle` and scaled.
    public void at(double x, double y, double angle, double scale, Runnable painter) {
        nvgSave(this.vg);
        nvgTranslate(this.vg, (float) x, (float) y);
        nvgRotate(this.vg, (float) angle);
        nvgScale(this.vg, (float) scale, (float) scale);
        painter.run();
        nvgRestore(this.vg);
    }

    public void clipped(double x, double y, double width, double height, Runnable painter) {
        nvgSave(this.vg);
        nvgIntersectScissor(this.vg, (float) x, (float) y, (float) width, (float) height);
        painter.run();
        nvgRestore(this.vg);
    }

    public void faded(double alpha, Runnable painter) {
        nvgSave(this.vg);
        nvgGlobalAlpha(this.vg, (float) alpha);
        painter.run();
        nvgRestore(this.vg);
    }

    // --- Shapes ---

    public Renderer path() {
        nvgBeginPath(this.vg);
        return this;
    }

    public Renderer moveTo(double x, double y) {
        nvgMoveTo(this.vg, (float) x, (float) y);
        return this;
    }

    public Renderer lineTo(double x, double y) {
        nvgLineTo(this.vg, (float) x, (float) y);
        return this;
    }

    /// A curve to (x, y) that bends towards the control point.
    public Renderer curveTo(double controlX, double controlY, double x, double y) {
        nvgQuadTo(this.vg, (float) controlX, (float) controlY, (float) x, (float) y);
        return this;
    }

    /// Joins the end of the current line back to its start.
    public Renderer closed() {
        nvgClosePath(this.vg);
        return this;
    }

    public Renderer line(double x1, double y1, double x2, double y2) {
        return moveTo(x1, y1).lineTo(x2, y2);
    }

    public Renderer circle(double x, double y, double radius) {
        nvgCircle(this.vg, (float) x, (float) y, (float) radius);
        return this;
    }

    public Renderer ellipse(double x, double y, double radiusX, double radiusY) {
        nvgEllipse(this.vg, (float) x, (float) y, (float) radiusX, (float) radiusY);
        return this;
    }

    /// Part of a circle, clockwise from one angle to the other.
    public Renderer arc(double x, double y, double radius, double from, double to) {
        nvgArc(this.vg, (float) x, (float) y, (float) radius, (float) from, (float) to, NVG_CW);
        return this;
    }

    public Renderer box(double x, double y, double width, double height, double cornerRadius) {
        nvgRoundedRect(this.vg, (float) x, (float) y, (float) width, (float) height, (float) cornerRadius);
        return this;
    }

    // --- Paint ---

    public Renderer fill(int argb) {
        nvgFillColor(this.vg, set(this.colour, argb));
        nvgFill(this.vg);
        return this;
    }

    /// Fades from `centre` to `edge` between the two radii around (x, y).
    public Renderer fillRadial(double x, double y, double innerRadius, double outerRadius, int centre, int edge) {
        nvgFillPaint(this.vg, nvgRadialGradient(this.vg, (float) x, (float) y, (float) innerRadius, (float) outerRadius,
                set(this.colour, centre), set(this.secondColour, edge), this.paint));
        nvgFill(this.vg);
        return this;
    }

    public Renderer fillVertical(double top, double bottom, int topColour, int bottomColour) {
        nvgFillPaint(this.vg, nvgLinearGradient(this.vg, 0, (float) top, 0, (float) bottom, set(this.colour, topColour),
                set(this.secondColour, bottomColour), this.paint));
        nvgFill(this.vg);
        return this;
    }

    public Renderer stroke(int argb, double width) {
        nvgStrokeColor(this.vg, set(this.colour, argb));
        nvgStrokeWidth(this.vg, (float) width);
        nvgStroke(this.vg);
        return this;
    }

    private static NVGColor set(NVGColor target, int argb) {
        return nvgRGBA((byte) (argb >> 16), (byte) (argb >> 8), (byte) argb, (byte) (argb >>> 24), target);
    }

    /// The same colour with its opacity multiplied by `alpha`.
    public static int fade(int argb, double alpha) {
        int opacity = (int) Math.round((argb >>> 24) * Math.clamp(alpha, 0, 1));
        return opacity << 24 | argb & 0xFFFFFF;
    }

    // --- Text ---

    /// One line of text, centred vertically on y.
    public void text(Font font, String text, double x, double y, double size, int argb, Align align) {
        useFont(font, size, argb, align.flag | NVG_ALIGN_MIDDLE);
        nvgText(this.vg, (float) x, (float) y, text);
    }

    /// Text that starts at the given top and wraps at `width`.
    public void paragraph(Font font, String text, double x, double top, double width, double size, int argb,
            Align align) {
        useFont(font, size, argb, align.flag | NVG_ALIGN_TOP);
        nvgTextLineHeight(this.vg, 1.25f);
        nvgTextBox(this.vg, (float) x, (float) top, (float) width, text);
    }

    private void useFont(Font font, double size, int argb, int align) {
        int id = nvgFindFont(this.vg, font.name());
        if (id == -1) {
            throw new IllegalStateException(font.name() + " was not read before init()");
        }
        nvgFontFaceId(this.vg, id);
        nvgFontSize(this.vg, (float) size);
        nvgTextAlign(this.vg, align);
        nvgFillColor(this.vg, set(this.colour, argb));
    }

    private void createFont(Font font, ByteBuffer data) {
        if (nvgCreateFontMem(this.vg, font.name(), data, false) == -1) {
            throw new IllegalStateException(font.name() + " is not a font");
        }
    }

}
