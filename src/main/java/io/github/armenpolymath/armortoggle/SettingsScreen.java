package io.github.armenpolymath.armortoggle;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.Locale;

import static io.github.armenpolymath.armortoggle.Visibility.Piece;

final class SettingsScreen extends Screen {
    private final Screen parent;
    private Visibility draft = ArmorToggle.settings();

    SettingsScreen(Screen parent) {
        super(text("title"));
        this.parent = parent;
    }

    private static Component text(String key) {
        return Component.translatable("armor_toggle." + key);
    }

    static Component modeName(Mode mode) {
        return text("mode." + mode.name().toLowerCase(Locale.ROOT));
    }

    @Override
    protected void init() {
        int left = width / 2 - 150;
        int top = height / 2 - 100;

        addRenderableWidget(CycleButton.builder(SettingsScreen::modeName, draft.mode())
                .withValues(Mode.values())
                .create(left, top + 22, 300, 20, text("mode"),
                        (button, mode) -> draft = draft.withMode(mode)));

        int i = 0;
        for (Piece piece : Piece.values()) {
            int x = left + (i % 2) * 153;
            int y = top + 69 + (i / 2) * 24;
            addRenderableWidget(CycleButton.booleanBuilder(text("hide"), text("keep"), draft.slots().contains(piece))
                    .withTooltip(value -> Tooltip.create(text("slot_hint")))
                    .create(x, y, 147, 20, text("slot." + piece.name().toLowerCase(Locale.ROOT)),
                            (button, selected) -> draft = draft.withSlot(piece, selected)));
            i++;
        }

        addRenderableWidget(CycleButton.booleanBuilder(text("hidden"), text("visible"), draft.hideElytra())
                .withTooltip(value -> Tooltip.create(text("elytra_hint")))
                .create(left, top + 139, 300, 20, text("elytra"),
                        (button, hidden) -> draft = draft.withElytraHidden(hidden)));

        addRenderableWidget(Button.builder(text("reset"), button -> {
            draft = Visibility.DEFAULT;
            rebuildWidgets();
        }).bounds(left, top + 179, 96, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(left + 102, top + 179, 96, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            ArmorToggle.apply(draft);
            onClose();
        }).bounds(left + 204, top + 179, 96, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int top = height / 2 - 100;
        graphics.centeredText(font, title, width / 2, top + 3, 0xFFFFFFFF);
        graphics.centeredText(font, text("slots"), width / 2, top + 55, 0xFFDDDDDD);
        graphics.centeredText(font, text("independent"), width / 2, top + 125, 0xFFDDDDDD);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
