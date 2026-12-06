package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.Consumer
import java.util.function.IntSupplier
import net.minecraft.client.gui.GuiGraphics

class ProgressBarNode(
    private val progress: IntSupplier,
    private val maximum: IntSupplier
) : UiNode<ProgressBarNode>() {
    private var defaultTrackStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var defaultFillStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var trackStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var fillStyleConfigurer: Consumer<UiStyle.Builder>? = null

    init {
        Objects.requireNonNull(progress, "progress")
        Objects.requireNonNull(maximum, "maximum")
    }

    override fun self(): ProgressBarNode = this

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int = DEFAULT_WIDTH

    override fun measuredContentHeight(): Int = DEFAULT_HEIGHT

    fun trackStyle(style: Consumer<UiStyle.Builder>): ProgressBarNode {
        trackStyleConfigurer = Objects.requireNonNull(style, "trackStyle")
        invalidateLayout()
        return this
    }

    fun fillStyle(style: Consumer<UiStyle.Builder>): ProgressBarNode {
        fillStyleConfigurer = Objects.requireNonNull(style, "fillStyle")
        invalidateLayout()
        return this
    }

    internal fun defaultPartStyles(
        trackStyle: Consumer<UiStyle.Builder>,
        fillStyle: Consumer<UiStyle.Builder>
    ): ProgressBarNode {
        defaultTrackStyleConfigurer = Objects.requireNonNull(trackStyle, "trackStyle")
        defaultFillStyleConfigurer = Objects.requireNonNull(fillStyle, "fillStyle")
        invalidateLayout()
        return this
    }

    override fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val inset = style().borderWidth().coerceAtLeast(0)
        val innerWidth = (bounds().width() - inset * 2).coerceAtLeast(0)
        val innerHeight = (bounds().height() - inset * 2).coerceAtLeast(0)
        val innerBounds = LayoutRect(
            bounds().x() + inset,
            bounds().y() + inset,
            innerWidth,
            innerHeight
        )
        renderStyledBackground(graphics, innerBounds, trackStyle(), false)

        val maxValue = maximum.asInt
        if (maxValue <= 0) return
        val fraction = (progress.asInt.toDouble() / maxValue).coerceIn(0.0, 1.0)
        val fillWidth = (innerWidth * fraction).toInt()
        if (fillWidth > 0 && innerHeight > 0) {
            renderStyledBackground(
                graphics,
                LayoutRect(innerBounds.x(), innerBounds.y(), fillWidth, innerHeight),
                fillStyle(),
                false
            )
        }
    }

    private fun trackStyle(): UiStyle =
        partStyle(defaultTrackStyleConfigurer, trackStyleConfigurer, null)

    private fun fillStyle(): UiStyle =
        partStyle(defaultFillStyleConfigurer, fillStyleConfigurer, FILL_COLOR)

    private fun partStyle(
        defaults: Consumer<UiStyle.Builder>?,
        configure: Consumer<UiStyle.Builder>?,
        color: String?
    ): UiStyle {
        val builder = UiStyle.builder()
        color?.let(builder::backgroundColor)
        defaults?.accept(builder)
        configure?.accept(builder)
        return builder.build()
    }

    private companion object {
        const val DEFAULT_WIDTH = 120
        const val DEFAULT_HEIGHT = 10
        const val FILL_COLOR = "#FF75B957"
    }
}
