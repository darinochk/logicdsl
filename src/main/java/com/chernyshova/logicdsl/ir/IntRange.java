package com.chernyshova.logicdsl.ir;

public record IntRange(int startInclusive, int endInclusive) {
    public int size() {
        return endInclusive - startInclusive + 1;
    }

    @Override
    public String toString() {
        return startInclusive + ".." + endInclusive;
    }
}
