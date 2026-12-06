package mejiroblight.mejiro_core.ui

internal const val DEFAULT_SCROLLBAR_THICKNESS = 6

enum class Display {
    BLOCK,
    FLEX
}

enum class FlexDirection {
    ROW,
    COLUMN
}

enum class FlexWrap {
    NOWRAP,
    WRAP
}

enum class JustifyContent {
    FLEX_START,
    FLEX_END,
    CENTER,
    SPACE_BETWEEN,
    SPACE_AROUND,
    SPACE_EVENLY
}

enum class AlignItems {
    STRETCH,
    FLEX_START,
    FLEX_END,
    CENTER
}

enum class AlignSelf {
    AUTO,
    STRETCH,
    FLEX_START,
    FLEX_END,
    CENTER
}

enum class Overflow {
    VISIBLE,
    HIDDEN,
    SCROLLABLE
}

enum class ScrollbarPart {
    SLIDER,
    THUMB
}

class UiStyle private constructor(builder: Builder) {
    internal val childrenStyleConfigurer = builder.childrenStyleConfigurerValue
    private val scrollbarSliderStyle = builder.scrollbarSliderStyleValue
    private val scrollbarThumbStyle = builder.scrollbarThumbStyleValue
    private val display = builder.displayValue
    private val flexDirection = builder.flexDirectionValue
    private val flexWrap = builder.flexWrapValue
    private val justifyContent = builder.justifyContentValue
    private val alignItems = builder.alignItemsValue
    private val alignSelf = builder.alignSelfValue
    private val overflowX = builder.overflowXValue
    private val overflowY = builder.overflowYValue
    private val width = builder.widthValue
    private val height = builder.heightValue
    private val minWidth = builder.minWidthValue
    private val maxWidth = builder.maxWidthValue
    private val minHeight = builder.minHeightValue
    private val maxHeight = builder.maxHeightValue
    private val flexBasis = builder.flexBasisValue
    private val marginTop = builder.marginTopValue
    private val marginRight = builder.marginRightValue
    private val marginBottom = builder.marginBottomValue
    private val marginLeft = builder.marginLeftValue
    private val paddingTop = builder.paddingTopValue
    private val paddingRight = builder.paddingRightValue
    private val paddingBottom = builder.paddingBottomValue
    private val paddingLeft = builder.paddingLeftValue
    private val roundedRadius = builder.roundedRadiusValue
    private val gap = builder.gapValue
    private val flexGrow = builder.flexGrowValue
    private val flexShrink = builder.flexShrinkValue
    private val backgroundColor = builder.backgroundColorValue
    private val backgroundColorArgb =
        backgroundColor?.let(::parseColorCode) ?: 0
    private val hasBackgroundColor = builder.hasBackgroundColorValue
    private val hoverBackgroundColor = builder.hoverBackgroundColorValue
    private val hoverBackgroundColorArgb =
        hoverBackgroundColor?.let(::parseColorCode) ?: 0
    private val hasHoverBackgroundColor = builder.hasHoverBackgroundColorValue
    private val borderColor = builder.borderColorValue
    private val borderColorArgb = borderColor?.let(::parseColorCode) ?: 0
    private val hasBorderColor = builder.hasBorderColorValue
    private val borderWidth = builder.borderWidthValue
    private val textColor = builder.textColorValue
    private val textColorArgb = parseColorCode(textColor)
    private val fontSize = builder.fontSizeValue
    private val textShadow = builder.textShadowValue

    internal fun copyTo(builder: Builder) {
        builder.childrenStyleConfigurerValue = childrenStyleConfigurer
        builder.scrollbarSliderStyleValue = scrollbarSliderStyle
        builder.scrollbarThumbStyleValue = scrollbarThumbStyle
        builder.displayValue = display
        builder.flexDirectionValue = flexDirection
        builder.flexWrapValue = flexWrap
        builder.justifyContentValue = justifyContent
        builder.alignItemsValue = alignItems
        builder.alignSelfValue = alignSelf
        builder.overflowXValue = overflowX
        builder.overflowYValue = overflowY
        builder.widthValue = width
        builder.heightValue = height
        builder.minWidthValue = minWidth
        builder.maxWidthValue = maxWidth
        builder.minHeightValue = minHeight
        builder.maxHeightValue = maxHeight
        builder.flexBasisValue = flexBasis
        builder.marginTopValue = marginTop
        builder.marginRightValue = marginRight
        builder.marginBottomValue = marginBottom
        builder.marginLeftValue = marginLeft
        builder.paddingTopValue = paddingTop
        builder.paddingRightValue = paddingRight
        builder.paddingBottomValue = paddingBottom
        builder.paddingLeftValue = paddingLeft
        builder.roundedRadiusValue = roundedRadius
        builder.gapValue = gap
        builder.flexGrowValue = flexGrow
        builder.flexShrinkValue = flexShrink
        builder.backgroundColorValue = backgroundColor
        builder.hasBackgroundColorValue = hasBackgroundColor
        builder.hoverBackgroundColorValue = hoverBackgroundColor
        builder.hasHoverBackgroundColorValue = hasHoverBackgroundColor
        builder.borderColorValue = borderColor
        builder.hasBorderColorValue = hasBorderColor
        builder.borderWidthValue = borderWidth
        builder.textColorValue = textColor
        builder.fontSizeValue = fontSize
        builder.textShadowValue = textShadow
    }

