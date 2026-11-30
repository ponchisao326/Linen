package com.victorgponce.linen.limits.mixin.pickup_arrow_despawn;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.victorgponce.linen.limits.ArrowDespawn;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0071 Configurable Non Player Arrow Despawn Rate in AbstractArrow
@Mixin(AbstractArrow.class)
abstract class AbstractArrowMixin {

    @ModifyExpressionValue(method = "tickDespawn", at = @At(value = "CONSTANT", args = "intValue=1200"))
    private int linen$despawnByPickup(int vanilla) {
        return ArrowDespawn.threshold((AbstractArrow) (Object) this, vanilla);
    }
}
