import json
import pathlib
import re
import sys

MODULE_NAME = re.compile(r"[a-z]+")


def main():
    if len(sys.argv) != 3 or not MODULE_NAME.fullmatch(sys.argv[1]):
        print("usage: python3 -I tools/new_module.py <lowercase name> <description>")
        sys.exit(1)
    name, description = sys.argv[1], sys.argv[2]
    root = pathlib.Path(__file__).resolve().parent.parent
    module = f"linen-{name}"
    package = f"com.victorgponce.linen.{name}"
    catalog = name.capitalize() + "Features"
    module_dir = root / module
    if module_dir.exists():
        print(f"{module} already exists")
        sys.exit(1)
    java_dir = module_dir / "src" / "main" / "java" / pathlib.Path(*package.split("."))
    resources = module_dir / "src" / "main" / "resources"
    (java_dir / "mixin").mkdir(parents=True)
    resources.mkdir(parents=True)
    write_mod_json(resources, module, name, description, package, catalog)
    write_mixin_json(resources, module, package)
    write_catalog(java_dir, package, catalog)
    register_module(root, module)
    print(f"created {module} with catalog {package}.{catalog}")


def write_mod_json(resources, module, name, description, package, catalog):
    content = {
        "schemaVersion": 1,
        "id": module,
        "version": "${version}",
        "name": f"Linen {name.capitalize()}",
        "description": description,
        "license": "GPL-3.0-only",
        "environment": "server",
        "entrypoints": {"linen:features": [f"{package}.{catalog}"]},
        "mixins": [f"{module}.mixins.json"],
        "depends": {
            "fabricloader": ">=0.16.0",
            "minecraft": "1.21.1",
            "java": ">=21",
            "fabric-api": "*",
            "linen-common": "*"
        }
    }
    (resources / "fabric.mod.json").write_text(json.dumps(content, indent=2) + "\n", encoding="utf-8")


def write_mixin_json(resources, module, package):
    content = {
        "required": True,
        "package": f"{package}.mixin",
        "compatibilityLevel": "JAVA_21",
        "plugin": "com.victorgponce.linen.common.feature.FeatureMixinPlugin",
        "mixins": [],
        "injectors": {"defaultRequire": 1},
        "overwrites": {"requireAnnotations": True}
    }
    (resources / f"{module}.mixins.json").write_text(json.dumps(content, indent=2) + "\n", encoding="utf-8")


def write_catalog(java_dir, package, catalog):
    source = f"""package {package};

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class {catalog} implements FeatureCatalog {{

    @Override
    public List<Feature> features() {{
        return List.of();
    }}
}}
"""
    (java_dir / f"{catalog}.java").write_text(source, encoding="utf-8")


def register_module(root, module):
    settings = root / "settings.gradle"
    text = settings.read_text(encoding="utf-8")
    settings.write_text(text.rstrip("\n") + f'\ninclude "{module}"\n', encoding="utf-8")
    mod_json_path = root / "src" / "main" / "resources" / "fabric.mod.json"
    mod_json = json.loads(mod_json_path.read_text(encoding="utf-8"))
    mod_json["depends"][module] = "*"
    mod_json_path.write_text(json.dumps(mod_json, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
