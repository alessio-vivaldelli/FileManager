package org.example;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileSystemUtilTest {

    @TempDir
    Path tempDir;

    @Test
    void copyFile() throws Exception {
        Path source = Files.createFile(tempDir.resolve("test.txt"));
        Path destination = Files.createDirectory(tempDir.resolve("dest"));

        Files.writeString(source, "Hello");

        FileSystemUtil.copyItems(
                new ArrayList<>(List.of(source.toFile())),
                destination.toFile()
        );

        assertTrue(Files.exists(source));
        assertEquals("Hello",
                Files.readString(destination.resolve("test.txt")));
    }

    @Test
    void moveFile() throws Exception {
        Path source = Files.createFile(tempDir.resolve("test.txt"));
        Path destination = Files.createDirectory(tempDir.resolve("dest"));

        Files.writeString(source, "Hello");

        FileSystemUtil.moveItems(
                List.of(source.toFile()),
                destination.toFile()
        );

        assertFalse(Files.exists(source));
        assertEquals("Hello",
                Files.readString(destination.resolve("test.txt")));
    }

    @Test
    void copyFolder() throws Exception {
        Path source = Files.createDirectory(tempDir.resolve("folder"));
        Path destination = Files.createDirectory(tempDir.resolve("dest"));

        Files.writeString(source.resolve("test.txt"), "Hello");

        FileSystemUtil.copyItems(
                new ArrayList<>(List.of(source.toFile())),
                destination.toFile()
        );

        assertTrue(Files.exists(source));
        assertEquals("Hello", Files.readString(
                destination.resolve("folder/test.txt")));
    }

    @Test
    void failedMovePreservesSource() throws Exception {
        Path source = Files.createFile(tempDir.resolve("test.txt"));
        Path destination = Files.createFile(tempDir.resolve("invalid"));

        FileSystemUtil.moveItems(
                List.of(source.toFile()),
                destination.toFile()
        );

        assertTrue(Files.exists(source));
    }
}