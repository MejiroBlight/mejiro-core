package mejiroblight.mejiro_core.ui

import java.util.ArrayList
import java.util.Collections
import java.util.Objects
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
        options.maxOf { font().width(it) + HORIZONTAL_PADDING * 2 + ARROW_WIDTH }
    )

    override fun measuredContentHeight(): Int =
        CONTROL_HEIGHT + if (expanded) options.size * OPTION_HEIGHT else 0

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
        if (relativeY < CONTROL_HEIGHT) {
            if (expanded) {
                close()
            } else {
                highlightedIndex = currentIndex()
                expanded = true
                invalidateLayout()
            }
        } else if (expanded) {
            val optionIndex = ((relativeY - CONTROL_HEIGHT) / OPTION_HEIGHT).toInt()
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
        graphics.fill(left, top, left + width, top + CONTROL_HEIGHT, CONTROL_COLOR)
        drawBorder(graphics, left, top, width, CONTROL_HEIGHT)

        val currentIndex = currentIndex()
        drawOption(
            graphics,
            font,
            options[currentIndex],
            left + HORIZONTAL_PADDING,
            top,
            width - HORIZONTAL_PADDING * 2 - ARROW_WIDTH,
            CONTROL_HEIGHT,
            style().textColorArgb()
        )
        val arrowX = left + width - ARROW_WIDTH
        val arrowY = top + CONTROL_HEIGHT / 2
        graphics.fill(arrowX + 5, arrowY - 1, arrowX + 8, arrowY + 1, ARROW_COLOR)
        graphics.fill(arrowX + 6, arrowY, arrowX + 7, arrowY + 2, ARROW_COLOR)

        if (!expanded) return
        for (index in options.indices) {
            val optionTop = top + CONTROL_HEIGHT + index * OPTION_HEIGHT
            if (optionTop + OPTION_HEIGHT > top + bounds.height()) break
            val isHoveredOption =
                mouseX >= left && mouseX < left + width &&
                    mouseY >= optionTop && mouseY < optionTop + OPTION_HEIGHT
            val background = when {
                index == highlightedIndex -> HIGHLIGHT_COLOR
                isHoveredOption -> HOVER_COLOR
                else -> OPTION_COLOR
            }
            graphics.fill(
                left,
                optionTop,
                left + width,
                optionTop + OPTION_HEIGHT,
                background
            )
            drawBorder(graphics, left, optionTop, width, OPTION_HEIGHT)
            drawOption(
                graphics,
                font,
                options[index],
                left + HORIZONTAL_PADDING,
                optionTop,
                width - HORIZONTAL_PADDING * 2,
                OPTION_HEIGHT,
                style().textColorArgb()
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
        color: Int
    ) {
        graphics.enableScissor(x, y, x + maxOf(0, availableWidth), y + height)
        try {
            graphics.drawString(
                font,
                option.visualOrderText,
                x,
                y + (height - font.lineHeight) / 2,
                color,
                style().textShadow()
            )
        } finally {
            graphics.disableScissor()
        }
    }

    private fun drawBorder(graphics: GuiGraphics, x: Int, y: Int, width: Int, height: Int) {
        graphics.fill(x, y, x + width, y + 1, BORDER_COLOR)
        graphics.fill(x, y + height - 1, x + width, y + height, BORDER_COLOR)
        graphics.fill(x, y, x + 1, y + height, BORDER_COLOR)
        graphics.fill(x + width - 1, y, x + width, y + height, BORDER_COLOR)
    }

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
