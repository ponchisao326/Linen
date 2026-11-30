package com.victorgponce.linen.entities.mixin.nearby_player_index;

import com.victorgponce.linen.entities.NearbyPlayerTracking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper unapplied patch 1036 Optimise nearby player retrieval in Entity
@Mixin(Entity.class)
abstract class EntityMixin {

    @Inject(method = "setPosRaw(DDD)V", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;chunkPosition:Lnet/minecraft/world/level/ChunkPos;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void linen$movePlayerBetweenChunks(double x, double y, double z, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) {
            NearbyPlayerTracking.moved(player);
        }
    }
}
