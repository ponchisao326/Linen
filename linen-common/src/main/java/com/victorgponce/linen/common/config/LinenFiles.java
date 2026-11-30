package com.victorgponce.linen.common.config;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.yaml.Yaml;
import com.victorgponce.linen.common.yaml.YamlMap;
import com.victorgponce.linen.common.yaml.YamlParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class LinenFiles {

    public static final String CONFIG_FILE = "linen.yml";
    public static final String MESSAGES_FILE = "linen-messages.yml";

    private LinenFiles() {
    }

    public static Path path(String fileName) {
        return FabricLoader.getInstance().getConfigDir().resolve(fileName);
    }

    public static YamlRead readYaml(String fileName) {
        Path file = path(fileName);
        if (!Files.exists(file)) {
            return YamlRead.missing();
        }
        try {
            return YamlRead.parsed(Yaml.parse(Files.readString(file, StandardCharsets.UTF_8)));
        } catch (IOException | YamlParseException failure) {
            Linen.LOGGER.error("Could not read {}, using defaults and leaving the file untouched", file, failure);
            return YamlRead.broken();
        }
    }

    public static void writeYaml(String fileName, YamlMap content) {
        Path file = path(fileName);
        Path temporary = file.resolveSibling(fileName + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(temporary, Yaml.write(content), StandardCharsets.UTF_8);
            replace(temporary, file);
        } catch (IOException failure) {
            throw new UncheckedIOException("Could not write " + file, failure);
        }
    }

    public static boolean writeIfMissing(Path file, ContentSource source) throws IOException {
        if (Files.exists(file)) {
            return false;
        }
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        Files.createDirectories(file.getParent());
        try (InputStream content = source.open()) {
            Files.copy(content, temporary, StandardCopyOption.REPLACE_EXISTING);
        }
        replace(temporary, file);
        return true;
    }

    private static void replace(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException unsupported) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @FunctionalInterface
    public interface ContentSource {

        InputStream open() throws IOException;
    }
}
