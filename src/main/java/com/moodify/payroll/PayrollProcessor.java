package com.moodify.payroll;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class PayrollProcessor {
    private static final int WORKER_COUNT = Math.min(
            4,
            Math.max(2, Runtime.getRuntime().availableProcessors()));

    public PayrollReport process(Employee... employees) throws InterruptedException, ExecutionException {
        Objects.requireNonNull(employees, "employees");
        return process(Arrays.asList(employees));
    }

    public PayrollReport process(List<? extends Employee> employees)
            throws InterruptedException, ExecutionException {
        List<? extends Employee> employeeList = List.copyOf(Objects.requireNonNull(employees, "employees"));
        if (employeeList.isEmpty()) {
            return new PayrollReport(LocalDateTime.now(), List.of(), 0.0);
        }

        ExecutorService executor = Executors.newFixedThreadPool(Math.min(WORKER_COUNT, employeeList.size()));
        try {
            List<Future<PayrollLine>> results = new ArrayList<>();
            for (Employee employee : employeeList) {
                results.add(executor.submit(() -> new PayrollLine(
                        employee.getEmployeeId(),
                        employee.getName(),
                        employee.calculatePay())));
            }

            List<PayrollLine> lines = new ArrayList<>();
            double total = 0;
            for (Future<PayrollLine> result : results) {
                PayrollLine line = result.get();
                lines.add(line);
                total += line.grossPay();
            }
            return new PayrollReport(LocalDateTime.now(), lines, total);
        } catch (InterruptedException | ExecutionException exception) {
            executor.shutdownNow();
            throw exception;
        } finally {
            executor.shutdown();
        }
    }
}
