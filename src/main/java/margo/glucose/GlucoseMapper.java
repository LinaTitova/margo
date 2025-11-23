package margo.glucose;

import org.springframework.stereotype.Service;

@Service
public class GlucoseMapper {
    public GlucoseDto map(DirtyGlucoseData glucoseData) {
        return new GlucoseDto(glucoseData.getGlucoseLevel(),
                glucoseData.getTimestamp());
    }
}
