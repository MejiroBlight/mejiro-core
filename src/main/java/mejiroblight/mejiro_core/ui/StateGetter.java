package mejiroblight.mejiro_core.ui;

import java.util.Objects;
import java.util.function.Function;

@FunctionalInterface
public interface StateGetter<T> {
    T get();

    default StateSubscription subscribe(Runnable listener) {
        Objects.requireNonNull(listener, "listener");
        return () -> {
        };
    }

    default <R> StateGetter<R> map(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        StateGetter<T> source = this;
        return new StateGetter<>() {
            @Override
            public R get() {
                return mapper.apply(source.get());
            }

            @Override
            public StateSubscription subscribe(Runnable listener) {
                return source.subscribe(listener);
            }
        };
    }
}
