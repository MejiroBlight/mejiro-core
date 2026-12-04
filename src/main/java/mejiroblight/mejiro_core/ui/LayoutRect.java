package mejiroblight.mejiro_core.ui;

public record LayoutRect(int x, int y, int width, int height) {
    public LayoutRect {
        width = Math.max(0, width);
        height = Math.max(0, height);
    }

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public LayoutRect inset(int top, int right, int bottom, int left) {
        int boundedLeft = Math.min(Math.max(0, left), width);
        int boundedTop = Math.min(Math.max(0, top), height);
        int boundedRight = Math.min(Math.max(0, right), width - boundedLeft);
        int boundedBottom = Math.min(Math.max(0, bottom), height - boundedTop);
        return new LayoutRect(
                x + boundedLeft,
                y + boundedTop,
                width - boundedLeft - boundedRight,
                height - boundedTop - boundedBottom);
    }
}
