package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class DatabasesUtilTest {

    @TempDir
    Path tempDir;

    @Test
    @EnabledOnOs({OS.MAC, OS.LINUX})
    void tagAssociationsArePreserved() throws Exception {

        String originalHome = System.getProperty("user.home");

        try {
            System.setProperty("user.home", tempDir.toString());

            DatabasesUtil.initDatabaseData();

            File first = Files.createFile(
                    tempDir.resolve("first.txt")).toFile();

            File second = Files.createFile(
                    tempDir.resolve("second.txt")).toFile();

            DatabasesUtil.newTag("Work", "#123456");
            DatabasesUtil.newTag("Personal", "#654321");

            DatabasesUtil.newFileTag("Work", first.getPath());
            DatabasesUtil.newFileTag("Personal", first.getPath());
            DatabasesUtil.newFileTag("Work", second.getPath());

            assertEquals(Set.of("Work", "Personal"),
                    new HashSet<>(DatabasesUtil.getSubsTags(first)));

            assertEquals(List.of("Work"),
                    DatabasesUtil.getSubsTags(second));

            assertEquals(Set.of(first, second),
                    new HashSet<>(DatabasesUtil.getFilesFromTags(
                            List.of("Work"))));

            assertEquals(List.of(first),
                    DatabasesUtil.getFilesFromTags(
                            List.of("Personal")));

            DatabasesUtil.initDatabaseData();

            assertEquals(Set.of("Work", "Personal"),
                    new HashSet<>(DatabasesUtil.getSubsTags(first)));

            assertEquals(List.of("Work"),
                    DatabasesUtil.getSubsTags(second));

            assertEquals(Set.of(first, second),
                    new HashSet<>(DatabasesUtil.getFilesFromTags(
                            List.of("Work"))));

            assertEquals(List.of(first),
                    DatabasesUtil.getFilesFromTags(
                            List.of("Personal")));
            String color = DatabasesUtil.generateNewColor();
            assertTrue(color.matches("#[0-9A-F]{6}"));

            int red = Integer.parseInt(color.substring(1, 3), 16);
            int green = Integer.parseInt(color.substring(3, 5), 16);
            int blue = Integer.parseInt(color.substring(5, 7), 16);

            assertTrue(red >= 64 && red <= 253);
            assertTrue(green >= 64 && green <= 253);
            assertTrue(blue >= 64 && blue <= 253);

        } finally {
            System.setProperty("user.home", originalHome);
        }
    }
}