package mejiroblight.mejiro_core;

import mejiroblight.mejiro_core.multiblock.MultiblockPattern;
import mejiroblight.mejiro_core.client.UiTestClientEvents;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

@Mod(MejiroCore.MOD_ID)
public class MejiroCore {
    public static final String MOD_ID = "mejiro_core";

    public MejiroCore(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onBlockBreak);
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onNeighborNotify);
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onLevelTick);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            UiTestClientEvents.register(modEventBus);
        }
    }
}
