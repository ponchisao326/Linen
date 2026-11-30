package com.victorgponce.linen.common.feature;

public record SettingAssignment<T>(Setting<T> setting, T value) {

    public boolean changesCurrentValue() {
        return !this.value.equals(this.setting.get());
    }

    public void apply() {
        this.setting.set(this.value);
    }
}
