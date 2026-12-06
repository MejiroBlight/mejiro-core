package mejiroblight.mejiro_core.ui

import java.util.function.IntSupplier
import net.minecraft.client.gui.GuiGraphics

class ProgressBarNode(
    private val progress: IntSupplier,
    private val maximum: IntSupplier
) : UiNode<ProgressBarNode>() {
    override fun self(): ProgressBarNode = this

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int = DEFAULT_WIDTH

    override fun measuredContentHeight(): Int = DEFAULT_HEIGHT

    override fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val maxValue = maximum.asInt
        if (maxValue <= 0) return

        val fraction = (progress.asInt.toDouble() / maxValue).coerceIn(0.0, 1.0)
        val inset = style().borderWidth().coerceAtLeast(0)
        val innerWidth = (bounds().width() - inset * 2).coerceAtLeast(0)
        val innerHeight = (bounds().height() - inset * 2).coerceAtLeast(0)
        val fillWidth = (innerWidth * fraction).toInt()
        if (fillWidth > 0 && innerHeight > 0) {
            graphics.fill(
                bounds().x() + inset,
                bounds().y() + inset,
                bounds().x() + inset + fillWidth,
                bounds().y() + inset + innerHeight,
                FILL_COLOR
            )
        }
    }

    private companion object {
        const val DEFAULT_WIDTH = 120
        const val DEFAULT_HEIGHT = 10
        const val FILL_COLOR = 0xFF75B957.toInt()
    }
}
