package com.chernyshova.logicdsl;

import com.chernyshova.logicdsl.util.TablePrinter;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.chernyshova.logicdsl.ast.*;
import com.chernyshova.logicdsl.backend.OrToolsCpSatBackend;
import com.chernyshova.logicdsl.backend.SolverResult;
import com.chernyshova.logicdsl.error.ThrowingErrorListener;
import com.chernyshova.logicdsl.ir.ModelIR;
import com.chernyshova.logicdsl.metrics.MetricsCalculator;
import com.chernyshova.logicdsl.parser.AstBuilder;
import com.chernyshova.logicdsl.semantic.SemanticAnalyzer;
import com.chernyshova.logicdsl.translator.AstToIrTranslator;
import com.chernyshova.logicdsl.util.AstFormatter;
import com.chernyshova.logicdsl.util.IrFormatter;
import com.chernyshova.logicdsl.util.SymbolTableFormatter;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public class Main {
    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                printUsage();
                return;
            }

            switch (args[0]) {
                case "parse" -> handleParse(args);
                case "validate" -> handleValidate(args);
                case "ast" -> handleAst(args);
                case "symbols" -> handleSymbols(args);
                case "ir" -> handleIr(args);
                case "stats" -> handleStats(args);
                case "solve" -> handleSolve(args);
                case "metrics" -> handleMetrics(args);
                case "benchmark" -> handleBenchmark();
                default -> printUsage();
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    private static void handleParse(String[] args) throws Exception {
        requireArgs(args, 2, "parse <file.dsl>");
        ParseResult result = parseProgram(args[1]);
        System.out.println("Parsing completed successfully.");
        System.out.println("Semantic analysis completed successfully.");
        System.out.println("Program name: " + result.program().getName());
        System.out.println("Statements count: " + result.program().getStatements().size());
    }

    private static void handleValidate(String[] args) throws Exception {
        requireArgs(args, 2, "validate <file.dsl>");
        parseProgram(args[1]);
        System.out.println("Validation completed successfully.");
    }

    private static void handleAst(String[] args) throws Exception {
        requireArgs(args, 2, "ast <file.dsl>");
        ParseResult result = parseProgram(args[1]);
        System.out.println(AstFormatter.format(result.program()));
    }

    private static void handleSymbols(String[] args) throws Exception {
        requireArgs(args, 2, "symbols <file.dsl>");
        ParseResult result = parseProgram(args[1]);
        System.out.println(SymbolTableFormatter.format(result.report()));
    }

    private static void handleIr(String[] args) throws Exception {
        requireArgs(args, 2, "ir <file.dsl>");
        ParseResult result = parseProgram(args[1]);
        ModelIR model = new AstToIrTranslator().translate(result.program());
        System.out.println(IrFormatter.format(model));
    }

    private static void handleStats(String[] args) throws Exception {
        requireArgs(args, 2, "stats <file.dsl>");
        ParseResult result = parseProgram(args[1]);
        ModelIR model = new AstToIrTranslator().translate(result.program());
        Stats stats = collectStats(result.program(), result.report(), model);
        System.out.println("Program statistics");
        System.out.println("  program: " + result.program().getName());
        System.out.println("  params: " + stats.params);
        System.out.println("  vars: " + stats.vars);
        System.out.println("  givens: " + stats.givens);
        System.out.println("  constraints: " + stats.constraints);
        System.out.println("  array vars: " + stats.arrayVars);
        System.out.println("  scalar vars: " + stats.scalarVars);
        System.out.println("  total variable instances: " + model.totalVariableInstances());
    }

    private static void handleSolve(String[] args) throws Exception {
        requireArgs(args, 2, "solve <file.dsl>");
        ParseResult result = parseProgram(args[1]);
        ModelIR model = new AstToIrTranslator().translate(result.program());
        SolverResult solverResult = new OrToolsCpSatBackend().solve(model);

        System.out.println("Solver: " + solverResult.getSolverName());
        System.out.println("Status: " + solverResult.getStatus());
        System.out.println("Wall time (ms): " + solverResult.getWallTimeMillis());
        if (!solverResult.getAssignments().isEmpty()) {
            System.out.println("Assignments:");
            solverResult.getAssignments().forEach((name, value) -> System.out.println("  " + name + " = " + value));
        }
    }

    private static void handleMetrics(String[] args) throws Exception {
        requireArgs(args, 2, "metrics <dsl-file> [reference-java-file]");
        MetricsCalculator.FileMetrics dslMetrics = MetricsCalculator.fromFile(Path.of(args[1]));

        if (args.length >= 3) {
            MetricsCalculator.FileMetrics javaMetrics = MetricsCalculator.fromFile(Path.of(args[2]));
            printMetricsComparisonTable(dslMetrics, javaMetrics);
        } else {
            printSingleMetricsTable("DSL", dslMetrics);
        }
    }

    private static void handleBenchmark() throws Exception {
        String base = "src/main/resources/examples/";

        String[][] cases = {
                {"binary_assignment.dsl", "binary_assignment_reference.java"},
                {"courier_assignment.dsl", "courier_assignment_reference.java"},
                {"shift_scheduling.dsl", "shift_scheduling_reference.java"}
        };

        List<List<String>> rows = new ArrayList<>();

        for (String[] c : cases) {
            String dslPath = base + c[0];
            String refPath = base + c[1];

            MetricsCalculator.FileMetrics dslMetrics = MetricsCalculator.fromFile(Path.of(dslPath));
            MetricsCalculator.FileMetrics refMetrics = MetricsCalculator.fromFile(Path.of(refPath));

            SolverResult solverResult = solveFile(dslPath);

            rows.add(List.of(
                    c[0].replace(".dsl", ""),
                    solverResult.getStatus(),
                    String.valueOf(solverResult.getWallTimeMillis()),
                    String.valueOf(dslMetrics.effectiveLines()),
                    String.valueOf(refMetrics.effectiveLines()),
                    formatRatio(refMetrics.effectiveLines(), dslMetrics.effectiveLines()),
                    formatPercent(dslMetrics.payloadRatio()),
                    formatPercent(refMetrics.payloadRatio()),
                    formatRatio(dslMetrics.payloadRatio(), refMetrics.payloadRatio())
            ));
        }

        TablePrinter.printTable(
                List.of(
                        "Case",
                        "Status",
                        "Time (ms)",
                        "DSL LOC",
                        "Java LOC",
                        "Compression",
                        "DSL Payload",
                        "Java Payload",
                        "Payload Gain"
                ),
                rows
        );
    }

    private static SolverResult solveFile(String dslPath) throws Exception {
        ParseResult result = parseProgram(dslPath);
        ModelIR model = new AstToIrTranslator().translate(result.program());
        return new OrToolsCpSatBackend().solve(model);
    }

    private static void printSingleMetricsTable(String label, MetricsCalculator.FileMetrics metrics) {
        String[] headers = {"Metric", label};
        String[][] rows = {
                {"File", metrics.fileName()},
                {"Total lines", String.valueOf(metrics.totalLines())},
                {"Non-empty lines", String.valueOf(metrics.nonEmptyLines())},
                {"Effective lines", String.valueOf(metrics.effectiveLines())},
                {"Payload lines", String.valueOf(metrics.payloadLines())},
                {"Boilerplate lines", String.valueOf(metrics.boilerplateLines())},
                {"Payload ratio", formatPercent(metrics.payloadRatio())}
        };
        TablePrinter.printTable(headers, rows);
    }

    private static void printMetricsComparisonTable(MetricsCalculator.FileMetrics dslMetrics,
                                                    MetricsCalculator.FileMetrics javaMetrics) {
        String[] headers = {"Metric", "DSL", "Reference"};
        String[][] rows = {
                {"File", dslMetrics.fileName(), javaMetrics.fileName()},
                {"Total lines", String.valueOf(dslMetrics.totalLines()), String.valueOf(javaMetrics.totalLines())},
                {"Non-empty lines", String.valueOf(dslMetrics.nonEmptyLines()), String.valueOf(javaMetrics.nonEmptyLines())},
                {"Effective lines", String.valueOf(dslMetrics.effectiveLines()), String.valueOf(javaMetrics.effectiveLines())},
                {"Payload lines", String.valueOf(dslMetrics.payloadLines()), String.valueOf(javaMetrics.payloadLines())},
                {"Boilerplate lines", String.valueOf(dslMetrics.boilerplateLines()), String.valueOf(javaMetrics.boilerplateLines())},
                {"Payload ratio", formatPercent(dslMetrics.payloadRatio()), formatPercent(javaMetrics.payloadRatio())},
                {"Compression ratio", formatRatio(javaMetrics.effectiveLines(), dslMetrics.effectiveLines()), "-"},
                {"Payload ratio improvement", formatRatio(dslMetrics.payloadRatio(), javaMetrics.payloadRatio()), "-"}
        };
        TablePrinter.printTable(headers, rows);
    }

    private static String formatPercent(double value) {
        return String.format("%.2f%%", value * 100.0);
    }

    private static String formatRatio(double numerator, double denominator) {
        if (denominator == 0.0) {
            return "n/a";
        }
        return String.format("%.2fx", numerator / denominator);
    }


    private static ParseResult parseProgram(String fileName) throws Exception {
        CharStream input = CharStreams.fromFileName(fileName);

        LogicDslLexer lexer = new LogicDslLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(new ThrowingErrorListener());

        CommonTokenStream tokens = new CommonTokenStream(lexer);

        LogicDslParser parser = new LogicDslParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(new ThrowingErrorListener());

        AstBuilder astBuilder = new AstBuilder();
        ProgramNode program = astBuilder.visitProgram(parser.program());

        SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
        SemanticAnalyzer.AnalysisReport report = semanticAnalyzer.analyze(program);

        return new ParseResult(program, report);
    }

    private static Stats collectStats(ProgramNode program, SemanticAnalyzer.AnalysisReport report, ModelIR model) {
        int params = 0;
        int vars = 0;
        int givens = 0;
        int constraints = 0;
        int arrayVars = 0;
        int scalarVars = 0;

        for (StatementNode statement : program.getStatements()) {
            if (statement instanceof ParamDeclNode) params++;
            else if (statement instanceof VarDeclNode varDecl) {
                vars++;
                if (varDecl.getDimensions().isEmpty()) scalarVars++; else arrayVars++;
            } else if (statement instanceof GivenDeclNode) givens++;
            else if (statement instanceof ConstraintDeclNode) constraints++;
        }
        return new Stats(params, vars, givens, constraints, arrayVars, scalarVars);
    }

    private static void requireArgs(String[] args, int minArgs, String usage) {
        if (args.length < minArgs) {
            throw new IllegalArgumentException("Usage: java -jar logicdsl.jar " + usage);
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java -jar logicdsl.jar parse <file.dsl>");
        System.out.println("  java -jar logicdsl.jar validate <file.dsl>");
        System.out.println("  java -jar logicdsl.jar ast <file.dsl>");
        System.out.println("  java -jar logicdsl.jar symbols <file.dsl>");
        System.out.println("  java -jar logicdsl.jar ir <file.dsl>");
        System.out.println("  java -jar logicdsl.jar stats <file.dsl>");
        System.out.println("  java -jar logicdsl.jar solve <file.dsl>");
        System.out.println("  java -jar logicdsl.jar metrics <dsl-file> [reference-java-file]");
        System.out.println("  java -jar logicdsl.jar benchmark");
    }

    private record ParseResult(ProgramNode program, SemanticAnalyzer.AnalysisReport report) {
    }

    private record Stats(int params, int vars, int givens, int constraints, int arrayVars, int scalarVars) {
    }
}
