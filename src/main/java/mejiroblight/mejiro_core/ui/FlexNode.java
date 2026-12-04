package mejiroblight.mejiro_core.ui;

abstract class FlexNode<N extends FlexNode<N>> extends UiNode<N> {
    private final boolean horizontal;

    FlexNode(boolean horizontal) {
        this.horizontal = horizontal;
    }

    @Override
    protected final void layoutChildren(LayoutRect content) {
        int count = children.size();
        if (count == 0) {
            return;
        }

        int gap = style().gap();
        int availableMain = Math.max(
                0,
                (horizontal ? content.width() : content.height()) - gap * (count - 1));
        int[] mainSizes = new int[count];
        int mainTotal = 0;
        float totalGrow = 0.0F;
        for (int i = 0; i < count; i++) {
            UiNode<?> child = children.get(i);
            int preferred = horizontal ? child.preferredWidth() : child.preferredHeight();
            mainSizes[i] = Math.max(0, preferred);
            mainTotal += mainSizes[i];
            totalGrow += child.style().flexGrow();
        }

        int extra = Math.max(0, availableMain - mainTotal);
        if (extra > 0 && totalGrow > 0.0F) {
            int remaining = extra;
            float remainingGrow = totalGrow;
            for (int i = 0; i < count; i++) {
                float grow = children.get(i).style().flexGrow();
                if (grow <= 0.0F) {
                    continue;
                }
                int share = Math.min(remaining, Math.round(remaining * grow / remainingGrow));
                mainSizes[i] += share;
                remaining -= share;
                remainingGrow -= grow;
            }
        }

        int cursor = horizontal ? content.x() : content.y();
        for (int i = 0; i < count; i++) {
            UiNode<?> child = children.get(i);
            int crossSize = horizontal
                    ? (child.style().height() < 0 ? content.height() : child.preferredHeight())
                    : (child.style().width() < 0 ? content.width() : child.preferredWidth());
            if (horizontal) {
                child.layoutAllocated(cursor, content.y(), mainSizes[i], crossSize);
            } else {
                child.layoutAllocated(content.x(), cursor, crossSize, mainSizes[i]);
            }
            cursor += mainSizes[i] + gap;
        }
    }

    @Override
    protected final int measuredContentWidth() {
        if (!horizontal) {
            return children.stream().mapToInt(UiNode::preferredWidth).max().orElse(0);
        }
        return children.stream().mapToInt(UiNode::preferredWidth).sum()
                + style().gap() * Math.max(0, children.size() - 1);
    }

    @Override
    protected final int measuredContentHeight() {
        if (horizontal) {
            return children.stream().mapToInt(UiNode::preferredHeight).max().orElse(0);
        }
        return children.stream().mapToInt(UiNode::preferredHeight).sum()
                + style().gap() * Math.max(0, children.size() - 1);
    }
}
