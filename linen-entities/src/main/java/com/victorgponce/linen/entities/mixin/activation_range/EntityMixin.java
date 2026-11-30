package com.victorgponce.linen.entities.mixin.activation_range;

import com.victorgponce.linen.entities.ActivatedEntity;
import com.victorgponce.linen.entities.ActivationState;
import com.victorgponce.linen.entities.EntityActivation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0990 Entity Activation Range 2.0 in Entity
@Mixin(Entity.class)
abstract class EntityMixin implements ActivatedEntity {

    @Unique
    private final ActivationState linen$activationState = new ActivationState();

    @Override
    public ActivationState linen$activationState() {
        return this.linen$activationState;
    }

    @Inject(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;limitPistonMovement(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"))
    private void linen$immunizePistonMove(MoverType type, Vec3 movement, CallbackInfo callback) {
        EntityActivation.pushed((Entity) (Object) this, EntityActivation.PISTON_MOVE_IMMUNITY);
    }

    @Inject(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;maybeBackOffFromEdge(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/MoverType;)Lnet/minecraft/world/phys/Vec3;"), cancellable = true)
    private void linen$holdTemporarilyActiveMove(MoverType type, Vec3 movement, CallbackInfo callback) {
        if (EntityActivation.holdsSelfMovement((Entity) (Object) this, type, movement)) {
            callback.cancel();
        }
    }
}
