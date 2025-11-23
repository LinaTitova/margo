package margo.service;

import java.util.List;

import static margo.service.ArUtils.calculateAutocovariances;
import static margo.service.ArUtils.calculateMiddleRow;

public class ArEstimator {
    /**
     * Главный метод: считает phi, sigma2 и constant
     */
    public static ArModelEstimate estimate(List<Double> glucose, int order) {
        // 1. Среднее
        double mean = calculateMiddleRow(glucose);
        // 2. Автоковариации γ[0..order]
        List<Double> autocov = calculateAutocovariances(glucose, order);
        // 3. γ → массив
        double[] gamma = ArUtils.listToArray(autocov);
        // 4. Levinson–Durbin
        LevinsonDurbin.Result res = LevinsonDurbin.solve(gamma);
        // 5. Константа
        double constant = ArUtils.calculateConstant(mean, res.phi);

        return new ArModelEstimate(res.phi, res.sigma2, constant);
    }

    public static class ArModelEstimate {
        public final double[] phi;
        public final double sigma2;
        public final double constant;

        public ArModelEstimate(double[] phi, double sigma2, double constant) {
            this.phi = phi;
            this.sigma2 = sigma2;
            this.constant = constant;
        }
    }
}
