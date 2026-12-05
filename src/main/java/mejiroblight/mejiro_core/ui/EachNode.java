package mejiroblight.mejiro_core.ui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public final class EachNode<T> extends UiNode<EachNode<T>> {
    private final ReactiveValue<List<T>> items;
    private final Function<? super T, ? extends UiNode<?>> itemFactory;
    private final Function<? super T, ?> keySelector;
    private final Function<? super UiState<T>, ? extends UiNode<?>> keyedItemFactory;
    private final UiNode<?> layoutNode;
    private List<T> displayedItems;
    private Map<Object, KeyedEntry<T>> keyedItems = Map.of();

    public EachNode(
            StateGetter<List<T>> items,
            Function<? super T, ? extends UiNode<?>> itemFactory,
            boolean horizontal) {
        this(items, itemFactory, null, null, horizontal);
    }

    EachNode(
            StateGetter<List<T>> items,
            Function<? super T, ?> keySelector,
            Function<? super UiState<T>, ? extends UiNode<?>> itemFactory,
            boolean horizontal) {
        this(items, null, keySelector, itemFactory, horizontal);
    }

    private EachNode(
            StateGetter<List<T>> items,
            Function<? super T, ? extends UiNode<?>> itemFactory,
            Function<? super T, ?> keySelector,
            Function<? super UiState<T>, ? extends UiNode<?>> keyedItemFactory,
            boolean horizontal) {
        this.items = bindState(
                Objects.requireNonNull(items, "items"),
                ignored -> updateItems());
        this.itemFactory = itemFactory;
        this.keySelector = keySelector;
        this.keyedItemFactory = keyedItemFactory;
        if (keySelector == null) {
            Objects.requireNonNull(itemFactory, "itemFactory");
        } else {
            Objects.requireNonNull(keyedItemFactory, "keyedItemFactory");
        }
        layoutNode = horizontal ? new RowNode() : new ColumnNode();
        children(layoutNode);
        updateItems();
    }

    @Override
    protected EachNode<T> self() {
        return this;
    }

    private void updateItems() {
        List<T> nextItems = List.copyOf(
                Objects.requireNonNull(items.get(), "items getter returned null"));
        if (displayedItems != null && displayedItems.equals(nextItems)) {
            return;
        }

        if (keySelector != null) {
            updateKeyedItems(nextItems);
            return;
        }

        UiNode<?>[] nextNodes = new UiNode<?>[nextItems.size()];
        for (int i = 0; i < nextItems.size(); i++) {
            nextNodes[i] = Objects.requireNonNull(
                    itemFactory.apply(nextItems.get(i)), "item factory returned null");
        }
        layoutNode.children(nextNodes);
        displayedItems = new ArrayList<>(nextItems);
    }

    private void updateKeyedItems(List<T> nextItems) {
        Map<Object, KeyedEntry<T>> nextEntries = new LinkedHashMap<>();
        List<Object> nextKeys = new ArrayList<>(nextItems.size());
        UiNode<?>[] nextNodes = new UiNode<?>[nextItems.size()];
        for (int i = 0; i < nextItems.size(); i++) {
            T item = nextItems.get(i);
            Object key = keySelector.apply(item);
            nextKeys.add(key);
            if (nextEntries.containsKey(key)) {
                throw new IllegalArgumentException("each key must be unique: " + key);
            }
            KeyedEntry<T> entry = keyedItems.get(key);
            if (entry == null) {
                UiState<T> itemState = new UiState<>(item);
                UiNode<?> node = Objects.requireNonNull(
                        keyedItemFactory.apply(itemState), "keyed item factory returned null");
                entry = new KeyedEntry<>(itemState, node);
            }
            nextEntries.put(key, entry);
            nextNodes[i] = entry.node();
        }

        for (int i = 0; i < nextItems.size(); i++) {
            T item = nextItems.get(i);
            Object key = nextKeys.get(i);
            nextEntries.get(key).item().set(item);
        }
        layoutNode.children(nextNodes);
        keyedItems = nextEntries;
        displayedItems = new ArrayList<>(nextItems);
    }

    @Override
    protected void layoutChildren(LayoutRect content) {
        layoutNode.layoutAllocated(content.x(), content.y(), content.width(), content.height());
    }

    @Override
    protected int measuredContentWidth() {
        return layoutNode.preferredWidth();
    }

    @Override
    protected int measuredContentHeight() {
        return layoutNode.preferredHeight();
    }

    private record KeyedEntry<T>(UiState<T> item, UiNode<?> node) {
    }
}
