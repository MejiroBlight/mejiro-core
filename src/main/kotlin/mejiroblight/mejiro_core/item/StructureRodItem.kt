package mejiroblight.mejiro_core.item

import mejiroblight.mejiro_core.MejiroCore
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.component.CustomData
import net.minecraft.core.component.DataComponents
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent

class StructureRodItem(properties: Properties) : Item(properties) {
    enum class Mode(val translationKey: String) {
        CREATE("create"),
        COPY("copy"),
        PASTE("paste")
    }

    companion object {
        private const val MODE_KEY = "Mode"
        private const val COPY_KEY = "CopiedBlock"
        private const val STATE_KEY = "State"
        private const val BLOCK_ENTITY_KEY = "BlockEntity"

        fun onLeftClickBlock(event: PlayerInteractEvent.LeftClickBlock) {
            val stack = event.itemStack
            if (stack.item !is StructureRodItem) return
            event.isCanceled = true
            if (event.level.isClientSide) return

            val nextMode = Mode.values()[(mode(stack).ordinal + 1) % Mode.values().size]
            CustomData.update(DataComponents.CUSTOM_DATA, stack) { tag ->
                tag.putInt(MODE_KEY, nextMode.ordinal)
            }
            event.entity.displayClientMessage(
                Component.translatable("message.mejiro_core.structure_rod.mode.${nextMode.translationKey}"),
                true
            )
        }

        fun onRightClickBlock(event: PlayerInteractEvent.RightClickBlock) {
            val stack = event.itemStack
            if (stack.item !is StructureRodItem) return

            val selectedMode = mode(stack)
            val state = event.level.getBlockState(event.pos)
            val isSupportedSource = state.`is`(Blocks.JIGSAW) || state.`is`(Blocks.STRUCTURE_BLOCK)
            val shouldHandle = when (selectedMode) {
                Mode.CREATE, Mode.PASTE -> true
                Mode.COPY -> event.entity.isShiftKeyDown && isSupportedSource
            }
            if (!shouldHandle) return

            event.cancellationResult = InteractionResult.SUCCESS
            event.isCanceled = true
            val level = event.level as? ServerLevel ?: return
            when (selectedMode) {
                Mode.CREATE -> placeBlock(level, event, stack, if (event.entity.isShiftKeyDown) {
                    Blocks.STRUCTURE_BLOCK
                } else {
                    Blocks.JIGSAW
                })
                Mode.COPY -> copyBlock(level, event.pos, stack, event.entity)
                Mode.PASTE -> pasteBlock(level, event, stack)
            }
        }

        private fun mode(stack: ItemStack): Mode {
            val index = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getInt(MODE_KEY)
            return Mode.values().getOrElse(index) { Mode.CREATE }
        }

        private fun placeBlock(
            level: ServerLevel,
            event: PlayerInteractEvent.RightClickBlock,
            stack: ItemStack,
            block: Block
        ) {
            val context = BlockPlaceContext(
                level,
                event.entity,
                event.hand,
                stack,
                event.hitVec
            )
            if (!context.canPlace()) {
                event.entity.displayClientMessage(
                    Component.translatable("message.mejiro_core.structure_rod.cannot_place"),
                    true
                )
                return
            }
            val position = context.clickedPos
            val placedState = block.getStateForPlacement(context)
            if (placedState == null || !level.setBlock(position, placedState, Block.UPDATE_ALL)) {
                event.entity.displayClientMessage(
                    Component.translatable("message.mejiro_core.structure_rod.cannot_place"),
                    true
                )
                return
            }

            placedState.block.setPlacedBy(level, position, placedState, event.entity, stack)
            val soundType = placedState.getSoundType(level, position, event.entity)
            level.playSound(
                null,
                position,
                soundType.placeSound,
                SoundSource.BLOCKS,
                (soundType.volume + 1.0f) / 2.0f,
                soundType.pitch * 0.8f
            )
            event.entity.swing(event.hand, true)
            event.entity.awardStat(Stats.ITEM_USED.get(MejiroCore.STRUCTURE_ROD.get()))
        }

        private fun copyBlock(level: ServerLevel, position: BlockPos, stack: ItemStack, player: Player) {
            val state = level.getBlockState(position)
            val blockEntity = level.getBlockEntity(position)
            if ((state.`is`(Blocks.JIGSAW) || state.`is`(Blocks.STRUCTURE_BLOCK)) && blockEntity != null) {
                val copy = CompoundTag().apply {
                    put(STATE_KEY, NbtUtils.writeBlockState(state))
                    put(BLOCK_ENTITY_KEY, blockEntity.saveWithFullMetadata(level.registryAccess()))
                }
                CustomData.update(DataComponents.CUSTOM_DATA, stack) { tag ->
                    tag.put(COPY_KEY, copy)
                }
                player.displayClientMessage(
                    Component.translatable("message.mejiro_core.structure_rod.copied"),
                    true
                )
            } else {
                player.displayClientMessage(
                    Component.translatable("message.mejiro_core.structure_rod.not_copyable"),
                    true
                )
            }
        }

        private fun pasteBlock(level: ServerLevel, event: PlayerInteractEvent.RightClickBlock, stack: ItemStack) {
            val copy = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getCompound(COPY_KEY)
            if (!copy.contains(STATE_KEY) || !copy.contains(BLOCK_ENTITY_KEY)) {
                event.entity.displayClientMessage(
                    Component.translatable("message.mejiro_core.structure_rod.nothing_copied"),
                    true
                )
                return
            }
            val sourceState = NbtUtils.readBlockState(
                level.registryAccess().lookupOrThrow(Registries.BLOCK),
                copy.getCompound(STATE_KEY)
            )
            if (!sourceState.`is`(Blocks.JIGSAW) && !sourceState.`is`(Blocks.STRUCTURE_BLOCK)) {
                event.entity.displayClientMessage(
                    Component.translatable("message.mejiro_core.structure_rod.nothing_copied"),
                    true
                )
                return
            }

            val context = BlockPlaceContext(level, event.entity, event.hand, stack, event.hitVec)
            if (!context.canPlace()) {
                event.entity.displayClientMessage(
                    Component.translatable("message.mejiro_core.structure_rod.cannot_place"),
                    true
                )
                return
            }
            val position = context.clickedPos
            val placedState = sourceState.block.getStateForPlacement(context)
            if (placedState == null || !level.setBlock(position, placedState, Block.UPDATE_ALL)) {
                event.entity.displayClientMessage(
                    Component.translatable("message.mejiro_core.structure_rod.cannot_place"),
                    true
                )
                return
            }
            val blockEntity = level.getBlockEntity(position)
            if (blockEntity == null) {
                level.removeBlock(position, false)
                event.entity.displayClientMessage(
                    Component.translatable("message.mejiro_core.structure_rod.paste_failed"),
                    true
                )
                return
            }

            val blockEntityData = copy.getCompound(BLOCK_ENTITY_KEY).copy().apply {
                putInt("x", position.x)
                putInt("y", position.y)
                putInt("z", position.z)
            }
            blockEntity.loadWithComponents(blockEntityData, level.registryAccess())
            blockEntity.setChanged()
            level.sendBlockUpdated(position, placedState, placedState, Block.UPDATE_ALL)
            placedState.block.setPlacedBy(level, position, placedState, event.entity, stack)
            val soundType = placedState.getSoundType(level, position, event.entity)
            level.playSound(
                null,
                position,
                soundType.placeSound,
                SoundSource.BLOCKS,
                (soundType.volume + 1.0f) / 2.0f,
                soundType.pitch * 0.8f
            )
            event.entity.swing(event.hand, true)
            event.entity.awardStat(Stats.ITEM_USED.get(MejiroCore.STRUCTURE_ROD.get()))
        }
    }
}
