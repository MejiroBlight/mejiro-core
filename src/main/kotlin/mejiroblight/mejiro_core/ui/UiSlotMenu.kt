package mejiroblight.mejiro_core.ui

import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.minecraft.world.Container

abstract class UiSlotMenu(menuType: MenuType<*>, containerId: Int) :
    AbstractContainerMenu(menuType, containerId) {
    private val uiSlots = LinkedHashMap<String, Slot>()

    protected fun addUiSlot(id: String, container: Container, containerIndex: Int): Slot =
        addUiSlot(id, Slot(container, containerIndex, 0, 0))

    protected fun addUiSlot(id: String, slot: Slot): Slot {
        require(id.isNotBlank()) { "UI slot id cannot be blank" }
        require(id !in uiSlots) { "Duplicate UI slot id: $id" }
        slot.x = 0
        slot.y = 0
        return addSlot(slot).also { uiSlots[id] = it }
    }

    fun uiSlot(id: String): Slot =
        uiSlots[id] ?: throw IllegalArgumentException("Unknown UI slot id: $id")

    fun uiSlotIds(): Set<String> = uiSlots.keys.toSet()

    internal fun clearUiSlotPositions() {
        uiSlots.values.forEach {
            it.x = HIDDEN_SLOT_COORDINATE
            it.y = HIDDEN_SLOT_COORDINATE
        }
    }

    private companion object {
        const val HIDDEN_SLOT_COORDINATE = -10_000
    }
}
