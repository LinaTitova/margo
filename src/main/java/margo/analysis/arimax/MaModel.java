package margo.analysis.arimax;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import margo.glucose.GlucoseDto;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class MaModel {
    private static List<Double> theta; // MA коэффициенты

    public static double calculateMaModel(List<GlucoseDto> glucoseDto) {
        double result = 0;
        for (int i = 0; i < theta.size(); i++) {
            result += theta.get(i) * glucoseDto.get(i).getGlucoseLevel();
        }
        return result;
    }

    private static List<Double> calculateTheta(List<GlucoseDto> glucose) {
        return null;
    }
}