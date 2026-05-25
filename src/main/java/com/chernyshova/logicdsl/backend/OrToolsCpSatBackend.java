package com.chernyshova.logicdsl.backend;

import com.chernyshova.logicdsl.ast.expr.*;
import com.chernyshova.logicdsl.ir.*;
import com.chernyshova.logicdsl.semantic.SemanticException;
import com.google.ortools.Loader;
import com.google.ortools.sat.*;

import java.util.*;

public class OrToolsCpSatBackend implements SolverBackend {

    @Override
    public SolverResult solve(ModelIR model) {
        Loader.loadNativeLibraries();

        CpModel cpModel = new CpModel();
        BackendContext context = createVariables(cpModel, model);
        applyGivens(cpModel, model, context);
        applyConstraints(cpModel, model, context);

        CpSolver solver = new CpSolver();
        CpSolverStatus status = solver.solve(cpModel);

        Map<String, Long> assignments = new LinkedHashMap<>();
        if (status == CpSolverStatus.OPTIMAL || status == CpSolverStatus.FEASIBLE) {
            for (Map.Entry<String, IntVar> entry : context.vars.entrySet()) {
                assignments.put(entry.getKey(), solver.value(entry.getValue()));
            }
        }

        return new SolverResult(
                "OR-Tools CP-SAT",
                status.name(),
                Math.round(solver.wallTime() * 1000),
                assignments
        );
    }

    private BackendContext createVariables(CpModel model, ModelIR ir) {
        BackendContext context = new BackendContext();

        for (ParameterDef parameter : ir.getParameters()) {
            context.params.put(parameter.name(), parameter.value());
        }

        for (VariableDef variable : ir.getVariables()) {
            if (variable.isScalar()) {
                String key = variable.name();
                context.vars.put(key, model.newIntVar(variable.domain().startInclusive(), variable.domain().endInclusive(), key));
                continue;
            }

            expandVariable(model, variable, 0, new ArrayList<>(), context);
        }

        return context;
    }

    private void expandVariable(CpModel model, VariableDef variable, int depth, List<Integer> current, BackendContext context) {
        if (depth == variable.dimensions().size()) {
            String key = variableKey(variable.name(), current);
            context.vars.put(key, model.newIntVar(variable.domain().startInclusive(), variable.domain().endInclusive(), key));
            return;
        }

        IntRange range = variable.dimensions().get(depth);
        for (int value = range.startInclusive(); value <= range.endInclusive(); value++) {
            current.add(value);
            expandVariable(model, variable, depth + 1, current, context);
            current.remove(current.size() - 1);
        }
    }

    private void applyGivens(CpModel model, ModelIR ir, BackendContext context) {
        for (GivenDef given : ir.getGivens()) {
            IntVar variable = context.lookupVar(given.variableName(), given.indices());
            model.addEquality(variable, given.value());
        }
    }

    private void applyConstraints(CpModel model, ModelIR ir, BackendContext context) {
        for (ConstraintDef constraint : ir.getConstraints()) {
            ExprNode expression = constraint.expression();
            if (expression instanceof AllDifferentExprNode allDifferent) {
                applyAllDifferent(model, allDifferent, context);
                continue;
            }

            if (!(expression instanceof BinaryExprNode binary) || !isComparison(binary.getOperator())) {
                throw new SemanticException("Constraint backend currently supports comparison expressions and allDifferent only.");
            }

            LinearForm left = toLinearForm(binary.getLeft(), context);
            LinearForm right = toLinearForm(binary.getRight(), context);
            LinearForm normalized = left.subtract(right);
            applyLinearConstraint(model, normalized, binary.getOperator(), context);
        }
    }

    private void applyAllDifferent(CpModel model, AllDifferentExprNode allDifferent, BackendContext context) {
        List<IntVar> vars = context.lookupAllInstances(allDifferent.getTarget());
        if (vars.isEmpty()) {
            throw new SemanticException("Variable '" + allDifferent.getTarget() + "' has no instances for allDifferent.");
        }
        model.addAllDifferent(vars.toArray(new IntVar[0]));
    }

    private void applyLinearConstraint(CpModel model, LinearForm form, String operator, BackendContext context) {
        LinearArgument leftExpr = form.withoutConstant().toLinearArgument();
        long rhs = -form.constant();
        switch (operator) {
            case "==" -> model.addEquality(leftExpr, rhs);
            case "!=" -> model.addDifferent(leftExpr, rhs);
            case "<=" -> model.addLessOrEqual(leftExpr, rhs);
            case "<" -> model.addLessOrEqual(leftExpr, rhs - 1);
            case ">=" -> model.addGreaterOrEqual(leftExpr, rhs);
            case ">" -> model.addGreaterOrEqual(leftExpr, rhs + 1);
            default -> throw new SemanticException("Unsupported comparison operator: " + operator);
        }
    }

    private LinearForm toLinearForm(ExprNode expr, BackendContext context) {
        if (expr instanceof IntLiteralNode literal) {
            return LinearForm.constant(literal.getValue());
        }

        if (expr instanceof IdentifierNode identifier) {
            if (context.params.containsKey(identifier.getName())) {
                return LinearForm.constant(context.params.get(identifier.getName()));
            }
            return LinearForm.variable(context.lookupScalar(identifier.getName()));
        }

        if (expr instanceof RefExprNode ref) {
            IntVar var = context.lookupVar(ref.getName(), evaluateIndices(ref.getIndices(), context));
            return LinearForm.variable(var);
        }

        if (expr instanceof BinaryExprNode binary) {
            LinearForm left = toLinearForm(binary.getLeft(), context);
            LinearForm right = toLinearForm(binary.getRight(), context);

            return switch (binary.getOperator()) {
                case "+" -> left.add(right);
                case "-" -> left.subtract(right);
                case "*" -> multiply(left, right);
                case "/" -> divide(left, right);
                default -> throw new SemanticException("Unsupported arithmetic operator in linear form: " + binary.getOperator());
            };
        }

        throw new SemanticException("Unsupported expression in backend: " + expr.getClass().getSimpleName());
    }

