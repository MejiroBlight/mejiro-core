package mejiroblight.mejiro_core.ui;

import java.util.Objects;
import java.util.function.Supplier;

public final class ConditionalNode extends UiNode<ConditionalNode> {
    private final ReactiveValue<Boolean> condition;
    private final Supplier<? extends UiNode<?>> whenTrue;
    private final Supplier<? extends UiNode<?>> whenFalse;
    private boolean branchInitialized;
    private boolean displayedCondition;

    public ConditionalNode(
            StateGetter<Boolean> condition,
            Supplier<? extends UiNode<?>> whenTrue,
            Supplier<? extends UiNode<?>> whenFalse) {
        this.condition = bindState(
                Objects.requireNonNull(condition, "condition"),
                this::updateBranch);
        this.whenTrue = Objects.requireNonNull(whenTrue, "whenTrue");
        this.whenFalse = whenFalse;
        updateBranch(this.condition.get());
    }

    @Override
    protected ConditionalNode self() {
        return this;
    }

    private void updateBranch(Boolean value) {
        boolean nextCondition = Boolean.TRUE.equals(
                Objects.requireNonNull(value, "condition getter returned null"));
        if (branchInitialized && displayedCondition == nextCondition) {
            return;
        }

        Supplier<? extends UiNode<?>> branch = nextCondition ? whenTrue : whenFalse;
        UiNode<?> nextNode = branch == null
                ? null
                : Objects.requireNonNull(branch.get(), "conditional branch returned null");
        children(nextNode == null ? new UiNode<?>[0] : new UiNode<?>[] {nextNode});
        displayedCondition = nextCondition;
        branchInitialized = true;
    }

    @Override
    protected void layoutChildren(LayoutRect content) {
        for (UiNode<?> child : children) {
            child.layoutAllocated(content.x(), content.y(), content.width(), content.height());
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
