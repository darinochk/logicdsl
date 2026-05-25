package com.chernyshova.logicdsl.ast.expr;

import java.util.List;

public class RefExprNode extends ExprNode {
    private final String name;
    private final List<ExprNode> indices;

    public RefExprNode(String name, List<ExprNode> indices) {
        this.name = name;
        this.indices = indices;
    }

    public String getName() {
        return name;
    }

    public List<ExprNode> getIndices() {
        return indices;
    }
}