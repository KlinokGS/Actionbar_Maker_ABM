package net.klinok.actionbar_maker.client;

import net.minecraft.client.gui.GuiGraphics;

/** Draws only the actionbar panel background; actionbar text and icons remain untouched. */
public final class AbmStyleRenderer {
    private AbmStyleRenderer() {
    }

    public static void render(GuiGraphics graphics, int left, int top, int right, int bottom, float fadeAlpha) {
        render(graphics, left, top, right, bottom, fadeAlpha, false);
    }

    public static void render(GuiGraphics graphics, int left, int top, int right, int bottom,
                              float fadeAlpha, boolean hasLeadingHead) {
        AbmStyleConfig.Settings style = AbmStyleConfig.get();
        style.normalize();
        if (right <= left || bottom <= top) return;

        float alpha = clamp(fadeAlpha);
        int baseAlpha = Math.round(style.backgroundOpacity * 2.55F * alpha);
        int decorationAlpha = Math.round(220.0F * alpha);
        int background = withAlpha(style.backgroundColor, baseAlpha);
        int radius = Math.min(style.cornerRadius, Math.min((right - left) / 2, (bottom - top) / 2));

        if (style.shadowEnabled && style.shadowIntensity > 0) {
            int shadowAlpha = Math.round(170.0F * alpha * (style.shadowIntensity / 100.0F) * 0.45F);
            int shadow = withAlpha(0x000000, shadowAlpha);
            fillRounded(graphics, left + 2, top + 3, right + 2, bottom + 3, radius, shadow);
        }

        if (style.glowEnabled && style.glowIntensity > 0) {
            int glowBase = Math.round(190.0F * alpha * (style.glowIntensity / 100.0F) * 0.22F);
            for (int layer = 3; layer >= 1; layer--) {
                int glowAlpha = Math.max(0, glowBase / layer);
                int glow = withAlpha(style.glowColor, glowAlpha);
                graphics.fill(left - layer, top - layer, right + layer, top, glow);
                graphics.fill(left - layer, bottom, right + layer, bottom + layer, glow);
                graphics.fill(left - layer, top, left, bottom, glow);
                graphics.fill(right, top, right + layer, bottom, glow);
            }
        }

        if (style.borderEnabled && style.borderThickness > 0) {
            int thickness = Math.min(style.borderThickness, Math.max(1, Math.min(right - left, bottom - top) / 3));
            fillRounded(graphics, left, top, right, bottom, radius, withAlpha(style.borderColor, decorationAlpha));
            fillRounded(graphics, left + thickness, top + thickness, right - thickness, bottom - thickness,
                    Math.max(0, radius - thickness), background);
        } else {
            fillRounded(graphics, left, top, right, bottom, radius, background);
        }

        if (!"NONE".equals(style.pattern) && baseAlpha > 0) {
            int patternAlpha = Math.round(decorationAlpha * 0.72F);
            int patternColor = withAlpha(style.borderEnabled ? style.borderColor : lighten(style.backgroundColor, 0x777777), patternAlpha);
            if ("RUNES".equals(style.pattern)) {
                drawRunes(graphics, left, top, right, bottom, style, patternColor, hasLeadingHead);
            } else {
                drawOrnateCorners(graphics, left, top, right, bottom, style, patternColor);
            }
        }
    }

    private static void fillRounded(GuiGraphics graphics, int left, int top, int right, int bottom, int radius, int color) {
        if (right <= left || bottom <= top) return;
        int r = Math.max(0, Math.min(radius, Math.min((right - left) / 2, (bottom - top) / 2)));
        if (r == 0) {
            graphics.fill(left, top, right, bottom, color);
            return;
        }
        for (int y = 0; y < bottom - top; y++) {
            int dy;
            if (y < r) dy = r - y;
            else if (y >= bottom - top - r) dy = y - (bottom - top - r - 1);
            else dy = 0;
            int inset = dy <= 0 ? 0 : r - (int) Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            graphics.fill(left + inset, top + y, right - inset, top + y + 1, color);
        }
    }

    private static void drawOrnateCorners(GuiGraphics graphics, int left, int top, int right, int bottom,
                                           AbmStyleConfig.Settings style, int color) {
        int padX = Math.min(style.paddingX, Math.max(2, (right - left) / 4));
        int padY = Math.min(style.paddingY, Math.max(2, (bottom - top) / 3));
        int length = Math.min(12, Math.max(5, (right - left) / 10));
        int x1 = left + Math.max(2, padX / 2);
        int x2 = right - Math.max(2, padX / 2);
        int y1 = top + Math.max(2, padY / 2);
        int y2 = bottom - Math.max(2, padY / 2);
        int t = Math.max(1, style.borderThickness);
        // Angular corner flourishes, kept inside the background padding.
        graphics.fill(x1, y1, x1 + length, y1 + t, color);
        graphics.fill(x1, y1, x1 + t, y1 + length / 2, color);
        graphics.fill(x1 + length / 2, y1 + length / 2, x1 + length / 2 + t, y1 + length / 2 + t, color);
        graphics.fill(x2 - length, y1, x2, y1 + t, color);
        graphics.fill(x2 - t, y1, x2, y1 + length / 2, color);
        graphics.fill(x2 - length / 2, y1 + length / 2, x2 - length / 2 + t, y1 + length / 2 + t, color);
        graphics.fill(x1, y2 - t, x1 + length, y2, color);
        graphics.fill(x1, y2 - length / 2, x1 + t, y2, color);
        graphics.fill(x1 + length / 2, y2 - length / 2, x1 + length / 2 + t, y2 - length / 2 + t, color);
        graphics.fill(x2 - length, y2 - t, x2, y2, color);
        graphics.fill(x2 - t, y2 - length / 2, x2, y2, color);
        graphics.fill(x2 - length / 2, y2 - length / 2, x2 - length / 2 + t, y2 - length / 2 + t, color);
    }

