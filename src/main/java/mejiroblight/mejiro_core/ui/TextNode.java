package mejiroblight.mejiro_core.ui;

import java.util.Objects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class TextNode extends UiNode<TextNode> {
    private final ReactiveValue<Component> text;

    public TextNode(StateGetter<Component> text) {
        this.text = bindState(
                Objects.requireNonNull(text, "text"),
                ignored -> invalidateLayout());
    }

    @Override
    protected TextNode self() {
        return this;
    }

    @Override
    protected void layoutChildren(LayoutRect content) {
    }

    @Override
    protected int measuredContentWidth() {
        return Math.round(font().width(text.get()) * textScale());
    }

    @Override
    protected int measuredContentHeight() {
        return Math.round(font().lineHeight * textScale());
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Font font = font();
        float scale = textScale();
        float y = bounds().y() + Math.max(0, (bounds().height() - font.lineHeight * scale) / 2.0F);
        Component component = Objects.requireNonNull(text.get(), "text getter returned null");
        graphics.pose().pushPose();
        graphics.pose().translate(bounds().x(), y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(
                font,
                component.getVisualOrderText(),
                style().paddingLeft() / scale,
                0,
                style().textColorArgb(),
                style().textShadow());
        graphics.pose().popPose();
    }

    private float textScale() {
        return style().fontSize() / 9.0F;
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }
}
