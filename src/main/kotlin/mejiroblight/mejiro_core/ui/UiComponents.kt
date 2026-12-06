package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.BiFunction
import java.util.function.BooleanSupplier
import java.util.function.Consumer
import java.util.function.DoubleConsumer
import java.util.function.DoubleSupplier
import java.util.function.IntConsumer
import java.util.function.IntSupplier
import java.util.function.Supplier
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

object UiComponents {
    private val defaultStyle = Consumer<UiStyle.Builder> {}
    private const val DEFAULT_SLOT_GRID_COLUMNS = 9
    private const val MAIN_INVENTORY_SLOT_COUNT = 27
    private const val HOTBAR_SLOT_COUNT = 9
    private const val PLAYER_INVENTORY_SLOT_COUNT =
        MAIN_INVENTORY_SLOT_COUNT + HOTBAR_SLOT_COUNT

    @JvmStatic
    fun div(vararg children: UiNode<*>): DivNode = div(defaultStyle, *children)

    @JvmStatic
    fun div(style: Consumer<UiStyle.Builder>, vararg children: UiNode<*>): DivNode =
        styled(DivNode().children(*children), style)

    @JvmStatic
    fun state(
        polling: Supplier<*>,
        vararg children: UiNode<*>
    ): StateNode = StateNode(polling, *children)

    @JvmStatic
    fun state(
        polling: Supplier<*>,
        style: Consumer<UiStyle.Builder>,
        vararg children: UiNode<*>
    ): StateNode = styled(StateNode(polling, *children), style)

    @JvmStatic
    fun state(
        polling: Array<out Supplier<*>>,
        vararg children: UiNode<*>
    ): StateNode = StateNode(polling, *children)

    @JvmStatic
    fun state(
        polling: Array<out Supplier<*>>,
        style: Consumer<UiStyle.Builder>,
        vararg children: UiNode<*>
    ): StateNode = styled(StateNode(polling, *children), style)

    @JvmStatic
    fun condition(
        condition: Supplier<Boolean>,
        vararg children: UiNode<*>
    ): ConditionalNode = ConditionalNode(condition, *children)

    @JvmStatic
    fun condition(
        condition: Supplier<Boolean>,
        style: Consumer<UiStyle.Builder>,
        vararg children: UiNode<*>
    ): ConditionalNode = styled(ConditionalNode(condition, *children), style)

