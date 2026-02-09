package margo.Signaflo;

import com.fasterxml.jackson.databind.ObjectMapper;
import margo.glucose.DirtyGlucoseData;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GlucoseDataConverter {
    public static List<SignafloGlucoseData> toSignaflo(List<DirtyGlucoseData> raw) {
        return raw.stream()
                .map(d -> new SignafloGlucoseData(
                        d.getGlucoseLevel(),
                        d.getTimestamp() // ZonedDateTime можно сделать позже
                ))
                .collect(Collectors.toList());
    }

    public static List<Double> toNumericSeries(List<DirtyGlucoseData> raw) {
        return raw.stream()
                .map(DirtyGlucoseData::getGlucoseLevel)
                .collect(Collectors.toList());
    }

}
