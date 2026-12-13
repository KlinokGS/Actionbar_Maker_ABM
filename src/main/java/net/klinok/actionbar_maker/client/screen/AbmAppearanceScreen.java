package net.klinok.actionbar_maker.client.screen;

import net.klinok.actionbar_maker.client.AbmOverlay;
import net.klinok.actionbar_maker.client.AbmStyleConfig;
import net.klinok.actionbar_maker.client.AbmText;
import net.klinok.actionbar_maker.data.ActionbarDefinition;
import net.klinok.actionbar_maker.data.ActionbarElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Client-only appearance settings for the actionbar background. */
public class AbmAppearanceScreen extends AbmCompactScreen {
    private static final int MAX_PANEL_WIDTH = 780;
    private final Screen previous;
    private final List<Label> labels = new ArrayList<>();
    private AbmStyleConfig.Settings working;

    private EditBox opacityBox;
    private EditBox backgroundColorBox;
    private EditBox paddingXBox;
    private EditBox paddingYBox;
    private EditBox borderColorBox;
    private EditBox borderThicknessBox;
    private EditBox cornerRadiusBox;
    private EditBox glowColorBox;
    private EditBox glowIntensityBox;
    private EditBox shadowIntensityBox;

    private static final ActionbarDefinition PREVIEW = createPreview();

    public AbmAppearanceScreen(Screen previous) {
        super(AbmText.component("appearance.title"));
        this.previous = previous;
    }

    private static ActionbarDefinition createPreview() {
        ActionbarDefinition definition = new ActionbarDefinition();
        definition.name = "ABM preview";
        definition.background = true;
        definition.head = "";
        definition.elements.add(new ActionbarElement("Preview message", 0xFFFFFF));
        return definition;
    }

    @Override
    protected void init() {
        prepareCompactLayout();
        if (working == null) working = AbmStyleConfig.get().copy();
        labels.clear();

        int left = getPanelLeft();
        int panelWidth = getPanelWidth();
        int cellWidth = panelWidth / 4;

        labels.add(new Label(AbmText.component("appearance.theme"), left, 22));
        addRenderableWidget(Button.builder(themeName(), button -> {
            syncFields();
            String next = switch (working.theme) {
                case "STANDARD" -> "MINIMALIST";
                case "MINIMALIST" -> "RPG";
                default -> "STANDARD";
            };
            working.applyPreset(next);
            applyWorking();
            refresh();
        }).bounds(left, 34, panelWidth, 20).build());

        int bgY = 76;
        opacityBox = addNumberField(left, cellWidth, 0, bgY, "appearance.opacity", working.backgroundOpacity, 3);
        backgroundColorBox = addColorField(left, cellWidth, 1, bgY, "appearance.background_color", working.backgroundColor);
        paddingXBox = addNumberField(left, cellWidth, 2, bgY, "appearance.padding_x", working.paddingX, 2);
        paddingYBox = addNumberField(left, cellWidth, 3, bgY, "appearance.padding_y", working.paddingY, 2);

        int borderY = 124;
        addToggle(left, cellWidth, 0, borderY, "appearance.border", working.borderEnabled, enabled -> working.borderEnabled = enabled);
        borderColorBox = addColorField(left, cellWidth, 1, borderY, "appearance.border_color", working.borderColor);
        borderThicknessBox = addNumberField(left, cellWidth, 2, borderY, "appearance.border_thickness", working.borderThickness, 1);
        cornerRadiusBox = addNumberField(left, cellWidth, 3, borderY, "appearance.corner_radius", working.cornerRadius, 2);

        int effectsY = 172;
        addCycleButton(left, cellWidth, 0, effectsY, "appearance.pattern", patternName(), () -> {
            syncFields();
            working.pattern = switch (working.pattern) {
                case "NONE" -> "ORNATE";
                case "ORNATE" -> "RUNES";
                default -> "NONE";
            };
            applyWorking();
            refresh();
        });
        addToggle(left, cellWidth, 1, effectsY, "appearance.glow", working.glowEnabled, enabled -> working.glowEnabled = enabled);
        glowColorBox = addColorField(left, cellWidth, 2, effectsY, "appearance.glow_color", working.glowColor);
        glowIntensityBox = addNumberField(left, cellWidth, 3, effectsY, "appearance.glow_intensity", working.glowIntensity, 3);

        int shadowY = 220;
        addToggle(left, cellWidth, 0, shadowY, "appearance.shadow", working.shadowEnabled, enabled -> working.shadowEnabled = enabled);
        shadowIntensityBox = addNumberField(left, cellWidth, 1, shadowY, "appearance.shadow_intensity", working.shadowIntensity, 3);

        int footerY = abmHeight() - 28;
        int gap = 8;
        int resetW = Math.min(104, (panelWidth - gap * 2) / 3);
        int saveW = Math.min(116, (panelWidth - gap * 2) / 3);
        int backW = Math.min(104, (panelWidth - gap * 2) / 3);
        addRenderableWidget(Button.builder(AbmText.component("appearance.reset"), button -> {
            working.applyPreset("STANDARD");
            applyWorking();
            refresh();
        }).bounds(left, footerY, resetW, 20).build());
        addRenderableWidget(Button.builder(AbmText.component("appearance.save"), button -> saveAndReturn())
                .bounds(abmWidth() / 2 - saveW / 2, footerY, saveW, 20).build());
        addRenderableWidget(Button.builder(AbmText.component("button.back"), button -> onClose())
                .bounds(left + panelWidth - backW, footerY, backW, 20).build());
    }

