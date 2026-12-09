package mejiroblight.mejiro_core.ui

import java.util.LinkedHashSet
import net.minecraft.client.gui.GuiGraphics
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

open class DivNode : UiNode<DivNode>() {
    private var scrollOffsetX = 0
    private var scrollOffsetY = 0
    private var draggingScrollbar: ScrollAxis? = null
    private var scrollbarDragOffset = 0.0
    private var contentWidth = 0
    private var contentHeight = 0
    private var contentBounds = LayoutRect(0, 0, 0, 0)
    private var verticalScrollbarGutter = 0
    private var horizontalScrollbarGutter = 0

    override fun self(): DivNode = this

    override fun render(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        if (!isVisible()) return
        super.render(graphics, mouseX, mouseY, partialTick)
        scrollbarGeometries().forEach { scrollbar ->
            val sliderStyle = scrollbarStyle(ScrollbarPart.SLIDER)
            val thumbStyle = scrollbarStyle(ScrollbarPart.THUMB)
            renderStyledBackground(
                graphics,
                scrollbar.track,
                sliderStyle,
                scrollbar.track.contains(mouseX.toDouble(), mouseY.toDouble())
            )
            renderStyledBackground(
                graphics,
                scrollbar.thumb,
                thumbStyle,
                draggingScrollbar == scrollbar.axis ||
                scrollbar.thumb.contains(mouseX.toDouble(), mouseY.toDouble())
            )
        }
    }

    override fun layoutChildren(content: LayoutRect) {
        contentBounds = createScrollViewport(content)
        if (style().display() != Display.FLEX) {
            layoutBlock(contentBounds)
        } else {
            layoutFlex(contentBounds)
        }
    }

    override fun dispatchAuxiliaryMouseClick(
        mouseX: Double,
        mouseY: Double,
        button: Int
    ): Boolean {
        if (button == 0 && isVisible() && isEnabled() && bounds().contains(mouseX, mouseY)) {
            val scrollbar = scrollbarGeometries()
                .firstOrNull { it.track.contains(mouseX, mouseY) }
            if (scrollbar != null) {
                draggingScrollbar = scrollbar.axis
                scrollbarDragOffset = if (scrollbar.thumb.contains(mouseX, mouseY)) {
                    mouseCoordinate(scrollbar.axis, mouseX, mouseY) -
                        scrollbarThumbStart(scrollbar)
                } else {
                    scrollbar.thumbLength / 2.0
                }
                updateScrollbarDrag(mouseX, mouseY)
                return true
            }
        }
        return super.dispatchAuxiliaryMouseClick(mouseX, mouseY, button)
    }

    override fun dispatchMouseDragged(
        mouseX: Double,
        mouseY: Double,
        button: Int,
        dragX: Double,
        dragY: Double
    ): Boolean {
        if (draggingScrollbar != null) {
            if (button == 0) updateScrollbarDrag(mouseX, mouseY)
            return true
        }
        return super.dispatchMouseDragged(mouseX, mouseY, button, dragX, dragY)
    }

    override fun dispatchMouseReleased(button: Int): Boolean {
        if (button == 0 && draggingScrollbar != null) {
            draggingScrollbar = null
            return true
        }
        return super.dispatchMouseReleased(button)
    }

    private fun layoutBlock(content: LayoutRect) {
        contentWidth = children.maxOfOrNull(UiNode<*>::preferredWidth) ?: 0
        contentHeight = children.sumOf(UiNode<*>::preferredHeight) +
            style().gap() * maxOf(0, children.size - 1)
        scrollOffsetX = scrollOffsetX.coerceIn(0, maxScrollX(content.width()))
        scrollOffsetY = scrollOffsetY.coerceIn(0, maxScrollY(content.height()))

        var cursorY = content.y() - scrollOffsetY
        children.forEach { child ->
            val childWidth = if (child.style().width() < 0) content.width() else child.preferredWidth()
            val childHeight = child.preferredHeight()
            child.layoutAllocated(content.x() - scrollOffsetX, cursorY, childWidth, childHeight)
            cursorY += childHeight + style().gap()
        }
    }

