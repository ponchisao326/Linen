package com.victorgponce.linen.common.yaml;

public sealed interface YamlNode permits YamlScalar, YamlList, YamlMap {
}
