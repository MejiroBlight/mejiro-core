package mejiroblight.mejiro_core.ui;

import java.util.Objects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public final class ItemNode extends UiNode<ItemNode> {
    private final StateGetter<ItemStack> item;

    public ItemNode(StateGetter<ItemStack> item) {
        this.item = Objects.requireNonNull(item, "item");
    }

    @Override
    protected ItemNode self() {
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
        graphics.renderItem(stack, bounds().x(), bounds().y());
        graphics.renderItemDecorations(Minecraft.getInstance().font, stack, bounds().x(), bounds().y());
    }
}
