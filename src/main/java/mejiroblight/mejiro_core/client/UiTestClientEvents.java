package mejiroblight.mejiro_core.client;

import mejiroblight.mejiro_core.MejiroCore;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class UiTestClientEvents {
    private UiTestClientEvents() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(UiTestModEvents::registerKeyMappings);
        NeoForge.EVENT_BUS.addListener(UiTestClientEvents::onClientTick);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (UiTestModEvents.OPEN_UI_TEST.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null) {
                minecraft.setScreen(new UiTestScreen());
            }
        }
    }
}
