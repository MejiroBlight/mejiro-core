package mejiroblight.mejiro_core.ui.demo

import mejiroblight.mejiro_core.MejiroCore
import mejiroblight.mejiro_core.ui.UiSlotMenu
import net.minecraft.commands.Commands
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.inventory.ContainerData
import net.minecraft.world.inventory.SimpleContainerData
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent

class UiSlotDemoMenu private constructor(
    containerId: Int,
    inventory: Inventory,
    private val sampleContainer: Container,
    private val progressData: ContainerData
) : UiSlotMenu(MejiroCore.UI_SLOT_DEMO_MENU.get(), containerId) {
    constructor(containerId: Int, inventory: Inventory, buffer: RegistryFriendlyByteBuf?) :
        this(
            containerId,
            inventory,
            SimpleContainer(SAMPLE_SLOT_COUNT),
            createProgressData()
        )

    init {
        addUiSlot(SAMPLE_IRON_SLOT, sampleContainer, 0)
        addUiSlot(SAMPLE_GOLD_SLOT, sampleContainer, 1)
        addUiSlot(SAMPLE_EMERALD_SLOT, sampleContainer, 2)
        addDataSlots(progressData)
    }

    fun progress(): Int = progressData.get(PROGRESS_INDEX)

    fun processDuration(): Int = progressData.get(DURATION_INDEX)

    fun advanceProcessing() {
        val duration = processDuration()
        if (duration <= 0) return
        val nextProgress = progress() + 1
        progressData.set(PROGRESS_INDEX, if (nextProgress >= duration) 0 else nextProgress)
    }

    override fun quickMoveStack(player: Player, slotIndex: Int): ItemStack = ItemStack.EMPTY

    override fun stillValid(player: Player): Boolean = true

    companion object {
        const val SAMPLE_IRON_SLOT = "sample.iron"
        const val SAMPLE_GOLD_SLOT = "sample.gold"
        const val SAMPLE_EMERALD_SLOT = "sample.emerald"
        private const val SAMPLE_SLOT_COUNT = 3
        private const val PROGRESS_INDEX = 0
        private const val DURATION_INDEX = 1
        private const val PROCESS_DURATION = 200
        private const val PROGRESS_DATA_SIZE = 2

        private fun createProgressData(): ContainerData =
            SimpleContainerData(PROGRESS_DATA_SIZE).apply {
                set(DURATION_INDEX, PROCESS_DURATION)
            }

        @JvmStatic
        fun registerCommands(event: RegisterCommandsEvent) {
            event.dispatcher.register(
                Commands.literal("mejiro_core")
                    .then(
                        Commands.literal("ui_slots").executes { context ->
                            val player = context.source.playerOrException
                            val container = SimpleContainer(SAMPLE_SLOT_COUNT).apply {
                                setItem(0, ItemStack(Items.IRON_INGOT, 12))
                                setItem(1, ItemStack(Items.GOLD_INGOT, 5))
                                setItem(2, ItemStack(Items.EMERALD, 3))
                            }
                            openDemo(player, container)
                            1
                        }
                    )
            )
        }

        @JvmStatic
        fun onPlayerTick(event: PlayerTickEvent.Post) {
            val player = event.entity as? ServerPlayer ?: return
            (player.containerMenu as? UiSlotDemoMenu)?.advanceProcessing()
        }

        private fun openDemo(player: ServerPlayer, container: Container) {
            player.openMenu(
                SimpleMenuProvider(
                    { containerId, inventory, _ ->
                        UiSlotDemoMenu(containerId, inventory, container, createProgressData())
                    },
                    Component.literal("UI Slot Demo")
                )
            )
        }
    }
}