    fun display(): Display = display
    fun flexDirection(): FlexDirection = flexDirection
    fun flexWrap(): FlexWrap = flexWrap
    fun justifyContent(): JustifyContent = justifyContent
    fun alignItems(): AlignItems = alignItems
    fun alignSelf(): AlignSelf = alignSelf
    fun overflowX(): Overflow = overflowX
    fun overflowY(): Overflow = overflowY
    fun width(): Int = width
    fun height(): Int = height
    fun minWidth(): Int = minWidth
    fun maxWidth(): Int = maxWidth
    fun minHeight(): Int = minHeight
    fun maxHeight(): Int = maxHeight
    fun flexBasis(): Int = flexBasis
    fun marginTop(): Int = marginTop
    fun marginRight(): Int = marginRight
    fun marginBottom(): Int = marginBottom
    fun marginLeft(): Int = marginLeft
    fun paddingTop(): Int = paddingTop
    fun paddingRight(): Int = paddingRight
    fun paddingBottom(): Int = paddingBottom
    fun paddingLeft(): Int = paddingLeft
    fun roundedRadius(): Int = roundedRadius
    fun gap(): Int = gap
    fun flexGrow(): Float = flexGrow
    fun flexShrink(): Float = flexShrink
    fun backgroundColor(): String? = backgroundColor
    fun backgroundColorArgb(): Int = backgroundColorArgb
    fun hasBackgroundColor(): Boolean = hasBackgroundColor
    fun hoverBackgroundColor(): String? = hoverBackgroundColor
    fun hoverBackgroundColorArgb(): Int = hoverBackgroundColorArgb
    fun hasHoverBackgroundColor(): Boolean = hasHoverBackgroundColor
    fun borderColor(): String? = borderColor
    fun borderColorArgb(): Int = borderColorArgb
    fun hasBorderColor(): Boolean = hasBorderColor
    fun borderWidth(): Int = borderWidth
    fun textColor(): String = textColor
    fun textColorArgb(): Int = textColorArgb
    fun fontSize(): Int = fontSize
    fun textShadow(): Boolean = textShadow

    internal fun scrollbarStyle(part: ScrollbarPart): UiStyle? =
        when (part) {
            ScrollbarPart.SLIDER -> scrollbarSliderStyle
            ScrollbarPart.THUMB -> scrollbarThumbStyle
        }

    class Builder private constructor() {
        internal var childrenStyleConfigurerValue: java.util.function.Consumer<Builder>? = null
        internal var scrollbarSliderStyleValue: UiStyle? = null
        internal var scrollbarThumbStyleValue: UiStyle? = null
        internal var displayValue = Display.BLOCK
        internal var flexDirectionValue = FlexDirection.COLUMN
        internal var flexWrapValue = FlexWrap.NOWRAP
        internal var justifyContentValue = JustifyContent.FLEX_START
        internal var alignItemsValue = AlignItems.STRETCH
        internal var alignSelfValue = AlignSelf.AUTO
        internal var overflowXValue = Overflow.VISIBLE
        internal var overflowYValue = Overflow.VISIBLE
        internal var widthValue = -1
        internal var heightValue = -1
        internal var minWidthValue = 0
        internal var maxWidthValue = -1
        internal var minHeightValue = 0
        internal var maxHeightValue = -1
        internal var flexBasisValue = -1
        internal var marginTopValue = 0
        internal var marginRightValue = 0
        internal var marginBottomValue = 0
        internal var marginLeftValue = 0
        internal var paddingTopValue = 0
        internal var paddingRightValue = 0
        internal var paddingBottomValue = 0
        internal var paddingLeftValue = 0
        internal var roundedRadiusValue = 0
        internal var gapValue = 0
        internal var flexGrowValue = 0f
        internal var flexShrinkValue = 1f
        internal var backgroundColorValue: String? = null
        internal var hasBackgroundColorValue = false
        internal var hoverBackgroundColorValue: String? = null
        internal var hasHoverBackgroundColorValue = false
        internal var borderColorValue: String? = null
        internal var hasBorderColorValue = false
        internal var borderWidthValue = 0
        internal var textColorValue = "#FFFFFFFF"
        internal var fontSizeValue = 9
        internal var textShadowValue = true

