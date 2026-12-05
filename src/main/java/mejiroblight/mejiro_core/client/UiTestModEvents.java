package mejiroblight.mejiro_core.client;

import com.mojang.blaze3d.platform.InputConstants;
import mejiroblight.mejiro_core.MejiroCore;
import net.minecraft.client.KeyMapping;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public final class UiTestModEvents {
    public static final KeyMapping OPEN_UI_TEST = new KeyMapping(
            "key.mejiro_core.open_ui_test",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F7,
            "key.categories.mejiro_core");

    private UiTestModEvents() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_UI_TEST);
    }
}
