package mejiroblight.mejiro_core.ui

import java.util.ArrayList
import java.util.Objects
import java.util.function.BiFunction
import java.util.function.Supplier

class EachNode<T>(
    items: Supplier<out List<T>>,
    itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
) : ReactiveDivNode<EachNode<T>>(
    arrayOf(Objects.requireNonNull(items, "items")),
    createFactory(items, itemFactory)
) {
    constructor(
        items: List<T>,
        itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
    ) : this(Supplier { items }, itemFactory)

    override fun self(): EachNode<T> = this

    companion object {
        private fun <T> createFactory(
            items: Supplier<out List<T>>,
            itemFactory: BiFunction<in T, in Int, out UiNode<*>?>
        ): () -> Array<UiNode<*>> = {
            val source = ArrayList(Objects.requireNonNull(items.get(), "items supplier returned null"))
            source.mapIndexed { index, item ->
                Objects.requireNonNull(itemFactory.apply(item, index), "item factory returned null")
            }.toTypedArray()
        }
    }
}