        fun children(style: java.util.function.Consumer<Builder>): Builder {
            childrenStyleConfigurerValue =
                java.util.Objects.requireNonNull(style, "children")
            return this
        }

        fun scrollbar(
            part: ScrollbarPart,
            style: java.util.function.Consumer<Builder>
        ): Builder {
            val checkedPart = java.util.Objects.requireNonNull(part, "part")
            val scrollbarBuilder = UiStyle.builder()
            UiStyle.defaultScrollbarStyle(checkedPart).copyTo(scrollbarBuilder)
            val previousStyle = when (checkedPart) {
                ScrollbarPart.SLIDER -> scrollbarSliderStyleValue
                ScrollbarPart.THUMB -> scrollbarThumbStyleValue
            }
            previousStyle?.copyTo(scrollbarBuilder)
            java.util.Objects.requireNonNull(style, "style").accept(scrollbarBuilder)
            val scrollbarStyle = scrollbarBuilder.build()
            when (checkedPart) {
                ScrollbarPart.SLIDER -> scrollbarSliderStyleValue = scrollbarStyle
                ScrollbarPart.THUMB -> scrollbarThumbStyleValue = scrollbarStyle
            }
            return this
        }

        fun display(display: Display): Builder {
            displayValue = java.util.Objects.requireNonNull(display, "display")
            return this
        }

        fun flexDirection(direction: FlexDirection): Builder {
            flexDirectionValue = java.util.Objects.requireNonNull(direction, "flexDirection")
            return this
        }

        fun flexWrap(wrap: FlexWrap): Builder {
            flexWrapValue = java.util.Objects.requireNonNull(wrap, "flexWrap")
            return this
        }

        fun justifyContent(justify: JustifyContent): Builder {
            justifyContentValue = java.util.Objects.requireNonNull(justify, "justifyContent")
            return this
        }

        fun alignItems(align: AlignItems): Builder {
            alignItemsValue = java.util.Objects.requireNonNull(align, "alignItems")
            return this
        }

        fun alignSelf(align: AlignSelf): Builder {
            alignSelfValue = java.util.Objects.requireNonNull(align, "alignSelf")
            return this
        }

        fun overflow(overflow: Overflow): Builder {
            overflowXValue = java.util.Objects.requireNonNull(overflow, "overflow")
            overflowYValue = overflow
            return this
        }

        fun overflowX(overflow: Overflow): Builder {
            overflowXValue = java.util.Objects.requireNonNull(overflow, "overflowX")
            return this
        }

        fun overflowY(overflow: Overflow): Builder {
            overflowYValue = java.util.Objects.requireNonNull(overflow, "overflowY")
            return this
        }

        fun width(width: Int): Builder {
            widthValue = dimension(width, "width")
            return this
        }

        fun height(height: Int): Builder {
            heightValue = dimension(height, "height")
            return this
        }

        fun minWidth(width: Int): Builder {
            minWidthValue = nonNegative(width, "minimum width")
            return this
        }

        fun maxWidth(width: Int): Builder {
            maxWidthValue = dimension(width, "maximum width")
            return this
        }

        fun minHeight(height: Int): Builder {
            minHeightValue = nonNegative(height, "minimum height")
            return this
        }

        fun maxHeight(height: Int): Builder {
            maxHeightValue = dimension(height, "maximum height")
            return this
        }

        fun flexBasis(basis: Int): Builder {
            flexBasisValue = dimension(basis, "flex basis")
            return this
        }

        fun margin(margin: Int): Builder = margin(margin, margin, margin, margin)

        fun margin(top: Int, right: Int, bottom: Int, left: Int): Builder {
            marginTopValue = nonNegative(top, "top margin")
            marginRightValue = nonNegative(right, "right margin")
            marginBottomValue = nonNegative(bottom, "bottom margin")
            marginLeftValue = nonNegative(left, "left margin")
            return this
        }

