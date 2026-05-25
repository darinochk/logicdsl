package com.chernyshova.logicdsl.ast.expr;

public class IntLiteralNode extends ExprNode {
    private final int value;

    public IntLiteralNode(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}