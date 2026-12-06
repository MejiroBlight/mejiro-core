package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.Consumer
import java.util.function.Supplier
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import org.lwjgl.glfw.GLFW
import kotlin.math.roundToInt

class TextFieldNode(
    private val value: Supplier<String>,
    private val onChanged: Consumer<String>,
    private val placeholder: Component
) : UiNode<TextFieldNode>() {
    private var textValue = ""
    private var cursorPosition = 0
    private var selectionAnchor = 0
    private var scrollOffset = 0
    private var preparedForFocus = false
    private var defaultTextStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var defaultPlaceholderStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var textStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var placeholderStyleConfigurer: Consumer<UiStyle.Builder>? = null

    init {
        Objects.requireNonNull(value, "value")
        Objects.requireNonNull(onChanged, "onChanged")
        Objects.requireNonNull(placeholder, "placeholder")
    }

    override fun self(): TextFieldNode = this

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int = DEFAULT_WIDTH

    override fun measuredContentHeight(): Int = DEFAULT_HEIGHT

    fun textStyle(style: Consumer<UiStyle.Builder>): TextFieldNode {
        textStyleConfigurer = Objects.requireNonNull(style, "textStyle")
        invalidateLayout()
        return this
    }

    fun placeholderStyle(style: Consumer<UiStyle.Builder>): TextFieldNode {
        placeholderStyleConfigurer = Objects.requireNonNull(style, "placeholderStyle")
        invalidateLayout()
        return this
    }

    internal fun defaultPartStyles(
        textStyle: Consumer<UiStyle.Builder>,
        placeholderStyle: Consumer<UiStyle.Builder>
    ): TextFieldNode {
        defaultTextStyleConfigurer = Objects.requireNonNull(textStyle, "textStyle")
        defaultPlaceholderStyleConfigurer = Objects.requireNonNull(placeholderStyle, "placeholderStyle")
        invalidateLayout()
        return this
    }

    override fun acceptsKeyboardInput(): Boolean = true

    override fun onKeyboardFocusChanged(focused: Boolean) {
        if (!focused) return
        if (!preparedForFocus) {
            textValue = currentValue()
            cursorPosition = textValue.length
            selectionAnchor = cursorPosition
        }
        preparedForFocus = false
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
        if (!isKeyboardFocused()) {
            textValue = currentValue()
            cursorPosition = textValue.length
            selectionAnchor = cursorPosition
        }
        moveCursorTo(mouseX)
        preparedForFocus = true
        return true
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (!isKeyboardFocused()) return false
        val controlDown = modifiers and GLFW.GLFW_MOD_CONTROL != 0
        val shiftDown = modifiers and GLFW.GLFW_MOD_SHIFT != 0
        when (keyCode) {
            GLFW.GLFW_KEY_LEFT -> moveCursor(
                if (controlDown) previousWordBoundary(cursorPosition)
                else previousCharacterBoundary(cursorPosition),
                shiftDown
            )
            GLFW.GLFW_KEY_RIGHT -> moveCursor(
                if (controlDown) nextWordBoundary(cursorPosition)
                else nextCharacterBoundary(cursorPosition),
                shiftDown
            )
            GLFW.GLFW_KEY_HOME -> moveCursor(0, shiftDown)
            GLFW.GLFW_KEY_END -> moveCursor(textValue.length, shiftDown)
            GLFW.GLFW_KEY_BACKSPACE -> {
                if (!deleteSelection()) {
                    val start = previousCharacterBoundary(cursorPosition)
                    if (start != cursorPosition) replaceRange(start, cursorPosition, "")
                }
            }
            GLFW.GLFW_KEY_DELETE -> {
                if (!deleteSelection()) {
                    val end = nextCharacterBoundary(cursorPosition)
                    if (end != cursorPosition) replaceRange(cursorPosition, end, "")
                }
            }
            GLFW.GLFW_KEY_A -> if (controlDown) {
                selectionAnchor = 0
                cursorPosition = textValue.length
            } else return false
            GLFW.GLFW_KEY_C -> if (controlDown) {
                copySelection()
            } else return false
            GLFW.GLFW_KEY_X -> if (controlDown) {
                copySelection()
                deleteSelection()
            } else return false
            GLFW.GLFW_KEY_V -> if (controlDown) {
                pasteClipboard()
            } else return false
            GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> return true
            else -> return false
        }
        return true
    }

    override fun charTyped(codePoint: Char, modifiers: Int): Boolean {
        if (!isKeyboardFocused() || Character.isISOControl(codePoint) ||
            modifiers and (GLFW.GLFW_MOD_CONTROL or GLFW.GLFW_MOD_ALT) != 0
        ) {
            return false
        }
        replaceSelection(codePoint.toString())
        return true
    }

    override fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val fieldBounds = bounds()
        val font = Minecraft.getInstance().font
        val textStyle = textStyle()
        val scale = textScale(textStyle)
        val left = fieldBounds.x()
        val top = fieldBounds.y()
        val width = fieldBounds.width()
        val height = fieldBounds.height()
        val borderColor = if (isKeyboardFocused()) FOCUSED_BORDER_COLOR else BORDER_COLOR
        if (!style().hasBackgroundColor()) {
            graphics.fill(left, top, left + width, top + height, BACKGROUND_COLOR)
        }
        if (!style().hasBorderColor()) {
            graphics.fill(left, top, left + width, top + 1, borderColor)
            graphics.fill(left, top + height - 1, left + width, top + height, borderColor)
            graphics.fill(left, top, left + 1, top + height, borderColor)
            graphics.fill(left + width - 1, top, left + width, top + height, borderColor)
        }

        val text = if (isKeyboardFocused()) textValue else currentValue()
        val contentX = left + HORIZONTAL_PADDING
        val contentWidth = maxOf(0, width - HORIZONTAL_PADDING * 2)
        val visibleText = visibleText(font, text, contentWidth, scale)
        val showingPlaceholder =
            text.isEmpty() && !isKeyboardFocused() && !placeholder.string.isEmpty()
        val displayStyle = if (showingPlaceholder) placeholderStyle() else textStyle
        val displayScale = textScale(displayStyle)
        val displayY = top + (height - font.lineHeight * displayScale) / 2f
        val selectionStart = minOf(cursorPosition, selectionAnchor)
        val selectionEnd = maxOf(cursorPosition, selectionAnchor)
        if (isKeyboardFocused() && selectionStart < selectionEnd) {
            val visibleStart = maxOf(selectionStart, scrollOffset)
            val visibleEnd = minOf(selectionEnd, scrollOffset + visibleText.length)
            if (visibleStart < visibleEnd) {
                val selectionLeft = contentX +
                    font.width(text.substring(scrollOffset, visibleStart)) * scale
                val selectionRight = contentX +
                    font.width(text.substring(scrollOffset, visibleEnd)) * scale
                graphics.fill(
                    selectionLeft.toInt(),
                    top + 2,
                    selectionRight.toInt(),
                    top + height - 2,
                    SELECTION_COLOR
                )
            }
        }

        graphics.enableScissor(contentX, top, contentX + contentWidth, top + height)
        try {
            graphics.pose().pushPose()
            graphics.pose().translate(contentX.toDouble(), displayY.toDouble(), 0.0)
            graphics.pose().scale(displayScale, displayScale, 1f)
            if (showingPlaceholder) {
                graphics.drawString(
                    font,
                    placeholder.visualOrderText,
                    0f,
                    0f,
                    if (placeholderStyleConfigurer == null) {
                        PLACEHOLDER_COLOR
                    } else {
                        displayStyle.textColorArgb()
                    },
                    displayStyle.textShadow()
                )
            } else {
                graphics.drawString(
                    font,
                    visibleText,
                    0f,
                    0f,
                    displayStyle.textColorArgb(),
                    displayStyle.textShadow()
                )
            }
            graphics.pose().popPose()

            if (isKeyboardFocused() && selectionStart == selectionEnd) {
                val cursorX = contentX +
                    font.width(text.substring(scrollOffset, cursorPosition)) * scale
                graphics.fill(
                    cursorX.toInt(),
                    top + 3,
                    cursorX.toInt() + 1,
                    top + height - 3,
                    CURSOR_COLOR
                )
            }
        } finally {
            graphics.disableScissor()
        }
    }

    private fun currentValue(): String =
        Objects.requireNonNull(value.get(), "text field value supplier returned null")

    private fun visibleText(font: Font, text: String, availableWidth: Int, scale: Float): String {
        if (!isKeyboardFocused()) return fitText(font, text, availableWidth, scale)
        scrollOffset = scrollOffset.coerceIn(0, text.length)
        while (scrollOffset < cursorPosition &&
            font.width(text.substring(scrollOffset, cursorPosition)) * scale > availableWidth
        ) {
            scrollOffset = nextCharacterBoundary(scrollOffset)
        }
        while (scrollOffset > 0 &&
            font.width(text.substring(scrollOffset - 1, cursorPosition)) * scale <= availableWidth
        ) {
            scrollOffset = previousCharacterBoundary(scrollOffset)
        }
        return fitText(font, text.substring(scrollOffset), availableWidth, scale)
    }

    private fun fitText(font: Font, text: String, availableWidth: Int, scale: Float): String {
        var end = text.length
        while (end > 0 && font.width(text.substring(0, end)) * scale > availableWidth) {
            end = Character.offsetByCodePoints(text, end, -1)
        }
        return text.substring(0, end)
    }

    private fun moveCursor(position: Int, extendSelection: Boolean) {
        cursorPosition = position.coerceIn(0, textValue.length)
        if (!extendSelection) selectionAnchor = cursorPosition
    }

    private fun replaceSelection(replacement: String) {
        val start = minOf(cursorPosition, selectionAnchor)
        val end = maxOf(cursorPosition, selectionAnchor)
        replaceRange(start, end, replacement)
    }

    private fun replaceRange(start: Int, end: Int, replacement: String) {
        textValue = textValue.replaceRange(start, end, replacement)
        cursorPosition = start + replacement.length
        selectionAnchor = cursorPosition
        scrollOffset = minOf(scrollOffset, cursorPosition)
        onChanged.accept(textValue)
    }

    private fun deleteSelection(): Boolean {
        if (cursorPosition == selectionAnchor) return false
        replaceSelection("")
        return true
    }

    private fun moveCursorTo(mouseX: Double) {
        val font = Minecraft.getInstance().font
        val scale = textScale(textStyle())
        val targetWidth = ((mouseX - bounds().x() - HORIZONTAL_PADDING) / scale)
            .coerceAtLeast(0.0)
        var position = scrollOffset.coerceIn(0, textValue.length)
        while (position < textValue.length) {
            val next = nextCharacterBoundary(position)
            if (font.width(textValue.substring(scrollOffset, next)) > targetWidth) break
            position = next
        }
        cursorPosition = position
        selectionAnchor = position
    }

    private fun previousCharacterBoundary(position: Int): Int =
        if (position <= 0) 0 else Character.offsetByCodePoints(textValue, position, -1)

    private fun nextCharacterBoundary(position: Int): Int =
        if (position >= textValue.length) textValue.length
        else Character.offsetByCodePoints(textValue, position, 1)

    private fun previousWordBoundary(position: Int): Int {
        var cursor = position
        while (cursor > 0 && textValue[cursor - 1].isWhitespace()) cursor--
        while (cursor > 0 && !textValue[cursor - 1].isWhitespace()) cursor--
        return cursor
    }

    private fun nextWordBoundary(position: Int): Int {
        var cursor = position
        while (cursor < textValue.length && !textValue[cursor].isWhitespace()) cursor++
        while (cursor < textValue.length && textValue[cursor].isWhitespace()) cursor++
        return cursor
    }

    private fun copySelection() {
        if (cursorPosition == selectionAnchor) return
        val start = minOf(cursorPosition, selectionAnchor)
        val end = maxOf(cursorPosition, selectionAnchor)
        Minecraft.getInstance().keyboardHandler.setClipboard(textValue.substring(start, end))
    }

    private fun pasteClipboard() {
        val clipboard = Minecraft.getInstance().keyboardHandler.getClipboard()
            .filterNot(Character::isISOControl)
        replaceSelection(clipboard)
    }

    private fun textStyle(): UiStyle =
        innerStyle(defaultTextStyleConfigurer, textStyleConfigurer)

    private fun placeholderStyle(): UiStyle =
        innerStyle(defaultPlaceholderStyleConfigurer, placeholderStyleConfigurer)

    private fun textScale(style: UiStyle): Float = style.fontSize() / 9f

    companion object {
        private const val DEFAULT_WIDTH = 120
        private const val DEFAULT_HEIGHT = 20
        private const val HORIZONTAL_PADDING = 5
        private const val BACKGROUND_COLOR = 0xFF171717.toInt()
        private const val BORDER_COLOR = 0xFF777777.toInt()
        private const val FOCUSED_BORDER_COLOR = 0xFFFFFFFF.toInt()
        private const val PLACEHOLDER_COLOR = 0xFF888888.toInt()
        private const val SELECTION_COLOR = 0xFF3355AA.toInt()
        private const val CURSOR_COLOR = 0xFFFFFFFF.toInt()
    }
}