        fun padding(padding: Int): Builder = padding(padding, padding, padding, padding)

        fun padding(top: Int, right: Int, bottom: Int, left: Int): Builder {
            paddingTopValue = nonNegative(top, "top padding")
            paddingRightValue = nonNegative(right, "right padding")
            paddingBottomValue = nonNegative(bottom, "bottom padding")
            paddingLeftValue = nonNegative(left, "left padding")
            return this
        }

        fun rounded(): Builder = rounded(DEFAULT_ROUNDED_RADIUS)

        fun rounded(radius: Int): Builder {
            roundedRadiusValue = nonNegative(radius, "rounded radius")
            return this
        }

        fun gap(gap: Int): Builder {
            gapValue = nonNegative(gap, "gap")
            return this
        }

        fun flexGrow(flexGrow: Float): Builder {
            require(flexGrow.isFinite() && flexGrow >= 0f) {
                "flexGrow must be finite and non-negative"
            }
            flexGrowValue = flexGrow
            return this
        }

        fun flexShrink(flexShrink: Float): Builder {
            require(flexShrink.isFinite() && flexShrink >= 0f) {
                "flexShrink must be finite and non-negative"
            }
            flexShrinkValue = flexShrink
            return this
        }

        fun backgroundColor(colorCode: String?): Builder {
            backgroundColorValue = validatedColor(colorCode)
            hasBackgroundColorValue = true
            return this
        }

        fun hoverBackgroundColor(colorCode: String?): Builder {
            hoverBackgroundColorValue = validatedColor(colorCode)
            hasHoverBackgroundColorValue = true
            return this
        }

        fun border(colorCode: String?, width: Int): Builder {
            borderColorValue = validatedColor(colorCode)
            borderWidthValue = nonNegative(width, "border width")
            hasBorderColorValue = width > 0
            return this
        }

        fun textColor(colorCode: String?): Builder {
            textColorValue = validatedColor(colorCode)
            return this
        }

        fun fontSize(fontSize: Int): Builder {
            require(fontSize > 0) { "font size must be positive" }
            fontSizeValue = fontSize
            return this
        }

        fun textShadow(textShadow: Boolean): Builder {
            textShadowValue = textShadow
            return this
        }

        fun build(): UiStyle = UiStyle(this)

        private fun dimension(value: Int, name: String): Int {
            require(value >= -1) { "$name must be -1 (automatic) or non-negative" }
            return value
        }

        private fun nonNegative(value: Int, name: String): Int {
            require(value >= 0) { "$name must be non-negative" }
            return value
        }

        private fun validatedColor(colorCode: String?): String {
            parseColorCode(colorCode)
            return colorCode!!
        }

        companion object {
            private const val DEFAULT_ROUNDED_RADIUS = 4

            internal fun create(): Builder = Builder()
        }
    }

    companion object {
        private val COLOR_PATTERN = Regex("#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})")

        private val DEFAULT_SCROLLBAR_SLIDER_STYLE by lazy {
            builder()
                .width(DEFAULT_SCROLLBAR_THICKNESS)
                .height(DEFAULT_SCROLLBAR_THICKNESS)
                .rounded(DEFAULT_SCROLLBAR_THICKNESS / 2)
                .backgroundColor("#66000000")
                .build()
        }

        private val DEFAULT_SCROLLBAR_THUMB_STYLE by lazy {
            builder()
                .rounded(DEFAULT_SCROLLBAR_THICKNESS / 2)
                .backgroundColor("#FF777777")
                .hoverBackgroundColor("#FFB7B7B7")
                .build()
        }

        @JvmField
        val DEFAULT: UiStyle = builder().build()

        internal fun defaultScrollbarStyle(part: ScrollbarPart): UiStyle =
            when (part) {
                ScrollbarPart.SLIDER -> DEFAULT_SCROLLBAR_SLIDER_STYLE
                ScrollbarPart.THUMB -> DEFAULT_SCROLLBAR_THUMB_STYLE
            }

        @JvmStatic
        fun builder(): Builder = Builder.create()

        private fun parseColorCode(colorCode: String?): Int {
            require(colorCode != null && COLOR_PATTERN.matches(colorCode)) {
                "Color must be a #RRGGBB or #AARRGGBB hex code"
            }
            val value = colorCode.substring(1).toLong(16)
            return if (colorCode.length == 7) {
                (0xFF000000L or value).toInt()
            } else {
                value.toInt()
            }
        }

    }
}
