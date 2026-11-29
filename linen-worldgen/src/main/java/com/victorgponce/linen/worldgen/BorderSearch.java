package com.victorgponce.linen.worldgen;

// Paper patch 0871 Optimize nearest structure border iteration
public final class BorderSearch {

    private BorderSearch() {
    }

    public static <T> T firstOnBorder(int radius, Cell<T> cell) {
        for (int offsetX = -radius; offsetX <= radius; offsetX++) {
            boolean onBorderAlongX = offsetX == -radius || offsetX == radius;
            int stepZ = onBorderAlongX ? 1 : radius * 2;
            for (int offsetZ = -radius; offsetZ <= radius; offsetZ += stepZ) {
                T found = cell.visit(offsetX, offsetZ);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @FunctionalInterface
    public interface Cell<T> {
        T visit(int offsetX, int offsetZ);
    }
}
