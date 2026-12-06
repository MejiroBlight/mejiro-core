package mejiroblight.mejiro_core.ui.demo

import java.util.ArrayList
import java.util.function.Supplier
import mejiroblight.mejiro_core.ui.ButtonNode
import mejiroblight.mejiro_core.ui.Display
import mejiroblight.mejiro_core.ui.DivNode
import mejiroblight.mejiro_core.ui.FlexDirection
import mejiroblight.mejiro_core.ui.Overflow
import mejiroblight.mejiro_core.ui.UiComponents
import mejiroblight.mejiro_core.ui.UiHost
import mejiroblight.mejiro_core.ui.UiNode
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

class UiTestScreen : Screen(Component.literal("Mejiro Core UI Test")) {
    private var count = 0
    private var showDetails = true
    private var entries: List<TestEntry> = listOf(TestEntry(1, "Alpha"), TestEntry(2, "Beta"))
    private var externalField = 0
    private var nextEntryId = 3
    private var uiHost: UiHost? = null

    override fun init() {
        uiHost?.dispose()
        val panelWidth = minOf(PANEL_WIDTH, (width - PANEL_SCREEN_MARGIN * 2).coerceAtLeast(0))
        val panelHeight = minOf(PANEL_HEIGHT, (height - PANEL_SCREEN_MARGIN * 2).coerceAtLeast(0))
        val host = UiHost(createUi(panelWidth, panelHeight))
        uiHost = host
        host.layout(
            (width - panelWidth) / 2,
            (height - panelHeight) / 2,
            panelWidth,
            panelHeight
        )
    }

    private fun createUi(panelWidth: Int, panelHeight: Int): UiNode<*> {
        val entryList: DivNode = UiComponents.div(
            { style ->
                style.display(Display.FLEX)
                    .flexDirection(FlexDirection.COLUMN)
                    .overflowY(Overflow.SCROLLABLE)
                    .width((panelWidth - 26).coerceAtLeast(0))
                    .height(92)
                    .padding(3)
                    .gap(3)
                    .rounded(4)
                    .backgroundColor("#FF29251F")
            },
            UiComponents.each(
                Supplier { entries },
                { style ->
                    style.display(Display.FLEX)
                        .flexDirection(FlexDirection.COLUMN)
                        .gap(3)
                },
                this::createEntryRow
            )
        )

        return UiComponents.div(
            { style ->
                style.display(Display.FLEX)
                    .flexDirection(FlexDirection.COLUMN)
                    .width(panelWidth)
                    .height(panelHeight)
                    .padding(10)
                    .gap(4)
                    .rounded(6)
                    .backgroundColor("#FF171411")
                    .border("#FF766042", 1)
                    .overflowY(Overflow.SCROLLABLE)
            },
            UiComponents.text(
                { style -> style.height(16).textColor("#FFFFD780") },
                "Mejiro Core state UI"
            ),
            UiComponents.state(
                Supplier { count },
                { style ->
                    style.display(Display.FLEX)
                        .flexDirection(FlexDirection.COLUMN)
                        .gap(4)
                        .backgroundColor(if (count % 2 == 0) "#FF29251F" else "#FF42352D")
                },
                UiComponents.text(
                    { style ->
                        style.height(14)
                            .textColor(if (count % 2 == 0) "#FFFFFFFF" else "#FFFFD780")
                    },
                    { "Signal value: $count" }
                ),
                UiComponents.div(
                    { style ->
                        style.display(Display.FLEX)
                            .flexDirection(FlexDirection.ROW)
                            .height(20)
                            .gap(4)
                    },
                    button("-1") { count-- },
                    button("+1") { count++ }
                )
            ),
            UiComponents.state(
                Supplier { externalField },
                { style ->
                    style.display(Display.FLEX)
                        .flexDirection(FlexDirection.COLUMN)
                },
                UiComponents.div(
                    { style ->
                        style.display(Display.FLEX)
                            .flexDirection(FlexDirection.ROW)
                            .height(20)
                            .gap(4)
                    },
                    UiComponents.text(
                        { style -> style.flexGrow(1f) },
                        { "Polled Java field: $externalField" }
                    ),
                    button("Change") { externalField++ }
                )
            ),
            UiComponents.state(
                Supplier { showDetails },
                button({ if (showDetails) "Hide details" else "Show details" }) {
                    showDetails = !showDetails
                }
            ),
            UiComponents.condition(
                { showDetails },
                UiComponents.text(
                    { style -> style.height(14).textColor("#FF9CDCFE") },
                    { "Conditional node is mounted (count $count)" }
                )
            ).conditionElse(
                UiComponents.text(
                    { style -> style.height(14).textColor("#FF9CDCFE") },
                    "Conditional node is hidden"
                )
            ),
            UiComponents.text(
                { style -> style.height(14) },
                "Indexed list (rename or remove entries)"
            ),
            button("Add entry", ::addEntry),
            entryList,
            button("Close", ::onClose)
        )
    }

