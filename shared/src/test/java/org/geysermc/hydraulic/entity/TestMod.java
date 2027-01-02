package org.geysermc.hydraulic.entity;

import org.geysermc.conduit.ConduitContext;
import org.geysermc.hydraulic.entity.geckolib.GeckoLibEntity;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class TestMod {
    static final String CLIENT = "org/geysermc/hydraulic/fabric/test/client/";

    private static Path jar;

    public static ConduitContext context() {
        return ConduitContext.load(jar());
    }

    public static Map<String, CustomEntity> scan(ConduitContext context) {
        return new EntityScanner(context, LoggerFactory.getLogger("test"))
            .scan(TestRegistries.LAYERS)
            .stream().collect(Collectors.toMap(entity -> entity.id().getPath(), Function.identity()));
    }

    /**
     * Scans the test mod with GeckoLib's jar beside it, as on a server with both installed.
     */
    public static Map<String, GeckoLibEntity> scanGeckoLib() {
        ConduitContext context = context();
        context.addContextJar(geckoLib());
        EntityScanner scanner = new EntityScanner(context, LoggerFactory.getLogger("test"));
        scanner.scan(TestRegistries.LAYERS);
        return scanner.geckoLibEntities().stream().collect(Collectors.toMap(entity -> entity.id().getPath(), Function.identity()));
    }

    private static Path geckoLib() {
        try {
            JarURLConnection renderer = (JarURLConnection) TestMod.class.getClassLoader()
                .getResource("com/geckolib/renderer/GeoEntityRenderer.class").openConnection();
            return Path.of(renderer.getJarFileURL().toURI());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static synchronized Path jar() {
        if (jar != null) {
            return jar;
        }

        String classes = System.getProperty("hydraulic.test.mod");
        if (classes == null) {
            throw new IllegalStateException("hydraulic.test.mod is not set to the test mod's classes and resources");
        }

        try {
            jar = Files.createTempFile("hydraulic-test-mod", ".jar");
            jar.toFile().deleteOnExit();
            try (OutputStream out = Files.newOutputStream(jar); JarOutputStream jarOut = new JarOutputStream(out)) {
                for (String directory : classes.split(File.pathSeparator)) {
                    Path root = Path.of(directory);
                    try (Stream<Path> files = Files.walk(root)) {
                        for (Path file : files.filter(Files::isRegularFile).toList()) {
                            jarOut.putNextEntry(new JarEntry(root.relativize(file).toString().replace('\\', '/')));
                            Files.copy(file, jarOut);
                            jarOut.closeEntry();
                        }
                    }
                }
            }
            return jar;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
