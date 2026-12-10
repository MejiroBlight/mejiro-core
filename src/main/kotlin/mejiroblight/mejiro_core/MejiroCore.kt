package mejiroblight.mejiro_core

import mejiroblight.mejiro_core.multiblock.MultiblockPattern
import mejiroblight.mejiro_core.item.StructureRodItem
import mejiroblight.mejiro_core.ui.demo.UiSlotDemoMenu
import net.minecraft.network.chat.Component
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.minecraft.core.registries.Registries
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.neoforged.neoforge.network.IContainerFactory
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

@Mod(MejiroCore.MOD_ID)
class MejiroCore(modEventBus: IEventBus) {
    init {
        MENU_TYPES.register(modEventBus)
        ITEMS.register(modEventBus)
        CREATIVE_MODE_TABS.register(modEventBus)
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onBlockBreak)
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onNeighborNotify)
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onLevelTick)
        NeoForge.EVENT_BUS.addListener(StructureRodItem::onLeftClickBlock)
        NeoForge.EVENT_BUS.addListener(StructureRodItem::onRightClickBlock)
        NeoForge.EVENT_BUS.addListener(UiSlotDemoMenu::registerCommands)
        NeoForge.EVENT_BUS.addListener(UiSlotDemoMenu::onPlayerTick)
    }

    companion object {
        const val MOD_ID = "mejiro_core"

        private val MENU_TYPES: DeferredRegister<MenuType<*>> =
            DeferredRegister.create(Registries.MENU, MOD_ID)

        private val ITEMS = DeferredRegister.createItems(MOD_ID)

        @JvmField
        val STRUCTURE_ROD = ITEMS.register("structure_rod", Supplier {
            StructureRodItem(Item.Properties().stacksTo(1))
        })

        private val CREATIVE_MODE_TABS: DeferredRegister<CreativeModeTab> =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID)

        private val MEJIRO_CORE_TAB: DeferredHolder<CreativeModeTab, CreativeModeTab> =
            CREATIVE_MODE_TABS.register("mejiro_core", Supplier {
                CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.$MOD_ID"))
                    .icon { STRUCTURE_ROD.get().defaultInstance }
                    .displayItems { _, output -> output.accept(STRUCTURE_ROD.get()) }
                    .build()
            })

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
