package mejiroblight.mejiro_core.ui;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Supplier;

final class UiDependencyTracker {
    private static final ThreadLocal<Set<UiState<?>>> ACTIVE = new ThreadLocal<>();

    private UiDependencyTracker() {
    }

    static <T> Evaluation<T> evaluate(Supplier<T> expression) {
        Set<UiState<?>> previous = ACTIVE.get();
        Set<UiState<?>> dependencies = Collections.newSetFromMap(new IdentityHashMap<>());
        ACTIVE.set(dependencies);
        try {
            T value = expression.get();
            if (previous != null) {
                previous.addAll(dependencies);
            }
            return new Evaluation<>(value, dependencies);
        } finally {
            if (previous == null) {
                ACTIVE.remove();
            } else {
                ACTIVE.set(previous);
            }
        }
    }

    static void track(UiState<?> state) {
        Set<UiState<?>> dependencies = ACTIVE.get();
        if (dependencies != null) {
            dependencies.add(state);
        }
    }

    static void trackAll(Iterable<UiState<?>> states) {
        Set<UiState<?>> dependencies = ACTIVE.get();
        if (dependencies != null) {
            for (UiState<?> state : states) {
                dependencies.add(state);
            }
        }
    }

    record Evaluation<T>(T value, Set<UiState<?>> dependencies) {
    }
}
