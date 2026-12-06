package mejiroblight.mejiro_core.ui

import java.util.ArrayList
import java.util.Collections
import java.util.Objects
import java.util.Optional
import java.util.function.Consumer
import java.util.function.Supplier
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

abstract class UiNode<N : UiNode<N>> {
    protected val children: MutableList<UiNode<*>> = ArrayList()

    private var styleValue = UiStyle.DEFAULT
    private var styleConfigurer: Consumer<UiStyle.Builder>? = null
    private var fixedStyle: UiStyle? = null
    private var inheritedStyleConfigurer: Consumer<UiStyle.Builder>? = null
    private var boundsValue = LayoutRect(0, 0, 0, 0)
    private var parentNode: UiNode<*>? = null
    private var host: UiHost? = null
    private var onClick: UiEventHandler<ClickEvent>? = null
    private var onHover: UiEventHandler<HoverEvent>? = null
    private var tooltip: Supplier<out List<Component>>? = null
    private var visibleValue = true
    private var enabledValue = true
    private var tooltipEnabledValue = true
    private var hoveredValue = false
    private var keyboardFocusedValue = false

    protected abstract fun self(): N

    fun style(style: UiStyle): N {
        styleConfigurer = null
        fixedStyle = Objects.requireNonNull(style, "style")
        refreshStyleTree()
        return self()
    }

    internal fun style(configure: Consumer<UiStyle.Builder>): N {
        fixedStyle = null
        styleConfigurer = Objects.requireNonNull(configure, "style")
        refreshStyleTree()
        return self()
    }

    internal fun refreshStyleTree() {
        val builder = UiStyle.builder()
        fixedStyle?.copyTo(builder)
        styleConfigurer?.accept(builder)
        inheritedStyleConfigurer?.accept(builder)
        applyStyle(builder.build())
        val childStyle = styleValue.childrenStyleConfigurer
        children.toList().forEach { child ->
            child.inheritedStyleConfigurer = childStyle
            child.refreshStyleTree()
        }
    }

    private fun applyStyle(style: UiStyle) {
        styleValue = Objects.requireNonNull(style, "style")
        onStyleChanged(styleValue)
        invalidateLayout()
    }

    fun style(): UiStyle = styleValue

    fun onClick(handler: UiEventHandler<ClickEvent>?): N {
        onClick = handler
        return self()
    }

    fun onHover(handler: UiEventHandler<HoverEvent>?): N {
        onHover = handler
        return self()
    }

    fun tooltip(tooltip: Supplier<out List<Component>>): N {
        this.tooltip = Objects.requireNonNull(tooltip, "tooltip")
        return self()
    }

    fun tooltip(vararg lines: Component): N {
        Objects.requireNonNull(lines, "lines")
        val tooltipLines = ArrayList<Component>(lines.size)
        for (line in lines) tooltipLines.add(Objects.requireNonNull(line, "lines contains null"))
        return tooltip(Supplier { Collections.unmodifiableList(tooltipLines) })
    }

    fun tooltipEnabled(enabled: Boolean): N {
        tooltipEnabledValue = enabled
        return self()
    }

    fun visible(visible: Boolean): N {
        visibleValue = visible
        invalidateLayout()
        return self()
    }

    fun isVisible(): Boolean = visibleValue

    fun enabled(enabled: Boolean): N {
        enabledValue = enabled
        invalidateLayout()
        return self()
    }

    fun isEnabled(): Boolean = enabledValue
    fun isHovered(): Boolean = hoveredValue
    fun isKeyboardFocused(): Boolean = keyboardFocusedValue
    fun bounds(): LayoutRect = boundsValue

    fun children(): List<UiNode<*>> = Collections.unmodifiableList(children)

    fun add(child: UiNode<*>): N {
        val checkedChild = Objects.requireNonNull(child, "child")
        attach(checkedChild)
        children.add(checkedChild)
        applyChildrenStyle(checkedChild)
        host?.let(checkedChild::attachHost)
        invalidateLayout()
        return self()
    }

    fun children(vararg nodes: UiNode<*>): N {
        Objects.requireNonNull(nodes, "nodes")
        detachChildren()
        for (child in nodes) {
            val checkedChild = Objects.requireNonNull(child, "child")
            attach(checkedChild)
            children.add(checkedChild)
            applyChildrenStyle(checkedChild)
            host?.let(checkedChild::attachHost)
        }
        invalidateLayout()
        return self()
    }

    fun layout(x: Int, y: Int, availableWidth: Int, availableHeight: Int) {
        val width = if (styleValue.width() < 0) availableWidth
        else minOf(styleValue.width(), availableWidth)
        val height = if (styleValue.height() < 0) availableHeight
        else minOf(styleValue.height(), availableHeight)
        layoutAllocated(x, y, maxOf(0, width), maxOf(0, height))
    }

