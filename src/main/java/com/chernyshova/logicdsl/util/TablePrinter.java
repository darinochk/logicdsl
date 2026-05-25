package com.chernyshova.logicdsl.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TablePrinter {

    private TablePrinter() {
    }

    public static void printTable(List<String> headers, List<List<String>> rows) {
        List<Integer> widths = computeWidths(headers, rows);
        String border = buildBorder(widths);

        System.out.println(border);
        System.out.println(buildRow(headers, widths));
        System.out.println(border);
        for (List<String> row : rows) {
            System.out.println(buildRow(row, widths));
        }
        System.out.println(border);
    }

    public static void printTable(String[] headers, String[][] rows) {
        List<String> headerList = Arrays.asList(headers);
        List<List<String>> rowList = new ArrayList<>();
        for (String[] row : rows) {
            rowList.add(Arrays.asList(row));
        }
        printTable(headerList, rowList);
    }

    private static List<Integer> computeWidths(List<String> headers, List<List<String>> rows) {
        List<Integer> widths = new ArrayList<>();
        for (String header : headers) {
            widths.add(header.length());
        }

        for (List<String> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                widths.set(i, Math.max(widths.get(i), row.get(i).length()));
            }
        }
        return widths;
    }

    private static String buildBorder(List<Integer> widths) {
        StringBuilder sb = new StringBuilder();
        sb.append("+");
        for (Integer width : widths) {
            sb.append("-".repeat(width + 2)).append("+");
        }
        return sb.toString();
    }

    private static String buildRow(List<String> values, List<Integer> widths) {
        StringBuilder sb = new StringBuilder();
        sb.append("|");
        for (int i = 0; i < values.size(); i++) {
            sb.append(" ")
                    .append(padRight(values.get(i), widths.get(i)))
                    .append(" |");
        }
        return sb.toString();
    }

    private static String padRight(String value, int width) {
        return String.format("%-" + width + "s", value);
    }
}