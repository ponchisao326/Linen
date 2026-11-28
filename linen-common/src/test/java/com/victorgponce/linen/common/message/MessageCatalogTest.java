package com.victorgponce.linen.common.message;

import com.victorgponce.linen.common.yaml.Yaml;
import com.victorgponce.linen.common.yaml.YamlMap;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessageCatalogTest {

    private static final YamlMap DEFAULTS = Yaml.parse("""
            perf:
              status:
                header: "&6Linen &7{applied} of {total}"
              reload:
                done: "&aReloaded"
            """);

    @Test
    void formatsNestedKeysWithPlaceholdersAndColors() {
        MessageCatalog catalog = MessageCatalog.fromYaml(DEFAULTS);

        assertEquals("§6Linen §73 of 5", catalog.format("perf.status.header", Map.of("applied", "3", "total", "5")));
    }

    @Test
    void missingKeysAreShownAsTheKey() {
        assertEquals("perf.unknown", MessageCatalog.fromYaml(DEFAULTS).format("perf.unknown", Map.of()));
    }

    @Test
    void userValuesWinAndMissingDefaultsAreAddedOnce() {
        YamlMap userFile = Yaml.parse("""
                perf:
                  reload:
                    done: "&bRecargado"
                """);

        YamlMap merged = MessageCatalog.withDefaults(userFile, DEFAULTS);

        assertEquals(merged, MessageCatalog.withDefaults(merged, DEFAULTS));
        MessageCatalog catalog = MessageCatalog.fromYaml(merged);
        assertEquals("§bRecargado", catalog.format("perf.reload.done", Map.of()));
        assertEquals("§6Linen §71 of 2", catalog.format("perf.status.header", Map.of("applied", "1", "total", "2")));
    }
}
