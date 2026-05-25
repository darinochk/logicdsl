package com.chernyshova.logicdsl.ast;

import com.chernyshova.logicdsl.ast.expr.ExprNode;

public class ConstraintDeclNode extends StatementNode {
    private final ExprNode expression;

    public ConstraintDeclNode(ExprNode expression) {
        this.expression = expression;
    }

    public ExprNode getExpression() {
        return expression;
    }
}