package mejiroblight.mejiro_core.ui;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public final class UiState<T> implements StateGetter<T> {
    private final CopyOnWriteArrayList<Runnable> listeners = new CopyOnWriteArrayList<>();
    private final Supplier<? extends T> pollSource;
    private final UnaryOperator<T> snapshot;
    private volatile T value;

    public UiState(T initialValue) {
        this(initialValue, null, UnaryOperator.identity());
    }

    private UiState(T initialValue, Supplier<? extends T> pollSource, UnaryOperator<T> snapshot) {
        value = initialValue;
        this.pollSource = pollSource;
        this.snapshot = snapshot;
    }

    public static <T> UiState<T> polling(Supplier<? extends T> source) {
        return polling(source, UnaryOperator.identity());
    }

    public static <T> UiState<T> polling(
            Supplier<? extends T> source, UnaryOperator<T> snapshot) {
        Supplier<? extends T> checkedSource = Objects.requireNonNull(source, "source");
        UnaryOperator<T> checkedSnapshot = Objects.requireNonNull(snapshot, "snapshot");
        return new UiState<>(
                checkedSnapshot.apply(checkedSource.get()),
                checkedSource,
                checkedSnapshot);
    }

    @Override
    public T get() {
        UiDependencyTracker.track(this);
        return value;
    }

    public void set(T value) {
        if (Objects.equals(this.value, value)) {
            return;
        }
        this.value = value;
        for (Runnable listener : listeners) {
            listener.run();
        }
    }

    public void update(UnaryOperator<T> update) {
        set(Objects.requireNonNull(update, "update").apply(get()));
    }

    void poll() {
        if (pollSource != null) {
            set(snapshot.apply(pollSource.get()));
        }
    }

    @Override
    public StateSubscription subscribe(Runnable listener) {
        Objects.requireNonNull(listener, "listener");
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }
}
