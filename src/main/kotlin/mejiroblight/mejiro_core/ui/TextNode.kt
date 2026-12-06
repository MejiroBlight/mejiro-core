package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.Supplier
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import kotlin.math.roundToInt

class TextNode(private val text: Supplier<Component>) : UiNode<TextNode>() {
    init {
        Objects.requireNonNull(text, "text")
    }

    override fun self(): TextNode = this

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int =
        (font().width(Objects.requireNonNull(text.get(), "text supplier returned null")) *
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
        val scale = textScale()
        val y = bounds().y() + maxOf(0f, (bounds().height() - font.lineHeight * scale) / 2f)
        val component = Objects.requireNonNull(text.get(), "text supplier returned null")
        graphics.pose().pushPose()
        graphics.pose().translate(bounds().x().toDouble(), y.toDouble(), 0.0)
        graphics.pose().scale(scale, scale, 1f)
        graphics.drawString(
            font,
            component.visualOrderText,
            style().paddingLeft() / scale,
            0f,
            style().textColorArgb(),
            style().textShadow()
        )
        graphics.pose().popPose()
    }

    private fun textScale(): Float = style().fontSize() / 9f

    private companion object {
        fun font(): Font = Minecraft.getInstance().font
    }
}
