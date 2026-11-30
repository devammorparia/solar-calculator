import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SolarEstimatorTest {

    @Test
    public void testMonthlyCoverage() {
        SolarEstimator estimator = new SolarEstimator();
        double[] actual = estimator.monthlyCoverage(new double[]{400}, new double[]{800});
        assertEquals(50.0, actual[0], 0.01);
    }

    @Test
    public void testAnnualEmissions() {
        SolarEstimator estimator = new SolarEstimator();
        // 10,000 kWh = 10 MWh; 10 * 771.5 lb = 7,715 lb; 7,715 * 0.453592 = 3499.46 kg
        assertEquals(3499.46, estimator.annualEmissions(10000), 0.1);
    }

    @Test
    public void zeroUsageGivesZeroCoverage() {
        SolarEstimator estimator = new SolarEstimator();
        double[] actual = estimator.monthlyCoverage(new double[]{400}, new double[]{0});
        assertEquals(0.0, actual[0], 0.01);
    }

    @Test
    public void mismatchedLengthsThrowException() {
        SolarEstimator estimator = new SolarEstimator();
        assertThrows(IllegalArgumentException.class,
                () -> estimator.monthlyCoverage(new double[]{1, 2}, new double[]{1}));
    }

    @Test
    public void coverageCanExceedOneHundredPercent() {
        SolarEstimator estimator = new SolarEstimator();
        double[] actual = estimator.monthlyCoverage(new double[]{1000}, new double[]{800});
        assertEquals(125.0, actual[0], 0.01);
    }
        @Test
    public void annualCoverageIsProductionOverUsage() {
        SolarEstimator estimator = new SolarEstimator();
        assertEquals(50.0, estimator.annualCoverage(4000, 8000), 0.01);
    }

    @Test
    public void annualCoverageWithZeroUsageIsZero() {
        SolarEstimator estimator = new SolarEstimator();
        assertEquals(0.0, estimator.annualCoverage(4000, 0), 0.01);
    }
}