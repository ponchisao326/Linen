package com.victorgponce.linen.entities.mixin.resting_minecart_collisions;

import com.victorgponce.linen.entities.RestingMinecart;
import com.victorgponce.linen.entities.RestingMove;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AbstractMinecart.class)
abstract class AbstractMinecartMixin extends Entity implements RestingMinecart {

    @Unique
    private final RestingMove linen$restingMove = new RestingMove();

    AbstractMinecartMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public RestingMove linen$restingMove() {
        return this.linen$restingMove;
    }

    @Override
    protected void checkSupportingBlock(boolean onGround, Vec3 movement) {
        EntityAccessor self = (EntityAccessor) this;
        boolean noBlocks = self.linen$onGroundNoBlocks();
        if (this.linen$restingMove.keepsSupport(onGround, movement, noBlocks)) {
            this.mainSupportingBlockPos = this.linen$restingMove.supportingBlock();
            self.linen$setOnGroundNoBlocks(this.linen$restingMove.noBlocksAfterSupport());
            return;
        }
        super.checkSupportingBlock(onGround, movement);
        this.linen$restingMove.recordSupport(onGround, movement, noBlocks, this.mainSupportingBlockPos, self.linen$onGroundNoBlocks());
    }
}
