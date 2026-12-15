package software.ulpgc;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

public class Main {
    private static final String DEFAULT_SOURCE = "data/employees.tsv";
    private static final String OUTPUT_FILE = "summary.txt";

    public static void main(String[] args) {
        String source = args.length > 0 ? args[0] : DEFAULT_SOURCE;
        try (InputStream input = open(source)) {
            List<Employee> employees = new TsvEmployeeLoader().load(input);
            List<DepartmentSummary> summaries = new DepartmentSummarizer().summarize(employees);

            new SummaryWriter(System.out).write(summaries);
            try (OutputStream file = new FileOutputStream(OUTPUT_FILE)) {
                new SummaryWriter(file).write(summaries);
            }
            System.out.println("Summary also saved to " + OUTPUT_FILE);
        } catch (IOException | InvalidRowException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static InputStream open(String source) throws IOException {
        return source.startsWith("http") ? InputSources.fromUrl(source) : InputSources.fromFile(source);
    }
}