    private fun layoutFlex(content: LayoutRect) {
        val currentStyle = style()
        val horizontal = currentStyle.flexDirection() == FlexDirection.ROW
        val availableMain = if (horizontal) content.width() else content.height()
        val availableCross = if (horizontal) content.height() else content.width()
        val itemGap = currentStyle.gap()
        val items = children.map { child -> createFlexItem(child, horizontal) }
        val lines = collectLines(items, availableMain, itemGap, currentStyle.flexWrap())

        lines.forEach { line ->
            line.mainSizes = resolveFlexibleSizes(line.items, availableMain, itemGap)
            line.crossSize = line.items.maxOfOrNull { it.crossSize } ?: 0
        }

        if (lines.size == 1 && currentStyle.flexWrap() == FlexWrap.NOWRAP) {
            lines[0].crossSize = availableCross
        } else if (lines.size == 1) {
            lines[0].crossSize = maxOf(lines[0].crossSize, availableCross)
        } else if (lines.isNotEmpty()) {
            val naturalCross = lines.sumOf(FlexLine::crossSize) + itemGap * (lines.size - 1)
            val extraCross = maxOf(0, availableCross - naturalCross)
            val eachExtra = extraCross / lines.size
            var remainder = extraCross % lines.size
            lines.forEach { line ->
                line.crossSize += eachExtra
                if (remainder > 0) {
                    line.crossSize++
                    remainder--
                }
            }
        }

        val naturalMain = lines.maxOfOrNull { line ->
            line.mainSizes.sum() + itemGap * maxOf(0, line.items.size - 1)
        } ?: 0
        var naturalCross = lines.sumOf(FlexLine::crossSize) + itemGap * maxOf(0, lines.size - 1)
        if (lines.size == 1 && currentStyle.flexWrap() == FlexWrap.NOWRAP) {
            naturalCross = maxOf(naturalCross, lines[0].items.maxOfOrNull { item ->
                val style = item.node.style()
                val alignment = when (style.alignSelf()) {
                    AlignSelf.AUTO -> currentStyle.alignItems()
                    AlignSelf.STRETCH -> AlignItems.STRETCH
                    AlignSelf.FLEX_START -> AlignItems.FLEX_START
                    AlignSelf.FLEX_END -> AlignItems.FLEX_END
                    AlignSelf.CENTER -> AlignItems.CENTER
                }
                if (alignment == AlignItems.STRETCH &&
                    (if (horizontal) style.height() < 0 else style.width() < 0)
                ) {
                    val minimum = if (horizontal) {
                        style.minHeight().toLong() + style.paddingTop() + style.paddingBottom() +
                            style.marginTop() + style.marginBottom()
                    } else {
                        style.minWidth().toLong() + style.paddingLeft() + style.paddingRight() +
                            style.marginLeft() + style.marginRight()
                    }
                    minimum.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                } else item.crossSize
            } ?: 0)
        }
        contentWidth = if (horizontal) naturalMain else naturalCross
        contentHeight = if (horizontal) naturalCross else naturalMain
        scrollOffsetX = scrollOffsetX.coerceIn(0, maxScrollX(content.width()))
        scrollOffsetY = scrollOffsetY.coerceIn(0, maxScrollY(content.height()))

        var crossCursor = if (horizontal) content.y() - scrollOffsetY else content.x() - scrollOffsetX
        lines.forEach { line ->
            layoutLine(
                line,
                content,
                horizontal,
                availableMain,
                crossCursor,
                itemGap,
                currentStyle.justifyContent(),
                currentStyle.alignItems()
            )
            crossCursor += line.crossSize + itemGap
        }
    }

    private fun createFlexItem(node: UiNode<*>, horizontal: Boolean): FlexItem {
        val nodeStyle = node.style()
        val mainExtras = if (horizontal) {
            nodeStyle.paddingLeft() + nodeStyle.paddingRight() +
                nodeStyle.marginLeft() + nodeStyle.marginRight()
        } else {
            nodeStyle.paddingTop() + nodeStyle.paddingBottom() +
                nodeStyle.marginTop() + nodeStyle.marginBottom()
        }
        val minMainContent = if (horizontal) nodeStyle.minWidth() else nodeStyle.minHeight()
        val maxMainContent = if (horizontal) nodeStyle.maxWidth() else nodeStyle.maxHeight()
        val crossSize = if (horizontal) node.preferredHeight() else node.preferredWidth()
        val preferredMain = if (horizontal) node.preferredWidth() else node.preferredHeight()
        val requestedContentBasis = if (nodeStyle.flexBasis() >= 0) {
            nodeStyle.flexBasis()
        } else {
            maxOf(0, preferredMain - mainExtras)
        }
        val contentBasis = maxOf(
            minMainContent,
            if (maxMainContent < 0) requestedContentBasis
            else minOf(requestedContentBasis, maxMainContent)
        )
        val minMainSize = minMainContent + mainExtras
        val maxMainSize = if (maxMainContent < 0) {
            Int.MAX_VALUE
        } else {
            maxOf(minMainContent, maxMainContent) + mainExtras
        }
        return FlexItem(
            node = node,
            baseMainSize = contentBasis + mainExtras,
            minMainSize = minMainSize,
            maxMainSize = maxMainSize,
            contentBasis = contentBasis,
            crossSize = crossSize,
            grow = nodeStyle.flexGrow(),
            shrink = nodeStyle.flexShrink()
        )
    }

