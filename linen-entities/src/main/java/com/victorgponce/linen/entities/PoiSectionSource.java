package com.victorgponce.linen.entities;

import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.level.LevelHeightAccessor;

import java.util.Optional;

public interface PoiSectionSource {

    Optional<PoiSection> linen$section(long sectionKey);

    Optional<PoiSection> linen$loadSection(long sectionKey);

    LevelHeightAccessor linen$heightAccessor();
}
