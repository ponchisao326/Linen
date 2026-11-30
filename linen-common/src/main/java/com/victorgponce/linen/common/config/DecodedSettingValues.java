package com.victorgponce.linen.common.config;

import com.victorgponce.linen.common.feature.SettingAssignment;

import java.util.List;

public record DecodedSettingValues(List<SettingAssignment<?>> assignments, List<String> warnings) {

    public DecodedSettingValues {
        assignments = List.copyOf(assignments);
        warnings = List.copyOf(warnings);
    }

    public int applyAll() {
        int changed = 0;
        for (SettingAssignment<?> assignment : this.assignments) {
            if (assignment.changesCurrentValue()) {
                changed++;
            }
            assignment.apply();
        }
        return changed;
    }
}