    @JvmStatic
    fun <T> each(
        items: List<T>,
        style: Consumer<UiStyle.Builder>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = styled(EachNode(items, itemFactory), style)

    @JvmStatic
    fun <T> each(
        items: Supplier<out List<T>>,
        style: Consumer<UiStyle.Builder>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = styled(EachNode(items, itemFactory), style)

    @JvmStatic
    fun button(label: Supplier<String>, onClick: UiEventHandler<ClickEvent>): ButtonNode =
        ButtonNode(label).onClick(Objects.requireNonNull(onClick, "onClick"))

    @JvmStatic
    fun button(
        style: Consumer<UiStyle.Builder>,
        label: Supplier<String>,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode = styled(button(label, onClick), style)

    @JvmStatic
    fun buttonComponent(
        label: Supplier<Component>,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode =
        ButtonNode.fromComponent(label).onClick(Objects.requireNonNull(onClick, "onClick"))

    @JvmStatic
    fun buttonComponent(
        style: Consumer<UiStyle.Builder>,
        label: Supplier<Component>,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode = styled(buttonComponent(label, onClick), style)

    @JvmStatic
    fun button(label: String, onClick: UiEventHandler<ClickEvent>): ButtonNode =
        button(Supplier { label }, onClick)

    @JvmStatic
    fun button(
        style: Consumer<UiStyle.Builder>,
        label: String,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode = button(style, Supplier { label }, onClick)

    @JvmStatic
    fun button(label: Component, onClick: UiEventHandler<ClickEvent>): ButtonNode =
        ButtonNode(label).onClick(Objects.requireNonNull(onClick, "onClick"))

    @JvmStatic
    fun button(
        style: Consumer<UiStyle.Builder>,
        label: Component,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode = styled(button(label, onClick), style)

    @JvmStatic
    fun textField(value: Supplier<String>, onChanged: Consumer<String>): TextFieldNode =
        TextFieldNode(value, onChanged, Component.empty())

    @JvmStatic
    fun textField(
        style: Consumer<UiStyle.Builder>,
        value: Supplier<String>,
        onChanged: Consumer<String>
    ): TextFieldNode = styled(textField(value, onChanged), style)

    @JvmStatic
    fun textField(
        value: Supplier<String>,
        onChanged: Consumer<String>,
        placeholder: Component
    ): TextFieldNode = TextFieldNode(value, onChanged, placeholder)

    @JvmStatic
    fun textField(
        style: Consumer<UiStyle.Builder>,
        value: Supplier<String>,
        onChanged: Consumer<String>,
        placeholder: Component
    ): TextFieldNode = styled(textField(value, onChanged, placeholder), style)

    @JvmStatic
    fun slider(
        minimum: Double,
        maximum: Double,
        value: DoubleSupplier,
        onChanged: DoubleConsumer
    ): SliderNode = SliderNode(minimum, maximum, value, onChanged)

    @JvmStatic
    fun slider(
        style: Consumer<UiStyle.Builder>,
        minimum: Double,
        maximum: Double,
        value: DoubleSupplier,
        onChanged: DoubleConsumer
    ): SliderNode = styled(slider(minimum, maximum, value, onChanged), style)

    @JvmStatic
    fun radio(
        label: Component,
        selected: BooleanSupplier,
        onSelect: Runnable
    ): RadioNode = RadioNode(label, selected, onSelect)

    @JvmStatic
    fun radio(
        style: Consumer<UiStyle.Builder>,
        label: Component,
        selected: BooleanSupplier,
        onSelect: Runnable
    ): RadioNode = styled(radio(label, selected, onSelect), style)

    @JvmStatic
    fun radio(
        label: String,
        selected: BooleanSupplier,
        onSelect: Runnable
    ): RadioNode = radio(Component.literal(label), selected, onSelect)

    @JvmStatic
    fun radio(
        style: Consumer<UiStyle.Builder>,
        label: String,
        selected: BooleanSupplier,
        onSelect: Runnable
    ): RadioNode = styled(radio(label, selected, onSelect), style)

    @JvmStatic
    fun selectBox(
        options: List<Component>,
        selectedIndex: IntSupplier,
        onSelected: IntConsumer
    ): SelectBoxNode = SelectBoxNode(options, selectedIndex, onSelected)

    @JvmStatic
    fun selectBox(
        style: Consumer<UiStyle.Builder>,
        options: List<Component>,
        selectedIndex: IntSupplier,
        onSelected: IntConsumer
    ): SelectBoxNode = styled(selectBox(options, selectedIndex, onSelected), style)

    @JvmStatic
    fun text(text: Supplier<String>): TextNode {
        Objects.requireNonNull(text, "text")
        return TextNode(Supplier {
            Component.literal(Objects.requireNonNull(text.get(), "text supplier returned null"))
        })
    }

    @JvmStatic
    fun text(style: Consumer<UiStyle.Builder>, text: Supplier<String>): TextNode =
        styled(text(text), style)

    @JvmStatic
    fun textComponent(text: Supplier<Component>): TextNode =
        TextNode(Objects.requireNonNull(text, "text"))

    @JvmStatic
    fun textComponent(
        style: Consumer<UiStyle.Builder>,
        text: Supplier<Component>
    ): TextNode = styled(textComponent(text), style)

    @JvmStatic
    fun text(text: String): TextNode = text(Supplier { text })

    @JvmStatic
    fun text(style: Consumer<UiStyle.Builder>, text: String): TextNode =
        text(style, Supplier { text })

    @JvmStatic
    fun text(text: Component): TextNode = textComponent(Supplier { text })

    @JvmStatic
    fun text(style: Consumer<UiStyle.Builder>, text: Component): TextNode =
        textComponent(style, Supplier { text })

    @JvmStatic
    fun label(text: Supplier<Component>): TextNode =
        textComponent(text)

    @JvmStatic
    fun label(style: Consumer<UiStyle.Builder>, text: Supplier<Component>): TextNode =
        styled(label(text), style)

    @JvmStatic
    fun label(text: Component): TextNode = label(Supplier { text })

    @JvmStatic
    fun label(style: Consumer<UiStyle.Builder>, text: Component): TextNode =
        label(style, Supplier { text })

    @JvmStatic
    fun item(item: Supplier<ItemStack>): ItemNode =
        ItemNode(Objects.requireNonNull(item, "item"))

    @JvmStatic
    fun item(style: Consumer<UiStyle.Builder>, item: Supplier<ItemStack>): ItemNode =
        styled(item(item), style)

    @JvmStatic
    fun item(item: ItemStack): ItemNode {
        Objects.requireNonNull(item, "item")
        return item(Supplier { item })
    }

    @JvmStatic
    fun item(style: Consumer<UiStyle.Builder>, item: ItemStack): ItemNode =
        item(style, Supplier { Objects.requireNonNull(item, "item") })

    @JvmStatic
    fun slot(slot: Slot): UiSlotNode =
        UiSlotNode(Objects.requireNonNull(slot, "slot"))

    @JvmStatic
    fun slot(style: Consumer<UiStyle.Builder>, slot: Slot): UiSlotNode =
        styled(slot(slot), style)

    @JvmStatic
    fun slotGrid(slots: List<Slot>): DivNode =
        slotGrid(slots, DEFAULT_SLOT_GRID_COLUMNS)

    @JvmStatic
    fun slotGrid(slots: List<Slot>, columns: Int): DivNode =
        slotGrid(defaultStyle, slots, columns)

    @JvmStatic
    fun slotGrid(
        style: Consumer<UiStyle.Builder>,
        slots: List<Slot>
    ): DivNode = slotGrid(style, slots, DEFAULT_SLOT_GRID_COLUMNS)

    @JvmStatic
    fun slotGrid(
        style: Consumer<UiStyle.Builder>,
        slots: List<Slot>,
        columns: Int
    ): DivNode = styled(createSlotGrid(slots, columns), style)

    @JvmStatic
    fun playerInventory(slots: List<Slot>): DivNode =
        playerInventory(defaultStyle, slots)

    @JvmStatic
    fun playerInventory(
        style: Consumer<UiStyle.Builder>,
        slots: List<Slot>
    ): DivNode {
        val checkedSlots = Objects.requireNonNull(slots, "slots")
        require(checkedSlots.size == PLAYER_INVENTORY_SLOT_COUNT) {
            "Player inventory requires 36 registered slots ordered as 27 inventory slots then 9 hotbar slots"
        }
        val inventoryGrid = createSlotGrid(
            checkedSlots.subList(0, MAIN_INVENTORY_SLOT_COUNT),
            DEFAULT_SLOT_GRID_COLUMNS
        )
        val hotbarGrid = createSlotGrid(
            checkedSlots.subList(MAIN_INVENTORY_SLOT_COUNT, PLAYER_INVENTORY_SLOT_COUNT),
            DEFAULT_SLOT_GRID_COLUMNS
        )
        val inventoryNode = div(
            { builder ->
                builder.display(Display.FLEX)
                    .flexDirection(FlexDirection.COLUMN)
                    .gap(4)
            },
            inventoryGrid,
            hotbarGrid
        )
        return styled(inventoryNode, style)
    }

    @JvmStatic
    fun progressBar(progress: IntSupplier, maximum: IntSupplier): ProgressBarNode =
        ProgressBarNode(
            Objects.requireNonNull(progress, "progress"),
            Objects.requireNonNull(maximum, "maximum")
        )

    @JvmStatic
    fun progressBar(
        style: Consumer<UiStyle.Builder>,
        progress: IntSupplier,
        maximum: IntSupplier
    ): ProgressBarNode = styled(progressBar(progress, maximum), style)

    private fun <N : UiNode<N>> styled(
        node: N,
        configure: Consumer<UiStyle.Builder>
    ): N = node.style(Objects.requireNonNull(configure, "style"))

    private fun createSlotGrid(slots: List<Slot>, columns: Int): DivNode {
        val checkedSlots = Objects.requireNonNull(slots, "slots")
        require(columns > 0) { "Slot grid columns must be positive" }
        val rows = checkedSlots.chunked(columns).map { rowSlots ->
            val slotNodes = rowSlots.map { menuSlot ->
                slot({ style -> style.flexShrink(0f) }, menuSlot)
            }
            div(
                { style ->
                    style.display(Display.FLEX)
                        .flexDirection(FlexDirection.ROW)
                },
                *slotNodes.toTypedArray()
            )
        }
        return div(
            { style ->
                style.display(Display.FLEX)
                    .flexDirection(FlexDirection.COLUMN)
            },
            *rows.toTypedArray()
        )
    }
}
