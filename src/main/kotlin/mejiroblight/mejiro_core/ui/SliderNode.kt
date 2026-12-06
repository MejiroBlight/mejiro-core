package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.Consumer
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
    private var defaultTrackStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var defaultThumbStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var trackStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var thumbStyleConfigurer: Consumer<UiStyle.Builder>? = null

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

    fun trackStyle(style: Consumer<UiStyle.Builder>): SliderNode {
        trackStyleConfigurer = Objects.requireNonNull(style, "trackStyle")
        invalidateLayout()
        return this
    }

    fun thumbStyle(style: Consumer<UiStyle.Builder>): SliderNode {
        thumbStyleConfigurer = Objects.requireNonNull(style, "thumbStyle")
        invalidateLayout()
        return this
    }

    internal fun defaultPartStyles(
        trackStyle: Consumer<UiStyle.Builder>,
        thumbStyle: Consumer<UiStyle.Builder>
    ): SliderNode {
        defaultTrackStyleConfigurer = Objects.requireNonNull(trackStyle, "trackStyle")
        defaultThumbStyleConfigurer = Objects.requireNonNull(thumbStyle, "thumbStyle")
        invalidateLayout()
        return this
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
        val thumbLeft = thumbLeft()
        val thumbRight = thumbLeft + thumbWidth()
        dragOffset = if (mouseX in thumbLeft.toDouble()..thumbRight.toDouble()) {
            mouseX - thumbLeft
        } else {
            thumbWidth() / 2.0
        }
        dragging = true
        updateFromMouse(mouseX - dragOffset + thumbWidth() / 2.0)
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
        updateFromMouse(mouseX - dragOffset + thumbWidth() / 2.0)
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
        val centerY = bounds().y() + bounds().height() / 2
        val trackLeft = trackLeft()
        val trackRight = trackRight()
        val trackStyle = trackStyle()
        val trackHeight = dimensionOrDefault(trackStyle.height(), DEFAULT_TRACK_HEIGHT)
        renderStyledBackground(
            graphics,
            LayoutRect(
                trackLeft,
                centerY - trackHeight / 2,
                maxOf(0, trackRight - trackLeft),
                trackHeight
            ),
            trackStyle,
            false
        )
        val thumbStyle = thumbStyle()
        val thumbWidth = thumbWidth(thumbStyle)
        val thumbHeight = dimensionOrDefault(thumbStyle.height(), DEFAULT_THUMB_HEIGHT)
        val thumbLeft = thumbLeft()
        renderStyledBackground(
            graphics,
            LayoutRect(
                thumbLeft,
                centerY - thumbHeight / 2,
                thumbWidth,
                thumbHeight
            ),
            thumbStyle,
            dragging || isHovered()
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

    private fun trackLeft(): Int = bounds().x() + thumbWidth() / 2

    private fun trackRight(): Int =
        maxOf(trackLeft(), bounds().x() + bounds().width() - thumbWidth() / 2)

    private fun trackStyle(): UiStyle = configuredPartStyle(
        trackStyleConfigurer,
        DEFAULT_TRACK_HEIGHT,
        "#FF555555",
        TRACK_RADIUS,
        defaults = defaultTrackStyleConfigurer
    )

    private fun thumbStyle(): UiStyle = configuredPartStyle(
        thumbStyleConfigurer,
        DEFAULT_THUMB_HEIGHT,
        "#FFE0E0E0",
        THUMB_RADIUS,
        "#FFFFFFFF",
        defaultThumbStyleConfigurer
    )

    private fun configuredPartStyle(
        configure: Consumer<UiStyle.Builder>?,
        defaultHeight: Int,
        backgroundColor: String,
        roundedRadius: Int,
        hoverBackgroundColor: String? = null,
        defaults: Consumer<UiStyle.Builder>? = null
    ): UiStyle {
        val builder = UiStyle.builder()
            .height(defaultHeight)
            .backgroundColor(backgroundColor)
            .rounded(roundedRadius)
        if (hoverBackgroundColor != null) {
            builder.hoverBackgroundColor(hoverBackgroundColor)
        }
        defaults?.accept(builder)
        configure?.accept(builder)
        return builder.build()
    }

    private fun thumbWidth(style: UiStyle = thumbStyle()): Int =
        dimensionOrDefault(style.width(), DEFAULT_THUMB_WIDTH)

    private fun dimensionOrDefault(value: Int, default: Int): Int =
        if (value >= 0) value else default

    companion object {
        private const val DEFAULT_WIDTH = 120
        private const val DEFAULT_HEIGHT = 20
        private const val DEFAULT_TRACK_HEIGHT = 4
        private const val DEFAULT_THUMB_WIDTH = 8
        private const val DEFAULT_THUMB_HEIGHT = 14
        private const val TRACK_RADIUS = 2
        private const val THUMB_RADIUS = 2
    }
}
