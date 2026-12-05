package mejiroblight.mejiro_core.ui;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;

import net.minecraft.client.gui.GuiGraphics;

public final class UiHost {
    private final UiNode<?> root;
    private final Set<UiState<?>> polledStates =
            Collections.newSetFromMap(new IdentityHashMap<>());
    private UiNode<?> hoveredNode;
    private boolean laidOut;
    private boolean layoutDirty = true;
    private boolean hasMousePosition;
    private double mouseX;
    private double mouseY;
    private int layoutX;
    private int layoutY;
    private int layoutWidth;
    private int layoutHeight;
    private boolean disposed;

    public UiHost(UiNode<?> root) {
        this.root = Objects.requireNonNull(root, "root");
        root.attachToHost(this);
    }

    public UiNode<?> root() {
        return root;
    }

    public void layout(int x, int y, int width, int height) {
        layoutX = x;
        layoutY = y;
        layoutWidth = width;
        layoutHeight = height;
        laidOut = true;
        layoutDirty = true;
        ensureLayout();
    }

    void invalidateLayout() {
        layoutDirty = true;
    }

    public void dispose() {
        if (!disposed) {
            root.detachFromHost();
            hoveredNode = null;
            polledStates.clear();
            laidOut = false;
            disposed = true;
        }
    }

    private void ensureLayout() {
        if (!laidOut) {
            throw new IllegalStateException("Call layout before rendering or dispatching UI input");
        }
        if (layoutDirty) {
            root.layout(layoutX, layoutY, layoutWidth, layoutHeight);
            layoutDirty = false;
            if (hasMousePosition) {
                updateHover(mouseX, mouseY);
            }
        }
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        pollReactiveStates();
        ensureLayout();
        updateHover(mouseX, mouseY);
        ensureLayout();
        root.render(graphics, mouseX, mouseY, partialTick);
        UiNode<?> tooltipNode = hoveredNode;
        while (tooltipNode != null && !tooltipNode.shouldRenderTooltip()) {
            tooltipNode = tooltipNode.parent();
        }
        if (tooltipNode != null) {
            tooltipNode.renderHoveredTooltip(graphics, mouseX, mouseY);
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        pollReactiveStates();
        ensureLayout();
        return root.dispatchMouseClick(mouseX, mouseY, button);
    }

    public void mouseMoved(double mouseX, double mouseY) {
        pollReactiveStates();
        ensureLayout();
        updateHover(mouseX, mouseY);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollDelta) {
        pollReactiveStates();
        ensureLayout();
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

    private void pollReactiveStates() {
        if (disposed) {
            return;
        }
        polledStates.clear();
        root.collectReactiveStates(polledStates);
        for (UiState<?> state : polledStates) {
            state.poll();
        }
    }

}
