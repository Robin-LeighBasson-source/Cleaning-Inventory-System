package utils;

import model.Exportable;

import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.List;

/**
 * Writes any list of Exportable entities to a CSV file.
 * Because every entity implements the same Exportable interface,
 * this one method can export materials, suppliers, cleaners or
 * issuance records without knowing which entity it received.
 */
public final class CsvExporter {

    private CsvExporter() { }

    public static <T extends Exportable> void export(List<T> rows, String filePath) throws IOException {
        try (Writer writer = new FileWriter(filePath)) {
            if (rows.isEmpty()) {
                writer.write("No data available for this report.\n");
                return;
            }
            writer.write(String.join(",", escapeAll(rows.get(0).csvHeaders())));
            writer.write("\n");
            for (T row : rows) {
                writer.write(String.join(",", escapeAll(row.toCsvRow())));
                writer.write("\n");
            }
        }
    }

    private static String[] escapeAll(String[] values) {
        String[] out = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            String v = values[i] == null ? "" : values[i];
            if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
                v = "\"" + v.replace("\"", "\"\"") + "\"";
            }
            out[i] = v;
        }
        return out;
    }
}
