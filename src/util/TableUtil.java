package util;

import java.util.List;

public class TableUtil {

    public static void printTable(String title, String[] headers, List<String[]> rows) {
        System.out.println("\n=== " + title + " ===");

        int cols = headers.length;
        int[] w = new int[cols];

        for (int i = 0; i < cols; i++) w[i] = headers[i].length();

        for (String[] r : rows) {
            for (int i = 0; i < cols; i++) {
                String cell = (i < r.length && r[i] != null) ? r[i] : "";
                if (cell.length() > w[i]) w[i] = cell.length();
            }
        }

        line(w);
        row(headers, w);
        line(w);
        for (String[] r : rows) row(r, w);
        line(w);
    }

    private static void line(int[] w) {
        System.out.print("+");
        for (int x : w) {
            for (int i = 0; i < x + 2; i++) System.out.print("-");
            System.out.print("+");
        }
        System.out.println();
    }

    private static void row(String[] r, int[] w) {
        System.out.print("|");
        for (int i = 0; i < w.length; i++) {
            String cell = (i < r.length && r[i] != null) ? r[i] : "";
            System.out.print(" " + pad(cell, w[i]) + " |");
        }
        System.out.println();
    }

    private static String pad(String s, int len) {
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < len) sb.append(" ");
        return sb.toString();
    }
}
