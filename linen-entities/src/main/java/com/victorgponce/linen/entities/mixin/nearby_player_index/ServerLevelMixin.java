package com.victorgponce.linen.entities.mixin.nearby_player_index;

import com.victorgponce.linen.entities.IndexedNearbyPlayers;
import com.victorgponce.linen.entities.NearbyPlayerIndex;
import com.victorgponce.linen.entities.NearbyPlayerQueries;
import com.victorgponce.linen.entities.NearbyPlayerTracking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EntityGetter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
import java.util.function.Predicate;

// Paper unapplied patch 1036 Optimise nearby player retrieval in ServerLevel
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin implements EntityGetter, IndexedNearbyPlayers {

    @Shadow
    @Final
    private List<ServerPlayer> players;

    @Unique
    private final NearbyPlayerIndex<ServerPlayer> linen$nearbyPlayers = NearbyPlayerTracking.newIndex();

    @Override
    public NearbyPlayerIndex<ServerPlayer> linen$nearbyPlayers() {
        return this.linen$nearbyPlayers;
    }

    @Override
    public Player getNearestPlayer(double x, double y, double z, double maxDistance, Predicate<Entity> predicate) {
        return NearbyPlayerQueries.nearest(this.linen$nearbyPlayers, this.players, player -> player.distanceToSqr(x, y, z), x, z, maxDistance, predicate);
    }

    @Override
    public Player getNearestPlayer(TargetingConditions conditions, LivingEntity entity) {
        return this.getNearestPlayer(conditions, entity, entity.getX(), entity.getY(), entity.getZ());
    }

    @Override
    public Player getNearestPlayer(TargetingConditions conditions, LivingEntity entity, double x, double y, double z) {
        List<Player> candidates = entity == null || conditions == null ? null : NearbyPlayerQueries.targetable(this.linen$nearbyPlayers, entity.getX(), entity.getZ(), ((TargetingConditionsAccessor) conditions).linen$range());
        return this.getNearestEntity(candidates == null ? this.players : candidates, conditions, entity, x, y, z);
    }
}