    private EditBox addNumberField(int left, int cellWidth, int column, int rowY, String labelKey, int value, int maxLength) {
        int x = cellX(left, cellWidth, column);
        labels.add(new Label(AbmText.component(labelKey), x, rowY));
        EditBox box = new EditBox(font, x, rowY + 13, Math.min(cellWidth - 10, 78), 20, AbmText.component(labelKey));
        box.setMaxLength(maxLength);
        box.setValue(Integer.toString(value));
        box.setFilter(text -> text.isEmpty() || text.matches("\\d{0," + maxLength + "}"));
        addRenderableWidget(box);
        return box;
    }

    private EditBox addColorField(int left, int cellWidth, int column, int rowY, String labelKey, int value) {
        int x = cellX(left, cellWidth, column);
        labels.add(new Label(AbmText.component(labelKey), x, rowY));
        EditBox box = new EditBox(font, x, rowY + 13, Math.min(72, cellWidth - 62), 20, AbmText.component(labelKey));
        box.setMaxLength(7);
        box.setValue(String.format("%06X", value & 0xFFFFFF));
        box.setFilter(text -> text.matches("#?[0-9a-fA-F]{0,6}"));
        addRenderableWidget(box);
        addRenderableWidget(Button.builder(Component.translatable("actionbar_maker.appearance.color_picker.button"), button -> {
            syncFields();
            int current = readColor(box, value);
            minecraft.setScreen(new AbmColorPickerScreen(this, current, picked -> {
                box.setValue(String.format("%06X", picked & 0xFFFFFF));
                syncFields();
            }));
        }).bounds(x + Math.min(76, cellWidth - 72), rowY + 13, Math.min(60, cellWidth - 80), 20).build());
        return box;
    }

    private void addToggle(int left, int cellWidth, int column, int rowY, String labelKey, boolean value, Consumer<Boolean> setter) {
        int x = cellX(left, cellWidth, column);
        labels.add(new Label(AbmText.component(labelKey), x, rowY));
        String key = value ? "appearance.enabled" : "appearance.disabled";
        addRenderableWidget(Button.builder(AbmText.component(key), button -> {
            syncFields();
            setter.accept(!value);
            applyWorking();
            refresh();
        }).bounds(x, rowY + 13, cellWidth - 10, 20).build());
    }

