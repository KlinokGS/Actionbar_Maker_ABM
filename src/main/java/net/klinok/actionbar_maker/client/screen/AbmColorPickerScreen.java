package net.klinok.actionbar_maker.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.function.IntConsumer;

/** Simple cursor-based HSV color picker used by client appearance settings. */
public class AbmColorPickerScreen extends AbmCompactScreen {
    private final AbmAppearanceScreen previous;
    private final IntConsumer onChoose;
    private float hue;
    private float saturation;
    private float brightness;
    private int selectedColor;

    private int paletteX, paletteY, paletteW = 180, paletteH = 104;
    private int hueX, hueY, hueW = 14, hueH = 104;

    public AbmColorPickerScreen(AbmAppearanceScreen previous, int initialColor, IntConsumer onChoose) {
        super(Component.translatable("actionbar_maker.appearance.color_picker.title"));
        this.previous = previous;
        this.onChoose = onChoose;
        selectedColor = initialColor & 0xFFFFFF;
        float[] hsv = Color.RGBtoHSB((selectedColor >> 16) & 255, (selectedColor >> 8) & 255, selectedColor & 255, null);
        hue = hsv[0];
        saturation = hsv[1];
        brightness = hsv[2];
    }

    @Override
    protected void init() {
        prepareCompactLayout();
        int center = abmWidth() / 2;
        paletteX = center - 112;
        paletteY = 55;
        hueX = paletteX + paletteW + 12;
        hueY = paletteY;
        int footerY = abmHeight() - 30;
        addRenderableWidget(Button.builder(Component.translatable("actionbar_maker.appearance.color_picker.apply"), b -> {
            onChoose.accept(selectedColor);
            minecraft.setScreen(previous);
        }).bounds(center - 90, footerY, 96, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("actionbar_maker.button.back"), b ->
                minecraft.setScreen(previous))
                .bounds(center + 14, footerY, 84, 20).build());
    }

    private void updateFromMouse(double mouseX, double mouseY) {
        int x = (int) mouseX;
        int y = (int) mouseY;
        if (x >= paletteX && x < paletteX + paletteW && y >= paletteY && y < paletteY + paletteH) {
            saturation = clamp((x - paletteX) / (float) (paletteW - 1));
            brightness = 1.0F - clamp((y - paletteY) / (float) (paletteH - 1));
            updateColor();
        } else if (x >= hueX && x < hueX + hueW && y >= hueY && y < hueY + hueH) {
            hue = clamp((y - hueY) / (float) (hueH - 1));
            updateColor();
        }
    }

    private void updateColor() {
        selectedColor = Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double x = mouseX / abmScale();
        double y = mouseY / abmScale();
        if (button == 0 && ((x >= paletteX && x < paletteX + paletteW && y >= paletteY && y < paletteY + paletteH)
                || (x >= hueX && x < hueX + hueW && y >= hueY && y < hueY + hueH))) {
            updateFromMouse(x, y);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            updateFromMouse(mouseX / abmScale(), mouseY / abmScale());
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        beginCompactRender(graphics);
        int virtualMouseX = virtualMouseX(mouseX);
        int virtualMouseY = virtualMouseY(mouseY);
        int center = abmWidth() / 2;
        graphics.drawCenteredString(font, title, center, 18, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("actionbar_maker.appearance.color_picker.hint"), paletteX, 39, 0xAAAAAA, false);

        for (int py = 0; py < paletteH; py += 2) {
            float v = 1.0F - py / (float) (paletteH - 1);
            for (int px = 0; px < paletteW; px += 2) {
                float sat = px / (float) (paletteW - 1);
                int color = Color.HSBtoRGB(hue, sat, v) | 0xFF000000;
                graphics.fill(paletteX + px, paletteY + py, Math.min(paletteX + paletteW, paletteX + px + 2),
                        Math.min(paletteY + paletteH, paletteY + py + 2), color);
            }
        }
        for (int py = 0; py < hueH; py++) {
            int color = Color.HSBtoRGB(py / (float) (hueH - 1), 1.0F, 1.0F) | 0xFF000000;
            graphics.fill(hueX, hueY + py, hueX + hueW, hueY + py + 1, color);
        }
        graphics.renderOutline(paletteX, paletteY, paletteW, paletteH, 0xFFFFFFFF);
        graphics.renderOutline(hueX, hueY, hueW, hueH, 0xFFFFFFFF);
        int markerX = paletteX + Math.round(saturation * (paletteW - 1));
        int markerY = paletteY + Math.round((1.0F - brightness) * (paletteH - 1));
        graphics.renderOutline(markerX - 3, markerY - 3, 7, 7, 0xFFFFFFFF);
        int hueMarkerY = hueY + Math.round(hue * (hueH - 1));
        graphics.fill(hueX - 2, hueMarkerY - 1, hueX + hueW + 2, hueMarkerY + 2, 0xFFFFFFFF);

        int previewY = paletteY + paletteH + 18;
        graphics.drawString(font, Component.translatable("actionbar_maker.appearance.color_picker.selected"), paletteX, previewY, 0xAAAAAA, false);
        graphics.fill(paletteX + 72, previewY - 3, paletteX + 128, previewY + 12, 0xFF000000 | selectedColor);
        graphics.renderOutline(paletteX + 72, previewY - 3, 56, 15, 0xFFFFFFFF);
        graphics.drawString(font, String.format("#%06X", selectedColor), paletteX + 138, previewY, 0xFFFFFF, false);
        super.render(graphics, virtualMouseX, virtualMouseY, partialTick);
        endCompactRender(graphics);
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
