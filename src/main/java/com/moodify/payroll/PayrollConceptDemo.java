package com.moodify.payroll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutionException;

public final class PayrollConceptDemo {
    private PayrollConceptDemo() {
    }

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Provide at most one payroll report file path.");
        }

        Path reportPath = args.length == 1
                ? Path.of(args[0])
                : Path.of("payroll-report.ser");
        PayrollProcessor processor = new PayrollProcessor();
        List<Employee> employees = List.of(
                new SalariedEmployee(101, "Alex Morgan", 4_800.00),
                new HourlyEmployee(
                        Integer.valueOf(102),
                        "Jordan Lee",
                        Double.valueOf(38.5),
                        Double.valueOf(24.00)));

        try {
            PayrollReport report = processor.process(employees);
            PayrollReportStore.save(reportPath, report);
            PayrollReport restoredReport = PayrollReportStore.load(reportPath);

            for (PayrollLine line : restoredReport.lines()) {
                System.out.printf("%s (ID %d): $%.2f%n",
                        line.employeeName(), line.employeeId(), line.grossPay());
            }
            System.out.printf("Total payroll: $%.2f%n", restoredReport.totalPayroll());
            System.out.println("Serialized report saved to: " + reportPath.toAbsolutePath());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Payroll processing was interrupted.", exception);
        } catch (ExecutionException | IOException | ClassNotFoundException exception) {
            throw new IllegalStateException("Could not process or serialize the payroll report.", exception);
        }
    }
}
