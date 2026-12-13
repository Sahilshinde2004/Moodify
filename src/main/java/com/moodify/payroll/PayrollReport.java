package com.moodify.payroll;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record PayrollReport(
        LocalDateTime generatedAt,
        List<PayrollLine> lines,
        Double totalPayroll) implements Serializable {
    private static final long serialVersionUID = 1L;

    public PayrollReport {
        Objects.requireNonNull(generatedAt, "generatedAt");
        lines = new ArrayList<>(Objects.requireNonNull(lines, "lines"));
        Objects.requireNonNull(totalPayroll, "totalPayroll");
    }

    @Override
    public List<PayrollLine> lines() {
        return List.copyOf(lines);
    }
}
