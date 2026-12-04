package mejiroblight.mejiro_core.ui;

@FunctionalInterface
public interface StateGetter<T> {
    T get();
}
