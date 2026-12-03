# Dynamic Image Generator

A Java 17 command-line tool that uses FFmpeg to generate customized PNG images. It supports solid HEX backgrounds, centered or positioned text, custom fonts, and an optional PNG overlay.

## Repository Details

| Field | Value |
|---|---|
| Repository | [akashm199/akmimg](https://github.com/akashm199/akmimg) |
| Repository ID | `1482151021` |
| Owner | [akashm199](https://github.com/akashm199) |
| URL | https://github.com/akashm199/akmimg |
| Visibility | Public |
| Default branch | `main` |
| Primary language | Java |
| Language composition | Java: 13,930 bytes |

## Requirements

- Java 17 or newer
- Maven 3.8+
- FFmpeg available on `PATH` (or provide its executable with `--ffmpeg`)
- FFmpeg's `drawtext` filter enabled (standard FFmpeg builds typically include it)

Check FFmpeg with:

```bash
ffmpeg -version
ffmpeg -filters | grep drawtext
```

On Windows, use `findstr drawtext` instead of `grep`.

### Windows Fontconfig setup

Create the Fontconfig configuration once:

```bash
mkdir -p /c/fontconfig/cache

cat > /c/fontconfig/fonts.conf <<'EOF'
<?xml version="1.0"?>
<fontconfig>
  <dir>C:/Windows/Fonts</dir>
  <cachedir>C:/fontconfig/cache</cachedir>
</fontconfig>
EOF
```

Set the variables in the current Git Bash session:

```bash
export FONTCONFIG_PATH='C:/fontconfig'
export FONTCONFIG_FILE='C:/fontconfig/fonts.conf'
```

Then run the application:

```bash
java -jar target/dynamic-image-generator-1.0.0.jar \
  --font 'C:/Windows/Fonts/arial.ttf' \
  --text 'Hello' \
  --output result.png
```

## Build

```bash
mvn clean package
```

This creates `target/dynamic-image-generator-1.0.0.jar`.

## Examples

Generate a simple banner with centered text:

```bash
java -jar target/dynamic-image-generator-1.0.0.jar \
  --background '#1E3A8A' \
  --text 'Welcome to our platform' \
  --width 700 --height 500 \
  --output result.png
```

Add a PNG logo and choose its position and size:

```bash
java -jar target/dynamic-image-generator-1.0.0.jar \
  --background '#1E3A8A' \
  --text 'Welcome to our platform' \
  --icon logo.png --icon-x 24 --icon-y 24 --icon-width 96 \
  --width 700 --height 500 \
  --output output/result.png
```

Position the text and use a font file:

```bash
java -jar target/dynamic-image-generator-1.0.0.jar \
  --text 'Sale ends today!' --text-color '#FFFFFF' --font-size 48 \
  --font ./fonts/DejaVuSans-Bold.ttf --text-x 40 --text-y 360 \
  --output sale.png
```

Run `java -jar target/dynamic-image-generator-1.0.0.jar --help` for all options. Quote text and paths containing spaces in your shell. Dimensions and coordinates are in pixels; the default text position is centered.

## Options - $ java -jar dynamic-image-generator-1.0.0.jar --font "C:/Windows/Fonts/arial.ttf" --text "Hello" --icon /c/Akm_Pvt/akmBank/akmimg-main/icg.png --icon-x 24 --icon-y 24 --icon-width 96 --output result4.png


| Option | Default | Description |
|---|---:|---|
| `--background` | `#1E3A8A` | Background color as `#RRGGBB` or `RRGGBB` |
| `--text` | required | Text to render (Unicode supported) |
| `--text-color` | `#FFFFFF` | Text color as `#RRGGBB` or `RRGGBB` |
| `--width` | `700` | Image width in pixels |
| `--height` | `500` | Image height in pixels |
| `--font-size` | `36` | Text size in pixels |
| `--font` | FFmpeg default | Optional path to a font file |
| `--text-x` | centered | Text x-coordinate; expression may be negative if text exceeds the image |
| `--text-y` | centered | Text y-coordinate; expression may be negative if text exceeds the image |
| `--icon` | none | Optional PNG icon path |
| `--icon-x` | `20` | Icon x-coordinate |
| `--icon-y` | `20` | Icon y-coordinate |
| `--icon-width` | original size | Optional icon width; aspect ratio is preserved |
| `--output` | required | Output PNG path; parent directories are created |
| `--ffmpeg` | `ffmpeg` | FFmpeg executable name or path |

## Notes

- This application passes arguments directly to `ProcessBuilder`; it does not invoke a shell.
- The output is overwritten if it already exists.
- FFmpeg errors are printed to the console and result in a non-zero exit status.
- The project includes focused CLI parsing tests. The integration step requires a local FFmpeg installation.

## License

This project is provided without a specified license. Add a license before redistributing it.
