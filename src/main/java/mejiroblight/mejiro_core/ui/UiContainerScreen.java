package mejiroblight.mejiro_core.ui;

import java.util.Objects;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class UiContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    private UiHost uiHost;

    protected UiContainerScreen(M menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        if (uiHost != null) {
            uiHost.dispose();
        }
        super.init();
        uiHost = new UiHost(Objects.requireNonNull(createUi(), "createUi returned null"));
        layoutUi();
    }

    @Override
    public void removed() {
        if (uiHost != null) {
            uiHost.dispose();
            uiHost = null;
        }
        super.removed();
    }

    protected abstract UiNode<?> createUi();

    protected int uiWidth() {
        return imageWidth;
    }

    protected int uiHeight() {
        return imageHeight;
    }

    protected final UiHost uiHost() {
        if (uiHost == null) {
            throw new IllegalStateException("UI is not initialized");
        }
        return uiHost;
    }

    protected final void layoutUi() {
        if (uiHost != null) {
            uiHost.layout(leftPos, topPos, uiWidth(), uiHeight());
        }
    }

    protected void beforeUiRender(
            GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
    }

    @Override
    protected final void renderBg(
            GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        beforeUiRender(graphics, partialTick, mouseX, mouseY);
        uiHost().render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return (uiHost != null && uiHost.mouseClicked(mouseX, mouseY, button))
                || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (uiHost != null) {
            uiHost.mouseMoved(mouseX, mouseY);
        }
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
        return (uiHost != null && uiHost.mouseScrolled(mouseX, mouseY, verticalScroll))
                || super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
    }
}
