package com.victorgponce.linen.common.message;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.config.LinenFiles;
import com.victorgponce.linen.common.config.YamlRead;
import com.victorgponce.linen.common.yaml.Yaml;
import com.victorgponce.linen.common.yaml.YamlMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class LinenMessages {

    private static final String DEFAULTS_RESOURCE = "/linen-default-messages.yml";

    private static volatile MessageCatalog activeCatalog = MessageCatalog.empty();

    private LinenMessages() {
    }

    public static MessageCatalog loadFromDisk() {
        YamlRead userFile = LinenFiles.readYaml(LinenFiles.MESSAGES_FILE);
        YamlMap merged = MessageCatalog.withDefaults(userFile.content(), readDefaults());
        if (userFile.canBeRewritten()) {
            LinenFiles.writeYaml(LinenFiles.MESSAGES_FILE, merged);
        }
        return MessageCatalog.fromYaml(merged);
    }

    public static void activate(MessageCatalog catalog) {
        activeCatalog = catalog;
    }

    public static Component get(String key) {
        return get(key, Map.of());
    }

    public static Component get(String key, Map<String, String> placeholders) {
        MutableComponent message = Component.empty();
        for (TextSegment segment : LegacyText.parse(text(key, placeholders))) {
            message.append(Component.literal(segment.text()).withStyle(style(segment)));
        }
        return message;
    }

    private static Style style(TextSegment segment) {
        Style style = Style.EMPTY;
        for (char code : segment.formatCodes()) {
            ChatFormatting formatting = ChatFormatting.getByCode(code);
            if (formatting != null) {
                style = style.applyFormat(formatting);
            }
        }
        return style;
    }

    public static String text(String key, Map<String, String> placeholders) {
        return activeCatalog.format(key, placeholders);
    }

    private static YamlMap readDefaults() {
        try (InputStream stream = LinenMessages.class.getResourceAsStream(DEFAULTS_RESOURCE)) {
            if (stream == null) {
                Linen.LOGGER.error("Missing bundled messages {}", DEFAULTS_RESOURCE);
                return YamlMap.empty();
            }
            return Yaml.parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }
}
