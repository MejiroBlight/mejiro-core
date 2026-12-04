package mejiroblight.mejiro_core.ui;

public final class UiStyle {
    public static final UiStyle DEFAULT = builder().build();

    private final int width;
    private final int height;
    private final int marginTop;
    private final int marginRight;
    private final int marginBottom;
    private final int marginLeft;
    private final int paddingTop;
    private final int paddingRight;
    private final int paddingBottom;
    private final int paddingLeft;
    private final int gap;
    private final float flexGrow;
    private final int backgroundColor;
    private final boolean hasBackgroundColor;
    private final int hoverBackgroundColor;
    private final boolean hasHoverBackgroundColor;
    private final int borderColor;
    private final boolean hasBorderColor;
    private final int borderWidth;
    private final int textColor;
    private final int fontSize;
    private final boolean textShadow;

    private UiStyle(Builder builder) {
        width = builder.width;
        height = builder.height;
        marginTop = builder.marginTop;
        marginRight = builder.marginRight;
        marginBottom = builder.marginBottom;
        marginLeft = builder.marginLeft;
        paddingTop = builder.paddingTop;
        paddingRight = builder.paddingRight;
        paddingBottom = builder.paddingBottom;
        paddingLeft = builder.paddingLeft;
        gap = builder.gap;
        flexGrow = builder.flexGrow;
        backgroundColor = builder.backgroundColor;
        hasBackgroundColor = builder.hasBackgroundColor;
        hoverBackgroundColor = builder.hoverBackgroundColor;
        hasHoverBackgroundColor = builder.hasHoverBackgroundColor;
        borderColor = builder.borderColor;
        hasBorderColor = builder.hasBorderColor;
        borderWidth = builder.borderWidth;
        textColor = builder.textColor;
        fontSize = builder.fontSize;
        textShadow = builder.textShadow;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int marginTop() {
        return marginTop;
    }

    public int marginRight() {
        return marginRight;
    }

    public int marginBottom() {
        return marginBottom;
    }

    public int marginLeft() {
        return marginLeft;
    }

    public int paddingTop() {
        return paddingTop;
    }

    public int paddingRight() {
        return paddingRight;
    }

    public int paddingBottom() {
        return paddingBottom;
    }

    public int paddingLeft() {
        return paddingLeft;
    }

    public int gap() {
        return gap;
    }

    public float flexGrow() {
        return flexGrow;
    }

    public int backgroundColor() {
        return backgroundColor;
    }

    public boolean hasBackgroundColor() {
        return hasBackgroundColor;
    }

    public int hoverBackgroundColor() {
        return hoverBackgroundColor;
    }

    public boolean hasHoverBackgroundColor() {
        return hasHoverBackgroundColor;
    }

    public int borderColor() {
        return borderColor;
    }

    public boolean hasBorderColor() {
        return hasBorderColor;
    }

    public int borderWidth() {
        return borderWidth;
    }

    public int textColor() {
        return textColor;
    }

    public int fontSize() {
        return fontSize;
    }

    public boolean textShadow() {
        return textShadow;
    }

    public static final class Builder {
        private int width = -1;
        private int height = -1;
        private int marginTop;
        private int marginRight;
        private int marginBottom;
        private int marginLeft;
        private int paddingTop;
        private int paddingRight;
        private int paddingBottom;
        private int paddingLeft;
        private int gap;
        private float flexGrow;
        private int backgroundColor;
        private boolean hasBackgroundColor;
        private int hoverBackgroundColor;
        private boolean hasHoverBackgroundColor;
        private int borderColor;
        private boolean hasBorderColor;
        private int borderWidth;
        private int textColor = 0xFFFFFFFF;
        private int fontSize = 9;
        private boolean textShadow = true;

        private Builder() {
        }

        public Builder width(int width) {
            this.width = dimension(width, "width");
            return this;
        }

        public Builder height(int height) {
            this.height = dimension(height, "height");
            return this;
        }

        public Builder margin(int margin) {
            return margin(margin, margin, margin, margin);
        }

        public Builder margin(int top, int right, int bottom, int left) {
            marginTop = nonNegative(top, "top margin");
            marginRight = nonNegative(right, "right margin");
            marginBottom = nonNegative(bottom, "bottom margin");
            marginLeft = nonNegative(left, "left margin");
            return this;
        }

        public Builder padding(int padding) {
            return padding(padding, padding, padding, padding);
        }

        public Builder padding(int top, int right, int bottom, int left) {
            paddingTop = nonNegative(top, "top padding");
            paddingRight = nonNegative(right, "right padding");
            paddingBottom = nonNegative(bottom, "bottom padding");
            paddingLeft = nonNegative(left, "left padding");
            return this;
        }

        public Builder gap(int gap) {
            this.gap = nonNegative(gap, "gap");
            return this;
        }

        public Builder flexGrow(float flexGrow) {
            if (!Float.isFinite(flexGrow) || flexGrow < 0.0F) {
                throw new IllegalArgumentException("flexGrow must be finite and non-negative");
            }
            this.flexGrow = flexGrow;
            return this;
        }

        public Builder backgroundColor(int color) {
            backgroundColor = color;
            hasBackgroundColor = true;
            return this;
        }

        public Builder hoverBackgroundColor(int color) {
            hoverBackgroundColor = color;
            hasHoverBackgroundColor = true;
            return this;
        }

        public Builder border(int color, int width) {
            borderColor = color;
            borderWidth = nonNegative(width, "border width");
            hasBorderColor = width > 0;
            return this;
        }

        public Builder textColor(int color) {
            textColor = color;
            return this;
        }

        public Builder fontSize(int fontSize) {
            if (fontSize <= 0) {
                throw new IllegalArgumentException("font size must be positive");
            }
            this.fontSize = fontSize;
            return this;
        }

        public Builder textShadow(boolean textShadow) {
            this.textShadow = textShadow;
            return this;
        }

        public UiStyle build() {
            return new UiStyle(this);
        }

        private static int dimension(int value, String name) {
            if (value < -1) {
                throw new IllegalArgumentException(name + " must be -1 (automatic) or non-negative");
            }
            return value;
        }

        private static int nonNegative(int value, String name) {
            if (value < 0) {
                throw new IllegalArgumentException(name + " must be non-negative");
            }
            return value;
        }
    }
}
