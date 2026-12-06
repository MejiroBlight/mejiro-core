package mejiroblight.mejiro_core.ui

import net.minecraft.world.inventory.Slot

class UiSlotNode(private val slot: Slot) : UiNode<UiSlotNode>() {
    override fun self(): UiSlotNode = this

    fun slot(): Slot = slot

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int = SLOT_SIZE

    override fun measuredContentHeight(): Int = SLOT_SIZE

    companion object {
        private const val SLOT_SIZE = 18
    }
}
