package mejiroblight.mejiro_core.ui.demo

import mejiroblight.mejiro_core.ui.Display
import mejiroblight.mejiro_core.ui.FlexDirection
import mejiroblight.mejiro_core.ui.UiComponents
import mejiroblight.mejiro_core.ui.UiContainerScreen
import mejiroblight.mejiro_core.ui.UiNode
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory

class UiSlotDemoScreen(
    menu: UiSlotDemoMenu,
    inventory: Inventory,
    title: Component
) : UiContainerScreen<UiSlotDemoMenu>(menu, inventory, title) {
    init {
        imageWidth = 176
        imageHeight = 122
    }

    override fun createUi(): UiNode<*> =
        UiComponents.div(
            { style ->
                style.display(Display.FLEX)
                    .flexDirection(FlexDirection.COLUMN)
                    .width(imageWidth)
                    .height(imageHeight)
                    .padding(10)
                    .gap(8)
                    .backgroundColor("#FF25211C")
                    .border("#FF766042", 1)
            },
            UiComponents.label(Component.literal("UI Slot Demo")),
            UiComponents.text(
                { style -> style.textColor("#FFE7D8BF") },
                "Server-synced processing progress"
            ),
            UiComponents.progressBar(
                { style ->
                style.width(150)
                    .height(10)
                    .backgroundColor("#FF42392F")
                    .border("#FF766042", 1)
                },
                menu::progress,
                menu::processDuration
            ),
            UiComponents.text(
                { style -> style.textColor("#FFE7D8BF") },
                { "Progress: ${menu.progress()} / ${menu.processDuration()}" }
            ),
            UiComponents.div(
                { style ->
                    style.display(Display.FLEX)
                        .flexDirection(FlexDirection.ROW)
                        .gap(8)
                },
                UiComponents.slot(menu.uiSlot(UiSlotDemoMenu.SAMPLE_IRON_SLOT)),
                UiComponents.slot(menu.uiSlot(UiSlotDemoMenu.SAMPLE_GOLD_SLOT)),
                UiComponents.slot(menu.uiSlot(UiSlotDemoMenu.SAMPLE_EMERALD_SLOT))
            )
        )

    override fun renderLabels(graphics: GuiGraphics, mouseX: Int, mouseY: Int) = Unit
}
