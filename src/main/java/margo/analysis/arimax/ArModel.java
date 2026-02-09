package margo.analysis.arimax;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import margo.glucose.GlucoseDto;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class ArModel {
    private List<Double> phi;   // AR коэффициенты
    private Double constant;

    public double predict(List<GlucoseDto> recentValues) {
        double result = constant;
        for (int i = 0; i < phi.size(); i++) {
            result += phi.get(i) * recentValues.get(i).getGlucoseLevel();
        }
        return result;
    }

    /**
     * Разность временного ряда порядка d
     *
     * @param series исходный ряд
     * @param d      порядок дифференцирования (обычно 1)
     * @return дифференцированный ряд
     */
    public static List<Double> difference(List<Double> series, int d) {
        List<Double> result = new ArrayList<>();
        for (int t = d; t < series.size(); t++) {
            result.add(series.get(t) - series.get(t - d));
        }
        return result;
    }
}
