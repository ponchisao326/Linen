package com.victorgponce.linen.entities.mixin.resting_minecart_collisions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.RestingMinecart;
import com.victorgponce.linen.entities.RestingMove;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(Entity.class)
abstract class EntityMixin {

    @WrapOperation(method = "collide", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;collideBoundingBox(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 linen$reuseRestingCollision(Entity entity, Vec3 movement, AABB box, Level level, List<VoxelShape> entityShapes, Operation<Vec3> original) {
        if (!(entity instanceof RestingMinecart minecart)) {
            return original.call(entity, movement, box, level, entityShapes);
        }
        RestingMove move = minecart.linen$restingMove();
        if (move.keepsCollision(entity, movement, box, level, entityShapes)) {
            return move.collision();
        }
        Vec3 collision = original.call(entity, movement, box, level, entityShapes);
        move.recordCollision(entity, movement, box, level, entityShapes, collision);
        return collision;
    }
}
