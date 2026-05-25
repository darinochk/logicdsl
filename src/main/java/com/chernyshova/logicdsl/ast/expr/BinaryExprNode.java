package com.chernyshova.logicdsl.ast.expr;

public class BinaryExprNode extends ExprNode {
    private final ExprNode left;
    private final String operator;
    private final ExprNode right;

    public BinaryExprNode(ExprNode left, String operator, ExprNode right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    public ExprNode getLeft() {
        return left;
    }

    public String getOperator() {
        return operator;
    }

    public ExprNode getRight() {
        return right;
    }
}