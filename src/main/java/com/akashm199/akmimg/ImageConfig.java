package com.akashm199.akmimg;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.regex.Pattern;

/** Immutable, validated settings for one image generation run. */
public record ImageConfig(
        String background,
        String textColor,
        String text,
        int width,
        int height,
        int fontSize,
        Integer textX,
        Integer textY,
        Path icon,
        int iconX,
        int iconY,
        Integer iconWidth,
        Path font,
        Path output,
        String ffmpeg) {

    private static final Pattern HEX_COLOR = Pattern.compile("#?[0-9a-fA-F]{6}");

    public ImageConfig {
        background = normalizeColor(background, "background");
        textColor = normalizeColor(textColor, "text color");
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text cannot be blank.");
        }
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Width and height must be positive.");
        }
        if (fontSize <= 0) {
            throw new IllegalArgumentException("Font size must be positive.");
        }
        if (iconWidth != null && iconWidth <= 0) {
            throw new IllegalArgumentException("Icon width must be positive.");
        }
        if (iconX < 0 || iconY < 0) {
            throw new IllegalArgumentException("Icon coordinates cannot be negative.");
        }
        if (output == null) {
            throw new IllegalArgumentException("Output path is required.");
        }
        if (!output.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png")) {
            throw new IllegalArgumentException("Output file must have a .png extension.");
        }
        if (ffmpeg == null || ffmpeg.isBlank()) {
            throw new IllegalArgumentException("FFmpeg executable cannot be blank.");
        }
        if (icon != null && !Files.isRegularFile(icon)) {
            throw new IllegalArgumentException("Icon file does not exist: " + icon);
        }
        if (font != null && !Files.isRegularFile(font)) {
            throw new IllegalArgumentException("Font file does not exist: " + font);
        }
    }

    private static String normalizeColor(String color, String label) {
        if (color == null || !HEX_COLOR.matcher(color).matches()) {
            throw new IllegalArgumentException("Invalid " + label + " color. Use #RRGGBB or RRGGBB.");
        }
        return color.startsWith("#") ? color.substring(1).toUpperCase(Locale.ROOT)
                : color.toUpperCase(Locale.ROOT);
    }
}
