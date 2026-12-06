package mejiroblight.mejiro_core.ui

import java.util.Objects

class ClickEvent(
    target: UiNode<*>,
    private val mouseX: Double,
    private val mouseY: Double,
    private val button: Int
) {
    private val target: UiNode<*> = Objects.requireNonNull(target, "target")
    private var currentTarget: UiNode<*>? = null
    private var propagationStopped = false

    fun target(): UiNode<*> = target
    fun currentTarget(): UiNode<*>? = currentTarget
    fun mouseX(): Double = mouseX
    fun mouseY(): Double = mouseY
    fun button(): Int = button

    fun stopPropagation() {
        propagationStopped = true
    }

    fun propagationStopped(): Boolean = propagationStopped

    fun setCurrentTarget(currentTarget: UiNode<*>?) {
        this.currentTarget = currentTarget
    }
}
