package mejiroblight.mejiro_core;

import mejiroblight.mejiro_core.multiblock.MultiblockPattern;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(MejiroCore.MOD_ID)
public class MejiroCore {
    public static final String MOD_ID = "mejiro_core";

    public MejiroCore() {
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onBlockBreak);
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onNeighborNotify);
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onLevelTick);
    }
}
