public class SolarEstimator {

    // EPA GHG Emission Factors Hub (Jan 2025), Table 6, eGRID2023 US average total output.
    // I used the total output rate because EPA recommends it as the default for carbon footprints.
    // The source is in lb CO2 per MWh, so annualEmissions converts to kg.
    private static final double LB_CO2_PER_MWH = 771.5;
    private static final double KG_PER_LB = 0.453592;
    private static final double KWH_PER_MWH = 1000;

    // Coverage is not capped at 100% so months with surplus production show up as surplus.
    // A month with zero usage stays at 0 because a percentage of nothing is undefined,
    // and skipping it avoids dividing by zero.
    public double[] monthlyCoverage(double[] acMonthly, double[] monthlyUsage) {
        // Mismatched lengths mean a caller bug, so fail here instead of returning misaligned months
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

    // Returns kg of CO2 that the grid would have emitted to produce the same energy
    public double annualEmissions(double acAnnual) {
        double mwh = acAnnual / KWH_PER_MWH;
        double lbCo2 = mwh * LB_CO2_PER_MWH;
        return lbCo2 * KG_PER_LB;
    }

    // Same zero-usage choice as monthlyCoverage: return 0 instead of dividing by zero
    public double annualCoverage(double acAnnual, double totalUsage) {
        if (totalUsage == 0) {
            return 0;
        }
        return (acAnnual / totalUsage) * 100;
    }
}