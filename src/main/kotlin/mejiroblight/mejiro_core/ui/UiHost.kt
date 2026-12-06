package mejiroblight.mejiro_core.ui

import java.util.Objects
import net.minecraft.client.gui.GuiGraphics

class UiHost(root: UiNode<*>) {
    private val root: UiNode<*> = Objects.requireNonNull(root, "root")
    private var hoveredNode: UiNode<*>? = null
    private var keyboardFocusedNode: UiNode<*>? = null
    private var laidOut = false
    private var layoutDirty = true
    private var hasMousePosition = false
    private var mouseX = 0.0
    private var mouseY = 0.0
    private var layoutX = 0
    private var layoutY = 0
    private var layoutWidth = 0
    private var layoutHeight = 0
    private var disposed = false

    init {
        this.root.attachToHost(this)
    }

    fun root(): UiNode<*> = root

    fun layout(x: Int, y: Int, width: Int, height: Int) {
        layoutX = x
        layoutY = y
        layoutWidth = width
        layoutHeight = height
        laidOut = true
        layoutDirty = true
        ensureLayout()
    }

    fun invalidateLayout() {
        layoutDirty = true
    }

    fun dispose() {
        if (!disposed) {
            root.detachFromHost()
            hoveredNode = null
            setKeyboardFocus(null)
            laidOut = false
            disposed = true
        }
    }

    private fun ensureLayout() {
        check(laidOut) { "Call layout before rendering or dispatching UI input" }
        if (layoutDirty) {
            root.layout(layoutX, layoutY, layoutWidth, layoutHeight)
            layoutDirty = false
            if (hasMousePosition) updateHover(mouseX, mouseY)
        }
    }

    fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        pollStateNodes()
        ensureLayout()
        updateHover(mouseX.toDouble(), mouseY.toDouble())
        ensureLayout()
        root.render(graphics, mouseX, mouseY, partialTick)
        var tooltipNode = hoveredNode
        while (tooltipNode != null && !tooltipNode.shouldRenderTooltip()) {
            tooltipNode = tooltipNode.parent()
        }
        tooltipNode?.renderHoveredTooltip(graphics, mouseX, mouseY)
    }

    fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        pollStateNodes()
        ensureLayout()
        val target = root.findTopmostHit(mouseX, mouseY)
        val handled = root.dispatchMouseClick(mouseX, mouseY, button)
        if (button == 0) setKeyboardFocus(target?.takeIf { it.acceptsKeyboardInput() })
        return handled
    }

    fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        pollStateNodes()
        ensureLayout()
        val focused = keyboardFocusedNode ?: return false
        if (!isInTree(focused) || !focused.isVisible() || !focused.isEnabled()) {
            setKeyboardFocus(null)
            return false
        }
        return focused.keyPressed(keyCode, scanCode, modifiers)
    }

    fun charTyped(codePoint: Char, modifiers: Int): Boolean {
        pollStateNodes()
        ensureLayout()
        val focused = keyboardFocusedNode ?: return false
        if (!isInTree(focused) || !focused.isVisible() || !focused.isEnabled()) {
            setKeyboardFocus(null)
            return false
        }
        return focused.charTyped(codePoint, modifiers)
    }

    fun mouseDragged(
        mouseX: Double,
        mouseY: Double,
        button: Int,
        dragX: Double,
        dragY: Double
    ): Boolean {
        pollStateNodes()
        ensureLayout()
        return root.dispatchMouseDragged(mouseX, mouseY, button, dragX, dragY)
    }

    fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        pollStateNodes()
        ensureLayout()
        return root.dispatchMouseReleased(button)
    }

    fun mouseMoved(mouseX: Double, mouseY: Double) {
        pollStateNodes()
        ensureLayout()
        updateHover(mouseX, mouseY)
    }

    fun mouseScrolled(mouseX: Double, mouseY: Double, scrollDelta: Double): Boolean {
        pollStateNodes()
        ensureLayout()
        return root.dispatchMouseScroll(mouseX, mouseY, scrollDelta)
    }

    private fun updateHover(mouseX: Double, mouseY: Double) {
        if (!mouseX.isNaN() && !mouseY.isNaN()) {
            this.mouseX = mouseX
            this.mouseY = mouseY
            hasMousePosition = true
        }
        val next = if (mouseX.isNaN() || mouseY.isNaN()) {
            null
        } else {
            root.findTopmostHit(mouseX, mouseY)
        }
        if (next === hoveredNode) return
        hoveredNode?.updateHovered(false, mouseX, mouseY)
        hoveredNode = next
        hoveredNode?.updateHovered(true, mouseX, mouseY)
    }

    private fun pollStateNodes() {
        if (!disposed) root.pollStateTree()
    }

    private fun setKeyboardFocus(node: UiNode<*>?) {
        if (keyboardFocusedNode === node) return
        keyboardFocusedNode?.setKeyboardFocused(false)
        keyboardFocusedNode = node
        keyboardFocusedNode?.setKeyboardFocused(true)
    }

    private fun isInTree(node: UiNode<*>): Boolean {
        var current: UiNode<*>? = node
        while (current != null && current !== root) current = current.parent()
        return current === root
    }
}
