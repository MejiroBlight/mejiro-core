package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.BooleanSupplier
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import org.lwjgl.glfw.GLFW
import kotlin.math.roundToInt

class RadioNode(
    private val label: Component,
    private val selected: BooleanSupplier,
    private val onSelect: Runnable
) : UiNode<RadioNode>() {
    init {
        Objects.requireNonNull(label, "label")
        Objects.requireNonNull(selected, "selected")
        Objects.requireNonNull(onSelect, "onSelect")
    }

    override fun self(): RadioNode = this

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int =
        RADIO_SIZE + LABEL_GAP + (font().width(label) * textScale()).roundToInt()

    override fun measuredContentHeight(): Int =
        maxOf(RADIO_SIZE, (font().lineHeight * textScale()).roundToInt())

    override fun acceptsKeyboardInput(): Boolean = true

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
        select()
        return true
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (!isKeyboardFocused()) return false
        if (keyCode != GLFW.GLFW_KEY_SPACE && keyCode != GLFW.GLFW_KEY_ENTER &&
            keyCode != GLFW.GLFW_KEY_KP_ENTER
        ) {
            return false
        }
        select()
        return true
    }

    override fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val font = font()
        val scale = textScale()
        val bounds = bounds()
        val centerX = bounds.x() + RADIO_SIZE / 2
        val centerY = bounds.y() + bounds.height() / 2
        val outerColor = if (isEnabled()) RADIO_BORDER_COLOR else DISABLED_COLOR
        if (isKeyboardFocused()) {
            graphics.fill(
                bounds.x(),
                bounds.y(),
                bounds.x() + bounds.width(),
                bounds.y() + 1,
                FOCUS_COLOR
            )
            graphics.fill(
                bounds.x(),
                bounds.y() + bounds.height() - 1,
                bounds.x() + bounds.width(),
                bounds.y() + bounds.height(),
                FOCUS_COLOR
            )
        }
        drawCircle(graphics, centerX, centerY, RADIO_SIZE / 2, outerColor)
        if (isSelected()) {
            drawCircle(graphics, centerX, centerY, RADIO_SIZE / 2 - 3, RADIO_SELECTED_COLOR)
        }

        val textX = bounds.x() + RADIO_SIZE + LABEL_GAP
        val textY = bounds.y() + (bounds.height() - font.lineHeight * scale) / 2f
        graphics.pose().pushPose()
        graphics.pose().translate(textX.toDouble(), textY.toDouble(), 0.0)
        graphics.pose().scale(scale, scale, 1f)
        graphics.drawString(
            font,
            label.visualOrderText,
            0f,
            0f,
            if (isEnabled()) style().textColorArgb() else DISABLED_COLOR,
            style().textShadow()
        )
        graphics.pose().popPose()
    }

    private fun select() {
        if (!isSelected()) onSelect.run()
    }

    private fun isSelected(): Boolean =
        selected.asBoolean

    private fun textScale(): Float = style().fontSize() / 9f

    private fun drawCircle(graphics: GuiGraphics, centerX: Int, centerY: Int, radius: Int, color: Int) {
        for (dy in -radius..radius) {
            val halfWidth = kotlin.math.sqrt((radius * radius - dy * dy).toDouble()).toInt()
            graphics.fill(
                centerX - halfWidth,
                centerY + dy,
                centerX + halfWidth + 1,
                centerY + dy + 1,
                color
            )
        }
    }

    private companion object {
        const val RADIO_SIZE = 12
        const val LABEL_GAP = 5
        const val RADIO_BORDER_COLOR = 0xFFE0E0E0.toInt()
        const val RADIO_SELECTED_COLOR = 0xFF66AAFF.toInt()
        const val DISABLED_COLOR = 0xFF777777.toInt()
        const val FOCUS_COLOR = 0x553377AA.toInt()

        fun font(): Font = Minecraft.getInstance().font
    }
}