    private static void drawRunes(GuiGraphics graphics, int left, int top, int right, int bottom,
                                  AbmStyleConfig.Settings style, int color, boolean hasLeadingHead) {
        // A restrained arcane frame: rune-like corner sigils and broken ornamental lines.
        // Unlike the previous repeated glyph row, the marks form four connected corner motifs.
        int w = right - left;
        int h = bottom - top;
        if (w < 36 || h < 14) return;

        int inset = Math.max(3, Math.min(7, style.borderThickness + 3));
        int arm = Math.min(13, Math.max(7, w / 14));
        int t = 1;

        // Draw the complete frame. AbmOverlay renders the head texture after this
        // background pass, so the head naturally stays in front of the left sigils.
        drawRuneCorner(graphics, left + inset, top + inset, arm, t, color, false, false);
        drawRuneCorner(graphics, left + inset, bottom - inset, arm, t, color, false, true);
        drawRuneCorner(graphics, right - inset, top + inset, arm, t, color, true, false);
        drawRuneCorner(graphics, right - inset, bottom - inset, arm, t, color, true, true);

        // Fine lines leave the middle clear so they never compete with the message text.
        int mid = (left + right) / 2;
        int lineYTop = top + inset + 1;
        int lineYBottom = bottom - inset - 2;
        int lineLength = Math.max(4, Math.min(18, w / 12));
        int safeLeft = left + inset + arm + 3;
        graphics.fill(safeLeft, lineYTop, Math.min(mid - lineLength, safeLeft + lineLength), lineYTop + 1, color);
        graphics.fill(Math.max(mid + lineLength, right - inset - arm - 3 - lineLength), lineYTop, right - inset - arm - 3, lineYTop + 1, color);
        graphics.fill(safeLeft, lineYBottom, Math.min(mid - lineLength, safeLeft + lineLength), lineYBottom + 1, color);
        graphics.fill(Math.max(mid + lineLength, right - inset - arm - 3 - lineLength), lineYBottom, right - inset - arm - 3, lineYBottom + 1, color);

        // Small centered diamond ornaments on the upper and lower frame.
        drawDiamond(graphics, mid, lineYTop, 3, color);
        drawDiamond(graphics, mid, lineYBottom, 3, color);
    }

    private static void drawRuneCorner(GuiGraphics graphics, int x, int y, int size, int thickness,
                                       int color, boolean mirrorX, boolean mirrorY) {
        int sx = mirrorX ? -1 : 1;
        int sy = mirrorY ? -1 : 1;
        // Angular staff, fork and a small diamond: a single composed sigil per corner.
        runeLine(graphics, x, y, x + sx * size, y, thickness, color);
        runeLine(graphics, x, y, x, y + sy * size, thickness, color);
        runeLine(graphics, x + sx * 3, y + sy * 2, x + sx * 7, y + sy * 6, thickness, color);
        runeLine(graphics, x + sx * 7, y + sy * 6, x + sx * 11, y + sy * 2, thickness, color);
        runeLine(graphics, x + sx * 7, y + sy * 6, x + sx * 7, y + sy * 11, thickness, color);
        drawDiamond(graphics, x + sx * 7, y + sy * 6, 2, color);
    }

    private static void runeLine(GuiGraphics graphics, int x1, int y1, int x2, int y2, int thickness, int color) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int steps = Math.max(dx, dy);
        if (steps == 0) {
            graphics.fill(x1, y1, x1 + thickness, y1 + thickness, color);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / steps;
            int y = y1 + (y2 - y1) * i / steps;
            graphics.fill(x, y, x + thickness, y + thickness, color);
        }
    }

    private static void drawDiamond(GuiGraphics graphics, int centerX, int centerY, int radius, int color) {
        for (int row = -radius; row <= radius; row++) {
            int half = radius - Math.abs(row);
            graphics.fill(centerX - half, centerY + row, centerX + half + 1, centerY + row + 1, color);
        }
    }

    private static int withAlpha(int rgb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    private static int lighten(int color, int toward) {
        int r = (((color >> 16) & 255) + ((toward >> 16) & 255)) / 2;
        int g = (((color >> 8) & 255) + ((toward >> 8) & 255)) / 2;
        int b = ((color & 255) + (toward & 255)) / 2;
        return (r << 16) | (g << 8) | b;
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}
