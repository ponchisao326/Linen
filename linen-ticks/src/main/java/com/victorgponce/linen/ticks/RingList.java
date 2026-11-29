package com.victorgponce.linen.ticks;

import java.util.AbstractList;
import java.util.Arrays;
import java.util.Objects;

public final class RingList<E> extends AbstractList<E> {

    private static final int INITIAL_CAPACITY = 8;

    private Object[] elements = new Object[INITIAL_CAPACITY];
    private int head;
    private int size;

    @Override
    public E get(int index) {
        Objects.checkIndex(index, this.size);
        return this.element(index);
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public boolean add(E element) {
        if (this.size == this.elements.length) {
            this.grow();
        }
        this.elements[this.slot(this.size)] = element;
        this.size++;
        this.modCount++;
        return true;
    }

    @Override
    public E remove(int index) {
        Objects.checkIndex(index, this.size);
        E removed = this.element(index);
        for (int position = index; position > 0; position--) {
            this.elements[this.slot(position)] = this.elements[this.slot(position - 1)];
        }
        this.elements[this.head] = null;
        this.head = this.slot(1);
        this.size--;
        this.modCount++;
        return removed;
    }

    @Override
    public void clear() {
        Arrays.fill(this.elements, null);
        this.head = 0;
        this.size = 0;
        this.modCount++;
    }

    @SuppressWarnings("unchecked")
    private E element(int index) {
        return (E) this.elements[this.slot(index)];
    }

    private int slot(int index) {
        return (this.head + index) & (this.elements.length - 1);
    }

    private void grow() {
        Object[] grown = new Object[this.elements.length * 2];
        for (int index = 0; index < this.size; index++) {
            grown[index] = this.elements[this.slot(index)];
        }
        this.elements = grown;
        this.head = 0;
    }
}
