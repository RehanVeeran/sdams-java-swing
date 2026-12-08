package sdams.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Small settings kept by the Manager, in data/manager_settings.txt (KEY|VALUE per line).
 * Used for the monthly revenue target on the dashboard.
 */
public final class Settings {

    public static final Path FILE = Paths.get("data", "manager_settings.txt");
    public static final double DEFAULT_TARGET = 3000;
    private static final String TARGET_KEY = "MONTHLY_TARGET";

    private Settings() { }

    /** The monthly revenue target in RM (3000 if none was saved). */
    public static double monthlyTarget() {
        try {
            if (Files.exists(FILE)) {
                for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                    String[] p = line.split("\\|", 2);
                    if (p.length == 2 && p[0].trim().equals(TARGET_KEY)) {
                        double value = Double.parseDouble(p[1].trim());
                        if (value > 0) {
                            return value;
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException ex) {
            // use the default
        }
        return DEFAULT_TARGET;
    }

    public static void setMonthlyTarget(double value) throws IOException {
        List<String> lines = new ArrayList<>();
        if (Files.exists(FILE)) {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                if (!line.startsWith(TARGET_KEY + "|") && !line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        }
        lines.add(TARGET_KEY + "|" + value);
        Files.write(FILE, lines, StandardCharsets.UTF_8);
    }
}
