package margo.service;

import lombok.RequiredArgsConstructor;
import margo.analysis.arimax.ArModel;
import margo.glucose.DirtyGlucoseData;
import margo.glucose.GlucoseDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DataService {

    private final CleanData cleanData;
    /**
     * Возвращает коэффициенты phi, sigma^2 и постоянную составляющую.
     */
    public ArEstimator.ArModelEstimate estimateArParameters(List<DirtyGlucoseData> rawData, int order) {
        List<Double> series = prepareCleanSeries(rawData);
        validateSeries(series, order);
        return ArEstimator.estimate(series, order);
    }

    private List<Double> prepareCleanSeries(List<DirtyGlucoseData> rawData) {
        List<GlucoseDto> cleaned = cleanData.cleanEmptiness(rawData);
        List<Double> values = new ArrayList<>(cleaned.size());
        for (GlucoseDto dto : cleaned) {
            if (dto.getGlucoseLevel() != null) {
                values.add(dto.getGlucoseLevel());
            }
        }
        return values;
    }

    private void validateSeries(List<Double> series, int order) {
        Objects.requireNonNull(series, "series must not be null");

        if (order < 1) {
            throw new IllegalArgumentException("AR order must be >= 1");
        }
        if (series.size() <= order) {
            throw new IllegalArgumentException("time series must be longer than AR order");
        }
        for (Double value : series) {
            if (value == null || value.isNaN() || value.isInfinite()) {
                throw new IllegalArgumentException("time series contains invalid values");
            }
        }
    }
}
