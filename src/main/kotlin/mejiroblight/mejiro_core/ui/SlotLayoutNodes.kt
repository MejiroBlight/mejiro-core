package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.Consumer
import net.minecraft.world.inventory.Slot

class SlotGridNode internal constructor(
    slots: List<Slot>,
    columns: Int,
    components: UiComponents
) : DivNode() {
    private val slotNodes: List<UiSlotNode>
    private var slotStyleConfigurer: Consumer<UiStyle.Builder>? = null

    init {
        Objects.requireNonNull(slots, "slots")
        require(columns > 0) { "Slot grid columns must be positive" }
        slotNodes = slots.map { slot ->
            components.slot(Objects.requireNonNull(slot, "slots contains null"))
        }
        val rows = slotNodes.chunked(columns).map { rowSlots ->
            components.div(
                { builder ->
                    builder.display(Display.FLEX)
                        .flexDirection(FlexDirection.ROW)
                },
                *rowSlots.toTypedArray()
            )
        }
        children(*rows.toTypedArray())
        applySlotStyle()
    }

    fun slotStyle(style: Consumer<UiStyle.Builder>): SlotGridNode {
        slotStyleConfigurer = Objects.requireNonNull(style, "slotStyle")
        applySlotStyle()
        return this
    }

    private fun applySlotStyle() {
        val configuredStyle = slotStyleConfigurer
        val combinedStyle = Consumer<UiStyle.Builder> { builder ->
            builder.flexShrink(0f)
            configuredStyle?.accept(builder)
        }
        slotNodes.forEach { it.configureSlotStyle(combinedStyle) }
    }
}

class PlayerInventoryNode internal constructor(
    private val inventoryGrid: SlotGridNode,
    private val hotbarGrid: SlotGridNode
) : DivNode() {
    init {
        children(inventoryGrid, hotbarGrid)
    }

    fun slotStyle(style: Consumer<UiStyle.Builder>): PlayerInventoryNode {
        inventoryGrid.slotStyle(style)
        hotbarGrid.slotStyle(style)
        return this
    }
}
