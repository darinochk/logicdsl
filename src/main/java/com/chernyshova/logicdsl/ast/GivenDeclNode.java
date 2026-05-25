package com.chernyshova.logicdsl.ast;

import com.chernyshova.logicdsl.ast.expr.ExprNode;
import com.chernyshova.logicdsl.ast.expr.RefExprNode;

public class GivenDeclNode extends StatementNode {
    private final RefExprNode target;
    private final ExprNode value;

    public GivenDeclNode(RefExprNode target, ExprNode value) {
        this.target = target;
        this.value = value;
    }

    public RefExprNode getTarget() {
        return target;
    }

    public ExprNode getValue() {
        return value;
    }
}
