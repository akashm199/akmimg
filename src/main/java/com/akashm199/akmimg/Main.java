package com.akashm199.akmimg;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Parses command-line options and starts the image generator. */
public final class Main {
    private static final String HELP = """
            Dynamic Image Generator - create PNG images using FFmpeg

            Usage:
              java -jar dynamic-image-generator-1.0.0.jar --text TEXT --output FILE [options]

            Required:
              --text TEXT             Text to draw (quote it if it contains spaces)
              --output FILE           Output PNG path

            Options:
              --background HEX        Background color (default: #1E3A8A)
              --text-color HEX       Text color (default: #FFFFFF)
              --width PIXELS          Image width (default: 700)
              --height PIXELS         Image height (default: 500)
              --font-size PIXELS      Text size (default: 36)
              --font FILE             Optional font file
              --text-x PIXELS         Text x position (default: centered)
              --text-y PIXELS         Text y position (default: centered)
              --icon FILE             Optional PNG icon
              --icon-x PIXELS         Icon x position (default: 20)
              --icon-y PIXELS         Icon y position (default: 20)
              --icon-width PIXELS     Optional icon width; preserves aspect ratio
              --ffmpeg FILE           FFmpeg executable (default: ffmpeg)
              --help                  Show this help
            """;

    private Main() { }

    public static void main(String[] args) {
        try {
            if (args.length == 1 && (args[0].equals("--help") || args[0].equals("-h"))) {
                System.out.print(HELP);
                return;
            }
            ImageConfig config = parseArguments(args);
            FfmpegImageGenerator.generate(config);
            System.out.println("Image created: " + config.output());
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.err.println("Run with --help to see usage.");
            System.exit(2);
        } catch (Exception e) {
            System.err.println("Image generation failed: " + e.getMessage());
            System.exit(1);
        }
    }

    static ImageConfig parseArguments(String[] args) {
        List<String> positional = new ArrayList<>();
        String background = "#1E3A8A";
        String textColor = "#FFFFFF";
        String text = null;
        String output = null;
        String icon = null;
        String font = null;
        String ffmpeg = "ffmpeg";
        int width = 700;
        int height = 500;
        int fontSize = 36;
        int iconX = 20;
        int iconY = 20;
        Integer textX = null;
        Integer textY = null;
        Integer iconWidth = null;

        for (int i = 0; i < args.length; i++) {
            String option = args[i];
            if (!option.startsWith("--")) {
                positional.add(option);
                continue;
            }
            if (option.equals("--help")) {
                throw new IllegalArgumentException("--help must be used by itself.");
            }
            if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
                throw new IllegalArgumentException("Missing value for " + option);
            }
            String value = args[++i];
            switch (option) {
                case "--background" -> background = value;
                case "--text-color" -> textColor = value;
                case "--text" -> text = value;
                case "--output" -> output = value;
                case "--icon" -> icon = value;
                case "--font" -> font = value;
                case "--ffmpeg" -> ffmpeg = value;
                case "--width" -> width = parseInteger(option, value);
                case "--height" -> height = parseInteger(option, value);
                case "--font-size" -> fontSize = parseInteger(option, value);
                case "--icon-x" -> iconX = parseInteger(option, value);
                case "--icon-y" -> iconY = parseInteger(option, value);
                case "--text-x" -> textX = parseInteger(option, value);
                case "--text-y" -> textY = parseInteger(option, value);
                case "--icon-width" -> iconWidth = parseInteger(option, value);
                default -> throw new IllegalArgumentException("Unknown option: " + option);
            }
        }
        if (!positional.isEmpty()) {
            throw new IllegalArgumentException("Unexpected positional argument: " + positional.get(0));
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("--text is required and cannot be blank.");
        }
        if (output == null || output.isBlank()) {
            throw new IllegalArgumentException("--output is required.");
        }
        return new ImageConfig(background, textColor, text, width, height, fontSize,
                textX, textY, icon == null ? null : Path.of(icon), iconX, iconY,
                iconWidth, font == null ? null : Path.of(font), Path.of(output), ffmpeg);
    }

    private static int parseInteger(String option, String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(option + " must be an integer: " + value);
        }
    }
}