    private fun collectLines(
        items: List<FlexItem>,
        availableMain: Int,
        gap: Int,
        wrap: FlexWrap
    ): List<FlexLine> {
        val lines = ArrayList<FlexLine>()
        var current = FlexLine()
        for (item in items) {
            val nextSize = if (current.items.isEmpty()) {
                item.baseMainSize
            } else {
                current.baseMainSize + gap + item.baseMainSize
            }
            if (
                wrap == FlexWrap.WRAP &&
                current.items.isNotEmpty() &&
                nextSize > availableMain
            ) {
                lines.add(current)
                current = FlexLine()
            }
            current.items.add(item)
            current.baseMainSize += item.baseMainSize
            if (current.items.size > 1) current.baseMainSize += gap
        }
        if (current.items.isNotEmpty()) lines.add(current)
        return lines
    }

    private fun resolveFlexibleSizes(
        items: List<FlexItem>,
        availableMain: Int,
        gap: Int
    ): IntArray {
        val sizes = DoubleArray(items.size) { items[it].baseMainSize.toDouble() }
        val baseTotal = sizes.sum() + gap * maxOf(0, items.size - 1)
        val freeSpace = availableMain - baseTotal

        if (freeSpace > 0.0) {
            var remainingSpace = freeSpace
            val unfrozen = items.indices.filterTo(LinkedHashSet()) {
                items[it].grow > 0f && sizes[it] < items[it].maxMainSize
            }
            while (remainingSpace > 0.0001 && unfrozen.isNotEmpty()) {
                val totalGrow = unfrozen.sumOf { items[it].grow.toDouble() }
                if (totalGrow <= 0.0) break

                val frozen = ArrayList<Int>()
                var frozenAmount = 0.0
                unfrozen.forEach { index ->
                    val item = items[index]
                    val share = remainingSpace * item.grow / totalGrow
                    val capacity = item.maxMainSize - sizes[index]
                    if (share >= capacity) {
                        sizes[index] = item.maxMainSize.toDouble()
                        frozen.add(index)
                        frozenAmount += capacity
                    }
                }
                if (frozen.isNotEmpty()) {
                    frozen.forEach(unfrozen::remove)
                    remainingSpace -= frozenAmount
                } else {
                    unfrozen.forEach { index ->
                        sizes[index] += remainingSpace * items[index].grow / totalGrow
                    }
                    remainingSpace = 0.0
                }
            }
        } else if (freeSpace < 0.0) {
            var deficit = -freeSpace
            val unfrozen = items.indices.filterTo(LinkedHashSet()) {
                items[it].shrink > 0f && items[it].contentBasis > 0
            }
            while (deficit > 0.0001 && unfrozen.isNotEmpty()) {
                val totalScaledShrink = unfrozen.sumOf {
                    items[it].shrink.toDouble() * items[it].contentBasis
                }
                if (totalScaledShrink <= 0.0) break

                val frozen = ArrayList<Int>()
                var frozenAmount = 0.0
                unfrozen.forEach { index ->
                    val item = items[index]
                    val weight = item.shrink.toDouble() * item.contentBasis
                    val reduction = deficit * weight / totalScaledShrink
                    val capacity = sizes[index] - item.minMainSize
                    if (reduction >= capacity) {
                        frozen.add(index)
                        frozenAmount += max(0.0, capacity)
                    }
                }
                if (frozen.isNotEmpty()) {
                    frozen.forEach { index ->
                        sizes[index] = items[index].minMainSize.toDouble()
                        unfrozen.remove(index)
                    }
                    deficit -= frozenAmount
                } else {
                    unfrozen.forEach { index ->
                        val item = items[index]
                        val weight = item.shrink.toDouble() * item.contentBasis
                        sizes[index] -= deficit * weight / totalScaledShrink
                    }
                    deficit = 0.0
                }
            }
        }

        val rounded = IntArray(sizes.size) { floor(sizes[it]).toInt() }
        var pixelsToDistribute = sizes.sum().roundToInt() - rounded.sum()
        val roundingOrder = sizes.indices.sortedByDescending { sizes[it] - floor(sizes[it]) }
        for (index in roundingOrder) {
            if (pixelsToDistribute <= 0) break
            rounded[index]++
            pixelsToDistribute--
        }
        return rounded
    }

