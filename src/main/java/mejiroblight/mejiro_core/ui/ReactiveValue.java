package mejiroblight.mejiro_core.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class ReactiveValue<T> implements StateGetter<T>, AutoCloseable {
    private final StateGetter<T> expression;
    private final Consumer<? super T> onChange;
    private final List<StateSubscription> subscriptions = new ArrayList<>();
    private final CopyOnWriteArrayList<Runnable> listeners = new CopyOnWriteArrayList<>();
    private Set<UiState<?>> dependencies = Set.of();
    private T value;
    private boolean connected;
    private boolean tracked;
    private boolean subscriptionsInitialized;
    private boolean refreshing;
    private boolean refreshPending;
    private boolean closed;

    ReactiveValue(StateGetter<T> expression, Consumer<? super T> onChange) {
        this.expression = Objects.requireNonNull(expression, "expression");
        this.onChange = Objects.requireNonNull(onChange, "onChange");
        value = expression.get();
    }

    @Override
    public T get() {
        if (tracked) {
            UiDependencyTracker.trackAll(dependencies);
            return value;
        }
        return expression.get();
    }

    @Override
    public StateSubscription subscribe(Runnable listener) {
        Objects.requireNonNull(listener, "listener");
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    void collectDependencies(Set<UiState<?>> states) {
        states.addAll(dependencies);
    }

    void connect() {
        if (closed) {
            throw new IllegalStateException("Reactive value has been closed");
        }
        if (!connected) {
            connected = true;
            refresh();
        }
    }

    void disconnect() {
        if (!connected) {
            return;
        }
        connected = false;
        clearSubscriptions();
        dependencies = Set.of();
        tracked = false;
        subscriptionsInitialized = false;
    }

    @Override
    public void close() {
        disconnect();
        closed = true;
        listeners.clear();
    }

    private void refresh() {
        if (!connected) {
            return;
        }
        if (refreshing) {
            refreshPending = true;
            return;
        }
        refreshing = true;
        try {
            do {
                refreshPending = false;
                refreshOnce();
            } while (refreshPending && connected);
        } finally {
            refreshing = false;
        }
    }

    private void refreshOnce() {
        UiDependencyTracker.Evaluation<T> evaluation =
                UiDependencyTracker.evaluate(expression::get);
        Set<UiState<?>> nextDependencies = evaluation.dependencies();
        boolean nextTracked = !nextDependencies.isEmpty();
        if (!subscriptionsInitialized
                || !dependencies.equals(nextDependencies)
                || tracked != nextTracked) {
            clearSubscriptions();
            dependencies = nextDependencies;
            tracked = nextTracked;
            subscriptionsInitialized = true;
            if (tracked) {
                for (UiState<?> state : dependencies) {
                    subscriptions.add(state.subscribe(this::refresh));
                }
            } else {
                subscriptions.add(Objects.requireNonNull(
                        expression.subscribe(this::refresh),
                        "state getter subscription returned null"));
            }
        }

        T nextValue = evaluation.value();
        boolean changed = !Objects.equals(value, nextValue);
        value = nextValue;
        if (changed) {
            onChange.accept(nextValue);
            for (Runnable listener : listeners) {
                listener.run();
            }
        }
    }

    private void clearSubscriptions() {
        for (StateSubscription subscription : subscriptions) {
            subscription.close();
        }
        subscriptions.clear();
    }
}
