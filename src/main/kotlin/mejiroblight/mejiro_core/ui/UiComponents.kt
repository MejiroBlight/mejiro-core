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

open class UiComponents {
    private companion object {
        const val DEFAULT_SLOT_GRID_COLUMNS = 9
        const val MAIN_INVENTORY_SLOT_COUNT = 27
        const val HOTBAR_SLOT_COUNT = 9
        const val PLAYER_INVENTORY_SLOT_COUNT =
            MAIN_INVENTORY_SLOT_COUNT + HOTBAR_SLOT_COUNT
    }

    fun div(vararg children: UiNode<*>): DivNode =
        styled(DivNode().children(*children), defaultConsumer(::configureDivDefaults))
    fun div(style: Consumer<UiStyle.Builder>, vararg children: UiNode<*>): DivNode =
        styled(DivNode().children(*children), defaultConsumer(::configureDivDefaults), style)
    fun state(
        polling: Supplier<*>,
        vararg children: UiNode<*>
    ): StateNode = styled(
        StateNode(polling, *children),
        defaultConsumer(::configureStateDefaults)
    )
    fun state(
        polling: Supplier<*>,
        style: Consumer<UiStyle.Builder>,
        vararg children: UiNode<*>
    ): StateNode = styled(
        StateNode(polling, *children),
        defaultConsumer(::configureStateDefaults),
        style
    )
    fun state(
        polling: Array<out Supplier<*>>,
        vararg children: UiNode<*>
    ): StateNode = styled(
        StateNode(polling, *children),
        defaultConsumer(::configureStateDefaults)
    )
    fun state(
        polling: Array<out Supplier<*>>,
        style: Consumer<UiStyle.Builder>,
        vararg children: UiNode<*>
    ): StateNode = styled(
        StateNode(polling, *children),
        defaultConsumer(::configureStateDefaults),
        style
    )
    fun condition(
        condition: Supplier<Boolean>,
        vararg children: UiNode<*>
    ): ConditionalNode = styled(
        ConditionalNode(condition, *children),
        defaultConsumer(::configureConditionDefaults)
    )
    fun condition(
        condition: Supplier<Boolean>,
        style: Consumer<UiStyle.Builder>,
        vararg children: UiNode<*>
    ): ConditionalNode = styled(
        ConditionalNode(condition, *children),
        defaultConsumer(::configureConditionDefaults),
        style
    )
    fun <T> each(
        items: List<T>,
        style: Consumer<UiStyle.Builder>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = styled(
        EachNode(items, itemFactory),
        defaultConsumer(::configureEachDefaults),
        style
    )
    fun <T> each(
        items: Supplier<out List<T>>,
        style: Consumer<UiStyle.Builder>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = styled(
        EachNode(items, itemFactory),
        defaultConsumer(::configureEachDefaults),
        style
    )

    fun <T> each(
        items: List<T>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = styled(
        EachNode(items, itemFactory),
        defaultConsumer(::configureEachDefaults)
    )

    fun <T> each(
        items: Supplier<out List<T>>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = styled(
        EachNode(items, itemFactory),
        defaultConsumer(::configureEachDefaults)
    )
    fun button(label: Supplier<String>, onClick: UiEventHandler<ClickEvent>): ButtonNode =
        withButtonDefaults(
            styled(
                ButtonNode(label).onClick(Objects.requireNonNull(onClick, "onClick")),
                defaultConsumer(::configureButtonDefaults)
            )
        )
    fun button(
        style: Consumer<UiStyle.Builder>,
        label: Supplier<String>,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode = styled(button(label, onClick), defaultConsumer(::configureButtonDefaults), style)
    fun buttonComponent(
        label: Supplier<Component>,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode =
        withButtonDefaults(
            styled(
                ButtonNode.fromComponent(label).onClick(Objects.requireNonNull(onClick, "onClick")),
                defaultConsumer(::configureButtonDefaults)
            )
        )
    fun buttonComponent(
        style: Consumer<UiStyle.Builder>,
        label: Supplier<Component>,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode = styled(
        buttonComponent(label, onClick),
        defaultConsumer(::configureButtonDefaults),
        style
    )
    fun button(label: String, onClick: UiEventHandler<ClickEvent>): ButtonNode =
        button(Supplier { label }, onClick)
    fun button(
        style: Consumer<UiStyle.Builder>,
        label: String,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode = button(style, Supplier { label }, onClick)
    fun button(label: Component, onClick: UiEventHandler<ClickEvent>): ButtonNode =
        withButtonDefaults(
            styled(
                ButtonNode(label).onClick(Objects.requireNonNull(onClick, "onClick")),
                defaultConsumer(::configureButtonDefaults)
            )
        )
    fun button(
        style: Consumer<UiStyle.Builder>,
        label: Component,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode = styled(
        button(label, onClick),
        defaultConsumer(::configureButtonDefaults),
        style
    )
    fun textField(value: Supplier<String>, onChanged: Consumer<String>): TextFieldNode =
        withTextFieldDefaults(styled(
            TextFieldNode(value, onChanged, Component.empty()),
            defaultConsumer(::configureTextFieldDefaults)
        ))
    fun textField(
        style: Consumer<UiStyle.Builder>,
        value: Supplier<String>,
        onChanged: Consumer<String>
    ): TextFieldNode = styled(
        textField(value, onChanged),
        defaultConsumer(::configureTextFieldDefaults),
        style
    )
    fun textField(
        value: Supplier<String>,
        onChanged: Consumer<String>,
        placeholder: Component
    ): TextFieldNode = withTextFieldDefaults(styled(
        TextFieldNode(value, onChanged, placeholder),
        defaultConsumer(::configureTextFieldDefaults)
    ))
    fun textField(
        style: Consumer<UiStyle.Builder>,
        value: Supplier<String>,
        onChanged: Consumer<String>,
        placeholder: Component
    ): TextFieldNode = styled(
        withTextFieldDefaults(
            styled(
                TextFieldNode(value, onChanged, placeholder),
                defaultConsumer(::configureTextFieldDefaults)
            )
        ),
        defaultConsumer(::configureTextFieldDefaults),
        style
    )
    fun slider(
        minimum: Double,
        maximum: Double,
        value: DoubleSupplier,
        onChanged: DoubleConsumer
    ): SliderNode = withSliderDefaults(styled(
        SliderNode(minimum, maximum, value, onChanged),
        defaultConsumer(::configureSliderDefaults)
    ))
    fun slider(
        style: Consumer<UiStyle.Builder>,
        minimum: Double,
        maximum: Double,
        value: DoubleSupplier,
        onChanged: DoubleConsumer
    ): SliderNode = styled(
        slider(minimum, maximum, value, onChanged),
        defaultConsumer(::configureSliderDefaults),
        style
    )
    fun radio(
        label: Component,
        selected: BooleanSupplier,
        onSelect: Runnable
    ): RadioNode = withRadioDefaults(styled(
        RadioNode(label, selected, onSelect),
        defaultConsumer(::configureRadioDefaults)
    ))
    fun radio(
        style: Consumer<UiStyle.Builder>,
        label: Component,
        selected: BooleanSupplier,
        onSelect: Runnable
    ): RadioNode = styled(
        radio(label, selected, onSelect),
        defaultConsumer(::configureRadioDefaults),
        style
    )
    fun radio(
        label: String,
        selected: BooleanSupplier,
        onSelect: Runnable
    ): RadioNode = radio(Component.literal(label), selected, onSelect)
    fun radio(
        style: Consumer<UiStyle.Builder>,
        label: String,
        selected: BooleanSupplier,
        onSelect: Runnable
    ): RadioNode = styled(
        radio(label, selected, onSelect),
        defaultConsumer(::configureRadioDefaults),
        style
    )
    fun selectBox(
        options: List<Component>,
        selectedIndex: IntSupplier,
        onSelected: IntConsumer
    ): SelectBoxNode = withSelectBoxDefaults(styled(
        SelectBoxNode(options, selectedIndex, onSelected),
        defaultConsumer(::configureSelectBoxDefaults)
    ))
    fun selectBox(
        style: Consumer<UiStyle.Builder>,
        options: List<Component>,
        selectedIndex: IntSupplier,
        onSelected: IntConsumer
    ): SelectBoxNode = styled(
        selectBox(options, selectedIndex, onSelected),
        defaultConsumer(::configureSelectBoxDefaults),
        style
    )
    fun text(text: Supplier<String>): TextNode {
        Objects.requireNonNull(text, "text")
        return styled(
            TextNode(Supplier {
                Component.literal(Objects.requireNonNull(text.get(), "text supplier returned null"))
            }),
            defaultConsumer(::configureTextDefaults)
        )
    }

    fun text(style: Consumer<UiStyle.Builder>, text: Supplier<String>): TextNode =
        styled(text(text), defaultConsumer(::configureTextDefaults), style)

    fun textComponent(text: Supplier<Component>): TextNode =
        styled(
            TextNode(Objects.requireNonNull(text, "text")),
            defaultConsumer(::configureTextDefaults)
        )

    fun textComponent(
        style: Consumer<UiStyle.Builder>,
        text: Supplier<Component>
    ): TextNode = styled(textComponent(text), defaultConsumer(::configureTextDefaults), style)

    fun text(text: String): TextNode = text(Supplier { text })

    fun text(style: Consumer<UiStyle.Builder>, text: String): TextNode =
        styled(text(Supplier { text }), defaultConsumer(::configureTextDefaults), style)

    fun text(text: Component): TextNode = textComponent(Supplier { text })

    fun text(style: Consumer<UiStyle.Builder>, text: Component): TextNode =
        styled(textComponent(Supplier { text }), defaultConsumer(::configureTextDefaults), style)

    fun label(text: Supplier<Component>): TextNode = textComponent(text)

    fun label(style: Consumer<UiStyle.Builder>, text: Supplier<Component>): TextNode =
        styled(label(text), defaultConsumer(::configureTextDefaults), style)

    fun label(text: Component): TextNode = label(Supplier { text })

    fun label(style: Consumer<UiStyle.Builder>, text: Component): TextNode =
        styled(label(text), defaultConsumer(::configureTextDefaults), style)

    fun item(item: Supplier<ItemStack>): ItemNode =
        styled(
            ItemNode(Objects.requireNonNull(item, "item")),
            defaultConsumer(::configureItemDefaults)
        )

    fun item(style: Consumer<UiStyle.Builder>, item: Supplier<ItemStack>): ItemNode =
        styled(item(item), defaultConsumer(::configureItemDefaults), style)

    fun item(item: ItemStack): ItemNode {
        Objects.requireNonNull(item, "item")
        return item(Supplier { item })
    }

    fun item(style: Consumer<UiStyle.Builder>, item: ItemStack): ItemNode =
        styled(item(Supplier { Objects.requireNonNull(item, "item") }), defaultConsumer(::configureItemDefaults), style)

    fun slot(slot: Slot): UiSlotNode =
        UiSlotNode(Objects.requireNonNull(slot, "slot")).also {
            it.defaultSlotStyle(defaultConsumer(::configureSlotDefaults))
        }

    fun slot(slot: Slot, vararg children: UiNode<*>): UiSlotNode =
        slot(slot).children(*children)

    fun slot(style: Consumer<UiStyle.Builder>, slot: Slot): UiSlotNode =
        slot(style, slot, *emptyArray())

    fun slot(
        style: Consumer<UiStyle.Builder>,
        slot: Slot,
        vararg children: UiNode<*>
    ): UiSlotNode =
        slot(slot, *children).also { node ->
            node.configureSlotStyle(Objects.requireNonNull(style, "style"))
        }

    fun slotGrid(slots: List<Slot>): SlotGridNode =
        slotGrid(slots, DEFAULT_SLOT_GRID_COLUMNS)

    fun slotGrid(slots: List<Slot>, columns: Int): SlotGridNode =
        styledDiv(
            createSlotGrid(slots, columns),
            defaultConsumer(::configureSlotGridDefaults)
        )

    fun slotGrid(style: Consumer<UiStyle.Builder>, slots: List<Slot>): SlotGridNode =
        slotGrid(style, slots, DEFAULT_SLOT_GRID_COLUMNS)

    fun slotGrid(
        style: Consumer<UiStyle.Builder>,
        slots: List<Slot>,
        columns: Int
    ): SlotGridNode = styledDiv(
        createSlotGrid(slots, columns),
        defaultConsumer(::configureSlotGridDefaults),
        style
    )

    fun playerInventory(slots: List<Slot>): PlayerInventoryNode =
        styledDiv(
            createPlayerInventory(slots),
            Consumer { builder ->
                builder.display(Display.FLEX)
                    .flexDirection(FlexDirection.COLUMN)
                    .gap(4)
                configurePlayerInventoryDefaults(builder)
            }
        )

    fun playerInventory(
        style: Consumer<UiStyle.Builder>,
        slots: List<Slot>
    ): PlayerInventoryNode = styledDiv(
        createPlayerInventory(slots),
        Consumer { builder ->
            builder.display(Display.FLEX)
                .flexDirection(FlexDirection.COLUMN)
                .gap(4)
            configurePlayerInventoryDefaults(builder)
        },
        style
    )

    fun progressBar(progress: IntSupplier, maximum: IntSupplier): ProgressBarNode =
        withProgressBarDefaults(styled(
            ProgressBarNode(
                Objects.requireNonNull(progress, "progress"),
                Objects.requireNonNull(maximum, "maximum")
            ),
            defaultConsumer(::configureProgressBarDefaults)
        ))

    fun progressBar(
        style: Consumer<UiStyle.Builder>,
        progress: IntSupplier,
        maximum: IntSupplier
    ): ProgressBarNode = styled(
        progressBar(progress, maximum),
        defaultConsumer(::configureProgressBarDefaults),
        style
    )

    protected open fun configureDivDefaults(style: UiStyle.Builder) {}
    protected open fun configureStateDefaults(style: UiStyle.Builder) {}
    protected open fun configureConditionDefaults(style: UiStyle.Builder) {}
    protected open fun configureEachDefaults(style: UiStyle.Builder) {}
    protected open fun configureButtonDefaults(style: UiStyle.Builder) {}
    protected open fun configureButtonLabelDefaults(style: UiStyle.Builder) {}
    protected open fun configureTextFieldDefaults(style: UiStyle.Builder) {}
    protected open fun configureTextFieldTextDefaults(style: UiStyle.Builder) {}
    protected open fun configureTextFieldPlaceholderDefaults(style: UiStyle.Builder) {}
    protected open fun configureSliderDefaults(style: UiStyle.Builder) {}
    protected open fun configureSliderTrackDefaults(style: UiStyle.Builder) {}
    protected open fun configureSliderThumbDefaults(style: UiStyle.Builder) {}
    protected open fun configureRadioDefaults(style: UiStyle.Builder) {}
    protected open fun configureRadioLabelDefaults(style: UiStyle.Builder) {}
    protected open fun configureRadioMarkerDefaults(style: UiStyle.Builder) {}
    protected open fun configureSelectBoxDefaults(style: UiStyle.Builder) {}
    protected open fun configureSelectBoxControlDefaults(style: UiStyle.Builder) {}
    protected open fun configureSelectBoxLabelDefaults(style: UiStyle.Builder) {}
    protected open fun configureSelectBoxOptionDefaults(style: UiStyle.Builder) {}
    protected open fun configureSelectBoxArrowDefaults(style: UiStyle.Builder) {}
    protected open fun configureTextDefaults(style: UiStyle.Builder) {}
    protected open fun configureItemDefaults(style: UiStyle.Builder) {}
    protected open fun configureSlotDefaults(style: UiStyle.Builder) {}
    protected open fun configureSlotGridDefaults(style: UiStyle.Builder) {}
    protected open fun configurePlayerInventoryDefaults(style: UiStyle.Builder) {}
    protected open fun configureProgressBarDefaults(style: UiStyle.Builder) {}
    protected open fun configureProgressBarTrackDefaults(style: UiStyle.Builder) {}
    protected open fun configureProgressBarFillDefaults(style: UiStyle.Builder) {}

    private fun <N : UiNode<N>> styled(
        node: N,
        defaults: Consumer<UiStyle.Builder>,
        configure: Consumer<UiStyle.Builder>? = null
    ): N = node.style(Consumer { builder ->
        defaults.accept(builder)
        configure?.let { Objects.requireNonNull(it, "style").accept(builder) }
    })

    private fun <N : DivNode> styledDiv(
        node: N,
        defaults: Consumer<UiStyle.Builder>,
        configure: Consumer<UiStyle.Builder>? = null
    ): N {
        node.style(Consumer { builder ->
            defaults.accept(builder)
            configure?.let { Objects.requireNonNull(it, "style").accept(builder) }
        })
        return node
    }

    private fun defaultConsumer(configure: (UiStyle.Builder) -> Unit): Consumer<UiStyle.Builder> =
        Consumer { builder -> configure(builder) }

    private fun withButtonDefaults(node: ButtonNode): ButtonNode =
        node.defaultLabelStyle(defaultConsumer(::configureButtonLabelDefaults))

    private fun withTextFieldDefaults(node: TextFieldNode): TextFieldNode =
        node.defaultPartStyles(
            defaultConsumer(::configureTextFieldTextDefaults),
            defaultConsumer(::configureTextFieldPlaceholderDefaults)
        )

    private fun withSliderDefaults(node: SliderNode): SliderNode =
        node.defaultPartStyles(
            defaultConsumer(::configureSliderTrackDefaults),
            defaultConsumer(::configureSliderThumbDefaults)
        )

    private fun withRadioDefaults(node: RadioNode): RadioNode =
        node.defaultPartStyles(
            defaultConsumer(::configureRadioLabelDefaults),
            defaultConsumer(::configureRadioMarkerDefaults)
        )

    private fun withSelectBoxDefaults(node: SelectBoxNode): SelectBoxNode =
        node.defaultPartStyles(
            defaultConsumer(::configureSelectBoxControlDefaults),
            defaultConsumer(::configureSelectBoxLabelDefaults),
            defaultConsumer(::configureSelectBoxOptionDefaults),
            defaultConsumer(::configureSelectBoxArrowDefaults)
        )

    private fun withProgressBarDefaults(node: ProgressBarNode): ProgressBarNode =
        node.defaultPartStyles(
            defaultConsumer(::configureProgressBarTrackDefaults),
            defaultConsumer(::configureProgressBarFillDefaults)
        )

    private fun createSlotGrid(slots: List<Slot>, columns: Int): SlotGridNode =
        SlotGridNode(slots, columns, this)

    private fun createPlayerInventory(slots: List<Slot>): PlayerInventoryNode {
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
        return PlayerInventoryNode(inventoryGrid, hotbarGrid)
    }

}
