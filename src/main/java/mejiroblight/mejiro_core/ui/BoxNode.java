package mejiroblight.mejiro_core.ui;

public final class BoxNode extends UiNode<BoxNode> {
    @Override
    protected BoxNode self() {
        return this;
    }

    @Override
    protected void layoutChildren(LayoutRect content) {
        for (UiNode<?> child : children) {
            int width = child.style().width() < 0 ? content.width() : child.preferredWidth();
            int height = child.style().height() < 0 ? content.height() : child.preferredHeight();
            child.layoutAllocated(content.x(), content.y(), width, height);
        }
    }

    @Override
    protected int measuredContentWidth() {
        return children.stream().mapToInt(UiNode::preferredWidth).max().orElse(0);
    }

    @Override
    protected int measuredContentHeight() {
        return children.stream().mapToInt(UiNode::preferredHeight).max().orElse(0);
    }
}
