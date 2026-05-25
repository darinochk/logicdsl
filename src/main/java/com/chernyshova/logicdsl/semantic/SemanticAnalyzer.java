package com.chernyshova.logicdsl.semantic;

import com.chernyshova.logicdsl.ast.*;
import com.chernyshova.logicdsl.ast.expr.*;

import java.util.*;

public class SemanticAnalyzer {

    private final Set<String> params = new LinkedHashSet<>();
    private final Set<String> vars = new LinkedHashSet<>();
    private final Map<String, Integer> variableArity = new LinkedHashMap<>();
    private boolean hasSolve = false;

    public AnalysisReport analyze(ProgramNode program) {
        reset();
        firstPass(program);
        secondPass(program);

        if (!hasSolve) {
            throw new SemanticException("Semantic error: program does not contain 'solve' statement.");
        }

        return new AnalysisReport(
                Collections.unmodifiableSet(new LinkedHashSet<>(params)),
                Collections.unmodifiableSet(new LinkedHashSet<>(vars)),
                Collections.unmodifiableMap(new LinkedHashMap<>(variableArity)),
                hasSolve
        );
    }

    private void reset() {
        params.clear();
        vars.clear();
        variableArity.clear();
        hasSolve = false;
    }

    private void firstPass(ProgramNode program) {
        for (StatementNode statement : program.getStatements()) {
            if (statement instanceof ParamDeclNode paramDecl) {
                checkParamDecl(paramDecl);
            } else if (statement instanceof VarDeclNode varDecl) {
                checkVarDecl(varDecl);
            } else if (statement instanceof SolveStmtNode) {
                if (hasSolve) {
                    throw new SemanticException("Semantic error: duplicate 'solve' statement.");
                }
                hasSolve = true;
            }
        }
    }

    private void secondPass(ProgramNode program) {
        for (StatementNode statement : program.getStatements()) {
            if (statement instanceof GivenDeclNode givenDecl) {
                checkGivenDecl(givenDecl);
            } else if (statement instanceof ConstraintDeclNode constraintDecl) {
                checkConstraintDecl(constraintDecl);
            }
        }
    }

    private void checkParamDecl(ParamDeclNode node) {
        String name = node.getName();

        if (params.contains(name) || vars.contains(name)) {
            throw new SemanticException("Semantic error: identifier '" + name + "' is already declared.");
        }

        params.add(name);
    }

    private void checkVarDecl(VarDeclNode node) {
        String name = node.getName();

        if (params.contains(name) || vars.contains(name)) {
            throw new SemanticException("Semantic error: identifier '" + name + "' is already declared.");
        }

        vars.add(name);
        variableArity.put(name, node.getDimensions().size());
    }

    private void checkGivenDecl(GivenDeclNode node) {
        RefExprNode target = node.getTarget();
        validateReference(target);
        validateExpr(node.getValue());
    }

    private void checkConstraintDecl(ConstraintDeclNode node) {
        validateExpr(node.getExpression());
    }

    private void validateExpr(ExprNode expr) {
        if (expr instanceof IntLiteralNode) {
            return;
        }

        if (expr instanceof IdentifierNode id) {
            validateIdentifier(id.getName());
            return;
        }

        if (expr instanceof RefExprNode ref) {
            validateReference(ref);
            return;
        }

        if (expr instanceof BinaryExprNode bin) {
            validateExpr(bin.getLeft());
            validateExpr(bin.getRight());
            return;
        }

        if (expr instanceof AllDifferentExprNode allDifferent) {
            if (!vars.contains(allDifferent.getTarget())) {
                throw new SemanticException(
                        "Semantic error: variable '" + allDifferent.getTarget() + "' in allDifferent is not declared."
                );
            }
        }
    }

    private void validateReference(RefExprNode ref) {
        validateIdentifier(ref.getName());

        if (!vars.contains(ref.getName())) {
            throw new SemanticException(
                    "Semantic error: identifier '" + ref.getName() + "' is not an array or scalar variable."
            );
        }

        int expectedArity = variableArity.getOrDefault(ref.getName(), 0);
        int actualArity = ref.getIndices().size();
        if (expectedArity != actualArity) {
            throw new SemanticException(
                    "Semantic error: variable '" + ref.getName() + "' expects " + expectedArity
                            + " indices, but got " + actualArity + "."
            );
        }

        for (ExprNode index : ref.getIndices()) {
            validateExpr(index);
        }
    }

    private void validateIdentifier(String identifier) {
        if (!params.contains(identifier) && !vars.contains(identifier)) {
            throw new SemanticException(
                    "Semantic error: identifier '" + identifier + "' is not declared."
            );
        }
    }

    public record AnalysisReport(Set<String> parameters,
                                 Set<String> variables,
                                 Map<String, Integer> variableArity,
                                 boolean hasSolve) {
    }
}
