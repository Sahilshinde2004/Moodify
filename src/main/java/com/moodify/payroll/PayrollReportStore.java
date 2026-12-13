package com.moodify.payroll;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

public final class PayrollReportStore {
    private static final Set<String> ALLOWED_TYPES = Set.of(
            PayrollReport.class.getName(),
            PayrollLine.class.getName(),
            "java.util.ArrayList",
            "java.lang.String",
            "java.lang.Integer",
            "java.lang.Double",
            "java.lang.Number",
            "java.time.LocalDateTime",
            "java.time.Ser");

    private PayrollReportStore() {
    }

    public static void save(Path path, PayrollReport report) throws IOException {
        Path absolutePath = path.toAbsolutePath();
        Path parent = absolutePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(absolutePath))) {
            output.writeObject(report);
        }
    }

    public static PayrollReport load(Path path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(path))) {
            input.setObjectInputFilter(info -> {
                if (info.depth() > 10 || info.references() > 10_000 || info.streamBytes() > 1_000_000) {
                    return ObjectInputFilter.Status.REJECTED;
                }
                Class<?> serialClass = info.serialClass();
                if (serialClass == null) {
                    return ObjectInputFilter.Status.UNDECIDED;
                }
                if (serialClass.isArray() && serialClass.getComponentType() == Object.class) {
                    return ObjectInputFilter.Status.ALLOWED;
                }
                return ALLOWED_TYPES.contains(serialClass.getName())
                        ? ObjectInputFilter.Status.ALLOWED
                        : ObjectInputFilter.Status.REJECTED;
            });
            Object value = input.readObject();
            if (value instanceof PayrollReport report) {
                return report;
            }
            throw new InvalidObjectException("The file does not contain a payroll report.");
        }
    }
}
