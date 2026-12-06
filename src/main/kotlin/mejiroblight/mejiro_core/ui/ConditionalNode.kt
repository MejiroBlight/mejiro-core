package mejiroblight.mejiro_core.ui

import java.util.Objects
import java.util.function.Supplier

class ConditionalNode private constructor(
    condition: Supplier<Boolean>,
    private val branches: Branches,
    @Suppress("UNUSED_PARAMETER") marker: Unit
) : ReactiveDivNode<ConditionalNode>(
    arrayOf(condition),
    {
        val isTrue = Objects.requireNonNull(condition.get(), "condition supplier returned null")
        branches.childrenFor(isTrue)
    }
) {
    constructor(
        condition: Supplier<Boolean>,
        vararg children: UiNode<*>
    ) : this(condition, Branches(children), Unit)

    override fun self(): ConditionalNode = this

    fun conditionElse(vararg children: UiNode<*>): ConditionalNode {
        branches.setElse(children)
        refreshChildren()
        return this
    }

    companion object {
        private class Branches(private val whenTrue: Array<out UiNode<*>>) {
            private var whenFalse: Array<out UiNode<*>> = emptyArray()

            fun setElse(children: Array<out UiNode<*>>) {
                whenFalse = children
            }

            fun childrenFor(isTrue: Boolean): Array<UiNode<*>> =
                (if (isTrue) whenTrue else whenFalse).map { it }.toTypedArray()
        }
    }
}
