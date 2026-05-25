package com.chernyshova.logicdsl.translator;

import com.chernyshova.logicdsl.ast.*;
import com.chernyshova.logicdsl.ast.expr.ExprNode;
import com.chernyshova.logicdsl.ast.expr.IntLiteralNode;
import com.chernyshova.logicdsl.ast.expr.RefExprNode;
import com.chernyshova.logicdsl.ir.*;
import com.chernyshova.logicdsl.semantic.SemanticException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AstToIrTranslator {
    private final Map<String, Integer> params = new HashMap<>();

    public ModelIR translate(ProgramNode program) {
        ModelIR model = new ModelIR(program.getName());

        for (StatementNode statement : program.getStatements()) {
            if (statement instanceof ParamDeclNode param) {
                params.put(param.getName(), param.getValue());
                model.addParameter(new ParameterDef(param.getName(), param.getValue()));
            } else if (statement instanceof VarDeclNode var) {
                model.addVariable(new VariableDef(
                        var.getName(),
                        parseDimensions(var.getDimensions()),
                        parseRange(var.getDomain())
                ));
            } else if (statement instanceof GivenDeclNode given) {
                model.addGiven(toGiven(given));
            } else if (statement instanceof ConstraintDeclNode constraint) {
                model.addConstraint(new ConstraintDef(constraint.getExpression()));
            }
        }

        return model;
    }

    private List<IntRange> parseDimensions(List<String> dimensions) {
        List<IntRange> ranges = new ArrayList<>();
        for (String dimension : dimensions) {
            ranges.add(parseRange(dimension));
        }
        return ranges;
    }

    private IntRange parseRange(String raw) {
        String[] parts = raw.split("\\.\\.");
        if (parts.length != 2) {
            throw new SemanticException("Invalid range: " + raw);
        }
        return new IntRange(resolveBound(parts[0]), resolveBound(parts[1]));
    }

    private int resolveBound(String token) {
        token = token.trim();
        if (token.matches("-?\\d+")) {
            return Integer.parseInt(token);
        }
        Integer value = params.get(token);
        if (value == null) {
            throw new SemanticException("Unknown range bound or parameter: " + token);
        }
        return value;
    }

    private GivenDef toGiven(GivenDeclNode node) {
        RefExprNode target = node.getTarget();
        List<Integer> indices = new ArrayList<>();
        for (ExprNode expr : target.getIndices()) {
            indices.add(resolveIntExpr(expr));
        }
        int value = resolveIntExpr(node.getValue());
        return new GivenDef(target.getName(), indices, value);
    }

    private int resolveIntExpr(ExprNode expr) {
        if (expr instanceof IntLiteralNode literal) {
            return literal.getValue();
        }
        throw new SemanticException("Only integer literals are currently supported in givens and indices.");
    }
}
