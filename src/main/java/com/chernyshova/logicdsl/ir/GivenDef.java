package com.chernyshova.logicdsl.ir;

import java.util.List;

public record GivenDef(String variableName, List<Integer> indices, int value) {
}