    private fun layoutLine(
        line: FlexLine,
        content: LayoutRect,
        horizontal: Boolean,
        availableMain: Int,
        crossStart: Int,
        gap: Int,
        justify: JustifyContent,
        alignItems: AlignItems
    ) {
        val sizes = line.mainSizes
        val itemCount = line.items.size
        val occupiedMain = sizes.sum() + gap * maxOf(0, itemCount - 1)
        val freeMain = availableMain - occupiedMain
        val positiveFree = maxOf(0, freeMain)
        val extraGap = when (justify) {
            JustifyContent.SPACE_BETWEEN -> if (itemCount > 1) positiveFree.toDouble() / (itemCount - 1) else 0.0
            JustifyContent.SPACE_AROUND -> if (itemCount > 0) positiveFree.toDouble() / itemCount else 0.0
            JustifyContent.SPACE_EVENLY -> positiveFree.toDouble() / (itemCount + 1)
            else -> 0.0
        }
        val leadingSpace = when (justify) {
            JustifyContent.FLEX_END -> freeMain.toDouble()
            JustifyContent.CENTER -> freeMain / 2.0
            JustifyContent.SPACE_AROUND -> extraGap / 2.0
            JustifyContent.SPACE_EVENLY -> extraGap
            else -> 0.0
        }
        val mainOrigin = if (horizontal) content.x() - scrollOffsetX else content.y() - scrollOffsetY
        var mainCursor = mainOrigin + leadingSpace

        line.items.forEachIndexed { index, item ->
            val itemCrossAlign = when (item.node.style().alignSelf()) {
                AlignSelf.AUTO -> alignItems
                AlignSelf.STRETCH -> AlignItems.STRETCH
                AlignSelf.FLEX_START -> AlignItems.FLEX_START
                AlignSelf.FLEX_END -> AlignItems.FLEX_END
                AlignSelf.CENTER -> AlignItems.CENTER
            }
            val crossSize = if (itemCrossAlign == AlignItems.STRETCH) {
                if (horizontal && item.node.style().height() < 0) line.crossSize
                else if (!horizontal && item.node.style().width() < 0) line.crossSize
                else item.crossSize
            } else {
                item.crossSize
            }
            val crossOffset = when (itemCrossAlign) {
                AlignItems.FLEX_END -> (line.crossSize - crossSize).toDouble()
                AlignItems.CENTER -> (line.crossSize - crossSize) / 2.0
                else -> 0.0
            }
            val mainPosition = mainCursor.roundToInt()
            val crossPosition = (crossStart.toDouble() + crossOffset).roundToInt()
            if (horizontal) {
                item.node.layoutAllocated(mainPosition, crossPosition, sizes[index], crossSize)
            } else {
                item.node.layoutAllocated(crossPosition, mainPosition, crossSize, sizes[index])
            }
            mainCursor += sizes[index].toDouble() + gap + extraGap
        }
    }

    override fun measuredContentWidth(): Int {
        val currentStyle = style()
        return if (
            currentStyle.display() == Display.FLEX &&
            currentStyle.flexDirection() == FlexDirection.ROW &&
            currentStyle.flexWrap() == FlexWrap.NOWRAP
        ) {
            children.sumOf(UiNode<*>::preferredWidth) +
                currentStyle.gap() * maxOf(0, children.size - 1)
        } else {
            children.maxOfOrNull(UiNode<*>::preferredWidth) ?: 0
        }
    }

    override fun measuredContentHeight(): Int {
        val currentStyle = style()
        return if (
            currentStyle.display() == Display.FLEX &&
            currentStyle.flexDirection() == FlexDirection.ROW
        ) {
            children.maxOfOrNull(UiNode<*>::preferredHeight) ?: 0
        } else {
            children.sumOf(UiNode<*>::preferredHeight) +
                currentStyle.gap() * maxOf(0, children.size - 1)
        }
    }

    override fun renderChildren(
        graphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float
    ) {
        val currentStyle = style()
        if (currentStyle.overflowX() == Overflow.VISIBLE &&
            currentStyle.overflowY() == Overflow.VISIBLE
        ) {
            super.renderChildren(graphics, mouseX, mouseY, partialTick)
            return
        }

        val clip = contentBounds
        graphics.enableScissor(clip.x(), clip.y(), clip.x() + clip.width(), clip.y() + clip.height())
        try {
            super.renderChildren(graphics, mouseX, mouseY, partialTick)
        } finally {
            graphics.disableScissor()
        }
    }

