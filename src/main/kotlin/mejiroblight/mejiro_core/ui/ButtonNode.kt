package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.Supplier
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import kotlin.math.roundToInt

class ButtonNode(private val label: Supplier<String>) : UiNode<ButtonNode>() {
    init {
        Objects.requireNonNull(label, "label")
    }

    override fun self(): ButtonNode = this

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int =
        (font().width(Objects.requireNonNull(label.get(), "label supplier returned null")) *
            textScale()).roundToInt()

    override fun measuredContentHeight(): Int =
        (font().lineHeight * textScale()).roundToInt()

    override fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val font = font()
        val text = Objects.requireNonNull(label.get(), "label supplier returned null")
        val scale = textScale()
        val textWidth = font.width(text)
        val x = bounds().x() + (bounds().width() - textWidth * scale) / 2f
        val y = bounds().y() + (bounds().height() - font.lineHeight * scale) / 2f
        graphics.pose().pushPose()
        graphics.pose().translate(x.toDouble(), y.toDouble(), 0.0)
        graphics.pose().scale(scale, scale, 1f)
        graphics.drawString(font, text, 0, 0, style().textColorArgb(), style().textShadow())
        graphics.pose().popPose()
    }

    private fun textScale(): Float = style().fontSize() / 9f

    private companion object {
        fun font(): Font = Minecraft.getInstance().font
    }
}
