import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/**
 * Draws the placeholder brick and chiseled textures of a vanilla glass: the lines of vanilla's quartz bricks and
 * chiseled quartz in the colors of the glass frame, on the clear part of the glass. Never overwrites a file, so
 * final art is safe. Run from the repo root, naming each vanilla glass texture:
 *
 * <pre>java blocks/scripts/PlaceholderGlassTextures.java ~/.gradle/caches/fabric-loom/&lt;minecraft_version&gt;/minecraft-client.jar glass red_stained_glass</pre>
 */
public final class PlaceholderGlassTextures {
    private static final String VANILLA = "assets/minecraft/textures/block/";
    private static final Path OUTPUT = Path.of("blocks/src/main/resources/assets/plausiblyvanilla_blocks/textures/block");
    private static final Map<String, String> PATTERN_BY_NAME = Map.of("%s_bricks", "quartz_bricks", "chiseled_%s", "chiseled_quartz_block");
    /** Quartz draws its lines in its two darkest colors. */
    private static final int LINE_COLORS = 2;

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            throw new IllegalArgumentException("Usage: <minecraft client jar> <vanilla glass texture>...");
        }
        try (ZipFile jar = new ZipFile(args[0])) {
            for (String glass : List.of(args).subList(1, args.length)) {
                for (Map.Entry<String, String> texture : PATTERN_BY_NAME.entrySet()) {
                    draw(jar, glass, texture.getValue(), OUTPUT.resolve(texture.getKey().formatted(glass) + ".png"));
                }
            }
        }
    }

    private static void draw(ZipFile jar, String glass, String pattern, Path target) throws IOException {
        if (Files.exists(target)) {
            System.out.println("Kept " + target);
            return;
        }
        // The clear part is the most common color, the frame the next ones.
        List<Integer> glassColors = byCount(read(jar, glass));
        BufferedImage quartz = read(jar, pattern);
        List<Integer> lines = byCount(quartz).stream().sorted(Comparator.comparingInt(PlaceholderGlassTextures::brightness)).limit(LINE_COLORS).toList();
        BufferedImage image = new BufferedImage(quartz.getWidth(), quartz.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int line = lines.indexOf(quartz.getRGB(x, y));
                image.setRGB(x, y, glassColors.get(line + 1));
            }
        }
        Files.createDirectories(target.getParent());
        ImageIO.write(image, "png", target.toFile());
        copyMetadata(jar, glass, target);
        System.out.println("Drew " + target);
    }

    /** Vanilla sets how clear glass fades into the distance here; stained glass has no such file. */
    private static void copyMetadata(ZipFile jar, String glass, Path target) throws IOException {
        ZipEntry metadata = jar.getEntry(VANILLA + glass + ".png.mcmeta");
        Path copy = target.resolveSibling(target.getFileName() + ".mcmeta");
        if (metadata != null && !Files.exists(copy)) {
            try (InputStream in = jar.getInputStream(metadata)) {
                Files.write(copy, in.readAllBytes());
            }
        }
    }

    private static BufferedImage read(ZipFile jar, String texture) throws IOException {
        ZipEntry entry = jar.getEntry(VANILLA + texture + ".png");
        if (entry == null) {
            throw new IllegalArgumentException("No vanilla block texture " + texture);
        }
        try (InputStream in = jar.getInputStream(entry)) {
            return ImageIO.read(in);
        }
    }

    /** The image's colors, most common first. */
    private static List<Integer> byCount(BufferedImage image) {
        int width = image.getWidth();
        Map<Integer, Long> counts = Arrays.stream(image.getRGB(0, 0, width, image.getHeight(), null, 0, width)).boxed()
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()));
        return counts.entrySet().stream().sorted(Map.Entry.<Integer, Long>comparingByValue().reversed()).map(Map.Entry::getKey).toList();
    }

    private static int brightness(int color) {
        return (color >> 16 & 0xFF) + (color >> 8 & 0xFF) + (color & 0xFF);
    }
}
