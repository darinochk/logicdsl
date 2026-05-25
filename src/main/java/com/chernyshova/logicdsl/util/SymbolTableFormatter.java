package com.chernyshova.logicdsl.util;

import com.chernyshova.logicdsl.semantic.SemanticAnalyzer;

public final class SymbolTableFormatter {
    private SymbolTableFormatter() {
    }

    public static String format(SemanticAnalyzer.AnalysisReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("Semantic symbol table\n");
        sb.append("  parameters:\n");
        if (report.parameters().isEmpty()) {
            sb.append("    - <none>\n");
        } else {
            report.parameters().forEach(p -> sb.append("    - ").append(p).append("\n"));
        }

        sb.append("  variables:\n");
        if (report.variables().isEmpty()) {
            sb.append("    - <none>\n");
        } else {
            report.variables().forEach(v -> sb.append("    - ").append(v)
                    .append(" (arity=")
                    .append(report.variableArity().getOrDefault(v, 0))
                    .append(")\n"));
        }

        sb.append("  solve statement present: ").append(report.hasSolve());
        return sb.toString();
    }
}
