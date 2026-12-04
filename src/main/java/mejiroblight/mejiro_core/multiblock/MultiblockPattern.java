package mejiroblight.mejiro_core.multiblock;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class MultiblockPattern {
    private static final int ROTATION_COUNT = 4;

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

    public record Candidate(BlockPos anchor, int rotation) {
        public Candidate {
            anchor = anchor.immutable();
            checkRotation(rotation);
        }
    }
}
