package mejiroblight.mejiro_core.ui.demo

import mejiroblight.mejiro_core.MejiroCore
import net.minecraft.client.Minecraft
import net.minecraft.commands.Commands
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent

@EventBusSubscriber(modid = MejiroCore.MOD_ID, value = [Dist.CLIENT])
object UiDemoClientCommands {
    @JvmStatic
    @SubscribeEvent
    fun registerCommands(event: RegisterClientCommandsEvent) {
        event.dispatcher.register(
            Commands.literal("mejiro_ui_test").executes {
                Minecraft.getInstance().setScreen(UiTestScreen())
                1
            }
        )
    }
}
