package com.victorgponce.linen.common.yaml;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YamlTest {

    @Test
    void parsesNestedMapsScalarsAndLists() {
        String source = """
                # header comment
                safe-mode: false
                features:
                  memory:
                    release-crash-reserve:
                      apply: auto
                  network:
                    natives:
                      apply: "on"
                disabled:
                  - minecraft:recipes/
                  - 'quoted: value'
                """;

        YamlMap root = Yaml.parse(source);

        assertEquals("false", root.scalar("safe-mode").orElseThrow());
        YamlMap reserve = root.map("features").orElseThrow().map("memory").orElseThrow()
                .map("release-crash-reserve").orElseThrow();
        assertEquals("auto", reserve.scalar("apply").orElseThrow());
        assertEquals("on", root.map("features").orElseThrow().map("network").orElseThrow()
                .map("natives").orElseThrow().scalar("apply").orElseThrow());
        assertEquals(List.of("minecraft:recipes/", "quoted: value"), root.scalars("disabled"));
    }

    @Test
    void writesWhatItParses() {
        YamlMap root = YamlMap.empty()
                .with("safe-mode", new YamlScalar("false"))
                .with("message", new YamlScalar("&aDone: {count} items # not a comment"))
                .with("features", YamlMap.empty()
                        .with("memory", YamlMap.empty()
                                .with("release-crash-reserve", YamlMap.empty()
                                        .with("apply", new YamlScalar("auto")))))
                .with("ids", new YamlList(List.of(new YamlScalar("a"), new YamlScalar("b: c"))));

        assertEquals(root, Yaml.parse(Yaml.write(root)));
    }

    @Test
    void emptySourceIsAnEmptyMap() {
        assertTrue(Yaml.parse("\n# only comments\n\n").isEmpty());
    }

    @Test
    void rejectsTabsWithTheLineNumber() {
        YamlParseException error = assertThrows(YamlParseException.class, () -> Yaml.parse("a:\n\tb: c\n"));
        assertEquals(2, error.line());
    }

    @Test
    void rejectsDuplicateKeys() {
        assertThrows(YamlParseException.class, () -> Yaml.parse("a: b\na: c\n"));
    }

    @Test
    void rejectsLinesWithoutKey() {
        assertThrows(YamlParseException.class, () -> Yaml.parse("just text\n"));
    }
}
