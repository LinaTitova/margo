package margo.service;

import lombok.RequiredArgsConstructor;
import margo.glucose.DirtyGlucoseData;
import margo.glucose.GlucoseDto;
import margo.glucose.GlucoseMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CleanData {
    private final GlucoseMapper mapper;

    public List<GlucoseDto> cleanEmptiness(List<DirtyGlucoseData> dataList) {
        List<GlucoseDto> cleanData = new ArrayList<>();

        if (dataList == null || dataList.isEmpty()) {
            return cleanData;
        }

        for (DirtyGlucoseData dirtyGlucoseData : dataList) {
            if (dirtyGlucoseData == null) {
                continue;
            }

            Double glucoseLevel = dirtyGlucoseData.getGlucoseLevel();
            if (glucoseLevel == null || glucoseLevel.isNaN() || glucoseLevel.isInfinite()) {
                continue;
            }

            cleanData.add(mapper.map(dirtyGlucoseData));
        }

        cleanData.sort((first, second) -> {
            if (first.getTimestamp() == null && second.getTimestamp() == null) {
                return 0;
            }
            if (first.getTimestamp() == null) {
                return -1;
            }
            if (second.getTimestamp() == null) {
                return 1;
            }
            return first.getTimestamp().compareTo(second.getTimestamp());
        });

        return cleanData;
    }
}
