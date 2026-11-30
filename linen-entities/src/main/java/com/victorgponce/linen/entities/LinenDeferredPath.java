package com.victorgponce.linen.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class LinenDeferredPath extends Path {

    private final List<Node> nodes;
    private PathSearch search;
    private boolean reached;
    private float distToTarget = Float.MAX_VALUE;
    private PathNavigation mover;
    private Path previous;

    private LinenDeferredPath(List<Node> nodes, BlockPos target, PathSearch search) {
        super(nodes, target, false);
        this.nodes = nodes;
        this.search = search;
    }

    static LinenDeferredPath create(BlockPos target, PathSearch search) {
        return new LinenDeferredPath(new ArrayList<>(), target, search);
    }

    public static boolean isPending(Path path) {
        return path instanceof LinenDeferredPath deferred && deferred.search != null;
    }

    public boolean pending() {
        return this.search != null;
    }

    boolean holdsTick(long now) {
        return this.search != null && this.search.holdsTick(now);
    }

    boolean mayCross(BlockPos pos) {
        return this.search != null && this.search.mayCross(pos);
    }

    void replacing(Path current) {
        this.previous = isPending(current) ? null : current;
    }

    void deferMove(PathNavigation navigation, long now) {
        this.mover = navigation;
        this.search.submit(now);
    }

    void cancel() {
        if (this.search != null) {
            this.search.supersede();
        }
        this.mover = null;
        this.previous = null;
    }

    public void materialize() {
        PathSearch pending = this.search;
        if (pending == null) {
            return;
        }
        this.search = null;
        Path result = pending.resolve();
        if (result != null) {
            for (int i = 0; i < result.getNodeCount(); i++) {
                this.nodes.add(result.getNode(i));
            }
            this.reached = result.canReach();
            this.distToTarget = result.getDistToTarget();
        }
        this.completeMove();
    }

    private void completeMove() {
        PathNavigation navigation = this.mover;
        Path kept = this.previous;
        this.mover = null;
        this.previous = null;
        if (navigation == null || navigation.getPath() != this) {
            return;
        }
        DeferringNavigation deferring = (DeferringNavigation) navigation;
        if (kept != null && this.sameAs(kept)) {
            deferring.linen$setPath(kept);
        }
        deferring.linen$trimPath();
    }

    @Override
    public void advance() {
        this.materialize();
        super.advance();
    }

    @Override
    public boolean notStarted() {
        this.materialize();
        return super.notStarted();
    }

    @Override
    public boolean isDone() {
        return this.search == null && super.isDone();
    }

    @Override
    public Node getEndNode() {
        this.materialize();
        return super.getEndNode();
    }

    @Override
    public Node getNode(int index) {
        this.materialize();
        return super.getNode(index);
    }

    @Override
    public void truncateNodes(int length) {
        this.materialize();
        super.truncateNodes(length);
    }

    @Override
    public void replaceNode(int index, Node node) {
        this.materialize();
        super.replaceNode(index, node);
    }

    @Override
    public int getNodeCount() {
        this.materialize();
        return super.getNodeCount();
    }

    @Override
    public int getNextNodeIndex() {
        this.materialize();
        return super.getNextNodeIndex();
    }

    @Override
    public void setNextNodeIndex(int index) {
        this.materialize();
        super.setNextNodeIndex(index);
    }

    @Override
    public Vec3 getEntityPosAtNode(Entity entity, int index) {
        this.materialize();
        return super.getEntityPosAtNode(entity, index);
    }

    @Override
    public BlockPos getNodePos(int index) {
        this.materialize();
        return super.getNodePos(index);
    }

    @Override
    public Vec3 getNextEntityPos(Entity entity) {
        this.materialize();
        return super.getNextEntityPos(entity);
    }

    @Override
    public BlockPos getNextNodePos() {
        this.materialize();
        return super.getNextNodePos();
    }

    @Override
    public Node getNextNode() {
        this.materialize();
        return super.getNextNode();
    }

    @Override
    public Node getPreviousNode() {
        this.materialize();
        return super.getPreviousNode();
    }

    @Override
    public boolean sameAs(Path other) {
        this.materialize();
        return super.sameAs(other);
    }

    @Override
    public boolean canReach() {
        this.materialize();
        return this.reached;
    }

    @Override
    public float getDistToTarget() {
        this.materialize();
        return this.distToTarget;
    }

    @Override
    public void writeToStream(FriendlyByteBuf buffer) {
        this.materialize();
        super.writeToStream(buffer);
    }

    @Override
    public Path copy() {
        this.materialize();
        Path copy = new Path(this.nodes, this.getTarget(), this.reached);
        copy.setNextNodeIndex(super.getNextNodeIndex());
        return copy;
    }
}
