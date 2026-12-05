package mejiroblight.mejiro_core.ui;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class UiComponents {
    private UiComponents() {
    }

    public static RowNode row(UiNode<?>... children) {
        return new RowNode().children(children);
    }

    public static ColumnNode column(UiNode<?>... children) {
        return new ColumnNode().children(children);
    }

    public static ColumnNode col(UiNode<?>... children) {
        return column(children);
    }

    public static BoxNode box(UiNode<?>... children) {
        return new BoxNode().children(children);
    }

    public static ScrollNode scroll(UiNode<?>... children) {
        return new ScrollNode().children(children);
    }

    public static ConditionalNode when(
            StateGetter<Boolean> condition,
            Supplier<? extends UiNode<?>> content) {
        return new ConditionalNode(condition, content, null);
    }

    public static ConditionalNode whenElse(
            StateGetter<Boolean> condition,
            Supplier<? extends UiNode<?>> whenTrue,
            Supplier<? extends UiNode<?>> whenFalse) {
        return new ConditionalNode(condition, whenTrue, whenFalse);
    }

    public static <T> EachNode<T> each(
            StateGetter<List<T>> items,
            Function<? super T, ? extends UiNode<?>> itemFactory) {
        return new EachNode<>(items, itemFactory, false);
    }

    public static <T> EachNode<T> eachRow(
            StateGetter<List<T>> items,
            Function<? super T, ? extends UiNode<?>> itemFactory) {
        return new EachNode<>(items, itemFactory, true);
    }

    public static <T, K> EachNode<T> eachKeyed(
            StateGetter<List<T>> items,
            Function<? super T, ? extends K> keySelector,
            Function<? super UiState<T>, ? extends UiNode<?>> itemFactory) {
        return new EachNode<>(
                items,
                Objects.requireNonNull(keySelector, "keySelector"),
                itemFactory,
                false);
    }

    public static <T, K> EachNode<T> eachKeyedRow(
            StateGetter<List<T>> items,
            Function<? super T, ? extends K> keySelector,
            Function<? super UiState<T>, ? extends UiNode<?>> itemFactory) {
        return new EachNode<>(
                items,
                Objects.requireNonNull(keySelector, "keySelector"),
                itemFactory,
                true);
    }

    public static ButtonNode button(StateGetter<String> label, UiEventHandler<ClickEvent> onClick) {
        return new ButtonNode(label).onClick(Objects.requireNonNull(onClick, "onClick"));
    }

    public static ButtonNode button(String label, UiEventHandler<ClickEvent> onClick) {
        return button(() -> label, onClick);
    }

    public static TextNode text(StateGetter<String> text) {
        Objects.requireNonNull(text, "text");
        return new TextNode(text.map(value ->
                Component.literal(Objects.requireNonNull(value, "text getter returned null"))));
    }

    public static TextNode text(String text) {
        return text(() -> text);
    }

    public static TextNode label(StateGetter<Component> text) {
        return new TextNode(text);
    }

    public static TextNode label(Component text) {
        return label(() -> text);
    }

    public static ItemNode item(StateGetter<ItemStack> item) {
        return new ItemNode(item);
    }

    public static ItemNode item(ItemStack item) {
        Objects.requireNonNull(item, "item");
        return item(() -> item);
    }
}
