package com.chernyshova.logicdsl.parser;

import com.chernyshova.logicdsl.LogicDslBaseVisitor;
import com.chernyshova.logicdsl.LogicDslParser;
import com.chernyshova.logicdsl.ast.*;
import com.chernyshova.logicdsl.ast.expr.*;

import java.util.ArrayList;
import java.util.List;

public class AstBuilder extends LogicDslBaseVisitor<Object> {

    @Override
    public ProgramNode visitProgram(LogicDslParser.ProgramContext ctx) {
        return (ProgramNode) visit(ctx.problem());
    }

    @Override
    public ProgramNode visitProblem(LogicDslParser.ProblemContext ctx) {
        String name = ctx.ID().getText();
        List<StatementNode> statements = new ArrayList<>();

        for (LogicDslParser.StatementContext stmt : ctx.statement()) {
            StatementNode node = (StatementNode) visit(stmt);
            if (node != null) {
                statements.add(node);
            }
        }

        return new ProgramNode(name, statements);
    }

    @Override
    public StatementNode visitStatement(LogicDslParser.StatementContext ctx) {
        if (ctx.paramDecl() != null) return (StatementNode) visit(ctx.paramDecl());
        if (ctx.varDecl() != null) return (StatementNode) visit(ctx.varDecl());
        if (ctx.givenDecl() != null) return (StatementNode) visit(ctx.givenDecl());
        if (ctx.constraintDecl() != null) return (StatementNode) visit(ctx.constraintDecl());
        if (ctx.solveStmt() != null) return (StatementNode) visit(ctx.solveStmt());
        return null;
    }

    @Override
    public ParamDeclNode visitParamDecl(LogicDslParser.ParamDeclContext ctx) {
        return new ParamDeclNode(
                ctx.ID().getText(),
                Integer.parseInt(ctx.INT().getText())
        );
    }

    @Override
    public VarDeclNode visitVarDecl(LogicDslParser.VarDeclContext ctx) {
        List<String> dimensions = new ArrayList<>();

        if (ctx.arraySpec() != null) {
            for (LogicDslParser.RangeContext rangeCtx : ctx.arraySpec().range()) {
                dimensions.add(rangeCtx.getText());
            }
        }

        return new VarDeclNode(
                ctx.ID().getText(),
                dimensions,
                ctx.range().getText()
        );
    }

    @Override
    public GivenDeclNode visitGivenDecl(LogicDslParser.GivenDeclContext ctx) {
        return new GivenDeclNode(
                (RefExprNode) visit(ctx.ref()),
                (ExprNode) visit(ctx.expr())
        );
    }

    @Override
    public ConstraintDeclNode visitConstraintDecl(LogicDslParser.ConstraintDeclContext ctx) {
        return new ConstraintDeclNode((ExprNode) visit(ctx.expr()));
    }

    @Override
    public SolveStmtNode visitSolveStmt(LogicDslParser.SolveStmtContext ctx) {
        return new SolveStmtNode();
    }

    @Override
    public ExprNode visitIntExpr(LogicDslParser.IntExprContext ctx) {
        return new IntLiteralNode(Integer.parseInt(ctx.INT().getText()));
    }

    @Override
    public ExprNode visitIdExpr(LogicDslParser.IdExprContext ctx) {
        return new IdentifierNode(ctx.ID().getText());
    }

    @Override
    public ExprNode visitRefExpr(LogicDslParser.RefExprContext ctx) {
        return (ExprNode) visit(ctx.ref());
    }

    @Override
    public ExprNode visitParenExpr(LogicDslParser.ParenExprContext ctx) {
        return (ExprNode) visit(ctx.expr());
    }

    @Override
    public ExprNode visitAllDifferentExpr(LogicDslParser.AllDifferentExprContext ctx) {
        return new AllDifferentExprNode(ctx.ID().getText());
    }

    @Override
    public ExprNode visitMulDivExpr(LogicDslParser.MulDivExprContext ctx) {
        return new BinaryExprNode(
                (ExprNode) visit(ctx.expr(0)),
                ctx.op.getText(),
                (ExprNode) visit(ctx.expr(1))
        );
    }

    @Override
    public ExprNode visitAddSubExpr(LogicDslParser.AddSubExprContext ctx) {
        return new BinaryExprNode(
                (ExprNode) visit(ctx.expr(0)),
                ctx.op.getText(),
                (ExprNode) visit(ctx.expr(1))
        );
    }

    @Override
    public ExprNode visitCompareExpr(LogicDslParser.CompareExprContext ctx) {
        return new BinaryExprNode(
                (ExprNode) visit(ctx.expr(0)),
                ctx.op.getText(),
                (ExprNode) visit(ctx.expr(1))
        );
    }

    @Override
    public RefExprNode visitRef(LogicDslParser.RefContext ctx) {
        List<ExprNode> indices = new ArrayList<>();

        for (LogicDslParser.ExprContext exprCtx : ctx.expr()) {
            indices.add((ExprNode) visit(exprCtx));
        }

        return new RefExprNode(ctx.ID().getText(), indices);
    }
}
