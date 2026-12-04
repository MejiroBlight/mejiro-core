package mejiroblight.mejiro_core.multiblock;

import java.util.Objects;
import java.util.function.Predicate;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public abstract class MultiblockStructure {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final MultiblockPattern pattern;
    private final Predicate<BlockState> cancelEventWhenBroken;

    protected MultiblockStructure(
            MultiblockPattern pattern, Predicate<BlockState> cancelEventWhenBroken) {
        this.pattern = Objects.requireNonNull(pattern, "pattern");
        this.cancelEventWhenBroken = Objects.requireNonNull(cancelEventWhenBroken, "cancelEventWhenBroken");
    }

    public final void registerHandlers() {
        pattern.registerHandlers(
                this::onBlockBroken,
                cancelEventWhenBroken,
                this::onStructureInvalidated);
    }

    protected final int findMatchingRotation(Level level, BlockPos anchor) {
        return pattern.findMatchingRotation(level, anchor);
    }

    protected final boolean matchesActive(Level level, BlockPos anchor, int rotation) {
        return pattern.matchesActive(level, anchor, rotation);
    }

    protected final BlockPos getPosition(BlockPos anchor, int rotation, int layer, int row, int column) {
        return pattern.getPosition(anchor, rotation, layer, row, column);
    }

    protected final BlockPos getAnchor(BlockPos position, int rotation, int layer, int row, int column) {
        return pattern.getAnchor(position, rotation, layer, row, column);
    }

    protected final void trackStructure(Level level, BlockPos anchor, int rotation) {
        pattern.track(level, anchor, rotation);
    }

    protected static void restoreBlock(Level level, BlockPos position, BlockState state, CompoundTag data) {
        level.setBlock(position, state, Block.UPDATE_ALL);
        if (data == null) {
            return;
        }
        BlockEntity restoredEntity = BlockEntity.loadStatic(position, state, data, level.registryAccess());
        if (restoredEntity == null) {
            LOGGER.error("Failed to restore block entity at {}", position);
            return;
        }
        level.setBlockEntity(restoredEntity);
    }

    protected abstract boolean onStructureBroken(Level level, MultiblockPattern.Candidate candidate);

    protected boolean onStructureInvalidated(Level level, MultiblockPattern.Candidate candidate) {
        if (matchesActive(level, candidate.anchor(), candidate.rotation())) {
            return true;
        }
        onStructureBroken(level, candidate);
        return false;
    }

    private boolean onBlockBroken(
            Level level, BlockPos position, BlockState state, MultiblockPattern.Candidate candidate) {
        return onStructureBroken(level, candidate);
    }
}
