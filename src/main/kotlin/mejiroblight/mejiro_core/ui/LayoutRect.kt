package mejiroblight.mejiro_core.ui

class LayoutRect(x: Int, y: Int, width: Int, height: Int) {
    val x: Int = x
    val y: Int = y
    val width: Int = maxOf(0, width)
    val height: Int = maxOf(0, height)

    fun x(): Int = x
    fun y(): Int = y
    fun width(): Int = width
    fun height(): Int = height

    fun contains(mouseX: Double, mouseY: Double): Boolean =
        mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height

    fun inset(top: Int, right: Int, bottom: Int, left: Int): LayoutRect {
        val boundedLeft = left.coerceIn(0, width)
        val boundedTop = top.coerceIn(0, height)
        val boundedRight = right.coerceIn(0, width - boundedLeft)
        val boundedBottom = bottom.coerceIn(0, height - boundedTop)
        return LayoutRect(
            x + boundedLeft,
            y + boundedTop,
            width - boundedLeft - boundedRight,
            height - boundedTop - boundedBottom
        )
    }

    operator fun component1(): Int = x
    operator fun component2(): Int = y
    operator fun component3(): Int = width
    operator fun component4(): Int = height

    override fun equals(other: Any?): Boolean =
        this === other || other is LayoutRect &&
            x == other.x && y == other.y && width == other.width && height == other.height

    override fun hashCode(): Int {
        var result = x
        result = 31 * result + y
        result = 31 * result + width
        result = 31 * result + height
        return result
    }

    override fun toString(): String =
        "LayoutRect[x=$x, y=$y, width=$width, height=$height]"
}
