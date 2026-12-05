package mejiroblight.mejiro_core.ui;

import java.util.Objects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public final class ItemNode extends UiNode<ItemNode> {
    private final ReactiveValue<ItemStack> item;
    private boolean ghost;

    public ItemNode(StateGetter<ItemStack> item) {
        this.item = bindState(
                Objects.requireNonNull(item, "item"),
                ignored -> invalidateLayout());
    }

    @Override
    protected ItemNode self() {
        return this;
    }

    public ItemNode ghost() {
        return ghost(true);
    }

    public ItemNode ghost(boolean ghost) {
        this.ghost = ghost;
        return this;
    }

    @Override
    protected void layoutChildren(LayoutRect content) {
    }

    @Override
    protected int measuredContentWidth() {
        return 16;
    }

    @Override
    protected int measuredContentHeight() {
        return 16;
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ItemStack stack = Objects.requireNonNull(item.get(), "item getter returned null");
        if (stack.isEmpty()) {
            return;
        }
        if (ghost) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 0.45F);
            try {
                graphics.renderItem(stack, bounds().x(), bounds().y());
            } finally {
                graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
        } else {
            graphics.renderItem(stack, bounds().x(), bounds().y());
        }
        graphics.renderItemDecorations(Minecraft.getInstance().font, stack, bounds().x(), bounds().y());
    }

    @Override
    protected boolean hasTooltip() {
        return super.hasTooltip()
                || !Objects.requireNonNull(item.get(), "item getter returned null").isEmpty();
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (super.hasTooltip()) {
            super.renderTooltip(graphics, mouseX, mouseY);
            return;
        }
        ItemStack stack = Objects.requireNonNull(item.get(), "item getter returned null");
        if (!stack.isEmpty()) {
            graphics.renderTooltip(Minecraft.getInstance().font, stack, mouseX, mouseY);
        }
    }
}
