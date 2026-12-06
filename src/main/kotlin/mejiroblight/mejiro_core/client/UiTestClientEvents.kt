package mejiroblight.mejiro_core.client

import mejiroblight.mejiro_core.MejiroCore
import net.neoforged.api.distmarker.Dist
import net.minecraft.client.Minecraft
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientTickEvent

@EventBusSubscriber(
    modid = MejiroCore.MOD_ID,
    value = [Dist.CLIENT]
)
object UiTestClientEvents {
    @JvmStatic
    @SubscribeEvent
    fun onClientTick(event: ClientTickEvent.Post) {
        while (UiTestModEvents.OPEN_UI_TEST.consumeClick()) {
            val minecraft = Minecraft.getInstance()
            if (minecraft.player != null) {
                minecraft.setScreen(UiTestScreen())
            }
        }
    }
}
