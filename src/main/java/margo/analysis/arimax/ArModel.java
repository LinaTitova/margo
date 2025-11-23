package margo.analysis.arimax;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import margo.glucose.DirtyGlucoseData;
import margo.glucose.GlucoseDto;
import margo.glucose.GlucoseMapper;
import margo.service.ArEstimator;
import margo.service.CleanData;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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
}

class FF {
    public static void main(String[] args) {
        List<DirtyGlucoseData> rawData = Arrays.asList(
                DirtyGlucoseData.builder().glucoseLevel(5.4).timestamp(LocalDateTime.parse("2024-01-01T00:00:00")).build(),
                DirtyGlucoseData.builder().glucoseLevel(4.6).timestamp(LocalDateTime.parse("2024-01-01T01:00:00")).build(),
                DirtyGlucoseData.builder().glucoseLevel(6.9).timestamp(LocalDateTime.parse("2024-01-01T02:00:00")).build(),
                DirtyGlucoseData.builder().glucoseLevel(7.1).timestamp(LocalDateTime.parse("2024-01-01T03:00:00")).build(),
                DirtyGlucoseData.builder().glucoseLevel(7.8).timestamp(LocalDateTime.parse("2024-01-01T04:00:00")).build(),
                DirtyGlucoseData.builder().glucoseLevel(8.7).timestamp(LocalDateTime.parse("2024-01-01T05:00:00")).build(),
                DirtyGlucoseData.builder().glucoseLevel(8.9).timestamp(LocalDateTime.parse("2024-01-01T06:00:00")).build(),
                DirtyGlucoseData.builder().glucoseLevel(8.0).timestamp(LocalDateTime.parse("2024-01-01T07:00:00")).build(),
                DirtyGlucoseData.builder().glucoseLevel(9.8).timestamp(LocalDateTime.parse("2024-01-01T08:00:00")).build(),
                DirtyGlucoseData.builder().glucoseLevel(10.6).timestamp(LocalDateTime.parse("2024-01-01T09:00:00")).build()
        );

        CleanData cleaner = new CleanData(new GlucoseMapper());
        List<GlucoseDto> cleaned = cleaner.cleanEmptiness(rawData);

        List<Double> glucoseSeries = cleaned.stream()
                .map(GlucoseDto::getGlucoseLevel)
                .collect(Collectors.toList());

        int order = rawData.size() -1;
        ArEstimator.ArModelEstimate estimate = ArEstimator.estimate(glucoseSeries, order);

        ArModel model = ArModel.builder()
                .phi(Arrays.stream(estimate.phi).boxed().collect(Collectors.toList()))
                .constant(estimate.constant)
                .build();

        List<GlucoseDto> recentValues = new ArrayList<>(cleaned.subList(cleaned.size() - order, cleaned.size()));
        double prediction = model.predict(recentValues);

        System.out.println("AR coefficients (phi): " + model.getPhi());
        System.out.println("Constant term: " + model.getConstant());
        System.out.println("Predicted next glucose level: " + prediction);
    }
}