package mejiroblight.mejiro_core.ui

import java.util.ArrayList
import java.util.HashSet
import java.util.Objects
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Supplier

class EachNode<T> private constructor(
    items: Supplier<out List<T>>,
    keySelector: Function<in T, *>?,
    itemFactory: BiFunction<in T, in Int, out UiNode<*>?>,
    @Suppress("UNUSED_PARAMETER") marker: Unit
) : ReactiveDivNode<EachNode<T>>(
    arrayOf(items),
    createFactory(items, keySelector, itemFactory)
) {
    constructor(
        items: Supplier<out List<T>>,
        itemFactory: Function<in T, out UiNode<*>?>
    ) : this(items, null, BiFunction { item, _ -> itemFactory.apply(item) }, Unit)

    constructor(
        items: Supplier<out List<T>>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ) : this(items, null, itemFactory, Unit)

    constructor(
        items: Supplier<out List<T>>,
        keySelector: Function<in T, *>,
        itemFactory: Function<in T, out UiNode<*>?>
    ) : this(items, keySelector, BiFunction { item, _ -> itemFactory.apply(item) }, Unit)

    constructor(
        items: Supplier<out List<T>>,
        keySelector: Function<in T, *>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ) : this(items, keySelector, itemFactory, Unit)

    override fun self(): EachNode<T> = this

    companion object {
        private fun <T> createFactory(
            items: Supplier<out List<T>>,
            keySelector: Function<in T, *>?,
            itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
        ): () -> Array<UiNode<*>> = {
            val source = ArrayList(Objects.requireNonNull(items.get(), "items supplier returned null"))
            if (keySelector != null) {
                val keys = HashSet<Any?>()
                source.forEach { item ->
                    val key = keySelector.apply(item)
                    require(keys.add(key)) { "each key must be unique: $key" }
                }
            }
            source.mapIndexed { index, item ->
                Objects.requireNonNull(itemFactory.apply(item, index), "item factory returned null")
            }.toTypedArray()
        }
    }
}
