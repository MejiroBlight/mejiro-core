package mejiroblight.mejiro_core.ui

import java.util.function.Consumer
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.inventory.Slot

class UiSlotNode(private val slot: Slot) : UiNode<UiSlotNode>() {
    private var defaultSlotStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var slotStyleConfigurer: Consumer<UiStyle.Builder>? = null

    init {
        style(DEFAULT_STYLE)
    }

    override fun self(): UiSlotNode = this

    fun slot(): Slot = slot

    internal fun defaultSlotStyle(configure: Consumer<UiStyle.Builder>) {
        defaultSlotStyleConfigurer = configure
        applySlotStyle()
    }

    internal fun configureSlotStyle(configure: Consumer<UiStyle.Builder>) {
        slotStyleConfigurer = configure
        applySlotStyle()
    }

    private fun applySlotStyle() {
        style(Consumer { builder ->
            DEFAULT_STYLE.accept(builder)
            defaultSlotStyleConfigurer?.accept(builder)
            slotStyleConfigurer?.accept(builder)
        })
    }

    override fun layoutChildren(content: LayoutRect) {
        children.forEach { child ->
            val childWidth = minOf(child.preferredWidth(), content.width())
            val childHeight = minOf(child.preferredHeight(), content.height())
            child.layoutAllocated(
                content.x() + (content.width() - childWidth) / 2,
                content.y() + (content.height() - childHeight) / 2,
                childWidth,
                childHeight
            )
        }
    }

    override fun measuredContentWidth(): Int = SLOT_CONTENT_SIZE

    override fun measuredContentHeight(): Int = SLOT_CONTENT_SIZE

    override fun hasTooltip(): Boolean = super.hasTooltip() || slot.hasItem()

    override fun renderTooltip(graphics: GuiGraphics, mouseX: Int, mouseY: Int) {
        if (super.hasTooltip()) {
            super.renderTooltip(graphics, mouseX, mouseY)
        } else if (slot.hasItem()) {
            graphics.renderTooltip(Minecraft.getInstance().font, slot.item, mouseX, mouseY)
        }
    }

    companion object {
        private const val SLOT_CONTENT_SIZE = 16
        private val DEFAULT_STYLE = Consumer<UiStyle.Builder> { builder ->
            builder.padding(1)
                .backgroundColor("#FF51473D")
                .border("#FF1B1815", 1)
        }
    }
}
