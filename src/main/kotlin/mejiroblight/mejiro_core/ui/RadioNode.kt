package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.BooleanSupplier
import java.util.function.Consumer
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
    private var defaultLabelStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var defaultMarkerStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var labelStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var markerStyleConfigurer: Consumer<UiStyle.Builder>? = null

    init {
        Objects.requireNonNull(label, "label")
        Objects.requireNonNull(selected, "selected")
        Objects.requireNonNull(onSelect, "onSelect")
    }

    override fun self(): RadioNode = this

    override fun layoutChildren(content: LayoutRect) {}

    fun labelStyle(style: Consumer<UiStyle.Builder>): RadioNode {
        labelStyleConfigurer = Objects.requireNonNull(style, "labelStyle")
        invalidateLayout()
        return this
    }

    fun markerStyle(style: Consumer<UiStyle.Builder>): RadioNode {
        markerStyleConfigurer = Objects.requireNonNull(style, "markerStyle")
        invalidateLayout()
        return this
    }

    internal fun defaultPartStyles(
        labelStyle: Consumer<UiStyle.Builder>,
        markerStyle: Consumer<UiStyle.Builder>
    ): RadioNode {
        defaultLabelStyleConfigurer = Objects.requireNonNull(labelStyle, "labelStyle")
        defaultMarkerStyleConfigurer = Objects.requireNonNull(markerStyle, "markerStyle")
        invalidateLayout()
        return this
    }

    override fun measuredContentWidth(): Int =
        markerWidth() + LABEL_GAP + (font().width(label) * textScale(labelStyle())).roundToInt()

    override fun measuredContentHeight(): Int =
        maxOf(
            markerHeight(),
            (font().lineHeight * textScale(labelStyle())).roundToInt()
        )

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
        val labelStyle = labelStyle()
        val markerStyle = markerStyle()
        val scale = textScale(labelStyle)
        val bounds = bounds()
        val markerWidth = markerWidth(markerStyle)
        val markerHeight = markerHeight(markerStyle)
        val centerX = bounds.x() + markerWidth / 2
        val centerY = bounds.y() + bounds.height() / 2
        val outerColor = when {
            !isEnabled() -> DISABLED_COLOR
            markerStyle.hasBorderColor() -> markerStyle.borderColorArgb()
            else -> RADIO_BORDER_COLOR
        }
        val selectedColor = when {
            markerStyle.hasBackgroundColor() -> markerStyle.backgroundColorArgb()
            else -> RADIO_SELECTED_COLOR
        }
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
        drawEllipse(graphics, centerX, centerY, markerWidth / 2, markerHeight / 2, outerColor)
        if (isSelected()) {
            drawEllipse(
                graphics,
                centerX,
                centerY,
                maxOf(0, markerWidth / 2 - 3),
                maxOf(0, markerHeight / 2 - 3),
                selectedColor
            )
        }

        val textX = bounds.x() + markerWidth + LABEL_GAP
        val textY = bounds.y() + (bounds.height() - font.lineHeight * scale) / 2f
        graphics.pose().pushPose()
        graphics.pose().translate(textX.toDouble(), textY.toDouble(), 0.0)
        graphics.pose().scale(scale, scale, 1f)
        graphics.drawString(
            font,
            label.visualOrderText,
            0f,
            0f,
            if (isEnabled()) labelStyle.textColorArgb() else DISABLED_COLOR,
            labelStyle.textShadow()
        )
        graphics.pose().popPose()
    }

    private fun select() {
        if (!isSelected()) onSelect.run()
    }

    private fun isSelected(): Boolean =
        selected.asBoolean

    private fun labelStyle(): UiStyle =
        innerStyle(defaultLabelStyleConfigurer, labelStyleConfigurer)

    private fun markerStyle(): UiStyle {
        val builder = UiStyle.builder()
            .width(DEFAULT_MARKER_SIZE)
            .height(DEFAULT_MARKER_SIZE)
            .border("#FFE0E0E0", 1)
            .backgroundColor("#FF66AAFF")
        defaultMarkerStyleConfigurer?.accept(builder)
        markerStyleConfigurer?.accept(builder)
        return builder.build()
    }

    private fun markerWidth(style: UiStyle = markerStyle()): Int =
        if (style.width() >= 0) style.width() else DEFAULT_MARKER_SIZE

    private fun markerHeight(style: UiStyle = markerStyle()): Int =
        if (style.height() >= 0) style.height() else DEFAULT_MARKER_SIZE

    private fun textScale(style: UiStyle): Float = style.fontSize() / 9f

    private fun drawEllipse(
        graphics: GuiGraphics,
        centerX: Int,
        centerY: Int,
        radiusX: Int,
        radiusY: Int,
        color: Int
    ) {
        if (radiusX <= 0 || radiusY <= 0) return
        for (dy in -radiusY..radiusY) {
            val halfWidth = (
                radiusX * kotlin.math.sqrt(1.0 - dy.toDouble() * dy / (radiusY * radiusY))
                ).toInt()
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
        const val DEFAULT_MARKER_SIZE = 12
        const val LABEL_GAP = 5
        const val RADIO_BORDER_COLOR = 0xFFE0E0E0.toInt()
        const val RADIO_SELECTED_COLOR = 0xFF66AAFF.toInt()
        const val DISABLED_COLOR = 0xFF777777.toInt()
        const val FOCUS_COLOR = 0x553377AA.toInt()

        fun font(): Font = Minecraft.getInstance().font
    }
}
