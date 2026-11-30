package com.victorgponce.linen.common.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinenFilesTest {

    @TempDir
    Path directory;

    @Test
    void writesAMissingFileFromItsSource() throws IOException {
        Path file = this.directory.resolve("nested").resolve("linen-log4j2.xml");

        assertTrue(LinenFiles.writeIfMissing(file, () -> new ByteArrayInputStream("shipped".getBytes(StandardCharsets.UTF_8))));
        assertEquals("shipped", Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void neverOverwritesAFileTheOwnerAlreadyHas() throws IOException {
        Path file = this.directory.resolve("linen-log4j2.xml");
        Files.writeString(file, "edited by the owner", StandardCharsets.UTF_8);

        assertFalse(LinenFiles.writeIfMissing(file, () -> new ByteArrayInputStream("shipped".getBytes(StandardCharsets.UTF_8))));
        assertEquals("edited by the owner", Files.readString(file, StandardCharsets.UTF_8));
    }
}
