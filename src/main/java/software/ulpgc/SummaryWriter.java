package software.ulpgc;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public class SummaryWriter {
    private final OutputStream output;

    public SummaryWriter(OutputStream output) {
        this.output = output;
    }

    public void write(List<DepartmentSummary> summaries) {
        PrintStream out = new PrintStream(output, false, StandardCharsets.UTF_8);
        out.printf(Locale.ROOT, "%-22s %9s %12s\n", "Department", "Employees", "Avg. income");
        for (DepartmentSummary summary : summaries) {
            out.printf(Locale.ROOT, "%-22s %9d %12.2f\n",
                    summary.department(), summary.employees(), summary.averageIncome());
        }
        out.flush();
    }
}