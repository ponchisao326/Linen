package com.victorgponce.linen.common.yaml;

import java.util.List;

public record YamlList(List<YamlNode> items) implements YamlNode {

    public YamlList {
        items = List.copyOf(items);
    }
}
