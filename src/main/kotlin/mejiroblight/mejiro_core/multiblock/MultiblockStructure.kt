package mejiroblight.mejiro_core.multiblock

import com.mojang.logging.LogUtils
import java.util.Objects
import java.util.function.Predicate
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import org.slf4j.Logger

abstract class MultiblockStructure protected constructor(
    pattern: MultiblockPattern,
    cancelEventWhenBroken: Predicate<BlockState>
) {
    private val pattern = Objects.requireNonNull(pattern, "pattern")
    private val cancelEventWhenBroken =
        Objects.requireNonNull(cancelEventWhenBroken, "cancelEventWhenBroken")

    fun registerHandlers() {
        pattern.registerHandlers(
            this::onBlockBroken,
            cancelEventWhenBroken,
            this::onStructureInvalidated
        )
    }

    protected fun findMatchingRotation(level: Level, anchor: BlockPos): Int =
        pattern.findMatchingRotation(level, anchor)

    protected fun matchesActive(level: Level, anchor: BlockPos, rotation: Int): Boolean =
        pattern.matchesActive(level, anchor, rotation)

    protected fun getPosition(
        anchor: BlockPos,
        rotation: Int,
        layer: Int,
        row: Int,
        column: Int
    ): BlockPos = pattern.getPosition(anchor, rotation, layer, row, column)

    protected fun getAnchor(
        position: BlockPos,
        rotation: Int,
        layer: Int,
        row: Int,
        column: Int
    ): BlockPos = pattern.getAnchor(position, rotation, layer, row, column)

    protected fun trackStructure(level: Level, anchor: BlockPos, rotation: Int) {
        pattern.track(level, anchor, rotation)
    }

    protected abstract fun onStructureBroken(
        level: Level,
        candidate: MultiblockPattern.Candidate
    ): Boolean

    protected open fun onStructureInvalidated(
        level: Level,
        candidate: MultiblockPattern.Candidate
    ): Boolean {
        if (matchesActive(level, candidate.anchor(), candidate.rotation())) return true
        onStructureBroken(level, candidate)
        return false
    }

    private fun onBlockBroken(
        level: Level,
        position: BlockPos,
        state: BlockState,
        candidate: MultiblockPattern.Candidate
    ): Boolean = onStructureBroken(level, candidate)

    companion object {
        private val LOGGER: Logger = LogUtils.getLogger()

        @JvmStatic
        protected fun restoreBlock(
            level: Level,
            position: BlockPos,
            state: BlockState,
            data: CompoundTag?
        ) {
            level.setBlock(position, state, Block.UPDATE_ALL)
            if (data == null) return
            val restoredEntity = BlockEntity.loadStatic(position, state, data, level.registryAccess())
            if (restoredEntity == null) {
                LOGGER.error("Failed to restore block entity at {}", position)
                return
            }
            level.setBlockEntity(restoredEntity)
        }
    }
}
