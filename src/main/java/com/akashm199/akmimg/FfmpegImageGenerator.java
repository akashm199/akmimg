package com.akashm199.akmimg;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Builds and executes FFmpeg's image-generation command. */
public final class FfmpegImageGenerator {
    private FfmpegImageGenerator() { }

    public static void generate(ImageConfig config) throws IOException, InterruptedException {
        Path output = config.output().toAbsolutePath();
        Path parent = output.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path textFile = Path.of(".akmimg-text-" + UUID.randomUUID() + ".txt");
        try {
            Files.writeString(textFile, config.text(), StandardCharsets.UTF_8);
            List<String> command = buildCommand(config, textFile, output);
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            String processOutput = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IOException("FFmpeg exited with code " + exitCode
                        + (processOutput.isBlank() ? "." : ":\n" + processOutput.strip()));
            }
        } finally {
            Files.deleteIfExists(textFile);
        }
    }

    static List<String> buildCommand(ImageConfig config, Path textFile, Path output) {
        List<String> command = new ArrayList<>();
        command.add(config.ffmpeg());
        command.addAll(List.of("-y", "-hide_banner", "-loglevel", "error",
                "-f", "lavfi", "-i", "color=c=0x" + config.background()
                        + ":s=" + config.width() + "x" + config.height() + ":d=1"));

        if (config.icon() != null) {
            command.add("-i");
            command.add(config.icon().toString());
        }

        String base = "[0:v]";
        StringBuilder graph = new StringBuilder();
        if (config.icon() != null) {
            if (config.iconWidth() != null) {
                graph.append("[1:v]scale=").append(config.iconWidth()).append(":-1[icon];");
                graph.append("[0:v][icon]overlay=").append(config.iconX()).append(':')
                        .append(config.iconY()).append("[base];");
            } else {
                graph.append("[0:v][1:v]overlay=").append(config.iconX()).append(':')
                        .append(config.iconY()).append("[base];");
            }
            base = "[base]";
        }
        graph.append(base).append("drawtext=");
        if (config.font() != null) {
            graph.append("fontfile=").append(filterValue(config.font().toAbsolutePath().toString())).append(':');
        }
        graph.append("textfile=").append(filterValue(textFile.toString()))
                .append(":expansion=none")
                .append(":fontcolor=0x").append(config.textColor())
                .append(":fontsize=").append(config.fontSize())
                .append(":x=").append(config.textX() == null ? "(w-text_w)/2" : config.textX())
                .append(":y=").append(config.textY() == null ? "(h-text_h)/2" : config.textY())
                .append("[out]");

        command.addAll(List.of("-filter_complex", graph.toString(), "-map", "[out]",
                "-frames:v", "1", "-y", output.toString()));
        return command;
    }

    /** Escapes a string as one quoted FFmpeg filter-option value. */
    private static String filterValue(String value) {
        String escaped = value.replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace(":", "\\:")
                .replace(",", "\\,")
                .replace("[", "\\[")
                .replace("]", "\\]");
        return "'" + escaped + "'";
    }
}
