package com.victorgponce.linen.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.Optional;

public final class RestingMove {

    private final SweptBlocks blocks = new SweptBlocks();
    private Level level;
    private AABB box;
    private Vec3 position;
    private Vec3 movement;
    private AABB sweep;
    private Vec3 collision;
    private boolean blocksCurrent;
    private boolean supportKnown;
    private boolean noBlocksBefore;
    private Optional<BlockPos> supportingBlock;
    private boolean noBlocksAfter;

    public boolean keepsCollision(Entity entity, Vec3 movement, AABB box, Level level, List<VoxelShape> entityShapes) {
        this.blocksCurrent = this.collision != null
                && this.isSameMove(entity, movement, box, level)
                && entityShapes.isEmpty()
                && !level.getWorldBorder().isInsideCloseToBorder(entity, this.sweep)
                && this.blocks.isUnchanged(level);
        return this.blocksCurrent;
    }

    public Vec3 collision() {
        return this.collision;
    }

    public void recordCollision(Entity entity, Vec3 movement, AABB box, Level level, List<VoxelShape> entityShapes, Vec3 collision) {
        boolean stillRefused = this.collision == null && this.isSameMove(entity, movement, box, level) && this.blocks.isStillBlocked(level);
        this.collision = null;
        this.supportKnown = false;
        this.supportingBlock = null;
        this.blocksCurrent = false;
        AABB sweep = box.expandTowards(movement);
        if (!cancelsVerticalMove(movement, collision) || !entityShapes.isEmpty() || level.getWorldBorder().isInsideCloseToBorder(entity, sweep)) {
            this.level = null;
            return;
        }
        if (stillRefused) {
            return;
        }
        this.level = level;
        this.box = box;
        this.position = entity.position();
        this.movement = movement;
        this.sweep = sweep;
        if (this.blocks.capture(level, box, sweep)) {
            this.collision = collision;
            this.blocksCurrent = true;
        }
    }

    public boolean keepsSupport(boolean onGround, Vec3 movement, boolean noBlocks) {
        boolean kept = this.blocksCurrent && this.supportKnown && onGround && movement != null && movement == this.collision && noBlocks == this.noBlocksBefore;
        if (kept) {
            this.blocksCurrent = false;
        }
        return kept;
    }

    public Optional<BlockPos> supportingBlock() {
        return this.supportingBlock;
    }

    public boolean noBlocksAfterSupport() {
        return this.noBlocksAfter;
    }

    public void recordSupport(boolean onGround, Vec3 movement, boolean noBlocksBefore, Optional<BlockPos> supportingBlock, boolean noBlocksAfter) {
        this.supportKnown = this.blocksCurrent && onGround && movement != null && movement == this.collision;
        this.blocksCurrent = false;
        this.noBlocksBefore = noBlocksBefore;
        this.supportingBlock = this.supportKnown ? supportingBlock : null;
        this.noBlocksAfter = noBlocksAfter;
    }

    private boolean isSameMove(Entity entity, Vec3 movement, AABB box, Level level) {
        return level == this.level && box.equals(this.box) && movement.equals(this.movement) && entity.position().equals(this.position);
    }

    private static boolean cancelsVerticalMove(Vec3 movement, Vec3 collision) {
        return movement.x == 0.0 && movement.z == 0.0 && collision.x == 0.0 && collision.y == 0.0 && collision.z == 0.0;
    }
}
