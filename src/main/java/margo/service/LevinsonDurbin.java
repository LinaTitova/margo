package margo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LevinsonDurbin {

    public static class Result {
        public final double[] phi;   // phi[0]..phi[p-1]
        public final double sigma2;  // остаточная дисперсия

        public Result(double[] phi, double sigma2) {
            this.phi = phi;
            this.sigma2 = sigma2;
        }
    }
    public static Result solve(double[] gamma) {
        int p = gamma.length - 1;
        if (p < 1)
            throw new IllegalArgumentException("gamma length must be >= 2");

        // 1. Шаг m = 1
        double[] phiPrev = computePhiForM1(gamma);
        double sigmaPrev = computeSigmaForM1(gamma, phiPrev);

        if (p == 1) {
            return new Result(new double[]{phiPrev[0]}, sigmaPrev);
        }

        // 2. Шаги m = 2..p
        for (int m = 2; m <= p; m++) {

            double reflectionCoeff = computeReflectionCoefficient(gamma, phiPrev, sigmaPrev, m);

            double[] phiCurr = updatePhi(phiPrev, reflectionCoeff, m);

            double sigmaCurr = updateSigma(sigmaPrev, reflectionCoeff);

            // Прокатываем состояние дальше
            phiPrev = phiCurr;
            sigmaPrev = sigmaCurr;
        }

        return new Result(phiPrev, sigmaPrev);
    }

    /** Шаг m=1: φ₁ = γ₁ / γ₀ */
    private static double[] computePhiForM1(double[] gamma) {
        double[] phi1 = new double[1];
        phi1[0] = gamma[1] / gamma[0];
        return phi1;
    }

    /** Шаг m=1: σ₁ = γ₀ * (1 - φ₁²) */
    private static double computeSigmaForM1(double[] gamma, double[] phi1) {
        return gamma[0] * (1.0 - phi1[0] * phi1[0]);
    }

    /**
     * Вычисление отражающего коэффициента kappa:
     * κ_m = (γ_m - Σ φ_{m-1}[j-1] * γ[m-j]) / σ_{m-1}
     */
    private static double computeReflectionCoefficient(double[] gamma,
                                                       double[] phiPrev,
                                                       double sigmaPrev,
                                                       int m) {
        double numerator = gamma[m];
        for (int j = 1; j <= m - 1; j++) {
            numerator -= phiPrev[j - 1] * gamma[m - j];
        }
        return numerator / sigmaPrev;
    }

    /**
     * Обновление коэффициентов φ:
     * φ_j^{(m)} = φ_j^{(m-1)} - κ_m * φ_{m-j}^{(m-1)}
     * φ_m^{(m)} = κ_m
     */
    private static double[] updatePhi(double[] phiPrev, double kappa, int m) {
        double[] phiCurr = new double[m];

        for (int j = 1; j <= m - 1; j++) {
            phiCurr[j - 1] = phiPrev[j - 1] - kappa * phiPrev[m - j - 1];
        }

        phiCurr[m - 1] = kappa;

        return phiCurr;
    }

    /**
     * Обновление дисперсии ошибки:
     * σ_m = σ_{m-1} * (1 - κ_m²)
     */
    private static double updateSigma(double sigmaPrev, double kappa) {
        return sigmaPrev * (1.0 - kappa * kappa);
    }
}
