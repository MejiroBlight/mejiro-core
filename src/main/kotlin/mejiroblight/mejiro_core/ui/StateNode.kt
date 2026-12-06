package mejiroblight.mejiro_core.ui

import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.Objects
import java.util.function.Supplier
import net.minecraft.world.item.ItemStack

abstract class ReactiveDivNode<N : ReactiveDivNode<N>> protected constructor(
    private val polling: Array<out Supplier<*>>,
    private val childrenFactory: () -> Array<UiNode<*>>
) : UiNode<N>() {
    private val layoutNode = DivNode()
    private var lastValues: List<Any?> = sampleValues()

    init {
        require(polling.isNotEmpty()) { "state requires at least one polling source" }
        polling.forEach { Objects.requireNonNull(it, "polling source") }
        syncLayoutStyle(style())
        layoutNode.children(*createChildren())
        children(layoutNode)
    }

    override fun onStyleChanged(style: UiStyle) {
        syncLayoutStyle(style)
    }

    override fun pollState() {
        val nextValues = sampleValues()
        if (nextValues == lastValues) return

        refreshChildren()
        refreshStyleTree()
        lastValues = nextValues
        invalidateLayout()
    }

    protected open fun refreshChildren() {
        layoutNode.children(*createChildren())
    }

    override fun layoutChildren(content: LayoutRect) {
        layoutNode.layoutAllocated(content.x(), content.y(), content.width(), content.height())
    }

    override fun measuredContentWidth(): Int = layoutNode.preferredWidth()

    override fun measuredContentHeight(): Int = layoutNode.preferredHeight()

    private fun syncLayoutStyle(style: UiStyle) {
        layoutNode.style(
            UiStyle.builder()
                .display(style.display())
                .flexDirection(style.flexDirection())
                .flexWrap(style.flexWrap())
                .justifyContent(style.justifyContent())
                .alignItems(style.alignItems())
                .gap(style.gap())
                .overflowX(style.overflowX())
                .overflowY(style.overflowY())
                .build()
        )
    }

    private fun sampleValues(): List<Any?> =
        polling.map { source ->
            snapshot(Objects.requireNonNull(source, "polling source").get())
        }

    private fun createChildren(): Array<UiNode<*>> =
        Objects.requireNonNull(childrenFactory(), "children factory returned null")

    private fun snapshot(value: Any?): Any? = when (value) {
        is ItemStack -> value.copy()
        is List<*> -> value.map(::snapshot)
        is Set<*> -> LinkedHashSet(value.map(::snapshot))
        is Map<*, *> -> LinkedHashMap<Any?, Any?>().apply {
            value.forEach { (key, entry) -> put(snapshot(key), snapshot(entry)) }
        }
        is Array<*> -> value.map(::snapshot)
        is BooleanArray -> value.toList()
        is ByteArray -> value.toList()
        is CharArray -> value.toList()
        is ShortArray -> value.toList()
        is IntArray -> value.toList()
        is LongArray -> value.toList()
        is FloatArray -> value.toList()
        is DoubleArray -> value.toList()
        else -> value
    }
}

class StateNode private constructor(
    polling: Array<out Supplier<*>>,
    children: Array<out UiNode<*>>,
    @Suppress("UNUSED_PARAMETER") marker: Unit
) : ReactiveDivNode<StateNode>(polling, { children.map { it }.toTypedArray() }) {
    constructor(
        polling: Supplier<*>,
        vararg children: UiNode<*>
    ) : this(arrayOf(polling), children, Unit)

    constructor(
        polling: Array<out Supplier<*>>,
        vararg children: UiNode<*>
    ) : this(polling, children, Unit)

    override fun self(): StateNode = this

    override fun refreshChildren() = Unit
}
