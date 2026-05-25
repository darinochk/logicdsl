package com.chernyshova.logicdsl.util;

import com.chernyshova.logicdsl.ast.*;
import com.chernyshova.logicdsl.ast.expr.*;

import java.util.stream.Collectors;

public final class AstFormatter {
    private AstFormatter() {
    }

    public static String format(ProgramNode program) {
        StringBuilder sb = new StringBuilder();
        sb.append("Program(").append(program.getName()).append(")\n");
        for (StatementNode statement : program.getStatements()) {
            sb.append("  - ").append(formatStatement(statement)).append("\n");
        }
        return sb.toString();
    }

    private static String formatStatement(StatementNode statement) {
        if (statement instanceof ParamDeclNode p) {
            return "ParamDecl(name=" + p.getName() + ", value=" + p.getValue() + ")";
        }
        if (statement instanceof VarDeclNode v) {
            return "VarDecl(name=" + v.getName() + ", dims=" + v.getDimensions() + ", domain=" + v.getDomain() + ")";
        }
        if (statement instanceof GivenDeclNode g) {
            return "GivenDecl(target=" + formatExpr(g.getTarget()) + ", value=" + formatExpr(g.getValue()) + ")";
        }
        if (statement instanceof ConstraintDeclNode c) {
            return "ConstraintDecl(expr=" + formatExpr(c.getExpression()) + ")";
        }
        if (statement instanceof SolveStmtNode) {
            return "SolveStmt()";
        }
        return statement.getClass().getSimpleName();
    }

    public static String formatExpr(ExprNode expr) {
        if (expr instanceof IntLiteralNode i) {
            return "Int(" + i.getValue() + ")";
        }
        if (expr instanceof IdentifierNode id) {
            return "Id(" + id.getName() + ")";
        }
        if (expr instanceof RefExprNode ref) {
            return "Ref(" + ref.getName() + "[" + ref.getIndices().stream().map(AstFormatter::formatExpr).collect(Collectors.joining(", ")) + "])";
        }
        if (expr instanceof BinaryExprNode b) {
            return "Bin(" + formatExpr(b.getLeft()) + " " + b.getOperator() + " " + formatExpr(b.getRight()) + ")";
        }
        if (expr instanceof AllDifferentExprNode a) {
            return "AllDifferent(" + a.getTarget() + ")";
        }
        return expr.getClass().getSimpleName();
    }
}
