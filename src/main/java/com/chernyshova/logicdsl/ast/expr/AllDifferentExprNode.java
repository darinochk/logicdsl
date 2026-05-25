package com.chernyshova.logicdsl.ast.expr;

public class AllDifferentExprNode extends ExprNode {
    private final String target;

    public AllDifferentExprNode(String target) {
        this.target = target;
    }

    public String getTarget() {
        return target;
    }
}