package mejiroblight.mejiro_core.multiblock

import java.util.ArrayList
import java.util.Collections
import java.util.HashMap
import java.util.HashSet
import java.util.Objects
import java.util.WeakHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Predicate
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.event.level.BlockEvent
import net.neoforged.neoforge.event.tick.LevelTickEvent

class MultiblockPattern(
    layers: Array<Array<Array<String>>>,
    private val anchorRow: Int,
    private val anchorColumn: Int,
    matchers: Map<String, CellMatcher>
) {
    private val layers = copyAndValidateLayers(layers, anchorRow, anchorColumn, matchers)
    private val matchers: Map<String, CellMatcher> = immutableMatcherCopy(matchers)

    fun findMatchingRotation(level: Level, anchor: BlockPos): Int {
        for (rotation in 0 until ROTATION_COUNT) {
            if (matches(level, anchor, rotation)) return rotation
        }
        return -1
    }

    fun matches(level: Level, anchor: BlockPos, rotation: Int): Boolean =
        matches(level, anchor, rotation, false)

    fun matchesActive(level: Level, anchor: BlockPos, rotation: Int): Boolean =
        matches(level, anchor, rotation, true)

    @Synchronized
    fun registerHandlers(
        breakHandler: BreakHandler,
        cancelEventWhenHandled: Predicate<BlockState>,
        validator: StructureValidator
    ) {
        Objects.requireNonNull(breakHandler, "breakHandler")
        Objects.requireNonNull(cancelEventWhenHandled, "cancelEventWhenHandled")
        Objects.requireNonNull(validator, "validator")
        if (BREAK_REGISTRATIONS.any { it.pattern === this }) {
            throw IllegalStateException("Handlers are already registered for this pattern")
        }
        BREAK_REGISTRATIONS.add(BreakRegistration(this, breakHandler, cancelEventWhenHandled, validator))
    }

    fun track(level: Level, anchor: BlockPos, rotation: Int) {
        if (level.isClientSide) return
        val tracked = TrackedStructure(this, Candidate(anchor, rotation))
        synchronized(TRACKED_STRUCTURES) {
            TRACKED_STRUCTURES.getOrPut(level) { HashSet() }.add(tracked)
        }
    }

    fun getPosition(
        anchor: BlockPos,
        rotation: Int,
        layer: Int,
        row: Int,
        column: Int
    ): BlockPos {
        checkRotation(rotation)
        val x = column - anchorColumn
        val z = row - anchorRow
        return when (rotation) {
            1 -> anchor.offset(-z, layer, x)
            2 -> anchor.offset(-x, layer, -z)
            3 -> anchor.offset(z, layer, -x)
            else -> anchor.offset(x, layer, z)
        }
    }

    fun getAnchor(
        position: BlockPos,
        rotation: Int,
        layer: Int,
        row: Int,
        column: Int
    ): BlockPos = position.subtract(getPosition(BlockPos.ZERO, rotation, layer, row, column)).immutable()

    fun findCandidates(position: BlockPos, state: BlockState, active: Boolean): List<Candidate> {
        val candidates = ArrayList<Candidate>()
        for (rotation in 0 until ROTATION_COUNT) {
            for (layer in layers.indices) {
                for (row in layers[layer].indices) {
                    for (column in layers[layer][row].indices) {
                        val cell = layers[layer][row][column]
                        if (cell.isNotEmpty() && matchesCell(cell, state, active)) {
                            candidates.add(
                                Candidate(getAnchor(position, rotation, layer, row, column), rotation)
                            )
                        }
                    }
                }
            }
        }
        return Collections.unmodifiableList(candidates)
    }

    private fun matches(level: Level, anchor: BlockPos, rotation: Int, active: Boolean): Boolean {
        checkRotation(rotation)
        for (layer in layers.indices) {
            for (row in layers[layer].indices) {
                for (column in layers[layer][row].indices) {
                    val position = getPosition(anchor, rotation, layer, row, column)
                    if (level.isOutsideBuildHeight(position) ||
                        !matchesCell(layers[layer][row][column], level.getBlockState(position), active)
                    ) {
                        return false
                    }
                }
            }
        }
        return true
    }

    private fun matchesCell(cell: String, state: BlockState, active: Boolean): Boolean {
        if (cell.isEmpty()) return state.isAir
        return matchers.getValue(cell).matches(state, active)
    }

    private fun containsPosition(candidate: Candidate, position: BlockPos): Boolean {
        for (layer in layers.indices) {
            for (row in layers[layer].indices) {
                for (column in layers[layer][row].indices) {
                    if (getPosition(
                            candidate.anchor(),
                            candidate.rotation(),
                            layer,
                            row,
                            column
                        ) == position
                    ) {
                        return true
                    }
                }
            }
        }
        return false
    }

    fun interface CellMatcher {
        fun matches(state: BlockState, active: Boolean): Boolean
    }

    fun interface BreakHandler {
        fun onBlockBroken(level: Level, position: BlockPos, state: BlockState, candidate: Candidate): Boolean
    }

    fun interface StructureValidator {
        fun onInvalidated(level: Level, candidate: Candidate): Boolean
    }

    class Candidate(anchor: BlockPos, rotation: Int) {
        private val anchorValue = anchor.immutable()
        private val rotationValue = rotation

        init {
            checkRotation(rotation)
        }

        fun anchor(): BlockPos = anchorValue
        fun rotation(): Int = rotationValue

        override fun equals(other: Any?): Boolean =
            this === other || other is Candidate &&
                anchorValue == other.anchorValue && rotationValue == other.rotationValue

        override fun hashCode(): Int = 31 * anchorValue.hashCode() + rotationValue

        override fun toString(): String =
            "Candidate[anchor=$anchorValue, rotation=$rotationValue]"
    }

    private data class BreakRegistration(
        val pattern: MultiblockPattern,
        val breakHandler: BreakHandler,
        val cancelEventWhenHandled: Predicate<BlockState>,
        val validator: StructureValidator
    )

    private data class TrackedStructure(val pattern: MultiblockPattern, val candidate: Candidate)

    companion object {
        private const val ROTATION_COUNT = 4
        private const val VALIDATION_INTERVAL_TICKS = 20L
        private val BREAK_REGISTRATIONS = CopyOnWriteArrayList<BreakRegistration>()
        private val TRACKED_STRUCTURES: MutableMap<Level, MutableSet<TrackedStructure>> = WeakHashMap()

        @JvmStatic
        fun onBlockBreak(event: BlockEvent.BreakEvent) {
            val level = event.level as Level
            if (level.isClientSide) return
            val position = event.pos
            val state = event.state
            for (registration in BREAK_REGISTRATIONS) {
                for (candidate in registration.pattern.findCandidates(position, state, true)) {
                    val tracked = TrackedStructure(registration.pattern, candidate)
                    val wasTracked = removeTracked(level, tracked)
                    val handled = registration.breakHandler.onBlockBroken(level, position, state, candidate)
                    if (!handled && wasTracked) addTracked(level, tracked)
                    if (handled) {
                        if (registration.cancelEventWhenHandled.test(state)) event.isCanceled = true
                        break
                    }
                }
            }
        }

        @JvmStatic
        fun onNeighborNotify(event: BlockEvent.NeighborNotifyEvent) {
            val level = event.level as Level
            if (level.isClientSide) return
            val changedPosition = event.pos
            for (tracked in trackedStructures(level)) {
                if (tracked.pattern.containsPosition(tracked.candidate, changedPosition)) {
                    validate(level, tracked)
                }
            }
        }

        @JvmStatic
        fun onLevelTick(event: LevelTickEvent.Post) {
            val level = event.level
            if (level.isClientSide || level.gameTime % VALIDATION_INTERVAL_TICKS != 0L) return
            for (tracked in trackedStructures(level)) validate(level, tracked)
        }

        private fun validate(level: Level, tracked: TrackedStructure) {
            val pattern = tracked.pattern
            val candidate = tracked.candidate
            if (!isTracked(level, tracked) ||
                !isPatternLoaded(level, pattern, candidate) ||
                pattern.matchesActive(level, candidate.anchor(), candidate.rotation())
            ) {
                return
            }

            if (!removeTracked(level, tracked)) return
            val registration = registrationFor(pattern)
            if (registration != null && registration.validator.onInvalidated(level, candidate)) {
                addTracked(level, tracked)
            }
        }

        private fun isPatternLoaded(
            level: Level,
            pattern: MultiblockPattern,
            candidate: Candidate
        ): Boolean {
            val serverLevel = level as? ServerLevel ?: return false
            for (layer in pattern.layers.indices) {
                for (row in pattern.layers[layer].indices) {
                    for (column in pattern.layers[layer][row].indices) {
                        val position = pattern.getPosition(
                            candidate.anchor(),
                            candidate.rotation(),
                            layer,
                            row,
                            column
                        )
                        if (!level.isOutsideBuildHeight(position) &&
                            !serverLevel.chunkSource.hasChunk(position.x shr 4, position.z shr 4)
                        ) {
                            return false
                        }
                    }
                }
            }
            return true
        }

        private fun isTracked(level: Level, tracked: TrackedStructure): Boolean =
            synchronized(TRACKED_STRUCTURES) {
                TRACKED_STRUCTURES[level]?.contains(tracked) == true
            }

        private fun removeTracked(level: Level, tracked: TrackedStructure): Boolean =
            synchronized(TRACKED_STRUCTURES) {
                val structures = TRACKED_STRUCTURES[level] ?: return@synchronized false
                if (!structures.remove(tracked)) return@synchronized false
                if (structures.isEmpty()) TRACKED_STRUCTURES.remove(level)
                true
            }

        private fun addTracked(level: Level, tracked: TrackedStructure) {
            synchronized(TRACKED_STRUCTURES) {
                TRACKED_STRUCTURES.getOrPut(level) { HashSet() }.add(tracked)
            }
        }

        private fun trackedStructures(level: Level): List<TrackedStructure> =
            synchronized(TRACKED_STRUCTURES) {
                TRACKED_STRUCTURES[level]?.let(::ArrayList) ?: emptyList()
            }

        private fun registrationFor(pattern: MultiblockPattern): BreakRegistration? =
            BREAK_REGISTRATIONS.firstOrNull { it.pattern === pattern }

        private fun immutableMatcherCopy(matchers: Map<String, CellMatcher>): Map<String, CellMatcher> {
            Objects.requireNonNull(matchers, "matchers")
            val copy = HashMap<String, CellMatcher>()
            for ((key, value) in matchers) {
                copy[Objects.requireNonNull(key, "matcher key")] =
                    Objects.requireNonNull(value, "matcher")
            }
            return Collections.unmodifiableMap(copy)
        }

        private fun copyAndValidateLayers(
            layers: Array<Array<Array<String>>>,
            anchorRow: Int,
            anchorColumn: Int,
            matchers: Map<String, CellMatcher>
        ): Array<Array<Array<String>>> {
            Objects.requireNonNull(layers, "layers")
            Objects.requireNonNull(matchers, "matchers")
            if (layers.isEmpty() || layers[0].isEmpty() || layers[0][0].isEmpty()) {
                throw IllegalArgumentException("A multiblock pattern must contain at least one cell")
            }

            val rowCount = layers[0].size
            val columnCount = layers[0][0].size
            if (anchorRow < 0 || anchorRow >= rowCount ||
                anchorColumn < 0 || anchorColumn >= columnCount
            ) {
                throw IllegalArgumentException("The anchor must be inside the pattern footprint")
            }

            val copy = Array(layers.size) { Array(rowCount) { Array(columnCount) { "" } } }
            for (layer in layers.indices) {
                if (layers[layer].size != rowCount) {
                    throw IllegalArgumentException("All pattern layers must have the same number of rows")
                }
                for (row in 0 until rowCount) {
                    if (layers[layer][row].size != columnCount) {
                        throw IllegalArgumentException(
                            "All pattern rows must have the same number of columns"
                        )
                    }
                    for (column in 0 until columnCount) {
                        val cell = Objects.requireNonNull(
                            layers[layer][row][column],
                            "pattern cell"
                        )
                        if (cell.isNotEmpty() && !matchers.containsKey(cell)) {
                            throw IllegalArgumentException("No matcher registered for pattern cell: $cell")
                        }
                        copy[layer][row][column] = cell
                    }
                }
            }
            return copy
        }

        private fun checkRotation(rotation: Int) {
            if (rotation !in 0 until ROTATION_COUNT) {
                throw IllegalArgumentException("Rotation must be between 0 and 3: $rotation")
            }
        }
    }
}
