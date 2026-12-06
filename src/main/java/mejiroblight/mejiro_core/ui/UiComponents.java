package mejiroblight.mejiro_core.ui;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class UiComponents {
    private static final Consumer<UiStyle.Builder> DEFAULT_STYLE = style -> {
    };

    private UiComponents() {
    }

    public static RowNode row(UiNode<?>... children) {
        return row(DEFAULT_STYLE, children);
    }

    public static RowNode row(Consumer<UiStyle.Builder> style, UiNode<?>... children) {
        return styled(new RowNode().children(children), style);
    }

    public static ColumnNode column(UiNode<?>... children) {
        return column(DEFAULT_STYLE, children);
    }

    public static ColumnNode column(Consumer<UiStyle.Builder> style, UiNode<?>... children) {
        return styled(new ColumnNode().children(children), style);
    }

    public static ColumnNode col(UiNode<?>... children) {
        return column(children);
    }

    public static ColumnNode col(Consumer<UiStyle.Builder> style, UiNode<?>... children) {
        return column(style, children);
    }

    public static BoxNode box(UiNode<?>... children) {
        return box(DEFAULT_STYLE, children);
    }

    public static BoxNode box(Consumer<UiStyle.Builder> style, UiNode<?>... children) {
        return styled(new BoxNode().children(children), style);
    }

    public static ScrollNode scroll(UiNode<?>... children) {
        return scroll(DEFAULT_STYLE, children);
    }

    public static ScrollNode scroll(Consumer<UiStyle.Builder> style, UiNode<?>... children) {
        return styled(new ScrollNode().children(children), style);
    }

    public static ConditionalNode when(
            StateGetter<Boolean> condition,
            Supplier<? extends UiNode<?>> content) {
        return when(DEFAULT_STYLE, condition, content);
    }

    public static ConditionalNode when(
            Consumer<UiStyle.Builder> style,
            StateGetter<Boolean> condition,
            Supplier<? extends UiNode<?>> content) {
        return styled(new ConditionalNode(condition, content, null), style);
    }

    public static ConditionalNode whenElse(
            StateGetter<Boolean> condition,
            Supplier<? extends UiNode<?>> whenTrue,
            Supplier<? extends UiNode<?>> whenFalse) {
        return whenElse(DEFAULT_STYLE, condition, whenTrue, whenFalse);
    }

    public static ConditionalNode whenElse(
            Consumer<UiStyle.Builder> style,
            StateGetter<Boolean> condition,
            Supplier<? extends UiNode<?>> whenTrue,
            Supplier<? extends UiNode<?>> whenFalse) {
        return styled(new ConditionalNode(condition, whenTrue, whenFalse), style);
    }

    public static <T> EachNode<T> each(
            StateGetter<List<T>> items,
            Function<? super T, ? extends UiNode<?>> itemFactory) {
        return each(DEFAULT_STYLE, items, itemFactory);
    }

    public static <T> EachNode<T> each(
            Consumer<UiStyle.Builder> style,
            StateGetter<List<T>> items,
            Function<? super T, ? extends UiNode<?>> itemFactory) {
        return styled(new EachNode<>(items, itemFactory, false), style);
    }

    public static <T> EachNode<T> eachRow(
            StateGetter<List<T>> items,
            Function<? super T, ? extends UiNode<?>> itemFactory) {
        return eachRow(DEFAULT_STYLE, items, itemFactory);
    }

    public static <T> EachNode<T> eachRow(
            Consumer<UiStyle.Builder> style,
            StateGetter<List<T>> items,
            Function<? super T, ? extends UiNode<?>> itemFactory) {
        return styled(new EachNode<>(items, itemFactory, true), style);
    }

    public static <T, K> EachNode<T> eachKeyed(
            StateGetter<List<T>> items,
            Function<? super T, ? extends K> keySelector,
            Function<? super UiState<T>, ? extends UiNode<?>> itemFactory) {
        return eachKeyed(DEFAULT_STYLE, items, keySelector, itemFactory);
    }

    public static <T, K> EachNode<T> eachKeyed(
            Consumer<UiStyle.Builder> style,
            StateGetter<List<T>> items,
            Function<? super T, ? extends K> keySelector,
            Function<? super UiState<T>, ? extends UiNode<?>> itemFactory) {
        return styled(new EachNode<>(
                items,
                Objects.requireNonNull(keySelector, "keySelector"),
                itemFactory,
                false), style);
    }

    public static <T, K> EachNode<T> eachKeyedRow(
            StateGetter<List<T>> items,
            Function<? super T, ? extends K> keySelector,
            Function<? super UiState<T>, ? extends UiNode<?>> itemFactory) {
        return eachKeyedRow(DEFAULT_STYLE, items, keySelector, itemFactory);
    }

    public static <T, K> EachNode<T> eachKeyedRow(
            Consumer<UiStyle.Builder> style,
            StateGetter<List<T>> items,
            Function<? super T, ? extends K> keySelector,
            Function<? super UiState<T>, ? extends UiNode<?>> itemFactory) {
        return styled(new EachNode<>(
                items,
                Objects.requireNonNull(keySelector, "keySelector"),
                itemFactory,
                true), style);
    }

    public static ButtonNode button(StateGetter<String> label, UiEventHandler<ClickEvent> onClick) {
        return button(DEFAULT_STYLE, label, onClick);
    }

    public static ButtonNode button(
            Consumer<UiStyle.Builder> style,
            StateGetter<String> label,
            UiEventHandler<ClickEvent> onClick) {
        return styled(
                new ButtonNode(label).onClick(Objects.requireNonNull(onClick, "onClick")),
                style);
    }

    public static ButtonNode button(String label, UiEventHandler<ClickEvent> onClick) {
        return button(() -> label, onClick);
    }

    public static ButtonNode button(
            Consumer<UiStyle.Builder> style,
            String label,
            UiEventHandler<ClickEvent> onClick) {
        return button(style, () -> label, onClick);
    }

    public static TextNode text(StateGetter<String> text) {
        return text(DEFAULT_STYLE, text);
    }

    public static TextNode text(Consumer<UiStyle.Builder> style, StateGetter<String> text) {
        Objects.requireNonNull(text, "text");
        return styled(new TextNode(text.map(value ->
                Component.literal(Objects.requireNonNull(value, "text getter returned null")))), style);
    }

    public static TextNode text(String text) {
        return text(() -> text);
    }

    public static TextNode text(Consumer<UiStyle.Builder> style, String text) {
        return text(style, () -> text);
    }

    public static TextNode label(StateGetter<Component> text) {
        return label(DEFAULT_STYLE, text);
    }

    public static TextNode label(Consumer<UiStyle.Builder> style, StateGetter<Component> text) {
        return styled(new TextNode(text), style);
    }

    public static TextNode label(Component text) {
        return label(() -> text);
    }

    public static TextNode label(Consumer<UiStyle.Builder> style, Component text) {
        return label(style, () -> text);
    }

    public static ItemNode item(StateGetter<ItemStack> item) {
        return item(DEFAULT_STYLE, item);
    }

    public static ItemNode item(Consumer<UiStyle.Builder> style, StateGetter<ItemStack> item) {
        return styled(new ItemNode(item), style);
    }

    public static ItemNode item(ItemStack item) {
        Objects.requireNonNull(item, "item");
        return item(() -> item);
    }

    public static ItemNode item(Consumer<UiStyle.Builder> style, ItemStack item) {
        Objects.requireNonNull(item, "item");
        return item(style, () -> item);
    }

    private static <N extends UiNode<N>> N styled(
            N node, Consumer<UiStyle.Builder> configure) {
        Objects.requireNonNull(configure, "style");
        return node.style(() -> {
            UiStyle.Builder builder = UiStyle.builder();
            configure.accept(builder);
            return builder.build();
        });
    }
}
