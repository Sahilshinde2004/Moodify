package com.moodify.payroll;

import java.util.Objects;

public final class SalariedEmployee extends Employee {
    private static final long serialVersionUID = 1L;

    private final Double monthlySalary;

    public SalariedEmployee(Integer employeeId, String name, Double monthlySalary) {
        super(employeeId, name);
        this.monthlySalary = Objects.requireNonNull(monthlySalary, "monthlySalary");
        if (monthlySalary < 0) {
            throw new IllegalArgumentException("Monthly salary cannot be negative.");
        }
    }

    public SalariedEmployee(int employeeId, String name, double monthlySalary) {
        this(Integer.valueOf(employeeId), name, Double.valueOf(monthlySalary));
    }

    @Override
    public double calculatePay() {
        return monthlySalary;
    }
}
