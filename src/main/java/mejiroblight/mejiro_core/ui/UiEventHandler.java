package mejiroblight.mejiro_core.ui;

@FunctionalInterface
public interface UiEventHandler<E> {
    void handle(E event);
}
