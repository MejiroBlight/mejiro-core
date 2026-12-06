package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.Supplier
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.ItemStack

class ItemNode(private val item: Supplier<ItemStack>) : UiNode<ItemNode>() {
    init {
        Objects.requireNonNull(item, "item")
    }
    private var ghost = false

    override fun self(): ItemNode = this

    fun ghost(): ItemNode = ghost(true)

    fun ghost(ghost: Boolean): ItemNode {
        this.ghost = ghost
        return this
    }

    override fun layoutChildren(content: LayoutRect) {}
    override fun measuredContentWidth(): Int = 16
    override fun measuredContentHeight(): Int = 16

    override fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val stack = Objects.requireNonNull(item.get(), "item supplier returned null")
        if (stack.isEmpty) return
        if (ghost) {
            graphics.setColor(1f, 1f, 1f, 0.45f)
            try {
                graphics.renderItem(stack, bounds().x(), bounds().y())
            } finally {
                graphics.setColor(1f, 1f, 1f, 1f)
            }
        } else {
            graphics.renderItem(stack, bounds().x(), bounds().y())
        }
        graphics.renderItemDecorations(Minecraft.getInstance().font, stack, bounds().x(), bounds().y())
    }

    override fun hasTooltip(): Boolean {
        if (super.hasTooltip()) return true
        val parentSlot = parent() as? UiSlotNode
        if (ghost && parentSlot?.slot()?.hasItem() == true) return false
        return !Objects.requireNonNull(item.get(), "item supplier returned null").isEmpty
    }

    override fun renderTooltip(graphics: GuiGraphics, mouseX: Int, mouseY: Int) {
        if (super.hasTooltip()) {
            super.renderTooltip(graphics, mouseX, mouseY)
            return
        }
        val stack = Objects.requireNonNull(item.get(), "item supplier returned null")
        if (!stack.isEmpty) {
            graphics.renderTooltip(Minecraft.getInstance().font, stack, mouseX, mouseY)
        }
    }
}
