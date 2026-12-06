package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.BiFunction
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.IntSupplier
import java.util.function.Supplier
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

object UiComponents {
    private val defaultStyle = Consumer<UiStyle.Builder> {}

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
        items: Supplier<out List<T>>,
        itemFactory: Function<in T, out UiNode<*>?>
    ): EachNode<T> = EachNode(items, itemFactory)

    @JvmStatic
    fun <T> each(
        items: Supplier<out List<T>>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = EachNode(items, itemFactory)

    @JvmStatic
    fun <T> each(
        style: Consumer<UiStyle.Builder>,
        items: Supplier<out List<T>>,
        itemFactory: Function<in T, out UiNode<*>?>
    ): EachNode<T> = styled(EachNode(items, itemFactory), style)

    @JvmStatic
    fun <T> each(
        style: Consumer<UiStyle.Builder>,
        items: Supplier<out List<T>>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = styled(EachNode(items, itemFactory), style)

    @JvmStatic
    fun <T, K> eachKeyed(
        items: Supplier<out List<T>>,
        keySelector: Function<in T, out K>,
        itemFactory: Function<in T, out UiNode<*>?>
    ): EachNode<T> = EachNode(items, keySelector, itemFactory)

    @JvmStatic
    fun <T, K> eachKeyed(
        items: Supplier<out List<T>>,
        keySelector: Function<in T, out K>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = EachNode(items, keySelector, itemFactory)

    @JvmStatic
    fun <T, K> eachKeyed(
        style: Consumer<UiStyle.Builder>,
        items: Supplier<out List<T>>,
        keySelector: Function<in T, out K>,
        itemFactory: Function<in T, out UiNode<*>?>
    ): EachNode<T> = styled(EachNode(items, keySelector, itemFactory), style)

    @JvmStatic
    fun <T, K> eachKeyed(
        style: Consumer<UiStyle.Builder>,
        items: Supplier<out List<T>>,
        keySelector: Function<in T, out K>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ): EachNode<T> = styled(EachNode(items, keySelector, itemFactory), style)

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
    fun button(label: String, onClick: UiEventHandler<ClickEvent>): ButtonNode =
        button(Supplier { label }, onClick)

    @JvmStatic
    fun button(
        style: Consumer<UiStyle.Builder>,
        label: String,
        onClick: UiEventHandler<ClickEvent>
    ): ButtonNode = button(style, Supplier { label }, onClick)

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
    fun text(text: String): TextNode = text(Supplier { text })

    @JvmStatic
    fun text(style: Consumer<UiStyle.Builder>, text: String): TextNode =
        text(style, Supplier { text })

    @JvmStatic
    fun label(text: Supplier<Component>): TextNode =
        TextNode(Objects.requireNonNull(text, "text"))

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
    ): N {
        val builder = UiStyle.builder()
        Objects.requireNonNull(configure, "style").accept(builder)
        return node.style(builder.build())
    }
}
