package com.moodify.payroll;

import java.io.Serializable;
import java.util.Objects;

public abstract class Employee implements Payable, Serializable {
    private static final long serialVersionUID = 1L;

    private final Integer employeeId;
    private final String name;

    protected Employee(Integer employeeId, String name) {
        this.employeeId = Objects.requireNonNull(employeeId, "employeeId");
        this.name = Objects.requireNonNull(name, "name");
        if (employeeId <= 0 || name.isBlank()) {
            throw new IllegalArgumentException("Employee ID and name must be valid.");
        }
    }

    protected Employee(int employeeId, String name) {
        this(Integer.valueOf(employeeId), name);
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }
}
