package com.victorgponce.linen.entities;

import com.victorgponce.linen.entities.mixin.poi_search.PoiSectionAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.LevelHeightAccessor;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class PoiManagerColumns implements PoiColumns<Holder<PoiType>, PoiRecord> {

    private final PoiSectionSource source;
    private final boolean loadUnreadColumns;
    private final int minSection;
    private final int maxSection;

    public PoiManagerColumns(PoiSectionSource source, boolean loadUnreadColumns) {
        LevelHeightAccessor height = source.linen$heightAccessor();
        this.source = source;
        this.loadUnreadColumns = loadUnreadColumns;
        this.minSection = height.getMinSection();
        this.maxSection = height.getMaxSection();
    }

    @Override
    public int minSection() {
        return this.minSection;
    }

    @Override
    public int maxSection() {
        return this.maxSection;
    }

    @Override
    public void load(int chunkX, int chunkZ) {
        if (this.loadUnreadColumns) {
            this.source.linen$loadSection(SectionPos.asLong(chunkX, this.minSection, chunkZ));
        }
    }

    @Override
    public Map<Holder<PoiType>, Set<PoiRecord>> section(int chunkX, int sectionY, int chunkZ) {
        Optional<PoiSection> section = this.source.linen$section(SectionPos.asLong(chunkX, sectionY, chunkZ));
        if (section == null || section.isEmpty()) {
            return null;
        }
        return ((PoiSectionAccessor) section.get()).linen$byType();
    }

    @Override
    public int x(PoiRecord record) {
        return record.getPos().getX();
    }

    @Override
    public int y(PoiRecord record) {
        return record.getPos().getY();
    }

    @Override
    public int z(PoiRecord record) {
        return record.getPos().getZ();
    }
}
