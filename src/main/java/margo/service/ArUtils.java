package margo.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ArUtils {

    public static double[] listToArray(List<Double> list) {
        double[] arr = new double[list.size()];
        for (int i = 0; i < list.size(); i++) arr[i] = list.get(i);
        return arr;
    }

    /**
     * Вычисляет остатки AR: eps_t = G_t - c - sum_{i=1..p} phi[i-1] * G_{t-i}
     * Возвращает массив остатков длины N-p (t from p..N-1).
     */
    public static double[] calculateResidualsAR(List<Double> G, double[] phi, double c) {
        int N = G.size();
        int p = phi.length;
        if (N <= p) return new double[0];

        double[] residuals = new double[N - p];
        for (int t = p; t < N; t++) {
            double pred = c;
            // i from 1 to p -> phi[0] * G[t-1], phi[1] * G[t-2], ...
            for (int i = 0; i < p; i++) {
                double gLag = G.get(t - (i + 1));
                pred += phi[i] * gLag;
            }
            double eps = G.get(t) - pred;
            residuals[t - p] = eps;
        }
        return residuals;
    }

    public static double rss(double[] residuals) {
        double s = 0.0;
        for (double e : residuals) s += e * e;
        return s;
    }

    /** Считает константу AR модели: c = mean * (1 - sum(phi)) */
    public static double calculateConstant(double mean, double[] phi) {
        double sum = 0.0;
        for (double p : phi) sum += p;
        return mean * (1.0 - sum);
    }

    public static double calculateMiddleRow(List<Double> glucoseValue) {
        double sum = 0;
        for (double value : glucoseValue) {
            sum += value;
        }
        return sum / glucoseValue.size();
    }

    /**
     * Рассчитывает автоковариации γ_k для лагов от 0 до maxLag
     *
     * @param glucose временной ряд глюкозы
     * @param maxLag  максимальный лаг (порядок AR модели)
     * @return список γ_k длиной (maxLag + 1)
     */
    public static List<Double> calculateAutocovariances(List<Double> glucose, int maxLag) {
        double period = glucose.size();
        double mean = calculateMiddleRow(glucose);
        List<Double> autocovariances = new ArrayList<>();

        for (int i = 0; i <= maxLag; i++) {
            double sum = 0;
            for (int j = i; j < period; j++) {
                double Gt = glucose.get(j);
                double Gt_k = glucose.get(j - i);
                sum += (Gt - mean) * (Gt_k - mean);
            }
            autocovariances.add(sum / (period - i));
        }
        return autocovariances;
    }


}

