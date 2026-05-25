package com.chernyshova.logicdsl.util;

import com.chernyshova.logicdsl.ir.*;

import java.util.stream.Collectors;

public final class IrFormatter {
    private IrFormatter() {
    }

    public static String format(ModelIR model) {
        StringBuilder sb = new StringBuilder();
        sb.append("ModelIR(").append(model.getName()).append(")\n");
        sb.append("  params:\n");
        for (ParameterDef parameter : model.getParameters()) {
            sb.append("    - ").append(parameter.name()).append(" = ").append(parameter.value()).append('\n');
        }
        sb.append("  vars:\n");
        for (VariableDef variable : model.getVariables()) {
            String dims = variable.dimensions().isEmpty()
                    ? "scalar"
                    : variable.dimensions().stream().map(IntRange::toString).collect(Collectors.joining(", ", "[", "]"));
            sb.append("    - ").append(variable.name())
                    .append(" ").append(dims)
                    .append(" in ").append(variable.domain())
                    .append('\n');
        }
        sb.append("  givens:\n");
        for (GivenDef given : model.getGivens()) {
            sb.append("    - ").append(given.variableName())
                    .append(given.indices().isEmpty() ? "" : given.indices())
                    .append(" = ").append(given.value()).append('\n');
        }
        sb.append("  constraints: ").append(model.getConstraints().size()).append('\n');
        sb.append("  total var instances: ").append(model.totalVariableInstances()).append('\n');
        return sb.toString();
    }
}
