public class Main {
    public static void main(String[] args) throws Exception {
        SolarEstimator est = new SolarEstimator();

        // Quick checks with made-up numbers
        double[] testProduction = {400, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        double[] testUsage      = {800, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        double[] testCoverage = est.monthlyCoverage(testProduction, testUsage);
        System.out.println("January coverage (expect 50.0): " + testCoverage[0]);
        System.out.println("Emissions for 8189.37 kWh (expect about 2866): " + est.annualEmissions(8189.37));

        // Real data from the API
        PvWattsClient client = new PvWattsClient();
        PvWattsResponse r = client.getEstimate(40.43, -86.91, 6);
        double[] usage = {900, 850, 800, 750, 800, 900, 1000, 1000, 850, 750, 800, 900};  // made up
        double[] coverage = est.monthlyCoverage(r.outputs.ac_monthly, usage);
        System.out.println("Real January coverage: " + coverage[0]);
        System.out.println("Real annual CO2 avoided (kg): " + est.annualEmissions(r.outputs.ac_annual));
    }
}