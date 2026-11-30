package com.victorgponce.linen.chunkload;

import com.victorgponce.linen.chunkload.mixin.ChunkMapAccessor;
import com.victorgponce.linen.chunkload.mixin.ServerChunkCacheAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Paper patch 0009 MC Utils
public final class ChunkLoadHelper {

    private static final String MOONRISE = "moonrise";
    private static final boolean CHUNK_NOW_ON_ANY_THREAD = FabricLoader.getInstance().isModLoaded(MOONRISE);
    private static final ChunkProbe<Level> LOADED = ChunkLoadHelper::isChunkLoaded;

    private ChunkLoadHelper() {
    }

    public static boolean chunkSourceAnswersWithoutLoading() {
        return CHUNK_NOW_ON_ANY_THREAD;
    }

    public static ChunkProbe<Level> loadedChunks() {
        return LOADED;
    }

    public static LevelChunk getChunkIfLoaded(Level level, int chunkX, int chunkZ) {
        ChunkSource source = level.getChunkSource();
        if (source instanceof ServerChunkCache cache && route(cache) == ChunkLookupRoute.VISIBLE_HOLDER) {
            return fullChunk(((ChunkMapAccessor) cache.chunkMap).linen$getVisibleChunkIfPresent(ChunkPos.asLong(chunkX, chunkZ)));
        }
        return source.getChunkNow(chunkX, chunkZ);
    }

    public static boolean isChunkLoaded(Level level, int chunkX, int chunkZ) {
        return getChunkIfLoaded(level, chunkX, chunkZ) != null;
    }

    public static boolean isChunkLoaded(Level level, BlockPos pos) {
        return ChunkReads.loadedAt(level, LOADED, pos);
    }

    public static boolean isChunkLoadedAt(Level level, Vec3 position) {
        return ChunkReads.loadedAt(level, LOADED, position.x, position.z);
    }

    public static boolean canReadWithoutLoading(BlockGetter getter, BlockPos pos) {
        return !(getter instanceof Level level) || ChunkReads.readableWithoutLoading(level, LOADED, pos);
    }

    public static boolean isLoadedAndInBounds(Level level, BlockPos pos) {
        return ChunkReads.loadedAndInBounds(level, LOADED, level.getWorldBorder(), pos);
    }

    public static boolean isLoadedAndInBounds(Level level, BlockPos pos, ChunkPos held) {
        return ChunkReads.loadedAndInBounds(level, LOADED, level.getWorldBorder(), pos, held);
    }

    public static boolean isReadableInBounds(Level level, BlockPos pos, ChunkPos held) {
        return ChunkReads.readableInBounds(level, LOADED, level.getWorldBorder(), pos, held);
    }

    public static boolean areChunksLoadedForMove(Level level, AABB box) {
        return ChunkReads.loadedForMove(level, LOADED, box);
    }

    private static ChunkLookupRoute route(ServerChunkCache cache) {
        return ChunkLookupRoute.choose(true, CHUNK_NOW_ON_ANY_THREAD, CHUNK_NOW_ON_ANY_THREAD || Thread.currentThread() == ((ServerChunkCacheAccessor) cache).linen$mainThread());
    }

    private static LevelChunk fullChunk(ChunkHolder holder) {
        return holder != null && holder.getChunkIfPresent(ChunkStatus.FULL) instanceof LevelChunk chunk ? chunk : null;
    }
}
