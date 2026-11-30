package com.victorgponce.linen.entities;

import java.util.Map;

public interface PoiColumns<K, T> {

    int minSection();

    int maxSection();

    void load(int chunkX, int chunkZ);

    Map<K, ? extends Iterable<T>> section(int chunkX, int sectionY, int chunkZ);

    int x(T record);

    int y(T record);

    int z(T record);
}
