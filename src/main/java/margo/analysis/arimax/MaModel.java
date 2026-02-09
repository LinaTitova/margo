package margo.analysis.arimax;

import lombok.Data;
import org.apache.commons.math3.optim.nonlinear.scalar.GoalType;
import org.apache.commons.math3.optim.nonlinear.scalar.MultivariateFunctionMappingAdapter;
import org.apache.commons.math3.optim.nonlinear.scalar.ObjectiveFunction;
import org.apache.commons.math3.optim.nonlinear.scalar.noderiv.BOBYQAOptimizer;
import org.apache.commons.math3.optim.*;
import java.util.*;

@Data
public class MaModel {
    private final double mu;
    private final double[] theta;
    private final double sigma2;
    private final int q;

    // Прогноз X_{t+1} по последним q eps
    public double predict(double[] lastErrors) {
        double res = mu;
        for (int j = 0; j < theta.length; j++) {
            if (j < lastErrors.length)
                res += theta[j] * lastErrors[lastErrors.length - 1 - j]; // eps_t, eps_{t-1}, ...
        }
        return res;
    }

    // Рекурсивно вычисляет eps для входного ряда и (theta, mu)
    private static double[] errorsRecursive(double[] series, double mu, double[] theta) {
        int N = series.length;
        int q = theta.length;
        double[] eps = new double[N];
        for (int t = 0; t < N; t++) {
            double ma_part = 0;
            for (int j = 1; j <= q; j++) {
                if (t - j >= 0)
                    ma_part += theta[j-1] * eps[t-j];
            }
            eps[t] = series[t] - mu - ma_part;
        }
        return eps;
    }

    // Минус-лог-правдоподобие для MA(q) по θ, μ
    private static double negativeLogLikelihood(double[] series, double mu, double[] theta) {
        double[] eps = errorsRecursive(series, mu, theta);
        double sigma2 = Arrays.stream(eps).map(e -> e * e).sum() / series.length;
        if (Double.isNaN(sigma2) || sigma2 < 1e-8)
            return Double.POSITIVE_INFINITY;
        return 0.5 * series.length * (Math.log(2 * Math.PI * sigma2) + 1);
    }

    // fit: находит параметры MA(q) для серии
    public static MaModel fit(double[] series, int q) {
        int dim = 1 + q;
        double mean = Arrays.stream(series).average().orElse(0.0);
        double std = Math.sqrt(Arrays.stream(series).map(x -> (x - mean) * (x - mean)).sum() / series.length);

        // Начальное приближение: mu = среднее, theta = 0
        double[] start = new double[dim];
        start[0] = mean;
        for (int i = 1; i < dim; i++) start[i] = 0.0;

        // Ограничения для theta (например, -2 ... +2 достаточно для MA-коэффициентов)
        double[] lower = new double[dim];
        double[] upper = new double[dim];
        Arrays.fill(lower, -0.99); // theta ограничения
        Arrays.fill(upper, 0.99);
        lower[0] = mean - 3 * std;
        upper[0] = mean + 3 * std;

        // Обертка для адаптации параметров
        MultivariateFunctionMappingAdapter fun = new MultivariateFunctionMappingAdapter(
                point -> negativeLogLikelihood(series, point[0], Arrays.copyOfRange(point, 1, dim)),
                lower, upper);

        // Оптимизация BOBYQA
        int numInterpolationPoints = 2 * dim + 1;
        BOBYQAOptimizer optimizer = new BOBYQAOptimizer(numInterpolationPoints);
        PointValuePair result = optimizer.optimize(
                new MaxEval(5000),
                new InitialGuess(fun.boundedToUnbounded(start)),
                GoalType.MINIMIZE,
                new ObjectiveFunction(fun),
                SimpleBounds.unbounded(dim)
        );
        double[] optParams = fun.unboundedToBounded(result.getPoint());
        double muOpt = optParams[0];
        double[] thetaOpt = Arrays.copyOfRange(optParams, 1, dim);
        double sigma2Opt = Arrays.stream(errorsRecursive(series, muOpt, thetaOpt)).map(e -> e*e).sum() / series.length;
        return new MaModel(muOpt, thetaOpt, sigma2Opt, q);
    }
}