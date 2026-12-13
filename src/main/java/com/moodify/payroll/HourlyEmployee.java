package com.moodify.payroll;

import java.util.Objects;

public final class HourlyEmployee extends Employee {
    private static final long serialVersionUID = 1L;

    private final Double hoursWorked;
    private final Double hourlyRate;

    public HourlyEmployee(Integer employeeId, String name, Double hoursWorked, Double hourlyRate) {
        super(employeeId, name);
        this.hoursWorked = Objects.requireNonNull(hoursWorked, "hoursWorked");
        this.hourlyRate = Objects.requireNonNull(hourlyRate, "hourlyRate");
        if (hoursWorked < 0 || hourlyRate < 0) {
            throw new IllegalArgumentException("Hours and hourly rate cannot be negative.");
        }
    }

    public HourlyEmployee(int employeeId, String name, double hoursWorked, double hourlyRate) {
        this(
                Integer.valueOf(employeeId),
                name,
                Double.valueOf(hoursWorked),
                Double.valueOf(hourlyRate));
    }

    @Override
    public double calculatePay() {
        return hoursWorked * hourlyRate;
    }
}