    private LinearForm multiply(LinearForm left, LinearForm right) {
        if (left.isConstant()) {
            return right.scale(left.constant());
        }
        if (right.isConstant()) {
            return left.scale(right.constant());
        }
        throw new SemanticException("Backend currently supports multiplication only by constants.");
    }

    private LinearForm divide(LinearForm left, LinearForm right) {
        if (!right.isConstant() || right.constant() == 0) {
            throw new SemanticException("Backend currently supports division only by non-zero constants.");
        }
        if (!left.isDivisibleBy(right.constant())) {
            throw new SemanticException("Backend cannot divide a linear form by a constant without remainder.");
        }
        return left.divideBy(right.constant());
    }

    private List<Integer> evaluateIndices(List<ExprNode> indexExprs, BackendContext context) {
        List<Integer> values = new ArrayList<>();
        for (ExprNode indexExpr : indexExprs) {
            LinearForm form = toLinearForm(indexExpr, context);
            if (!form.isConstant()) {
                throw new SemanticException("Array indices must evaluate to constants.");
            }
            values.add((int) form.constant());
        }
        return values;
    }

    private boolean isComparison(String operator) {
        return Set.of("==", "!=", "<", "<=", ">", ">=").contains(operator);
    }

    private String variableKey(String name, List<Integer> indices) {
        if (indices.isEmpty()) {
            return name;
        }
        return name + "[" + indices.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("") + "]";
    }

    private static final class BackendContext {
        private final Map<String, Integer> params = new HashMap<>();
        private final Map<String, IntVar> vars = new LinkedHashMap<>();

        private IntVar lookupVar(String name, List<Integer> indices) {
            String key = indices.isEmpty()
                    ? name
                    : name + "[" + indices.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("") + "]";
            IntVar variable = vars.get(key);
            if (variable == null) {
                throw new SemanticException("No instantiated variable found for key: " + key);
            }
            return variable;
        }

        private IntVar lookupScalar(String name) {
            IntVar variable = vars.get(name);
            if (variable == null) {
                throw new SemanticException("Variable '" + name + "' is not instantiated as scalar.");
            }
            return variable;
        }

        private List<IntVar> lookupAllInstances(String variableName) {
            List<IntVar> result = new ArrayList<>();
            for (Map.Entry<String, IntVar> entry : vars.entrySet()) {
                if (entry.getKey().equals(variableName) || entry.getKey().startsWith(variableName + "[")) {
                    result.add(entry.getValue());
                }
            }
            return result;
        }
    }

    private static final class LinearForm {
        private final Map<IntVar, Long> coefficients;
        private final long constant;

        private LinearForm(Map<IntVar, Long> coefficients, long constant) {
            this.coefficients = coefficients;
            this.constant = constant;
        }

        static LinearForm constant(long value) {
            return new LinearForm(new LinkedHashMap<>(), value);
        }

        static LinearForm variable(IntVar var) {
            Map<IntVar, Long> coefficients = new LinkedHashMap<>();
            coefficients.put(var, 1L);
            return new LinearForm(coefficients, 0L);
        }

        long constant() {
            return constant;
        }

        boolean isConstant() {
            return coefficients.isEmpty();
        }

        LinearForm add(LinearForm other) {
            Map<IntVar, Long> merged = new LinkedHashMap<>(coefficients);
            other.coefficients.forEach((key, value) -> merged.merge(key, value, Long::sum));
            merged.entrySet().removeIf(entry -> entry.getValue() == 0L);
            return new LinearForm(merged, constant + other.constant);
        }

        LinearForm subtract(LinearForm other) {
            return add(other.scale(-1));
        }

        LinearForm scale(long factor) {
            Map<IntVar, Long> scaled = new LinkedHashMap<>();
            coefficients.forEach((key, value) -> scaled.put(key, value * factor));
            scaled.entrySet().removeIf(entry -> entry.getValue() == 0L);
            return new LinearForm(scaled, constant * factor);
        }

        boolean isDivisibleBy(long divisor) {
            if (divisor == 0) {
                return false;
            }
            if (constant % divisor != 0) {
                return false;
            }
            for (Long value : coefficients.values()) {
                if (value % divisor != 0) {
                    return false;
                }
            }
            return true;
        }

        LinearForm divideBy(long divisor) {
            Map<IntVar, Long> divided = new LinkedHashMap<>();
            coefficients.forEach((key, value) -> divided.put(key, value / divisor));
            return new LinearForm(divided, constant / divisor);
        }

        LinearForm withoutConstant() {
            return new LinearForm(new LinkedHashMap<>(coefficients), 0L);
        }

        LinearArgument toLinearArgument() {
            if (coefficients.isEmpty()) {
                return LinearExpr.constant(0);
            }

            IntVar[] vars = coefficients.keySet().toArray(new IntVar[0]);
            long[] coeffs = coefficients.values().stream().mapToLong(Long::longValue).toArray();
            return LinearExpr.weightedSum(vars, coeffs);
        }
    }
}
