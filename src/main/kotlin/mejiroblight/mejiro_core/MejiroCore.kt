package mejiroblight.mejiro_core

import mejiroblight.mejiro_core.multiblock.MultiblockPattern
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge

@Mod(MejiroCore.MOD_ID)
class MejiroCore(modEventBus: IEventBus) {
    init {
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onBlockBreak)
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onNeighborNotify)
        NeoForge.EVENT_BUS.addListener(MultiblockPattern::onLevelTick)
    }

    companion object {
        const val MOD_ID = "mejiro_core"
    }
}
