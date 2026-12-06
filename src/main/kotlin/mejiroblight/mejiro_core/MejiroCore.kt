package mejiroblight.mejiro_core

import mejiroblight.mejiro_core.multiblock.MultiblockPattern
import mejiroblight.mejiro_core.ui.demo.UiSlotDemoMenu
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.minecraft.core.registries.Registries
import net.minecraft.world.inventory.MenuType
import net.neoforged.neoforge.network.IContainerFactory
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

@Mod(MejiroCore.MOD_ID)
class MejiroCore(modEventBus: IEventBus) {
    init {
        MENU_TYPES.register(modEventBus)
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onBlockBreak)
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onNeighborNotify)
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onLevelTick)
        NeoForge.EVENT_BUS.addListener(UiSlotDemoMenu::registerCommands)
        NeoForge.EVENT_BUS.addListener(UiSlotDemoMenu::onPlayerTick)
    }

    companion object {
        const val MOD_ID = "mejiro_core"

        private val MENU_TYPES: DeferredRegister<MenuType<*>> =
            DeferredRegister.create(Registries.MENU, MOD_ID)

        @JvmField
        val UI_SLOT_DEMO_MENU: DeferredHolder<MenuType<*>, MenuType<UiSlotDemoMenu>> =
            MENU_TYPES.register("ui_slot_demo", Supplier {
                MenuType(
                    IContainerFactory { containerId, inventory, buffer ->
                        UiSlotDemoMenu(containerId, inventory, buffer)
                    },
                    net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS
                )
            })
    }
}
