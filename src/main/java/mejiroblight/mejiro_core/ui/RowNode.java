package mejiroblight.mejiro_core.ui;

public final class RowNode extends FlexNode<RowNode> {
    public RowNode() {
        super(true);
    }

    @Override
    protected RowNode self() {
        return this;
    }
}
