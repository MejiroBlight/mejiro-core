package mejiroblight.mejiro_core.multiblock;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class MultiblockPattern {
    private static final int ROTATION_COUNT = 4;
    private static final long VALIDATION_INTERVAL_TICKS = 20;
    private static final List<BreakRegistration> BREAK_REGISTRATIONS = new CopyOnWriteArrayList<>();
    private static final Map<Level, Set<TrackedStructure>> TRACKED_STRUCTURES = new WeakHashMap<>();

    private final String[][][] layers;
    private final int anchorRow;
    private final int anchorColumn;
    private final Map<String, CellMatcher> matchers;

    public MultiblockPattern(
            String[][][] layers,
            int anchorRow,
            int anchorColumn,
            Map<String, CellMatcher> matchers) {
        this.layers = copyAndValidateLayers(layers, anchorRow, anchorColumn, matchers);
        this.anchorRow = anchorRow;
        this.anchorColumn = anchorColumn;
        this.matchers = Map.copyOf(matchers);
    }

    public int findMatchingRotation(Level level, BlockPos anchor) {
        for (int rotation = 0; rotation < ROTATION_COUNT; rotation++) {
            if (matches(level, anchor, rotation)) {
                return rotation;
            }
        }
        return -1;
    }

    public boolean matches(Level level, BlockPos anchor, int rotation) {
        return matches(level, anchor, rotation, false);
    }

    public boolean matchesActive(Level level, BlockPos anchor, int rotation) {
        return matches(level, anchor, rotation, true);
    }

    public synchronized void registerHandlers(
            BreakHandler breakHandler,
            Predicate<BlockState> cancelEventWhenHandled,
            StructureValidator validator) {
        Objects.requireNonNull(breakHandler, "breakHandler");
        Objects.requireNonNull(cancelEventWhenHandled, "cancelEventWhenHandled");
        Objects.requireNonNull(validator, "validator");
        if (BREAK_REGISTRATIONS.stream().anyMatch(registration -> registration.pattern() == this)) {
            throw new IllegalStateException("Handlers are already registered for this pattern");
        }
        BREAK_REGISTRATIONS.add(new BreakRegistration(this, breakHandler, cancelEventWhenHandled, validator));
    }

    public void track(Level level, BlockPos anchor, int rotation) {
        if (level.isClientSide) {
            return;
        }
        Candidate candidate = new Candidate(anchor, rotation);
        TrackedStructure tracked = new TrackedStructure(this, candidate);
        synchronized (TRACKED_STRUCTURES) {
            TRACKED_STRUCTURES.computeIfAbsent(level, ignored -> new HashSet<>()).add(tracked);
        }
    }

    public BlockPos getPosition(BlockPos anchor, int rotation, int layer, int row, int column) {
        checkRotation(rotation);
        int x = column - anchorColumn;
        int z = row - anchorRow;
        return switch (rotation) {
            case 1 -> anchor.offset(-z, layer, x);
            case 2 -> anchor.offset(-x, layer, -z);
            case 3 -> anchor.offset(z, layer, -x);
            default -> anchor.offset(x, layer, z);
        };
    }

    public BlockPos getAnchor(BlockPos position, int rotation, int layer, int row, int column) {
        return position.subtract(getPosition(BlockPos.ZERO, rotation, layer, row, column)).immutable();
    }

    public List<Candidate> findCandidates(BlockPos position, BlockState state, boolean active) {
        List<Candidate> candidates = new ArrayList<>();
        for (int rotation = 0; rotation < ROTATION_COUNT; rotation++) {
            for (int layer = 0; layer < layers.length; layer++) {
                for (int row = 0; row < layers[layer].length; row++) {
                    for (int column = 0; column < layers[layer][row].length; column++) {
                        String cell = layers[layer][row][column];
                        if (!cell.isEmpty() && matchesCell(cell, state, active)) {
                            candidates.add(new Candidate(
                                    getAnchor(position, rotation, layer, row, column), rotation));
                        }
                    }
                }
            }
        }
        return List.copyOf(candidates);
    }

    private boolean matches(Level level, BlockPos anchor, int rotation, boolean active) {
        checkRotation(rotation);
        for (int layer = 0; layer < layers.length; layer++) {
            for (int row = 0; row < layers[layer].length; row++) {
                for (int column = 0; column < layers[layer][row].length; column++) {
                    BlockPos position = getPosition(anchor, rotation, layer, row, column);
                    if (level.isOutsideBuildHeight(position)
                            || !matchesCell(layers[layer][row][column], level.getBlockState(position), active)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean matchesCell(String cell, BlockState state, boolean active) {
        if (cell.isEmpty()) {
            return state.isAir();
        }
        return matchers.get(cell).matches(state, active);
    }

    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Level level = (Level) event.getLevel();
        if (level.isClientSide) {
            return;
        }
        BlockPos position = event.getPos();
        BlockState state = event.getState();
        for (BreakRegistration registration : BREAK_REGISTRATIONS) {
            for (Candidate candidate : registration.pattern().findCandidates(position, state, true)) {
                TrackedStructure tracked = new TrackedStructure(registration.pattern(), candidate);
                boolean wasTracked = removeTracked(level, tracked);
                boolean handled = registration.breakHandler().onBlockBroken(level, position, state, candidate);
                if (!handled && wasTracked) {
                    addTracked(level, tracked);
                }
                if (handled) {
                    if (registration.cancelEventWhenHandled().test(state)) {
                        event.setCanceled(true);
                    }
                    break;
                }
            }
        }
    }

    public static void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
        Level level = (Level) event.getLevel();
        if (level.isClientSide) {
            return;
        }
        BlockPos changedPosition = event.getPos();
        for (TrackedStructure tracked : trackedStructures(level)) {
            if (tracked.pattern().containsPosition(tracked.candidate(), changedPosition)) {
                validate(level, tracked);
            }
        }
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        Level level = event.getLevel();
        if (level.isClientSide || level.getGameTime() % VALIDATION_INTERVAL_TICKS != 0) {
            return;
        }
        for (TrackedStructure tracked : trackedStructures(level)) {
            validate(level, tracked);
        }
    }

    private boolean containsPosition(Candidate candidate, BlockPos position) {
        for (int layer = 0; layer < layers.length; layer++) {
            for (int row = 0; row < layers[layer].length; row++) {
                for (int column = 0; column < layers[layer][row].length; column++) {
                    if (getPosition(candidate.anchor(), candidate.rotation(), layer, row, column).equals(position)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void validate(Level level, TrackedStructure tracked) {
        MultiblockPattern pattern = tracked.pattern();
        Candidate candidate = tracked.candidate();
        if (!isTracked(level, tracked)
                || !isPatternLoaded(level, pattern, candidate)
                || pattern.matchesActive(level, candidate.anchor(), candidate.rotation())) {
            return;
        }

        if (!removeTracked(level, tracked)) {
            return;
        }
        BreakRegistration registration = registrationFor(pattern);
        if (registration != null && registration.validator().onInvalidated(level, candidate)) {
            addTracked(level, tracked);
        }
    }

    private static boolean isPatternLoaded(Level level, MultiblockPattern pattern, Candidate candidate) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        for (int layer = 0; layer < pattern.layers.length; layer++) {
            for (int row = 0; row < pattern.layers[layer].length; row++) {
                for (int column = 0; column < pattern.layers[layer][row].length; column++) {
                    BlockPos position = pattern.getPosition(
                            candidate.anchor(), candidate.rotation(), layer, row, column);
                    if (!level.isOutsideBuildHeight(position)
                            && !serverLevel.getChunkSource().hasChunk(position.getX() >> 4, position.getZ() >> 4)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean isTracked(Level level, TrackedStructure tracked) {
        synchronized (TRACKED_STRUCTURES) {
            Set<TrackedStructure> structures = TRACKED_STRUCTURES.get(level);
            return structures != null && structures.contains(tracked);
        }
    }

    private static boolean removeTracked(Level level, TrackedStructure tracked) {
        synchronized (TRACKED_STRUCTURES) {
            Set<TrackedStructure> structures = TRACKED_STRUCTURES.get(level);
            if (structures == null || !structures.remove(tracked)) {
                return false;
            }
            if (structures.isEmpty()) {
                TRACKED_STRUCTURES.remove(level);
            }
            return true;
        }
    }

    private static void addTracked(Level level, TrackedStructure tracked) {
        synchronized (TRACKED_STRUCTURES) {
            TRACKED_STRUCTURES.computeIfAbsent(level, ignored -> new HashSet<>()).add(tracked);
        }
    }

    private static List<TrackedStructure> trackedStructures(Level level) {
        synchronized (TRACKED_STRUCTURES) {
            Set<TrackedStructure> structures = TRACKED_STRUCTURES.get(level);
            return structures == null ? List.of() : List.copyOf(structures);
        }
    }

    private static BreakRegistration registrationFor(MultiblockPattern pattern) {
        for (BreakRegistration registration : BREAK_REGISTRATIONS) {
            if (registration.pattern() == pattern) {
                return registration;
            }
        }
        return null;
    }

    private static String[][][] copyAndValidateLayers(
            String[][][] layers,
            int anchorRow,
            int anchorColumn,
            Map<String, CellMatcher> matchers) {
        Objects.requireNonNull(layers, "layers");
        Objects.requireNonNull(matchers, "matchers");
        if (layers.length == 0 || layers[0].length == 0 || layers[0][0].length == 0) {
            throw new IllegalArgumentException("A multiblock pattern must contain at least one cell");
        }

        int rowCount = layers[0].length;
        int columnCount = layers[0][0].length;
        if (anchorRow < 0 || anchorRow >= rowCount || anchorColumn < 0 || anchorColumn >= columnCount) {
            throw new IllegalArgumentException("The anchor must be inside the pattern footprint");
        }

        String[][][] copy = new String[layers.length][rowCount][columnCount];
        for (int layer = 0; layer < layers.length; layer++) {
            if (layers[layer].length != rowCount) {
                throw new IllegalArgumentException("All pattern layers must have the same number of rows");
            }
            for (int row = 0; row < rowCount; row++) {
                if (layers[layer][row].length != columnCount) {
                    throw new IllegalArgumentException("All pattern rows must have the same number of columns");
                }
                for (int column = 0; column < columnCount; column++) {
                    String cell = Objects.requireNonNull(layers[layer][row][column], "pattern cell");
                    if (!cell.isEmpty() && !matchers.containsKey(cell)) {
                        throw new IllegalArgumentException("No matcher registered for pattern cell: " + cell);
                    }
                    copy[layer][row][column] = cell;
                }
            }
        }
        return copy;
    }

    private static void checkRotation(int rotation) {
        if (rotation < 0 || rotation >= ROTATION_COUNT) {
            throw new IllegalArgumentException("Rotation must be between 0 and 3: " + rotation);
        }
    }

    @FunctionalInterface
    public interface CellMatcher {
        boolean matches(BlockState state, boolean active);
    }

    @FunctionalInterface
    public interface BreakHandler {
        boolean onBlockBroken(Level level, BlockPos position, BlockState state, Candidate candidate);
    }

    @FunctionalInterface
    public interface StructureValidator {
        boolean onInvalidated(Level level, Candidate candidate);
    }

    private record BreakRegistration(
            MultiblockPattern pattern,
            BreakHandler breakHandler,
            Predicate<BlockState> cancelEventWhenHandled,
            StructureValidator validator) {
    }

    private record TrackedStructure(MultiblockPattern pattern, Candidate candidate) {
    }

    public record Candidate(BlockPos anchor, int rotation) {
        public Candidate {
            anchor = anchor.immutable();
            checkRotation(rotation);
        }
    }
}
