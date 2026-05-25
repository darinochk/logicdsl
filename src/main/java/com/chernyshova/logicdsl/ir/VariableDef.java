package com.chernyshova.logicdsl.ir;

import java.util.List;

public record VariableDef(String name, List<IntRange> dimensions, IntRange domain) {
    public boolean isScalar() {
        return dimensions.isEmpty();
    }
}
