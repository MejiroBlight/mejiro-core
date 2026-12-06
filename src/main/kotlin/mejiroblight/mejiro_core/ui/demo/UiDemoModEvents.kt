package mejiroblight.mejiro_core.ui.demo

import mejiroblight.mejiro_core.MejiroCore
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent

@EventBusSubscriber(
    modid = MejiroCore.MOD_ID,
    value = [Dist.CLIENT],
    bus = EventBusSubscriber.Bus.MOD
)
object UiDemoModEvents {
    @JvmStatic
    @SubscribeEvent
    fun registerMenuScreens(event: RegisterMenuScreensEvent) {
        event.register(MejiroCore.UI_SLOT_DEMO_MENU.get(), ::UiSlotDemoScreen)
    }
}
