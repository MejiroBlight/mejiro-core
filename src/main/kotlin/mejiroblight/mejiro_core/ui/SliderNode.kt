package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.DoubleConsumer
import java.util.function.DoubleSupplier
import net.minecraft.client.gui.GuiGraphics
import org.lwjgl.glfw.GLFW
import kotlin.math.roundToInt

class SliderNode(
    private val minimum: Double,
    private val maximum: Double,
    private val value: DoubleSupplier,
    private val onChanged: DoubleConsumer
) : UiNode<SliderNode>() {
    private var dragging = false
    private var dragOffset = 0.0

    init {
        require(minimum.isFinite() && maximum.isFinite() && minimum < maximum) {
            "Slider minimum and maximum must be finite and minimum must be less than maximum"
        }
        Objects.requireNonNull(value, "value")
        Objects.requireNonNull(onChanged, "onChanged")
    }

    override fun self(): SliderNode = this

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int = DEFAULT_WIDTH

    override fun measuredContentHeight(): Int = DEFAULT_HEIGHT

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
        val thumbLeft = thumbLeft()
        val thumbRight = thumbLeft + THUMB_WIDTH
        dragOffset = if (mouseX in thumbLeft.toDouble()..thumbRight.toDouble()) {
            mouseX - thumbLeft
        } else {
            THUMB_WIDTH / 2.0
        }
        dragging = true
        updateFromMouse(mouseX - dragOffset + THUMB_WIDTH / 2.0)
        return true
    }

    override fun dispatchMouseDragged(
        mouseX: Double,
        mouseY: Double,
        button: Int,
        dragX: Double,
        dragY: Double
    ): Boolean {
        if (!dragging || button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.dispatchMouseDragged(mouseX, mouseY, button, dragX, dragY)
        }
        updateFromMouse(mouseX - dragOffset + THUMB_WIDTH / 2.0)
        return true
    }

    override fun dispatchMouseReleased(button: Int): Boolean {
        if (dragging && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            dragging = false
            return true
        }
        return super.dispatchMouseReleased(button)
    }

    override fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val left = bounds().x()
        val centerY = bounds().y() + bounds().height() / 2
        val trackLeft = trackLeft()
        val trackRight = trackRight()
        graphics.fill(trackLeft, centerY - 2, trackRight, centerY + 2, TRACK_COLOR)
        val thumbLeft = thumbLeft()
        val thumbTop = centerY - THUMB_HEIGHT / 2
        graphics.fill(
            thumbLeft,
            thumbTop,
            thumbLeft + THUMB_WIDTH,
            thumbTop + THUMB_HEIGHT,
            if (dragging || isHovered()) THUMB_HOVER_COLOR else THUMB_COLOR
        )
    }

    private fun updateFromMouse(mouseX: Double) {
        val nextValue = minimum +
            ((mouseX - trackLeft()) / maxOf(1, trackRight() - trackLeft()))
                .coerceIn(0.0, 1.0) * (maximum - minimum)
        val currentValue = currentValue()
        if (nextValue != currentValue) onChanged.accept(nextValue)
    }

    private fun currentValue(): Double {
        val current = value.asDouble
        require(current.isFinite()) { "Slider value must be finite" }
        return current.coerceIn(minimum, maximum)
    }

    private fun thumbLeft(): Int {
        val travel = maxOf(0, trackRight() - trackLeft())
        val ratio = (currentValue() - minimum) / (maximum - minimum)
        return trackLeft() + (travel * ratio).roundToInt()
    }

    private fun trackLeft(): Int = bounds().x() + THUMB_WIDTH / 2

    private fun trackRight(): Int =
        maxOf(trackLeft(), bounds().x() + bounds().width() - THUMB_WIDTH / 2)

    companion object {
        private const val DEFAULT_WIDTH = 120
        private const val DEFAULT_HEIGHT = 20
        private const val THUMB_WIDTH = 8
        private const val THUMB_HEIGHT = 14
        private const val TRACK_COLOR = 0xFF555555.toInt()
        private const val THUMB_COLOR = 0xFFE0E0E0.toInt()
        private const val THUMB_HOVER_COLOR = 0xFFFFFFFF.toInt()
    }
}
