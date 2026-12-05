package mejiroblight.mejiro_core.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public abstract class UiNode<N extends UiNode<N>> {
    protected final List<UiNode<?>> children = new ArrayList<>();

    private UiStyle style = UiStyle.DEFAULT;
    private LayoutRect bounds = new LayoutRect(0, 0, 0, 0);
    private UiNode<?> parent;
    private UiHost host;
    private final List<ReactiveValue<?>> reactiveBindings = new ArrayList<>();
    private ReactiveValue<UiStyle> styleBinding;
    private ReactiveValue<Boolean> visibleBinding;
    private ReactiveValue<Boolean> enabledBinding;
    private ReactiveValue<List<Component>> tooltipBinding;
    private UiEventHandler<ClickEvent> onClick;
    private UiEventHandler<HoverEvent> onHover;
    private StateGetter<List<Component>> tooltip;
    private boolean visible = true;
    private boolean enabled = true;
    private boolean tooltipEnabled = true;
    private boolean hovered;

    protected abstract N self();

    public final N style(UiStyle style) {
        clearBinding(styleBinding);
        styleBinding = null;
        this.style = Objects.requireNonNull(style, "style");
        invalidateLayout();
        return self();
    }

    public final N style(StateGetter<UiStyle> style) {
        Objects.requireNonNull(style, "style");
        clearBinding(styleBinding);
        this.styleBinding = bindState(style, value -> {
            this.style = Objects.requireNonNull(value, "style getter returned null");
            invalidateLayout();
        });
        this.style = Objects.requireNonNull(styleBinding.get(), "style getter returned null");
        invalidateLayout();
        return self();
    }

    public final UiStyle style() {
        return style;
    }

    public final N onClick(UiEventHandler<ClickEvent> handler) {
        onClick = handler;
        return self();
    }

    public final N onHover(UiEventHandler<HoverEvent> handler) {
        onHover = handler;
        return self();
    }

    public final N tooltip(StateGetter<List<Component>> tooltip) {
        clearBinding(tooltipBinding);
        tooltipBinding = bindState(
                Objects.requireNonNull(tooltip, "tooltip"),
                ignored -> invalidateLayout());
        this.tooltip = tooltipBinding;
        return self();
    }

    public final N tooltip(Component... lines) {
        Objects.requireNonNull(lines, "lines");
        List<Component> tooltipLines = List.of(lines);
        return tooltip(() -> tooltipLines);
    }

    public final N tooltipEnabled(boolean enabled) {
        tooltipEnabled = enabled;
        return self();
    }

    public final N visible(boolean visible) {
        clearBinding(visibleBinding);
        visibleBinding = null;
        this.visible = visible;
        invalidateLayout();
        return self();
    }

    public final N visible(StateGetter<Boolean> visible) {
        Objects.requireNonNull(visible, "visible");
        clearBinding(visibleBinding);
        visibleBinding = bindState(visible, value -> {
            this.visible = Objects.requireNonNull(value, "visible getter returned null");
            invalidateLayout();
        });
        this.visible = Objects.requireNonNull(visibleBinding.get(), "visible getter returned null");
        invalidateLayout();
        return self();
    }

    public final boolean isVisible() {
        return visible;
    }

    public final N enabled(boolean enabled) {
        clearBinding(enabledBinding);
        enabledBinding = null;
        this.enabled = enabled;
        invalidateLayout();
        return self();
    }

    public final N enabled(StateGetter<Boolean> enabled) {
        Objects.requireNonNull(enabled, "enabled");
        clearBinding(enabledBinding);
        enabledBinding = bindState(enabled, value -> {
            this.enabled = Objects.requireNonNull(value, "enabled getter returned null");
            invalidateLayout();
        });
        this.enabled = Objects.requireNonNull(enabledBinding.get(), "enabled getter returned null");
        invalidateLayout();
        return self();
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final boolean isHovered() {
        return hovered;
    }

    public final LayoutRect bounds() {
        return bounds;
    }

    public final List<UiNode<?>> children() {
        return Collections.unmodifiableList(children);
    }

    public final N add(UiNode<?> child) {
        attach(Objects.requireNonNull(child, "child"));
        children.add(child);
        if (host != null) {
            child.attachHost(host);
        }
        invalidateLayout();
        return self();
    }

    public final N children(UiNode<?>... nodes) {
        Objects.requireNonNull(nodes, "nodes");
        detachChildren();
        for (UiNode<?> child : nodes) {
            attach(Objects.requireNonNull(child, "child"));
            children.add(child);
            if (host != null) {
                child.attachHost(host);
            }
        }
        invalidateLayout();
        return self();
    }

    public final void layout(int x, int y, int availableWidth, int availableHeight) {
        int width = style.width() < 0 ? availableWidth : Math.min(style.width(), availableWidth);
        int height = style.height() < 0 ? availableHeight : Math.min(style.height(), availableHeight);
        layoutAllocated(x, y, Math.max(0, width), Math.max(0, height));
    }

    final void layoutAllocated(int x, int y, int outerWidth, int outerHeight) {
        int left = Math.min(style.marginLeft(), outerWidth);
        int top = Math.min(style.marginTop(), outerHeight);
        int right = Math.min(style.marginRight(), Math.max(0, outerWidth - left));
        int bottom = Math.min(style.marginBottom(), Math.max(0, outerHeight - top));
        bounds = new LayoutRect(
                x + left,
                y + top,
                Math.max(0, outerWidth - left - right),
                Math.max(0, outerHeight - top - bottom));
        LayoutRect content = bounds.inset(
                style.paddingTop(),
                style.paddingRight(),
                style.paddingBottom(),
                style.paddingLeft());
        layoutChildren(content);
    }

    public final int preferredWidth() {
        int contentWidth = style.width() < 0 ? measuredContentWidth() : style.width();
        return contentWidth + style.paddingLeft() + style.paddingRight()
                + style.marginLeft() + style.marginRight();
    }

    public final int preferredHeight() {
        int contentHeight = style.height() < 0 ? measuredContentHeight() : style.height();
        return contentHeight + style.paddingTop() + style.paddingBottom()
                + style.marginTop() + style.marginBottom();
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) {
            return;
        }

        renderBackground(graphics);
        renderContent(graphics, mouseX, mouseY, partialTick);
        renderChildren(graphics, mouseX, mouseY, partialTick);
    }

    public final boolean dispatchMouseClick(double mouseX, double mouseY, int button) {
        UiNode<?> target = findTopmostHit(mouseX, mouseY);
        if (target == null) {
            return false;
        }

        ClickEvent event = new ClickEvent(target, mouseX, mouseY, button);
        boolean handled = false;
        for (UiNode<?> current = target; current != null; current = current.parent) {
            if (current.onClick != null) {
                event.setCurrentTarget(current);
                current.onClick.handle(event);
                handled = true;
            }
            if (event.propagationStopped()) {
                break;
            }
        }
        return handled;
    }

    public boolean dispatchMouseScroll(double mouseX, double mouseY, double scrollDelta) {
        if (!visible || !enabled || !bounds.contains(mouseX, mouseY)) {
            return false;
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            if (children.get(i).dispatchMouseScroll(mouseX, mouseY, scrollDelta)) {
                return true;
            }
        }
        return false;
    }

    final UiNode<?> findTopmostHit(double mouseX, double mouseY) {
        if (!visible || !enabled || !bounds.contains(mouseX, mouseY)) {
            return null;
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            UiNode<?> target = children.get(i).findTopmostHit(mouseX, mouseY);
            if (target != null) {
                return target;
            }
        }
        return this;
    }

    final void updateHovered(boolean hovered, double mouseX, double mouseY) {
        if (this.hovered == hovered) {
            return;
        }
        this.hovered = hovered;
        if (onHover != null) {
            onHover.handle(new HoverEvent(this, mouseX, mouseY, hovered));
        }
    }

    final UiNode<?> parent() {
        return parent;
    }

    final boolean shouldRenderTooltip() {
        return tooltipEnabled && hasTooltip();
    }

    final void renderHoveredTooltip(
            GuiGraphics graphics, int mouseX, int mouseY) {
        if (tooltipEnabled && hasTooltip()) {
            renderTooltip(graphics, mouseX, mouseY);
        }
    }

    protected boolean hasTooltip() {
        return tooltip != null;
    }

    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (tooltip != null) {
            List<Component> lines = List.copyOf(
                    Objects.requireNonNull(tooltip.get(), "tooltip getter returned null"));
            Font font = Minecraft.getInstance().font;
            graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
        }
    }

    protected abstract void layoutChildren(LayoutRect content);

    protected int measuredContentWidth() {
        return 0;
    }

    protected int measuredContentHeight() {
        return 0;
    }

    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    protected void renderChildren(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (UiNode<?> child : children) {
            child.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    protected final void renderBackground(GuiGraphics graphics) {
        int x = bounds.x();
        int y = bounds.y();
        int right = x + bounds.width();
        int bottom = y + bounds.height();
        if (hovered && style.hasHoverBackgroundColor()) {
            graphics.fill(x, y, right, bottom, style.hoverBackgroundColorArgb());
        } else if (style.hasBackgroundColor()) {
            graphics.fill(x, y, right, bottom, style.backgroundColorArgb());
        }
        if (style.hasBorderColor() && style.borderWidth() > 0) {
            int borderWidth = Math.min(style.borderWidth(), Math.min(bounds.width(), bounds.height()));
            graphics.fill(x, y, right, y + borderWidth, style.borderColorArgb());
            graphics.fill(x, bottom - borderWidth, right, bottom, style.borderColorArgb());
            graphics.fill(x, y + borderWidth, x + borderWidth, bottom - borderWidth, style.borderColorArgb());
            graphics.fill(right - borderWidth, y + borderWidth, right, bottom - borderWidth, style.borderColorArgb());
        }
    }

    private void attach(UiNode<?> child) {
        if (child == this || child.isAncestorOf(this)) {
            throw new IllegalArgumentException("A UI node cannot contain itself or an ancestor");
        }
        if (child.parent != null) {
            throw new IllegalArgumentException("A UI node can only have one parent");
        }
        child.parent = this;
    }

    private boolean isAncestorOf(UiNode<?> node) {
        for (UiNode<?> current = node.parent; current != null; current = current.parent) {
            if (current == this) {
                return true;
            }
        }
        return false;
    }

    private void detachChildren() {
        for (UiNode<?> child : children) {
            child.detachHost();
            child.parent = null;
        }
        children.clear();
    }

    protected final <T> ReactiveValue<T> bindState(
            StateGetter<T> state, Consumer<? super T> onChange) {
        ReactiveValue<T> binding = new ReactiveValue<>(
                Objects.requireNonNull(state, "state"),
                Objects.requireNonNull(onChange, "onChange"));
        reactiveBindings.add(binding);
        if (host != null) {
            binding.connect();
        }
        return binding;
    }

    private void clearBinding(ReactiveValue<?> binding) {
        if (binding != null) {
            binding.close();
            reactiveBindings.remove(binding);
        }
    }

    private void attachHost(UiHost host) {
        if (this.host == host) {
            return;
        }
        detachHost();
        this.host = host;
        for (ReactiveValue<?> binding : reactiveBindings) {
            binding.connect();
        }
        for (UiNode<?> child : children) {
            child.attachHost(host);
        }
    }

    private void detachHost() {
        for (UiNode<?> child : children) {
            child.detachHost();
        }
        for (ReactiveValue<?> binding : reactiveBindings) {
            binding.disconnect();
        }
        host = null;
    }

    protected final void invalidateLayout() {
        if (host != null) {
            host.invalidateLayout();
        }
    }

    final void attachToHost(UiHost host) {
        attachHost(host);
    }

    final void detachFromHost() {
        detachHost();
    }

    final void collectReactiveStates(Set<UiState<?>> states) {
        for (ReactiveValue<?> binding : reactiveBindings) {
            binding.collectDependencies(states);
        }
        for (UiNode<?> child : children) {
            child.collectReactiveStates(states);
        }
    }

}
