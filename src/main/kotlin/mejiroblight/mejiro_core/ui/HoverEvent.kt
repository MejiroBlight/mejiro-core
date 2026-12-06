package mejiroblight.mejiro_core.ui

import java.util.Objects

class HoverEvent(
    target: UiNode<*>,
    private val mouseX: Double,
    private val mouseY: Double,
    private val hovered: Boolean
) {
    private val target: UiNode<*> = Objects.requireNonNull(target, "target")
    private var currentTarget: UiNode<*>? = null

    fun target(): UiNode<*> = target
    fun currentTarget(): UiNode<*>? = currentTarget
    fun mouseX(): Double = mouseX
    fun mouseY(): Double = mouseY
    fun hovered(): Boolean = hovered

    fun setCurrentTarget(currentTarget: UiNode<*>?) {
        this.currentTarget = currentTarget
    }
}
