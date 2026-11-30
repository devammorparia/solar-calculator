import java.util.Scanner;

public class Main {

    private static final String[] MONTHS =
            {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    // System sizes (kW) shown in the comparison table
    private static final double[] COMPARISON_SIZES_KW = {3, 6, 9};

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        System.out.println("=== Solar Calculator ===");
        double lat = readDouble(in, "Latitude (e.g. 40.43): ", -90, 90);
        double lon = readDouble(in, "Longitude (e.g. -86.91): ", -180, 180);
        double systemKw = readDouble(in, "System size in kW (e.g. 6): ", 0.1, 1000);

        double[] usage = new double[12];
        for (int i = 0; i < 12; i++) {
            usage[i] = readDouble(in, "Usage for " + MONTHS[i] + " (kWh): ", 0, 100000);
        }

        PvWattsClient client = new PvWattsClient();
        SolarEstimator estimator = new SolarEstimator();

        PvWattsResponse response;
        try {
            response = client.getEstimate(lat, lon, systemKw);
        } catch (Exception e) {
            System.out.println("Could not get solar data: " + e.getMessage());
            return;
        }

        double[] production = response.outputs.ac_monthly;
        double[] coverage = estimator.monthlyCoverage(production, usage);
        double co2Kg = estimator.annualEmissions(response.outputs.ac_annual);

        printSummary(production, usage, coverage, response.outputs.ac_annual, co2Kg);
        printComparison(client, estimator, lat, lon, usage);
    }

    // Keeps asking until the user types a number between min and max.
    private static double readDouble(Scanner in, String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("That's not a number. Try again.");
            }
        }
    }

    private static void printSummary(double[] production, double[] usage, double[] coverage,
                                     double annualKwh, double co2Kg) {
        System.out.println();
        System.out.printf("%-5s %12s %12s %10s%n", "Month", "Solar (kWh)", "Usage (kWh)", "Coverage");
        for (int i = 0; i < 12; i++) {
            System.out.printf("%-5s %12.1f %12.1f %9.1f%%%n",
                    MONTHS[i], production[i], usage[i], coverage[i]);
        }
        System.out.println();
        System.out.printf("Annual solar production: %.1f kWh%n", annualKwh);
        System.out.printf("Annual CO2 avoided: %.0f kg%n", co2Kg);
    }

    // Compares several system sizes using the same usage values.
    private static void printComparison(PvWattsClient client, SolarEstimator estimator,
                                        double lat, double lon, double[] usage) {
        double totalUsage = 0;
        for (double u : usage) {
            totalUsage += u;
        }

        System.out.println();
        System.out.println("System size comparison (same usage):");
        System.out.printf("%-12s %20s %14s %18s%n",
                "System (kW)", "Annual solar (kWh)", "Avg coverage", "CO2 avoided (kg)");

        for (double kw : COMPARISON_SIZES_KW) {
            try {
                PvWattsResponse r = client.getEstimate(lat, lon, kw);
                double annual = r.outputs.ac_annual;
                double coverage = estimator.annualCoverage(annual, totalUsage);
                double co2 = estimator.annualEmissions(annual);
                System.out.printf("%-12.1f %20.1f %13.1f%% %18.0f%n", kw, annual, coverage, co2);
            } catch (Exception e) {
                System.out.printf("%-12.1f could not get data: %s%n", kw, e.getMessage());
            }
        }
    }
}