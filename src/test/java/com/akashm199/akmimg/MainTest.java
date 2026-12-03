package com.akashm199.akmimg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class MainTest {
    @Test
    void parsesOptionsAndUsesDefaults() {
        ImageConfig config = Main.parseArguments(new String[]{
                "--text", "Hello world", "--output", "result.png"});

        assertEquals("1E3A8A", config.background());
        assertEquals("FFFFFF", config.textColor());
        assertEquals(700, config.width());
        assertEquals(500, config.height());
        assertEquals("Hello world", config.text());
        assertEquals(Path.of("result.png"), config.output());
    }

    @Test
    void parsesCustomOptionsAndColor() {
        ImageConfig config = Main.parseArguments(new String[]{
                "--background", "#abcdef", "--width", "900", "--height", "600",
                "--text", "Hi", "--text-x", "10", "--output", "custom.png"});

        assertEquals("ABCDEF", config.background());
        assertEquals(900, config.width());
        assertEquals(600, config.height());
        assertEquals(10, config.textX());
    }

    @Test
    void rejectsMissingRequiredOptions() {
        assertThrows(IllegalArgumentException.class,
                () -> Main.parseArguments(new String[]{"--text", "Hello"}));
    }

    @Test
    void rejectsInvalidColor() {
        assertThrows(IllegalArgumentException.class,
                () -> Main.parseArguments(new String[]{
                        "--background", "blue", "--text", "Hello", "--output", "out.png"}));
    }

    @Test
    void rejectsUnknownOptions() {
        assertThrows(IllegalArgumentException.class,
                () -> Main.parseArguments(new String[]{
                        "--nope", "x", "--text", "Hello", "--output", "out.png"}));
    }
}
