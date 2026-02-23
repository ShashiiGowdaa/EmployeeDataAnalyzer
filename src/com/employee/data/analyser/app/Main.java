package com.employee.data.analyser.app;

import com.employee.data.analyser.service.BatchProcessor;
import com.employee.data.analyser.service.EmployeeManager;
import com.employee.data.analyser.service.ReportService;
import com.employee.data.analyzer.model.EmployeeNotFoundException;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        EmployeeManager mgr = new EmployeeManager();
        ReportService reports = new ReportService();
        BatchProcessor batch = new BatchProcessor();

        System.out.println("Loading employees from data/employees.csv ...");
        try {
            mgr.loadFromCSV(Path.of("data", "employees.csv"));
            System.out.println("Loaded " + mgr.findAll().size() + " employees.\n");
        } catch (Exception e) {
            System.err.println("Failed to load CSV: " + e.getMessage());
        }

        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Enter department (e.g., IT): ");
                        String dept = in.nextLine().trim();
                        mgr.filterByRole(dept).forEach(System.out::println);
                    }
                    case "2" -> System.out.println(reports.buildEmailsList(mgr));
                    case "3" -> System.out.printf("Total payroll: %.2f%n", mgr.totalPayroll());
                    case "4" -> mgr.sortByDescSalary().forEach(System.out::println);
                    case "5" -> {
                        Map<String, Long> map = mgr.countByRole();
                        map.forEach((k, v) -> System.out.println(k + " -> " + v));
                    }
                    case "6" -> {
                        System.out.println(reports.buildSummary(mgr));
                    }
                    case "7" -> {
                        System.out.print("Bonus percent (e.g., 10 for 10%): ");
                        double pct = Double.parseDouble(in.nextLine().trim());
                        long start = System.currentTimeMillis();
                        batch.applyConcurrentSalaryUpdate(
                                mgr.findAll(),
                                2,            // chunk size (demo; change to 500/1000 for large data)
                                Runtime.getRuntime().availableProcessors(),
                                s -> s * (1.0 + pct / 100.0)
                        );
                        long end = System.currentTimeMillis();
                        System.out.println("Applied bonus in " + (end - start) + " ms.");
                    }
                    case "8" -> {
                        System.out.print("Output CSV path (default: data/out.csv): ");
                        String p = in.nextLine().trim();
                        if (p.isEmpty()) p = "data/out.csv";
                        mgr.saveToCsv(Path.of(p));
                        System.out.println("Saved to " + p);
                    }
                    case "9" -> {
                        String report = reports.buildSummary(mgr);
                        System.out.print("Report file path (default: data/report.txt): ");
                        String p = in.nextLine().trim();
                        if (p.isEmpty()) p = "data/report.txt";
                        mgr.saveReport(Path.of(p), report);
                        System.out.println("Report written to " + p);
                    }
                    case "10" -> {
                        System.out.print("Enter ID to remove: ");
                        int id = Integer.parseInt(in.nextLine().trim());
                        mgr.removeById(id);
                        System.out.println("Removed employee " + id);
                    }
                    case "0" -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (EmployeeNotFoundException ex) {
                System.err.println("ERROR: " + ex.getMessage());
            } catch (Exception ex) {
                System.err.println("ERROR: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n=== Employee Data Analyzer ===");
        System.out.println("1) Filter by department");
        System.out.println("2) List all emails");
        System.out.println("3) Total payroll");
        System.out.println("4) Sort by salary (desc)");
        System.out.println("5) Count by department");
        System.out.println("6) Summary report");
        System.out.println("7) Apply concurrent bonus");
        System.out.println("8) Save employees to CSV");
        System.out.println("9) Save analytics report");
        System.out.println("10) Remove employee by ID");
        System.out.println("0) Exit");
        System.out.print("Choose: ");
    }
}