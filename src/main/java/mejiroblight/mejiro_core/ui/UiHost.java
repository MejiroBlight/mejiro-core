package mejiroblight.mejiro_core.ui;

import java.util.Objects;

import net.minecraft.client.gui.GuiGraphics;

public final class UiHost {
    private final UiNode<?> root;
    private UiNode<?> hoveredNode;
    private boolean laidOut;
    private boolean hasMousePosition;
    private double mouseX;
    private double mouseY;

    public UiHost(UiNode<?> root) {
        this.root = Objects.requireNonNull(root, "root");
    }

    public UiNode<?> root() {
        return root;
    }

    public void layout(int x, int y, int width, int height) {
        root.layout(x, y, width, height);
        laidOut = true;
        if (hasMousePosition) {
            updateHover(mouseX, mouseY);
        }
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        requireLayout();
        updateHover(mouseX, mouseY);
        root.render(graphics, mouseX, mouseY, partialTick);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        requireLayout();
        return root.dispatchMouseClick(mouseX, mouseY, button);
    }

    public void mouseMoved(double mouseX, double mouseY) {
        requireLayout();
        updateHover(mouseX, mouseY);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollDelta) {
        requireLayout();
        return root.dispatchMouseScroll(mouseX, mouseY, scrollDelta);
    }

    private void updateHover(double mouseX, double mouseY) {
        if (!Double.isNaN(mouseX) && !Double.isNaN(mouseY)) {
            this.mouseX = mouseX;
            this.mouseY = mouseY;
            hasMousePosition = true;
        }
        UiNode<?> next = Double.isNaN(mouseX) || Double.isNaN(mouseY)
                ? null
                : root.findTopmostHit(mouseX, mouseY);
        if (next == hoveredNode) {
            return;
        }
        if (hoveredNode != null) {
            hoveredNode.updateHovered(false, mouseX, mouseY);
        }
        hoveredNode = next;
        if (hoveredNode != null) {
            hoveredNode.updateHovered(true, mouseX, mouseY);
        }
    }

    private void requireLayout() {
        if (!laidOut) {
            throw new IllegalStateException("Call layout before rendering or dispatching UI input");
        }
    }
}
