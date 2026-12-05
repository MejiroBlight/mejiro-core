package mejiroblight.mejiro_core.client;

import java.util.ArrayList;
import java.util.List;

import mejiroblight.mejiro_core.ui.ButtonNode;
import mejiroblight.mejiro_core.ui.RowNode;
import mejiroblight.mejiro_core.ui.ScrollNode;
import mejiroblight.mejiro_core.ui.StateGetter;
import mejiroblight.mejiro_core.ui.UiComponents;
import mejiroblight.mejiro_core.ui.UiHost;
import mejiroblight.mejiro_core.ui.UiNode;
import mejiroblight.mejiro_core.ui.UiState;
import mejiroblight.mejiro_core.ui.UiStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class UiTestScreen extends Screen {
    private static final int PANEL_WIDTH = 320;
    private static final int PANEL_HEIGHT = 280;

    private final UiState<Integer> count = new UiState<>(0);
    private final UiState<Boolean> showDetails = new UiState<>(true);
    private final UiState<List<TestEntry>> entries = new UiState<>(List.of(
            new TestEntry(1, "Alpha"),
            new TestEntry(2, "Beta")));
    private int externalField;
    private final UiState<Integer> polledField = UiState.polling(() -> externalField);
    private int nextEntryId = 3;
    private UiHost uiHost;

    public UiTestScreen() {
        super(Component.literal("Mejiro Core UI Test"));
    }

    @Override
    protected void init() {
        if (uiHost != null) {
            uiHost.dispose();
        }
        uiHost = new UiHost(createUi());
        uiHost.layout(
                (width - PANEL_WIDTH) / 2,
                (height - PANEL_HEIGHT) / 2,
                PANEL_WIDTH,
                PANEL_HEIGHT);
    }

    private UiNode<?> createUi() {
        ScrollNode entryList = UiComponents.scroll(
                        UiComponents.eachKeyed(
                                () -> entries.get(),
                                TestEntry::id,
                                this::createEntryRow))
                .style(UiStyle.builder()
                        .width(PANEL_WIDTH - 20)
                        .height(92)
                        .padding(3)
                        .gap(3)
                        .backgroundColor("#FF29251F")
                        .build());

        return UiComponents.column(
                        UiComponents.text("Mejiro Core reactive UI")
                                .style(UiStyle.builder()
                                        .height(16)
                                        .textColor("#FFFFD780")
                                        .build()),
                        UiComponents.text(() -> "Signal value: " + count.get())
                                .style(UiStyle.builder().height(14).build()),
                        UiComponents.row(
                                        button("-1", () -> count.update(value -> value - 1)),
                                        button("+1", () -> count.update(value -> value + 1)))
                                .style(UiStyle.builder().height(20).gap(4).build()),
                        UiComponents.row(
                                        UiComponents.text(() -> "Polled Java field: " + polledField.get())
                                                .style(UiStyle.builder().flexGrow(1).build()),
                                        button("Change", () -> externalField++))
                                .style(UiStyle.builder().height(20).gap(4).build()),
                        button(
                                () -> showDetails.get() ? "Hide details" : "Show details",
                                () -> showDetails.update(value -> !value))
                                .style(UiStyle.builder().height(20).build()),
                        UiComponents.when(
                                        () -> showDetails.get(),
                                        () -> UiComponents.text(
                                                        () -> "Conditional node is mounted (count " + count.get() + ")")
                                                .style(UiStyle.builder()
                                                        .height(14)
                                                        .textColor("#FF9CDCFE")
                                                        .build()))
                                .style(UiStyle.builder().height(14).build()),
                        UiComponents.text("Keyed list (rename or remove entries)")
                                .style(UiStyle.builder().height(14).build()),
                        button("Add entry", this::addEntry)
                                .style(UiStyle.builder().height(20).build()),
                        entryList,
                        button("Close", this::onClose)
                                .style(UiStyle.builder().height(20).build()))
                .style(UiStyle.builder()
                        .width(PANEL_WIDTH)
                        .height(PANEL_HEIGHT)
                        .padding(10)
                        .gap(4)
                        .backgroundColor("#FF171411")
                        .border("#FF766042", 1)
                        .build());
    }

    private RowNode createEntryRow(UiState<TestEntry> entry) {
        int entryId = entry.get().id();
        return UiComponents.row(
                        UiComponents.text(() -> entry.get().name())
                                .style(UiStyle.builder().flexGrow(1).build()),
                        button("Rename", () -> updateEntry(entryId, TestEntry::renamed)),
                        button("Remove", () -> removeEntry(entryId)))
                .style(UiStyle.builder().height(20).gap(4).build());
    }

    private ButtonNode button(String label, Runnable action) {
        return button(() -> label, action);
    }

    private ButtonNode button(
            StateGetter<String> label, Runnable action) {
        return UiComponents.button(label, event -> {
                    if (event.button() == 0) {
                        action.run();
                    }
                })
                .style(UiStyle.builder()
                        .padding(3)
                        .backgroundColor("#FF51473D")
                        .hoverBackgroundColor("#FF766042")
                        .textColor("#FFFFF4DF")
                        .build());
    }

    private void addEntry() {
        int id = nextEntryId++;
        entries.update(current -> {
            List<TestEntry> updated = new ArrayList<>(current);
            updated.add(new TestEntry(id, "Entry " + id));
            return List.copyOf(updated);
        });
    }

    private void updateEntry(int id, java.util.function.UnaryOperator<TestEntry> update) {
        entries.update(current -> current.stream()
                .map(entry -> entry.id() == id ? update.apply(entry) : entry)
                .toList());
    }

    private void removeEntry(int id) {
        entries.update(current -> current.stream()
                .filter(entry -> entry.id() != id)
                .toList());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        uiHost.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return uiHost.mouseClicked(mouseX, mouseY, button)
                || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        uiHost.mouseMoved(mouseX, mouseY);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
        return uiHost.mouseScrolled(mouseX, mouseY, verticalScroll)
                || super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
    }

    @Override
    public void removed() {
        if (uiHost != null) {
            uiHost.dispose();
            uiHost = null;
        }
        super.removed();
    }

    private record TestEntry(int id, String name) {
        private TestEntry renamed() {
            return new TestEntry(id, name + "*");
        }
    }
}
