package mejiroblight.mejiro_core.ui;

@FunctionalInterface
public interface StateSubscription extends AutoCloseable {
    @Override
    void close();
}