    fun layoutAllocated(x: Int, y: Int, outerWidth: Int, outerHeight: Int) {
        val horizontalExtras = styleValue.paddingLeft().toLong() +
            styleValue.paddingRight() + styleValue.marginLeft() + styleValue.marginRight()
        val verticalExtras = styleValue.paddingTop().toLong() +
            styleValue.paddingBottom() + styleValue.marginTop() + styleValue.marginBottom()
        val constrainedWidth = constrainOuterSize(
            outerWidth,
            styleValue.minWidth(),
            styleValue.maxWidth(),
            horizontalExtras
        )
        val constrainedHeight = constrainOuterSize(
            outerHeight,
            styleValue.minHeight(),
            styleValue.maxHeight(),
            verticalExtras
        )
        val left = minOf(styleValue.marginLeft(), constrainedWidth)
        val top = minOf(styleValue.marginTop(), constrainedHeight)
        val right = minOf(styleValue.marginRight(), maxOf(0, constrainedWidth - left))
        val bottom = minOf(styleValue.marginBottom(), maxOf(0, constrainedHeight - top))
        boundsValue = LayoutRect(
            x + left,
            y + top,
            maxOf(0, constrainedWidth - left - right),
            maxOf(0, constrainedHeight - top - bottom)
        )
        val content = boundsValue.inset(
            styleValue.paddingTop(),
            styleValue.paddingRight(),
            styleValue.paddingBottom(),
            styleValue.paddingLeft()
        )
        layoutChildren(content)
    }

    fun preferredWidth(): Int {
        val contentWidth = if (styleValue.width() < 0) measuredContentWidth() else styleValue.width()
        return constrainContentSize(contentWidth, styleValue.minWidth(), styleValue.maxWidth()) +
            styleValue.paddingLeft() + styleValue.paddingRight() +
            styleValue.marginLeft() + styleValue.marginRight()
    }

    fun preferredHeight(): Int {
        val contentHeight = if (styleValue.height() < 0) measuredContentHeight() else styleValue.height()
        return constrainContentSize(contentHeight, styleValue.minHeight(), styleValue.maxHeight()) +
            styleValue.paddingTop() + styleValue.paddingBottom() +
            styleValue.marginTop() + styleValue.marginBottom()
    }

