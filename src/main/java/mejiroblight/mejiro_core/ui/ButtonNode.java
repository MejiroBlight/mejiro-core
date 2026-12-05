package mejiroblight.mejiro_core.ui;

import java.util.Objects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class ButtonNode extends UiNode<ButtonNode> {
    private final ReactiveValue<String> label;

    public ButtonNode(StateGetter<String> label) {
        this.label = bindState(
                Objects.requireNonNull(label, "label"),
                ignored -> invalidateLayout());
    }

    @Override
    protected ButtonNode self() {
        return this;
    }

    @Override
    protected void layoutChildren(LayoutRect content) {
    }

    @Override
    protected int measuredContentWidth() {
        return Math.round(font().width(Objects.requireNonNull(label.get(), "label getter returned null"))
                * textScale());
    }

    @Override
    protected int measuredContentHeight() {
        return Math.round(font().lineHeight * textScale());
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Font font = font();
        String text = Objects.requireNonNull(label.get(), "label getter returned null");
        float scale = textScale();
        int textWidth = font.width(text);
        float x = bounds().x() + (bounds().width() - textWidth * scale) / 2.0F;
        float y = bounds().y() + (bounds().height() - font.lineHeight * scale) / 2.0F;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, 0, 0, style().textColorArgb(), style().textShadow());
        graphics.pose().popPose();
    }

    private float textScale() {
        return style().fontSize() / 9.0F;
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }
}
