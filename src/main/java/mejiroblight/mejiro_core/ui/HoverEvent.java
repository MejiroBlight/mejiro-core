package mejiroblight.mejiro_core.ui;

import java.util.Objects;

public final class HoverEvent {
    private final UiNode<?> target;
    private final double mouseX;
    private final double mouseY;
    private final boolean hovered;
    private UiNode<?> currentTarget;

    HoverEvent(UiNode<?> target, double mouseX, double mouseY, boolean hovered) {
        this.target = Objects.requireNonNull(target, "target");
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.hovered = hovered;
    }

    public UiNode<?> target() {
        return target;
    }

    public UiNode<?> currentTarget() {
        return currentTarget;
    }

    public double mouseX() {
        return mouseX;
    }

    public double mouseY() {
        return mouseY;
    }

    public boolean hovered() {
        return hovered;
    }

    void setCurrentTarget(UiNode<?> currentTarget) {
        this.currentTarget = currentTarget;
    }
}
