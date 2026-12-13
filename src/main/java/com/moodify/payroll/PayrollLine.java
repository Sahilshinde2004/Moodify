package com.moodify.payroll;

import java.io.Serializable;
import java.util.Objects;

public record PayrollLine(Integer employeeId, String employeeName, Double grossPay) implements Serializable {
    private static final long serialVersionUID = 1L;

    public PayrollLine {
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(employeeName, "employeeName");
        Objects.requireNonNull(grossPay, "grossPay");
    }
}
