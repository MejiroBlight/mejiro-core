package mejiroblight.mejiro_core.ui

import java.util.function.Consumer
import net.minecraft.world.inventory.Slot

class UiSlotNode(private val slot: Slot) : UiNode<UiSlotNode>() {
    init {
        style(DEFAULT_STYLE)
    }

    override fun self(): UiSlotNode = this

    fun slot(): Slot = slot

    internal fun configureSlotStyle(configure: Consumer<UiStyle.Builder>) {
        style(Consumer { builder ->
            DEFAULT_STYLE.accept(builder)
            configure.accept(builder)
        })
    }

    override fun layoutChildren(content: LayoutRect) {}

    override fun measuredContentWidth(): Int = SLOT_CONTENT_SIZE

    override fun measuredContentHeight(): Int = SLOT_CONTENT_SIZE

    companion object {
        private const val SLOT_CONTENT_SIZE = 16
        private val DEFAULT_STYLE = Consumer<UiStyle.Builder> { builder ->
            builder.padding(1)
                .backgroundColor("#FF51473D")
                .border("#FF1B1815", 1)
        }
    }
}
