package mejiroblight.mejiro_core.ui

import java.util.ArrayList
import java.util.Collections
import java.util.Locale
import java.util.Objects
import java.util.function.Consumer
import java.util.function.IntConsumer
import java.util.function.IntSupplier
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import org.lwjgl.glfw.GLFW

class SelectBoxNode(
    options: List<Component>,
    private val selectedIndex: IntSupplier,
    private val onSelected: IntConsumer
) : UiNode<SelectBoxNode>() {
    private val options: List<Component>
    private var expanded = false
    private var highlightedIndex = 0
    private var defaultControlStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var defaultLabelStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var defaultOptionStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var defaultArrowStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var controlStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var labelStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var optionStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var arrowStyleConfigurer: Consumer<UiStyle.Builder>? = null

    init {
        Objects.requireNonNull(options, "options")
        require(options.isNotEmpty()) { "Select box requires at least one option" }
        val checkedOptions = ArrayList<Component>(options.size)
        options.forEach { option ->
            checkedOptions.add(Objects.requireNonNull(option, "options contains null"))
        }
        this.options = Collections.unmodifiableList(checkedOptions)
        Objects.requireNonNull(selectedIndex, "selectedIndex")
        Objects.requireNonNull(onSelected, "onSelected")
        highlightedIndex = currentIndex()
    }

    override fun self(): SelectBoxNode = this

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int = maxOf(
        DEFAULT_WIDTH,
        options.maxOf {
            (font().width(it) * textScale(labelStyle())).toInt() +
                HORIZONTAL_PADDING * 2 + ARROW_WIDTH
        }
    )

    override fun measuredContentHeight(): Int =
        controlHeight() + if (expanded) options.size * optionHeight() else 0

    fun controlStyle(style: Consumer<UiStyle.Builder>): SelectBoxNode {
        controlStyleConfigurer = Objects.requireNonNull(style, "controlStyle")
        invalidateLayout()
        return this
    }

    fun labelStyle(style: Consumer<UiStyle.Builder>): SelectBoxNode {
        labelStyleConfigurer = Objects.requireNonNull(style, "labelStyle")
        invalidateLayout()
        return this
    }

    fun optionStyle(style: Consumer<UiStyle.Builder>): SelectBoxNode {
        optionStyleConfigurer = Objects.requireNonNull(style, "optionStyle")
        invalidateLayout()
        return this
    }

    fun arrowStyle(style: Consumer<UiStyle.Builder>): SelectBoxNode {
        arrowStyleConfigurer = Objects.requireNonNull(style, "arrowStyle")
        invalidateLayout()
        return this
    }

    internal fun defaultPartStyles(
        controlStyle: Consumer<UiStyle.Builder>,
        labelStyle: Consumer<UiStyle.Builder>,
        optionStyle: Consumer<UiStyle.Builder>,
        arrowStyle: Consumer<UiStyle.Builder>
    ): SelectBoxNode {
        defaultControlStyleConfigurer = Objects.requireNonNull(controlStyle, "controlStyle")
        defaultLabelStyleConfigurer = Objects.requireNonNull(labelStyle, "labelStyle")
        defaultOptionStyleConfigurer = Objects.requireNonNull(optionStyle, "optionStyle")
        defaultArrowStyleConfigurer = Objects.requireNonNull(arrowStyle, "arrowStyle")
        invalidateLayout()
        return this
    }

    override fun acceptsKeyboardInput(): Boolean = true

    override fun onKeyboardFocusChanged(focused: Boolean) {
        if (focused) return
        if (expanded) {
            expanded = false
            invalidateLayout()
        }
    }

    override fun dispatchAuxiliaryMouseClick(
        mouseX: Double,
        mouseY: Double,
        button: Int
    ): Boolean {
        if (!isVisible() || !isEnabled() || button != GLFW.GLFW_MOUSE_BUTTON_LEFT ||
            !bounds().contains(mouseX, mouseY)
        ) {
            return false
        }
        val relativeY = mouseY - bounds().y()
        if (relativeY < controlHeight()) {
            if (expanded) {
                close()
            } else {
                highlightedIndex = currentIndex()
                expanded = true
                invalidateLayout()
            }
        } else if (expanded) {
            val optionHeight = optionHeight()
            if (optionHeight <= 0) return true
            val optionIndex = ((relativeY - controlHeight()) / optionHeight).toInt()
            if (optionIndex in options.indices) select(optionIndex)
        }
        return true
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (!isKeyboardFocused()) return false
        when (keyCode) {
            GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_RIGHT -> {
                if (!expanded) {
                    highlightedIndex = currentIndex()
                    expanded = true
                    invalidateLayout()
                } else {
                    highlightedIndex = (highlightedIndex + 1).coerceAtMost(options.lastIndex)
                }
            }
            GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_LEFT -> {
                if (!expanded) {
                    highlightedIndex = currentIndex()
                    expanded = true
                    invalidateLayout()
                } else {
                    highlightedIndex = (highlightedIndex - 1).coerceAtLeast(0)
                }
            }
            GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE ->
                if (expanded) select(highlightedIndex) else {
                    highlightedIndex = currentIndex()
                    expanded = true
                    invalidateLayout()
                }
            GLFW.GLFW_KEY_ESCAPE -> {
                if (!expanded) return false
                close()
            }
            else -> return false
        }
        return true
    }

    override fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val font = font()
        val bounds = bounds()
        val left = bounds.x()
        val top = bounds.y()
        val width = bounds.width()
        val controlHeight = controlHeight()
        val controlStyle = controlStyle()
        val isControlHovered =
            mouseX >= left && mouseX < left + width &&
                mouseY >= top && mouseY < top + controlHeight
        renderStyledBackground(
            graphics,
            LayoutRect(left, top, width, controlHeight),
            controlStyle,
            isControlHovered
        )

        val currentIndex = currentIndex()
        val labelStyle = labelStyle()
        drawOption(
            graphics,
            font,
            options[currentIndex],
            left + HORIZONTAL_PADDING,
            top,
            width - HORIZONTAL_PADDING * 2 - ARROW_WIDTH,
            controlHeight,
            labelStyle
        )
        val arrowColor = arrowStyle().backgroundColorArgb()
        val arrowX = left + width - ARROW_WIDTH
        val arrowY = top + controlHeight / 2
        graphics.fill(arrowX + 5, arrowY - 1, arrowX + 8, arrowY + 1, arrowColor)
        graphics.fill(arrowX + 6, arrowY, arrowX + 7, arrowY + 2, arrowColor)

        if (!expanded) return
        val optionHeight = optionHeight()
        val optionStyle = optionStyle()
        for (index in options.indices) {
            val optionTop = top + controlHeight + index * optionHeight
            if (optionTop + optionHeight > top + bounds.height()) break
            val isHoveredOption =
                mouseX >= left && mouseX < left + width &&
                    mouseY >= optionTop && mouseY < optionTop + optionHeight
            val background = when {
                index == highlightedIndex || isHoveredOption ->
                    if (optionStyle.hasHoverBackgroundColor()) {
                        optionStyle.hoverBackgroundColorArgb()
                    } else if (index == highlightedIndex) {
                        HIGHLIGHT_COLOR
                    } else {
                        HOVER_COLOR
                    }
                else -> optionStyle.backgroundColorArgb()
            }
            renderStyledBackground(
                graphics,
                LayoutRect(left, optionTop, width, optionHeight),
                withBackground(optionStyle, background),
                false
            )
            drawOption(
                graphics,
                font,
                options[index],
                left + HORIZONTAL_PADDING,
                optionTop,
                width - HORIZONTAL_PADDING * 2,
                optionHeight,
                labelStyle
            )
        }
    }

    private fun drawOption(
        graphics: GuiGraphics,
        font: Font,
        option: Component,
        x: Int,
        y: Int,
        availableWidth: Int,
        height: Int,
        style: UiStyle
    ) {
        val scale = textScale(style)
        graphics.enableScissor(x, y, x + maxOf(0, availableWidth), y + height)
        try {
            graphics.pose().pushPose()
            graphics.pose().translate(
                x.toDouble(),
                (y + (height - font.lineHeight * scale) / 2f).toDouble(),
                0.0
            )
            graphics.pose().scale(scale, scale, 1f)
            try {
                graphics.drawString(
                    font,
                    option.visualOrderText,
                    0f,
                    0f,
                    style.textColorArgb(),
                    style.textShadow()
                )
            } finally {
                graphics.pose().popPose()
            }
        } finally {
            graphics.disableScissor()
        }
    }

    private fun controlStyle(): UiStyle =
        partStyle(
            defaultControlStyleConfigurer,
            controlStyleConfigurer,
            CONTROL_HEIGHT,
            CONTROL_COLOR
        )

    private fun optionStyle(): UiStyle =
        partStyle(
            defaultOptionStyleConfigurer,
            optionStyleConfigurer,
            OPTION_HEIGHT,
            OPTION_COLOR
        )

    private fun arrowStyle(): UiStyle {
        val builder = UiStyle.builder().backgroundColor(colorCode(ARROW_COLOR))
        defaultArrowStyleConfigurer?.accept(builder)
        arrowStyleConfigurer?.accept(builder)
        return builder.build()
    }

    private fun labelStyle(): UiStyle =
        innerStyle(defaultLabelStyleConfigurer, labelStyleConfigurer)

    private fun partStyle(
        defaults: Consumer<UiStyle.Builder>?,
        configure: Consumer<UiStyle.Builder>?,
        defaultHeight: Int,
        defaultBackground: Int
    ): UiStyle {
        val builder = UiStyle.builder()
            .height(defaultHeight)
            .backgroundColor(colorCode(defaultBackground))
            .border(colorCode(BORDER_COLOR), 1)
        defaults?.accept(builder)
        configure?.accept(builder)
        return builder.build()
    }

    private fun withBackground(style: UiStyle, color: Int): UiStyle {
        val builder = UiStyle.builder()
        style.copyTo(builder)
        builder.backgroundColor(colorCode(color))
        return builder.build()
    }

    private fun colorCode(argb: Int): String =
        String.format(Locale.ROOT, "#%08X", argb)

    private fun controlHeight(): Int = dimensionOrDefault(controlStyle().height(), CONTROL_HEIGHT)

    private fun optionHeight(): Int = dimensionOrDefault(optionStyle().height(), OPTION_HEIGHT)

    private fun dimensionOrDefault(value: Int, default: Int): Int =
        if (value >= 0) value else default

    private fun textScale(style: UiStyle): Float = style.fontSize() / 9f

    private fun currentIndex(): Int {
        val index = selectedIndex.asInt
        require(index in options.indices) {
            "Select box selected index $index is outside the options list"
        }
        return index
    }

    private fun select(index: Int) {
        require(index in options.indices) { "Select box option index is out of range" }
        val changed = currentIndex() != index
        close()
        if (changed) onSelected.accept(index)
    }

    private fun close() {
        if (!expanded) return
        expanded = false
        invalidateLayout()
    }

    private companion object {
        const val DEFAULT_WIDTH = 120
        const val CONTROL_HEIGHT = 20
        const val OPTION_HEIGHT = 18
        const val HORIZONTAL_PADDING = 5
        const val ARROW_WIDTH = 18
        const val CONTROL_COLOR = 0xFF292929.toInt()
        const val OPTION_COLOR = 0xFF202020.toInt()
        const val HOVER_COLOR = 0xFF383838.toInt()
        const val HIGHLIGHT_COLOR = 0xFF454545.toInt()
        const val BORDER_COLOR = 0xFF777777.toInt()
        const val ARROW_COLOR = 0xFFE0E0E0.toInt()

        fun font(): Font = Minecraft.getInstance().font
    }
}
