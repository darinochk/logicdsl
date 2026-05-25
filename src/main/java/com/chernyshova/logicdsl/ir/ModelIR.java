package com.chernyshova.logicdsl.ir;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModelIR {
    private final String name;
    private final List<ParameterDef> parameters = new ArrayList<>();
    private final List<VariableDef> variables = new ArrayList<>();
    private final List<GivenDef> givens = new ArrayList<>();
    private final List<ConstraintDef> constraints = new ArrayList<>();

    public ModelIR(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<ParameterDef> getParameters() {
        return Collections.unmodifiableList(parameters);
    }

    public List<VariableDef> getVariables() {
        return Collections.unmodifiableList(variables);
    }

    public List<GivenDef> getGivens() {
        return Collections.unmodifiableList(givens);
    }

    public List<ConstraintDef> getConstraints() {
        return Collections.unmodifiableList(constraints);
    }

    public void addParameter(ParameterDef parameter) {
        parameters.add(parameter);
    }

    public void addVariable(VariableDef variable) {
        variables.add(variable);
    }

    public void addGiven(GivenDef given) {
        givens.add(given);
    }

    public void addConstraint(ConstraintDef constraint) {
        constraints.add(constraint);
    }

    public int totalVariableInstances() {
        int total = 0;
        for (VariableDef variable : variables) {
            if (variable.isScalar()) {
                total += 1;
                continue;
            }

            int product = 1;
            for (IntRange dimension : variable.dimensions()) {
                product *= dimension.size();
            }
            total += product;
        }
        return total;
    }
}
