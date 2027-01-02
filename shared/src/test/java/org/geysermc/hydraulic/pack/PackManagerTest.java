package org.geysermc.hydraulic.pack;

import org.geysermc.pack.converter.PackConverter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PackManagerTest {
    @TempDir
    Path directory;

    @Test
    void emptyPackDoesNotReuseTheOldOne() throws IOException {
        Path packPath = oldPack();
        Path content = Files.createDirectory(this.directory.resolve("content"));
        Path neighbour = Files.writeString(this.directory.resolve("other.mcpack"), "OTHER");

        assertFalse(PackManager.writePack("test", packPath, () -> {}, () -> new PackPackager()
                .pack(new PackConverter(), content, packPath, new PackLogListener(LoggerFactory.getLogger("test")))));
        assertFalse(Files.exists(packPath));
        assertEquals("OTHER", Files.readString(neighbour));
    }

    @Test
    void failedConversionDoesNotReuseTheOldPack() throws IOException {
        Path packPath = oldPack();

        assertFalse(PackManager.writePack("test", packPath, () -> {
            throw new IOException("conversion failed");
        }, () -> {}));
        assertFalse(Files.exists(packPath));
    }

    @Test
    void failedExportDoesNotReuseTheOldPack() throws IOException {
        Path packPath = oldPack();

        assertFalse(PackManager.writePack("test", packPath, () -> {}, () -> {
            throw new IOException("export failed");
        }));
        assertFalse(Files.exists(packPath));
    }

    @Test
    void newPackReplacesTheOldOne() throws IOException {
        Path packPath = oldPack();

        assertTrue(PackManager.writePack("test", packPath, () -> {}, () -> Files.writeString(packPath, "NEW PACK")));
        assertEquals("NEW PACK", Files.readString(packPath));
    }

    private Path oldPack() throws IOException {
        return Files.writeString(this.directory.resolve("test.mcpack"), "OLD PACK");
    }
}