    private void addCycleButton(int left, int cellWidth, int column, int rowY, String labelKey, Component value, Runnable action) {
        int x = cellX(left, cellWidth, column);
        labels.add(new Label(AbmText.component(labelKey), x, rowY));
        addRenderableWidget(Button.builder(value, button -> action.run())
                .bounds(x, rowY + 13, cellWidth - 10, 20).build());
    }

    private int cellX(int left, int cellWidth, int column) {
        return left + column * cellWidth + 4;
    }

    private Component themeName() {
        return switch (working.theme) {
            case "MINIMALIST" -> AbmText.component("appearance.theme.minimalist");
            case "RPG" -> AbmText.component("appearance.theme.rpg");
            default -> AbmText.component("appearance.theme.standard");
        };
    }

    private Component patternName() {
        return switch (working.pattern) {
            case "ORNATE" -> AbmText.component("appearance.pattern.ornate");
            case "RUNES" -> AbmText.component("appearance.pattern.runes");
            default -> AbmText.component("appearance.pattern.none");
        };
    }

    private void syncFields() {
        if (working == null) return;
        working.backgroundOpacity = readNumber(opacityBox, working.backgroundOpacity);
        working.backgroundColor = readColor(backgroundColorBox, working.backgroundColor);
        working.paddingX = readNumber(paddingXBox, working.paddingX);
        working.paddingY = readNumber(paddingYBox, working.paddingY);
        working.borderColor = readColor(borderColorBox, working.borderColor);
        working.borderThickness = readNumber(borderThicknessBox, working.borderThickness);
        working.cornerRadius = readNumber(cornerRadiusBox, working.cornerRadius);
        working.glowColor = readColor(glowColorBox, working.glowColor);
        working.glowIntensity = readNumber(glowIntensityBox, working.glowIntensity);
        working.shadowIntensity = readNumber(shadowIntensityBox, working.shadowIntensity);
        working.normalize();
        applyWorking();
    }

    private int readNumber(EditBox box, int fallback) {
        if (box == null || box.getValue().isBlank()) return fallback;
        try {
            return Integer.parseInt(box.getValue());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private int readColor(EditBox box, int fallback) {
        if (box == null) return fallback;
        String value = box.getValue().replace("#", "");
        if (value.length() != 6) return fallback;
        try {
            return Integer.parseInt(value, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private void applyWorking() {
        working.normalize();
        AbmStyleConfig.set(working.copy());
    }

    private void saveAndReturn() {
        syncFields();
        AbmStyleConfig.save();
        minecraft.setScreen(previous);
    }

    private void refresh() {
        clearWidgets();
        init();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        beginCompactRender(graphics);
        syncFields();
        int virtualMouseX = virtualMouseX(mouseX);
        int virtualMouseY = virtualMouseY(mouseY);
        graphics.drawCenteredString(font, title, abmWidth() / 2, 8, 0xFFFFFF);
        for (Label label : labels) {
            graphics.drawString(font, label.text(), label.x(), label.y(), 0xAAAAAA, false);
        }
        int previewLabelY = abmHeight() - 92;
        graphics.drawCenteredString(font, AbmText.component("appearance.local_hint"), abmWidth() / 2, 58, 0x777777);
        graphics.drawCenteredString(font, AbmText.component("appearance.preview"), abmWidth() / 2, previewLabelY, 0x888888);
        AbmOverlay.renderPreview(graphics, PREVIEW, abmWidth() / 2, abmHeight() - 72, 1.0F);
        super.render(graphics, virtualMouseX, virtualMouseY, partialTick);
        endCompactRender(graphics);
    }

    private int getPanelWidth() {
        return Math.max(320, Math.min(MAX_PANEL_WIDTH, abmWidth() - 32));
    }

    private int getPanelLeft() {
        return (abmWidth() - getPanelWidth()) / 2;
    }

    @Override
    public void onClose() {
        syncFields();
        AbmStyleConfig.save();
        minecraft.setScreen(previous);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record Label(Component text, int x, int y) {
    }
}
