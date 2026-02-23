package com.employee.data.analyser.service;



import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.employee.data.analyzer.model.Employee;

public class ReportService {

    public String buildSummary(EmployeeManager mgr) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Employee Analytics Report ===\n");
        sb.append("Total employees: ").append(mgr.findAll().size()).append("\n");
        sb.append(String.format("Total payroll: %.2f%n", mgr.totalPayroll()));

        Optional<Employee> top = mgr.highestPaid();
        top.ifPresent(employee ->
                sb.append("Highest paid: ").append(employee.getName())
                  .append(" (").append(employee.getRole())
                  .append(") - ").append(String.format("%.2f", employee.getSalary())).append("\n"));

        sb.append("\nEmployees per department:\n");
        for (Map.Entry<String, Long> e : mgr.countByRole().entrySet()) {
            sb.append(" - ").append(e.getKey()).append(": ").append(e.getValue()).append("\n");
        }

        sb.append("\nAverage salary per department:\n");
        for (Map.Entry<String, Double> e : mgr.averageSalaryByRole().entrySet()) {
            sb.append(" - ").append(e.getKey()).append(": ").append(String.format("%.2f", e.getValue())).append("\n");
        }

        return sb.toString();
    }

    public String buildEmailsList(EmployeeManager mgr) {
        List<String> emails = mgr.getAllEmails();
        StringBuilder sb = new StringBuilder("All emails (" + emails.size() + "):\n");
        emails.forEach(mail -> sb.append(mail).append("\n"));
        return sb.toString();
    }
}