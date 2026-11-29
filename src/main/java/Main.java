import java.util.Scanner;

public class Main {

    private static final String[] MONTHS =
            {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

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

        PvWattsResponse response;
        try {
            response = new PvWattsClient().getEstimate(lat, lon, systemKw);
        } catch (Exception e) {
            System.out.println("Could not get solar data: " + e.getMessage());
            return;
        }

        double[] production = response.outputs.ac_monthly;
        SolarEstimator estimator = new SolarEstimator();
        double[] coverage = estimator.monthlyCoverage(production, usage);
        double co2Kg = estimator.annualEmissions(response.outputs.ac_annual);

        printSummary(production, usage, coverage, response.outputs.ac_annual, co2Kg);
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
}