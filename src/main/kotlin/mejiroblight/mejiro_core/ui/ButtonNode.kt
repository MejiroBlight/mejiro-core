package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.Consumer
import java.util.function.Supplier
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import kotlin.math.roundToInt

class ButtonNode private constructor(
    private val label: Supplier<String>?,
    private val componentLabel: Supplier<Component>?
) : UiNode<ButtonNode>() {
    private var defaultLabelStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var labelStyleConfigurer: Consumer<UiStyle.Builder>? = null

    constructor(label: Supplier<String>) : this(
        Objects.requireNonNull(label, "label"),
        null
    )

    constructor(label: Component) : this(
        null,
        Supplier { Objects.requireNonNull(label, "label") }
    )

    override fun self(): ButtonNode = this

    override fun layoutChildren(content: LayoutRect) {}

    fun labelStyle(style: Consumer<UiStyle.Builder>): ButtonNode {
        labelStyleConfigurer = Objects.requireNonNull(style, "labelStyle")
        invalidateLayout()
        return this
    }

    internal fun defaultLabelStyle(style: Consumer<UiStyle.Builder>): ButtonNode {
        defaultLabelStyleConfigurer = Objects.requireNonNull(style, "labelStyle")
        invalidateLayout()
        return this
    }

    override fun measuredContentWidth(): Int =
        (font().width(labelComponent()) * textScale(labelStyle())).roundToInt()

    override fun measuredContentHeight(): Int =
        (font().lineHeight * textScale(labelStyle())).roundToInt()

    override fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val font = font()
        val text = labelComponent()
        val labelStyle = labelStyle()
        val scale = textScale(labelStyle)
        val textWidth = font.width(text)
        val x = bounds().x() + (bounds().width() - textWidth * scale) / 2f
        val y = bounds().y() + (bounds().height() - font.lineHeight * scale) / 2f
        graphics.pose().pushPose()
        graphics.pose().translate(x.toDouble(), y.toDouble(), 0.0)
        graphics.pose().scale(scale, scale, 1f)
        graphics.drawString(
            font,
            text.visualOrderText,
            0f,
            0f,
            labelStyle.textColorArgb(),
            labelStyle.textShadow()
        )
        graphics.pose().popPose()
    }

    private fun labelComponent(): Component {
        val componentLabel = componentLabel
        if (componentLabel != null) {
            return Objects.requireNonNull(
                componentLabel.get(),
                "component label supplier returned null"
            )
        }
        val stringLabel = label
            ?: throw IllegalStateException("ButtonNode is missing its label supplier")
        return Component.literal(
            Objects.requireNonNull(stringLabel.get(), "label supplier returned null")
        )
    }

    private fun labelStyle(): UiStyle =
        innerStyle(defaultLabelStyleConfigurer, labelStyleConfigurer)

    private fun textScale(style: UiStyle): Float = style.fontSize() / 9f

    companion object {
        internal fun fromComponent(label: Supplier<Component>): ButtonNode =
            ButtonNode(null, Objects.requireNonNull(label, "label"))

        private fun font(): Font = Minecraft.getInstance().font
    }
}
