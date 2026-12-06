package mejiroblight.mejiro_core.client

import com.mojang.blaze3d.platform.InputConstants
import mejiroblight.mejiro_core.MejiroCore
import net.neoforged.api.distmarker.Dist
import net.minecraft.client.KeyMapping
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import org.lwjgl.glfw.GLFW

@EventBusSubscriber(
    modid = MejiroCore.MOD_ID,
    value = [Dist.CLIENT],
    bus = EventBusSubscriber.Bus.MOD
)
object UiTestModEvents {
    @JvmField
    val OPEN_UI_TEST = KeyMapping(
        "key.mejiro_core.open_ui_test",
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_F7,
        "key.categories.mejiro_core"
    )

    @JvmStatic
    @SubscribeEvent
    fun registerKeyMappings(event: RegisterKeyMappingsEvent) {
        event.register(OPEN_UI_TEST)
    }
}
