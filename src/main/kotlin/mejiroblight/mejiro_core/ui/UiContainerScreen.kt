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
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean =
        uiHost?.mouseClicked(mouseX, mouseY, button) == true ||
            super.mouseClicked(mouseX, mouseY, button)

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        uiHost?.mouseMoved(mouseX, mouseY)
        super.mouseMoved(mouseX, mouseY)
    }

    override fun mouseScrolled(
        mouseX: Double,
        mouseY: Double,
        horizontalScroll: Double,
        verticalScroll: Double
    ): Boolean =
        uiHost?.mouseScrolled(mouseX, mouseY, verticalScroll) == true ||
            super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll)
}
