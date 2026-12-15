package software.ulpgc;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TsvEmployeeLoaderTest {
    private static final String HEADER =
            "Employee Name\tAge\tLast Working Day\tDepartment\tEducation\tGender\tMarital Status\tMonthly Income\tYears\tHike\tRating\n";

    private static InputStream memory(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void loads_each_row_as_an_employee() throws IOException {
        String tsv = HEADER
                + "Ana\t30\t31-12-9999\tSales\tMasters\tFemale\tSingle\t2000\t1\t10\t3\n"
                + "Luis\t40\t31-12-9999\tR&D\tMasters\tMale\tMarried\t3000\t5\t12\t4\n";
        List<Employee> employees = new TsvEmployeeLoader().load(memory(tsv));
        assertEquals(List.of(new Employee("Ana", "Sales", 2000), new Employee("Luis", "R&D", 3000)), employees);
    }

    @Test
    void loads_the_real_file() throws IOException {
        try (InputStream input = InputSources.fromFile("data/employees.tsv")) {
            assertEquals(25, new TsvEmployeeLoader().load(input).size());
        }
    }

    @Test
    void empty_input_gives_no_employees() throws IOException {
        assertTrue(new TsvEmployeeLoader().load(memory("")).isEmpty());
        assertTrue(new TsvEmployeeLoader().load(memory(HEADER)).isEmpty());
    }

    @Test
    void row_with_missing_columns_is_reported_with_its_line() {
        String tsv = HEADER + "Ana\t30\tSales\n";
        InvalidRowException e = assertThrows(InvalidRowException.class, () -> new TsvEmployeeLoader().load(memory(tsv)));
        assertTrue(e.getMessage().contains("Row 2"));
    }

    @Test
    void row_with_non_numeric_income_is_reported() {
        String tsv = HEADER + "Ana\t30\t31-12-9999\tSales\tMasters\tFemale\tSingle\tmucho\t1\t10\t3\n";
        InvalidRowException e = assertThrows(InvalidRowException.class, () -> new TsvEmployeeLoader().load(memory(tsv)));
        assertTrue(e.getMessage().contains("mucho"));
    }

    @Test
    void missing_file_gives_a_clear_message() {
        FileNotFoundException e = assertThrows(FileNotFoundException.class, () -> InputSources.fromFile("no-existe.tsv"));
        assertTrue(e.getMessage().contains("no-existe.tsv"));
    }

    @Test
    void invalid_url_gives_a_clear_message() {
        IOException e = assertThrows(IOException.class, () -> InputSources.fromUrl("esto no es una url"));
        assertTrue(e.getMessage().contains("Invalid URL"));
    }
}