    private fun createEntryRow(entry: TestEntry, index: Int): DivNode {
        val entryId = entry.id
        return UiComponents.div(
            { style ->
                style.display(Display.FLEX)
                    .flexDirection(FlexDirection.ROW)
                    .height(20)
                    .gap(4)
            },
            UiComponents.text({ style -> style.flexGrow(1f) }, "$index: ${entry.name}"),
            button("Rename") { updateEntry(entryId) { it.renamed() } },
            button("Remove") { removeEntry(entryId) }
        )
    }

    private fun button(label: String, action: () -> Unit): ButtonNode =
        button({ label }, action)

    private fun button(label: Supplier<String>, action: () -> Unit): ButtonNode =
        UiComponents.button(
            { style ->
                style.flexShrink(1f)
                    .padding(3)
                    .rounded(3)
                    .margin(3)
                    .backgroundColor("#FF51473D")
                    .hoverBackgroundColor("#FF766042")
                    .textColor("#FFFFF4DF")
            },
            label
        ) { event ->
            if (event.button() == 0) action()
        }

    private fun addEntry() {
        val id = nextEntryId++
        entries = ArrayList(entries).apply { add(TestEntry(id, "Entry $id")) }
    }

    private fun updateEntry(id: Int, update: (TestEntry) -> TestEntry) {
        entries = entries.map { entry -> if (entry.id == id) update(entry) else entry }
    }

    private fun removeEntry(id: Int) {
        entries = entries.filter { it.id != id }
    }

    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(graphics, mouseX, mouseY, partialTick)
        uiHost!!.render(graphics, mouseX, mouseY, partialTick)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean =
        uiHost!!.mouseClicked(mouseX, mouseY, button) ||
                super.mouseClicked(mouseX, mouseY, button)

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean =
        uiHost!!.keyPressed(keyCode, scanCode, modifiers) ||
                super.keyPressed(keyCode, scanCode, modifiers)

    override fun charTyped(codePoint: Char, modifiers: Int): Boolean =
        uiHost!!.charTyped(codePoint, modifiers) ||
                super.charTyped(codePoint, modifiers)

    override fun mouseDragged(
        mouseX: Double,
        mouseY: Double,
        button: Int,
        dragX: Double,
        dragY: Double
    ): Boolean =
        uiHost!!.mouseDragged(mouseX, mouseY, button, dragX, dragY) ||
                super.mouseDragged(mouseX, mouseY, button, dragX, dragY)

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean =
        uiHost!!.mouseReleased(mouseX, mouseY, button) ||
                super.mouseReleased(mouseX, mouseY, button)

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        uiHost!!.mouseMoved(mouseX, mouseY)
        super.mouseMoved(mouseX, mouseY)
    }

    override fun mouseScrolled(
        mouseX: Double,
        mouseY: Double,
        horizontalScroll: Double,
        verticalScroll: Double
    ): Boolean =
        uiHost!!.mouseScrolled(mouseX, mouseY, verticalScroll) ||
                super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll)

    override fun removed() {
        uiHost?.dispose()
        uiHost = null
        super.removed()
    }

    private data class TestEntry(val id: Int, val name: String) {
        fun renamed(): TestEntry = copy(name = "$name*")
    }

    companion object {
        private const val PANEL_SCREEN_MARGIN = 8
        private const val PANEL_WIDTH = 320
        private const val PANEL_HEIGHT = 280
    }
}
