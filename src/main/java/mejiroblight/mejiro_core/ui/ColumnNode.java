package mejiroblight.mejiro_core.ui;

public final class ColumnNode extends FlexNode<ColumnNode> {
    public ColumnNode() {
        super(false);
    }

    @Override
    protected ColumnNode self() {
        return this;
    }
}
