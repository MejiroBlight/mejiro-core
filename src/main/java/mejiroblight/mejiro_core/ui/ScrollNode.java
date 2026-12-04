package mejiroblight.mejiro_core.ui;

import net.minecraft.client.gui.GuiGraphics;

public final class ScrollNode extends UiNode<ScrollNode> {
    private int scrollOffset;
    private int contentHeight;
    private int scrollStep = 20;
    private LayoutRect contentBounds = new LayoutRect(0, 0, 0, 0);

    @Override
    protected ScrollNode self() {
        return this;
    }

    @Override
    protected void layoutChildren(LayoutRect content) {
        contentBounds = content;
        contentHeight = children.stream().mapToInt(UiNode::preferredHeight).sum()
                + style().gap() * Math.max(0, children.size() - 1);
        scrollOffset = Math.min(scrollOffset, maxScroll(content.height()));

        int cursorY = content.y() - scrollOffset;
        for (UiNode<?> child : children) {
            int childHeight = child.preferredHeight();
            int childWidth = child.style().width() < 0 ? content.width() : child.preferredWidth();
            child.layoutAllocated(content.x(), cursorY, childWidth, childHeight);
            cursorY += childHeight + style().gap();
        }
    }

    @Override
    protected int measuredContentWidth() {
        return children.stream().mapToInt(UiNode::preferredWidth).max().orElse(0);
    }

    @Override
    protected int measuredContentHeight() {
        return contentHeight;
    }

    @Override
    protected void renderChildren(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        LayoutRect clip = bounds().inset(
                style().paddingTop(),
                style().paddingRight(),
                style().paddingBottom(),
                style().paddingLeft());
        graphics.enableScissor(clip.x(), clip.y(), clip.x() + clip.width(), clip.y() + clip.height());
        try {
            super.renderChildren(graphics, mouseX, mouseY, partialTick);
        } finally {
            graphics.disableScissor();
        }
    }

    @Override
    public boolean dispatchMouseScroll(double mouseX, double mouseY, double scrollDelta) {
        if (!isVisible() || !isEnabled() || !bounds().contains(mouseX, mouseY)) {
            return false;
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            if (children.get(i).dispatchMouseScroll(mouseX, mouseY, scrollDelta)) {
                return true;
            }
        }
        int nextOffset = Math.max(
                0, Math.min(maxScroll(), scrollOffset - (int) Math.signum(scrollDelta) * scrollStep));
        if (nextOffset == scrollOffset) {
            return false;
        }
        scrollOffset = nextOffset;
        layoutChildren(contentBounds);
        return true;
    }

    public int scrollOffset() {
        return scrollOffset;
    }

    public ScrollNode scrollStep(int scrollStep) {
        if (scrollStep <= 0) {
            throw new IllegalArgumentException("scrollStep must be positive");
        }
        this.scrollStep = scrollStep;
        return this;
    }

    public ScrollNode scrollTo(int offset) {
        scrollOffset = Math.max(0, Math.min(maxScroll(), offset));
        layoutChildren(contentBounds);
        return this;
    }

    private int maxScroll() {
        return maxScroll(bounds().height()
                - style().paddingTop() - style().paddingBottom());
    }

    private int maxScroll(int viewportHeight) {
        return Math.max(0, contentHeight - viewportHeight);
    }
}