    override fun dispatchMouseScroll(mouseX: Double, mouseY: Double, scrollDelta: Double): Boolean {
        if (!isVisible() || !isEnabled() || !bounds().contains(mouseX, mouseY)) return false
        for (index in children.indices.reversed()) {
            if (children[index].dispatchMouseScroll(mouseX, mouseY, scrollDelta)) return true
        }
        if (style().overflowY() != Overflow.SCROLLABLE) return false

        val nextOffset = (scrollOffsetY - Math.signum(scrollDelta).toInt() * SCROLL_STEP)
            .coerceIn(0, maxScrollY(contentBounds.height()))
        if (nextOffset == scrollOffsetY) return false
        scrollOffsetY = nextOffset
        invalidateLayout()
        return true
    }

    fun scrollOffsetX(): Int = scrollOffsetX

    fun scrollOffsetY(): Int = scrollOffsetY

    fun scrollTo(x: Int, y: Int): DivNode {
        scrollOffsetX = x.coerceIn(0, maxScrollX(contentBounds.width()))
        scrollOffsetY = y.coerceIn(0, maxScrollY(contentBounds.height()))
        invalidateLayout()
        return this
    }

    private fun scrollbarGeometries(): List<ScrollbarGeometry> {
        val verticalRange = maxScrollY(contentBounds.height())
        val horizontalRange = maxScrollX(contentBounds.width())
        val showVertical = style().overflowY() == Overflow.SCROLLABLE && verticalRange > 0
        val showHorizontal = style().overflowX() == Overflow.SCROLLABLE && horizontalRange > 0
        val scrollbars = ArrayList<ScrollbarGeometry>(2)

        if (showVertical && verticalScrollbarGutter > 0) {
            val track = LayoutRect(
                contentBounds.x() + contentBounds.width(),
                contentBounds.y(),
                verticalScrollbarGutter,
                contentBounds.height()
            )
            createScrollbarGeometry(
                ScrollAxis.VERTICAL,
                track,
                verticalRange,
                contentBounds.height(),
                scrollOffsetY,
                thumbThickness(track.width(), ScrollAxis.VERTICAL)
            )?.let(scrollbars::add)
        }

        if (showHorizontal && horizontalScrollbarGutter > 0) {
            val track = LayoutRect(
                contentBounds.x(),
                contentBounds.y() + contentBounds.height(),
                contentBounds.width(),
                horizontalScrollbarGutter
            )
            createScrollbarGeometry(
                ScrollAxis.HORIZONTAL,
                track,
                horizontalRange,
                contentBounds.width(),
                scrollOffsetX,
                thumbThickness(track.height(), ScrollAxis.HORIZONTAL)
            )?.let(scrollbars::add)
        }
        return scrollbars
    }

    private fun createScrollViewport(content: LayoutRect): LayoutRect {
        verticalScrollbarGutter = if (style().overflowY() == Overflow.SCROLLABLE) {
            minOf(scrollbarThickness(ScrollbarPart.SLIDER, ScrollAxis.VERTICAL), content.width())
        } else 0
        horizontalScrollbarGutter = if (style().overflowX() == Overflow.SCROLLABLE) {
            minOf(scrollbarThickness(ScrollbarPart.SLIDER, ScrollAxis.HORIZONTAL), content.height())
        } else 0
        return LayoutRect(
            content.x(),
            content.y(),
            maxOf(0, content.width() - verticalScrollbarGutter),
            maxOf(0, content.height() - horizontalScrollbarGutter)
        )
    }

    private fun scrollbarStyle(part: ScrollbarPart): UiStyle =
        style().scrollbarStyle(part) ?: UiStyle.defaultScrollbarStyle(part)

    private fun scrollbarThickness(part: ScrollbarPart, axis: ScrollAxis): Int {
        val value = if (axis == ScrollAxis.VERTICAL) {
            scrollbarStyle(part).width()
        } else {
            scrollbarStyle(part).height()
        }
        return if (value >= 0) value else if (part == ScrollbarPart.SLIDER) {
            DEFAULT_SCROLLBAR_THICKNESS
        } else {
            -1
        }
    }