    open fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        if (!visibleValue) return
        renderBackground(graphics)
        renderContent(graphics, mouseX, mouseY, partialTick)
        renderChildren(graphics, mouseX, mouseY, partialTick)
    }

    open fun dispatchMouseClick(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (dispatchAuxiliaryMouseClick(mouseX, mouseY, button)) return true
        val target = findTopmostHit(mouseX, mouseY) ?: return false
        val event = ClickEvent(target, mouseX, mouseY, button)
        var handled = false
        var current: UiNode<*>? = target
        while (current != null) {
            current.onClick?.let {
                event.setCurrentTarget(current)
                it.handle(event)
                handled = true
            }
            if (event.propagationStopped()) break
            current = current.parentNode
        }
        return handled
    }

    protected open fun dispatchAuxiliaryMouseClick(
        mouseX: Double,
        mouseY: Double,
        button: Int
    ): Boolean {
        if (!visibleValue || !enabledValue || !boundsValue.contains(mouseX, mouseY)) return false
        for (index in children.indices.reversed()) {
            if (children[index].dispatchAuxiliaryMouseClick(mouseX, mouseY, button)) return true
        }
        return false
    }

    open fun dispatchMouseDragged(
        mouseX: Double,
        mouseY: Double,
        button: Int,
        dragX: Double,
        dragY: Double
    ): Boolean {
        for (index in children.indices.reversed()) {
            if (children[index].dispatchMouseDragged(mouseX, mouseY, button, dragX, dragY)) {
                return true
            }
        }
        return false
    }

    open fun dispatchMouseReleased(button: Int): Boolean {
        for (index in children.indices.reversed()) {
            if (children[index].dispatchMouseReleased(button)) return true
        }
        return false
    }

    open fun dispatchMouseScroll(mouseX: Double, mouseY: Double, scrollDelta: Double): Boolean {
        if (!visibleValue || !enabledValue || !boundsValue.contains(mouseX, mouseY)) return false
        for (index in children.indices.reversed()) {
            if (children[index].dispatchMouseScroll(mouseX, mouseY, scrollDelta)) return true
        }
        return false
    }

    open fun acceptsKeyboardInput(): Boolean = false

    open fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean = false

    open fun charTyped(codePoint: Char, modifiers: Int): Boolean = false

    internal fun setKeyboardFocused(focused: Boolean) {
        if (keyboardFocusedValue == focused) return
        keyboardFocusedValue = focused
        onKeyboardFocusChanged(focused)
    }

    fun findTopmostHit(mouseX: Double, mouseY: Double): UiNode<*>? {
        if (!visibleValue || !enabledValue || !boundsValue.contains(mouseX, mouseY)) return null
        for (index in children.indices.reversed()) {
            val target = children[index].findTopmostHit(mouseX, mouseY)
            if (target != null) return target
        }
        return this
    }

    fun updateHovered(hovered: Boolean, mouseX: Double, mouseY: Double) {
        if (hoveredValue == hovered) return
        hoveredValue = hovered
        onHover?.handle(HoverEvent(this, mouseX, mouseY, hovered))
    }

    fun parent(): UiNode<*>? = parentNode

    fun shouldRenderTooltip(): Boolean = tooltipEnabledValue && hasTooltip()

    fun renderHoveredTooltip(graphics: GuiGraphics, mouseX: Int, mouseY: Int) {
        if (tooltipEnabledValue && hasTooltip()) renderTooltip(graphics, mouseX, mouseY)
    }

    protected open fun hasTooltip(): Boolean = tooltip != null

    protected open fun renderTooltip(graphics: GuiGraphics, mouseX: Int, mouseY: Int) {
        tooltip?.let { supplier ->
            val lines = ArrayList(
                Objects.requireNonNull(supplier.get(), "tooltip getter returned null")
            )
            val font = Minecraft.getInstance().font
            graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY)
        }
    }

    protected abstract fun layoutChildren(content: LayoutRect)

    protected open fun pollState() {}

    protected open fun onStyleChanged(style: UiStyle) {}

    protected open fun onKeyboardFocusChanged(focused: Boolean) {}

    fun pollStateTree() {
        pollState()
        children.toList().forEach(UiNode<*>::pollStateTree)
    }

    protected open fun measuredContentWidth(): Int = 0
    protected open fun measuredContentHeight(): Int = 0

    protected open fun renderContent(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {}

    protected open fun renderChildren(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        children.forEach { it.render(graphics, mouseX, mouseY, partialTick) }
    }

    protected fun renderBackground(graphics: GuiGraphics) {
        renderStyledBackground(graphics, boundsValue, styleValue, hoveredValue)
    }

    protected fun innerStyle(configure: Consumer<UiStyle.Builder>?): UiStyle {
        return innerStyle(null, configure)
    }

    protected fun innerStyle(
        defaults: Consumer<UiStyle.Builder>?,
        configure: Consumer<UiStyle.Builder>?
    ): UiStyle {
        val builder = UiStyle.builder()
        styleValue.copyTo(builder)
        defaults?.accept(builder)
        configure?.accept(builder)
        return builder.build()
    }

    protected fun renderStyledBackground(
        graphics: GuiGraphics,
        bounds: LayoutRect,
        style: UiStyle,
        hovered: Boolean
    ) {
        when {
            hovered && style.hasHoverBackgroundColor() ->
                fillRoundedRect(
                    graphics,
                    bounds.x(),
                    bounds.y(),
                    bounds.width(),
                    bounds.height(),
                    style.roundedRadius(),
                    style.hoverBackgroundColorArgb()
                )
            style.hasBackgroundColor() ->
                fillRoundedRect(
                    graphics,
                    bounds.x(),
                    bounds.y(),
                    bounds.width(),
                    bounds.height(),
                    style.roundedRadius(),
                    style.backgroundColorArgb()
                )
        }
        if (style.hasBorderColor() && style.borderWidth() > 0) {
            drawRoundedBorder(
                graphics,
                bounds.x(),
                bounds.y(),
                bounds.width(),
                bounds.height(),
                style.roundedRadius(),
                style.borderWidth(),
                style.borderColorArgb()
            )
        }
    }

    private fun fillRoundedRect(
        graphics: GuiGraphics,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        requestedRadius: Int,
        color: Int
    ) {
        if (width <= 0 || height <= 0) return
        val radius = requestedRadius.coerceAtMost(minOf(width, height) / 2)
        if (radius == 0) {
            graphics.fill(x, y, x + width, y + height, color)
            return
        }

        var row = 0
        while (row < height) {
            val inset = roundedInset(row, height, radius)
            var endRow = row + 1
            while (endRow < height && roundedInset(endRow, height, radius) == inset) {
                endRow++
            }
            graphics.fill(
                x + inset,
                y + row,
                x + width - inset,
                y + endRow,
                color
            )
            row = endRow
        }
    }

    private fun drawRoundedBorder(
        graphics: GuiGraphics,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        requestedRadius: Int,
        requestedBorderWidth: Int,
        color: Int
    ) {
        if (width <= 0 || height <= 0) return
        val radius = requestedRadius.coerceAtMost(minOf(width, height) / 2)
        val borderWidth = requestedBorderWidth.coerceAtMost(minOf(width, height))
        val innerX = x + borderWidth
        val innerY = y + borderWidth
        val innerWidth = width - borderWidth * 2
        val innerHeight = height - borderWidth * 2
        val innerRadius = (radius - borderWidth)
            .coerceAtLeast(0)
            .coerceAtMost(minOf(maxOf(0, innerWidth), maxOf(0, innerHeight)) / 2)

        var runStart = -1
        var runLeftStart = 0
        var runLeftEnd = 0
        var runRightStart = 0
        var runRightEnd = 0

        for (row in 0..height) {
            var leftStart = -1
            var leftEnd = -1
            var rightStart = -1
            var rightEnd = -1
            if (row < height) {
                val outerInset = roundedInset(row, height, radius)
                val outerStart = x + outerInset
                val outerEnd = x + width - outerInset
                val innerRow = row - borderWidth
                if (innerWidth > 0 && innerHeight > 0 && innerRow in 0 until innerHeight) {
                    val innerInset = roundedInset(innerRow, innerHeight, innerRadius)
                    leftStart = outerStart
                    leftEnd = innerX + innerInset
                    rightStart = innerX + innerWidth - innerInset
                    rightEnd = outerEnd
                } else {
                    leftStart = outerStart
                    leftEnd = outerEnd
                }
            }

            if (runStart < 0) {
                runStart = row
                runLeftStart = leftStart
                runLeftEnd = leftEnd
                runRightStart = rightStart
                runRightEnd = rightEnd
            } else if (
                leftStart != runLeftStart ||
                leftEnd != runLeftEnd ||
                rightStart != runRightStart ||
                rightEnd != runRightEnd
            ) {
                fillSpan(graphics, runLeftStart, runLeftEnd, y + runStart, y + row, color)
                fillSpan(graphics, runRightStart, runRightEnd, y + runStart, y + row, color)
                runStart = row
                runLeftStart = leftStart
                runLeftEnd = leftEnd
                runRightStart = rightStart
                runRightEnd = rightEnd
            }
        }
    }

    private fun fillSpan(
        graphics: GuiGraphics,
        left: Int,
        right: Int,
        top: Int,
        bottom: Int,
        color: Int
    ) {
        if (right > left && bottom > top) {
            graphics.fill(left, top, right, bottom, color)
        }
    }

    private fun roundedInset(row: Int, height: Int, radius: Int): Int {
        val cornerRow = when {
            row < radius -> row
            row >= height - radius -> height - 1 - row
            else -> return 0
        }
        val verticalDistance = radius - cornerRow - 0.5
        val horizontalDistance = kotlin.math.sqrt(
            (radius * radius - verticalDistance * verticalDistance).coerceAtLeast(0.0)
        )
        return kotlin.math.ceil(radius - horizontalDistance).toInt().coerceIn(0, radius)
    }

    private fun attach(child: UiNode<*>) {
        if (child === this || child.isAncestorOf(this)) {
            throw IllegalArgumentException("A UI node cannot contain itself or an ancestor")
        }
        if (child.parentNode != null) {
            throw IllegalArgumentException("A UI node can only have one parent")
        }
        child.parentNode = this
    }

    private fun isAncestorOf(node: UiNode<*>): Boolean {
        var current = node.parentNode
        while (current != null) {
            if (current === this) return true
            current = current.parentNode
        }
        return false
    }

    private fun detachChildren() {
        for (child in children) {
            child.detachHost()
            child.parentNode = null
            child.inheritedStyleConfigurer = null
            child.refreshStyleTree()
        }
        children.clear()
    }

    private fun applyChildrenStyle(child: UiNode<*>) {
        child.inheritedStyleConfigurer = styleValue.childrenStyleConfigurer
        child.refreshStyleTree()
    }

    private fun constrainContentSize(size: Int, minimum: Int, maximum: Int): Int =
        maxOf(minimum, if (maximum < 0) size else minOf(size, maximum))

    private fun constrainOuterSize(
        size: Int,
        minimumContentSize: Int,
        maximumContentSize: Int,
        extras: Long
    ): Int {
        val minimum = (minimumContentSize.toLong() + extras)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
        val maximum = if (maximumContentSize < 0) {
            Int.MAX_VALUE
        } else {
            (maximumContentSize.toLong() + extras)
                .coerceAtMost(Int.MAX_VALUE.toLong())
                .toInt()
        }
        return maxOf(minimum, minOf(maxOf(0, size), maximum))
    }

    private fun attachHost(host: UiHost) {
        if (this.host === host) return
        detachHost()
        this.host = host
        children.forEach { it.attachHost(host) }
    }

    private fun detachHost() {
        children.forEach(UiNode<*>::detachHost)
        host = null
    }

    protected fun invalidateLayout() {
        host?.invalidateLayout()
    }

    fun attachToHost(host: UiHost) = attachHost(host)

    fun detachFromHost() = detachHost()
}
