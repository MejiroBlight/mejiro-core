package mejiroblight.mejiro_core.ui;

import java.util.Objects;

public final class ClickEvent {
    private final UiNode<?> target;
    private final double mouseX;
    private final double mouseY;
    private final int button;
    private UiNode<?> currentTarget;
    private boolean propagationStopped;

    ClickEvent(UiNode<?> target, double mouseX, double mouseY, int button) {
        this.target = Objects.requireNonNull(target, "target");
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.button = button;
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

    public int button() {
        return button;
    }

    public void stopPropagation() {
        propagationStopped = true;
    }

    boolean propagationStopped() {
        return propagationStopped;
    }

    void setCurrentTarget(UiNode<?> currentTarget) {
        this.currentTarget = currentTarget;
    }
}
