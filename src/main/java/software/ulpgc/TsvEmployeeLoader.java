package software.ulpgc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TsvEmployeeLoader implements EmployeeLoader {
    private static final String SEPARATOR = "\t";
    private static final int NAME = 0;
    private static final int DEPARTMENT = 3;
    private static final int MONTHLY_INCOME = 7;

    @Override
    public List<Employee> load(InputStream input) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        List<Employee> employees = new ArrayList<>();
        if (reader.readLine() == null) return employees;
        String line;
        int lineNumber = 1;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (line.isBlank()) continue;
            employees.add(parse(line, lineNumber));
        }
        return employees;
    }

    private Employee parse(String line, int lineNumber) {
        String[] fields = line.split(SEPARATOR, -1);
        if (fields.length <= MONTHLY_INCOME) {
            throw new InvalidRowException(lineNumber, "it has " + fields.length + " columns");
        }
        String name = fields[NAME].strip();
        String department = fields[DEPARTMENT].strip();
        if (name.isEmpty() || department.isEmpty()) {
            throw new InvalidRowException(lineNumber, "name or department is missing");
        }
        return new Employee(name, department, parseIncome(fields[MONTHLY_INCOME].strip(), lineNumber));
    }

    private int parseIncome(String text, int lineNumber) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidRowException(lineNumber, "income '" + text + "' is not a number");
        }
    }
}