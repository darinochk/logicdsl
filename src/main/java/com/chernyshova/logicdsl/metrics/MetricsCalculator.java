package com.chernyshova.logicdsl.metrics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public final class MetricsCalculator {
    private MetricsCalculator() {
    }

    public static FileMetrics fromFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        int totalLines = lines.size();
        int nonEmptyLines = 0;
        int effectiveLines = 0;
        int payloadLines = 0;
        int boilerplateLines = 0;
        boolean dsl = path.toString().toLowerCase(Locale.ROOT).endsWith(".dsl");

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (!line.isEmpty()) {
                nonEmptyLines++;
            }
            if (!isEffective(line)) {
                continue;
            }
            effectiveLines++;

            if (dsl) {
                if (isDslPayload(line)) {
                    payloadLines++;
                } else {
                    boilerplateLines++;
                }
            } else {
                if (isReferencePayload(line)) {
                    payloadLines++;
                } else {
                    boilerplateLines++;
                }
            }
        }

        double payloadRatio = effectiveLines == 0 ? 0.0 : (double) payloadLines / effectiveLines;
        return new FileMetrics(path.getFileName().toString(), totalLines, nonEmptyLines, effectiveLines, payloadLines, boilerplateLines, payloadRatio);
    }

    private static boolean isEffective(String line) {
        return !line.isEmpty()
                && !line.startsWith("//")
                && !line.startsWith("/*")
                && !line.startsWith("*")
                && !line.startsWith("#");
    }

    private static boolean isDslPayload(String line) {
        return line.startsWith("param ")
                || line.startsWith("var ")
                || line.startsWith("given ")
                || line.startsWith("constraint ")
                || line.startsWith("solve")
                || line.startsWith("problem ");
    }

    private static boolean isReferencePayload(String line) {
        return line.contains("addEquality")
                || line.contains("addDifferent")
                || line.contains("addLessOrEqual")
                || line.contains("addGreaterOrEqual")
                || line.contains("newIntVar")
                || line.contains("solver.solve")
                || line.matches(".*x\\[.*");
    }

    public record FileMetrics(String fileName,
                              int totalLines,
                              int nonEmptyLines,
                              int effectiveLines,
                              int payloadLines,
                              int boilerplateLines,
                              double payloadRatio) {
    }
}
