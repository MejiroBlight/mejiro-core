package mejiroblight.mejiro_core.ui

import java.util.Objects
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu

abstract class UiContainerScreen<M : AbstractContainerMenu>(
    menu: M,
    inventory: Inventory,
    title: Component
) : AbstractContainerScreen<M>(menu, inventory, title) {
    private val containerMenu = menu
    private var uiHost: UiHost? = null

    override fun init() {
        uiHost?.dispose()
        super.init()
        uiHost = UiHost(Objects.requireNonNull(createUi(), "createUi returned null"))
        layoutUi()
    }

    override fun removed() {
        uiHost?.dispose()
        uiHost = null
        super.removed()
    }

    protected abstract fun createUi(): UiNode<*>

    protected fun uiWidth(): Int = imageWidth

    protected fun uiHeight(): Int = imageHeight

    protected fun uiHost(): UiHost =
        uiHost ?: throw IllegalStateException("UI is not initialized")

    protected fun layoutUi() {
        uiHost?.layout(leftPos, topPos, uiWidth(), uiHeight())
        syncUiSlots()
    }

    protected fun beforeUiRender(
        graphics: GuiGraphics,
        partialTick: Float,
        mouseX: Int,
        mouseY: Int
    ) {}

    final override fun renderBg(
        graphics: GuiGraphics,
        partialTick: Float,
        mouseX: Int,
        mouseY: Int
    ) {
        beforeUiRender(graphics, partialTick, mouseX, mouseY)
        uiHost().render(graphics, mouseX, mouseY, partialTick)
        syncUiSlots()
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val handledByUi = uiHost?.mouseClicked(mouseX, mouseY, button) == true
        syncUiSlots()
        return handledByUi || super.mouseClicked(mouseX, mouseY, button)
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean =
        uiHost?.keyPressed(keyCode, scanCode, modifiers) == true ||
            super.keyPressed(keyCode, scanCode, modifiers)

    override fun charTyped(codePoint: Char, modifiers: Int): Boolean =
        uiHost?.charTyped(codePoint, modifiers) == true ||
            super.charTyped(codePoint, modifiers)

    override fun mouseDragged(
        mouseX: Double,
        mouseY: Double,
        button: Int,
        dragX: Double,
        dragY: Double
    ): Boolean {
        val handledByUi = uiHost?.mouseDragged(mouseX, mouseY, button, dragX, dragY) == true
        syncUiSlots()
        return handledByUi || super.mouseDragged(mouseX, mouseY, button, dragX, dragY)
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val handledByUi = uiHost?.mouseReleased(mouseX, mouseY, button) == true
        syncUiSlots()
        return handledByUi || super.mouseReleased(mouseX, mouseY, button)
    }

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        uiHost?.mouseMoved(mouseX, mouseY)
        syncUiSlots()
        super.mouseMoved(mouseX, mouseY)
    }

    override fun mouseScrolled(
        mouseX: Double,
        mouseY: Double,
        horizontalScroll: Double,
        verticalScroll: Double
    ): Boolean {
        val handledByUi = uiHost?.mouseScrolled(mouseX, mouseY, verticalScroll) == true
        syncUiSlots()
        return handledByUi || super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll)
    }

    private fun syncUiSlots() {
        (containerMenu as? UiSlotMenu)?.clearUiSlotPositions()
        val root = uiHost?.root() ?: return
        syncUiSlots(root)
    }

    private fun syncUiSlots(node: UiNode<*>) {
        if (node is UiSlotNode) {
            node.slot().x = node.bounds().x() + node.style().paddingLeft() - leftPos
            node.slot().y = node.bounds().y() + node.style().paddingTop() - topPos
        }
        node.children().forEach(::syncUiSlots)
    }
}
