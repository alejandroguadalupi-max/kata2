package software.ulpgc;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

public class DepartmentSummarizer {
    public List<DepartmentSummary> summarize(List<Employee> employees) {
        Map<String, List<Employee>> byDepartment = employees.stream()
                .collect(groupingBy(Employee::department, TreeMap::new, toList()));
        return byDepartment.entrySet().stream()
                .map(entry -> summaryOf(entry.getKey(), entry.getValue()))
                .toList();
    }

    private DepartmentSummary summaryOf(String department, List<Employee> employees) {
          double average = employees.stream().mapToInt(Employee::monthlyIncome).average().orElse(0);
      return new DepartmentSummary(department, employees.size(), average);
    }
}