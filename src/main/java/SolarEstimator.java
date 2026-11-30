public class SolarEstimator {

    // EPA GHG Emission Factors Hub (Jan 2025), Table 6, eGRID2023 US average total output
    private static final double LB_CO2_PER_MWH = 771.5;
    private static final double KG_PER_LB = 0.453592;
    private static final double KWH_PER_MWH = 1000;

    /**
     * Percent of each month's usage covered by solar production.
     * A month with zero usage is left at 0, since coverage is undefined there.
     */
    public double[] monthlyCoverage(double[] acMonthly, double[] monthlyUsage) {
        if (acMonthly.length != monthlyUsage.length) {
            throw new IllegalArgumentException("Production and usage must have the same number of months");
        }
        double[] coverages = new double[acMonthly.length];
        for (int i = 0; i < acMonthly.length; i++) {
            if (monthlyUsage[i] == 0) {
                continue;
            }
            coverages[i] = (acMonthly[i] / monthlyUsage[i]) * 100;
        }
        return coverages;
    }

    /** Annual CO2 avoided, in kg, for the given annual solar production in kWh. */
    public double annualEmissions(double acAnnual) {
        double mwh = acAnnual / KWH_PER_MWH;
        double lbCo2 = mwh * LB_CO2_PER_MWH;
        return lbCo2 * KG_PER_LB;
    }
        /** Percent of total annual usage covered by annual solar production. Returns 0 if usage is 0. */
    public double annualCoverage(double acAnnual, double totalUsage) {
        if (totalUsage == 0) {
            return 0;
        }
        return (acAnnual / totalUsage) * 100;
    }
}