    private fun thumbThickness(trackThickness: Int, axis: ScrollAxis): Int {
        val configuredThickness = scrollbarThickness(ScrollbarPart.THUMB, axis)
        return if (configuredThickness < 0) {
            trackThickness
        } else {
            minOf(trackThickness, configuredThickness)
        }
    }

    private fun createScrollbarGeometry(
        axis: ScrollAxis,
        track: LayoutRect,
        scrollRange: Int,
        viewportSize: Int,
        scrollOffset: Int,
        thumbThickness: Int
    ): ScrollbarGeometry? {
        val trackLength = if (axis == ScrollAxis.VERTICAL) track.height() else track.width()
        if (trackLength <= 0) return null
        val contentSize = viewportSize.toLong() + scrollRange
        val proportionalThumbLength =
            (trackLength.toDouble() * viewportSize / contentSize).roundToInt()
        val thumbLength = minOf(
            trackLength,
            maxOf(SCROLLBAR_MIN_THUMB_SIZE, proportionalThumbLength)
        )
        val thumbTravel = trackLength - thumbLength
        val thumbPosition = if (thumbTravel == 0) {
            0
        } else {
            (thumbTravel.toDouble() * scrollOffset / scrollRange).roundToInt()
        }
        val thumb = if (axis == ScrollAxis.VERTICAL) {
            LayoutRect(
                track.x() + (track.width() - thumbThickness) / 2,
                track.y() + thumbPosition,
                thumbThickness,
                thumbLength
            )
        } else {
            LayoutRect(
                track.x() + thumbPosition,
                track.y() + (track.height() - thumbThickness) / 2,
                thumbLength,
                thumbThickness
            )
        }
        return ScrollbarGeometry(axis, track, thumb, trackLength, thumbLength, scrollRange)
    }

    private fun scrollbarThumbStart(scrollbar: ScrollbarGeometry): Int =
        if (scrollbar.axis == ScrollAxis.VERTICAL) scrollbar.thumb.y() else scrollbar.thumb.x()

    private fun mouseCoordinate(axis: ScrollAxis, mouseX: Double, mouseY: Double): Double =
        if (axis == ScrollAxis.VERTICAL) mouseY else mouseX

    private fun updateScrollbarDrag(mouseX: Double, mouseY: Double) {
        val axis = draggingScrollbar ?: return
        val scrollbar = scrollbarGeometries().firstOrNull { it.axis == axis } ?: run {
            draggingScrollbar = null
            return
        }
        val trackStart = if (axis == ScrollAxis.VERTICAL) {
            scrollbar.track.y()
        } else {
            scrollbar.track.x()
        }
        val thumbTravel = scrollbar.trackLength - scrollbar.thumbLength
        val desiredThumbStart = mouseCoordinate(axis, mouseX, mouseY) -
            scrollbarDragOffset - trackStart
        val scrollOffset = if (thumbTravel <= 0) {
            0
        } else {
            (
                desiredThumbStart.coerceIn(0.0, thumbTravel.toDouble()) /
                    thumbTravel * scrollbar.scrollRange
                ).roundToInt()
        }
        if (axis == ScrollAxis.VERTICAL) {
            scrollOffsetY = scrollOffset
        } else {
            scrollOffsetX = scrollOffset
        }
        invalidateLayout()
    }

    private fun maxScrollX(viewportWidth: Int): Int =
        if (style().overflowX() == Overflow.SCROLLABLE) {
            maxOf(0, contentWidth - viewportWidth)
        } else 0

    private fun maxScrollY(viewportHeight: Int): Int =
        if (style().overflowY() == Overflow.SCROLLABLE) {
            maxOf(0, contentHeight - viewportHeight)
        } else 0

    private data class FlexItem(
        val node: UiNode<*>,
        val baseMainSize: Int,
        val minMainSize: Int,
        val maxMainSize: Int,
        val contentBasis: Int,
        val crossSize: Int,
        val grow: Float,
        val shrink: Float
    )

    private data class FlexLine(
        val items: MutableList<FlexItem> = ArrayList(),
        var baseMainSize: Int = 0,
        var mainSizes: IntArray = IntArray(0),
        var crossSize: Int = 0
    )

    private enum class ScrollAxis {
        HORIZONTAL,
        VERTICAL
    }

    private data class ScrollbarGeometry(
        val axis: ScrollAxis,
        val track: LayoutRect,
        val thumb: LayoutRect,
        val trackLength: Int,
        val thumbLength: Int,
        val scrollRange: Int
    )

    companion object {
        private const val SCROLL_STEP = 20
        private const val SCROLLBAR_MIN_THUMB_SIZE = 8
    }
}
