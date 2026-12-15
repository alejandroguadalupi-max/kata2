package software.ulpgc;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SummaryTest {
    private final List<Employee> employees = List.of(
            new Employee("Ana", "Sales", 2000),
            new Employee("Luis", "R&D", 3000),
            new Employee("Eva", "Sales", 4000));

    @Test
    void groups_by_department_with_count_and_average() {
        List<DepartmentSummary> summaries = new DepartmentSummarizer().summarize(employees);
        assertEquals(List.of(
                new DepartmentSummary("R&D", 1, 3000.0),
                new DepartmentSummary("Sales", 2, 3000.0)), summaries);
    }

    @Test
    void summary_does_not_change_if_rows_are_reordered() {
        List<Employee> shuffled = new ArrayList<>(employees);
        Collections.reverse(shuffled);
        DepartmentSummarizer summarizer = new DepartmentSummarizer();
        assertEquals(summarizer.summarize(employees), summarizer.summarize(shuffled));
    }

    @Test
    void no_employees_gives_an_empty_summary() {
        assertTrue(new DepartmentSummarizer().summarize(List.of()).isEmpty());
    }

    @Test
    void writer_sends_the_summary_to_any_output_stream() {
        ByteArrayOutputStream memory = new ByteArrayOutputStream();
        new SummaryWriter(memory).write(new DepartmentSummarizer().summarize(employees));
        String expected = """
                Department             Employees  Avg. income
                R&D                            1      3000.00
                Sales                          2      3000.00
                """;
        assertEquals(expected, memory.toString(StandardCharsets.UTF_8));
    }
}