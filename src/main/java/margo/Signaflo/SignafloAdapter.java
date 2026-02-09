package margo.Signaflo;


import com.fasterxml.jackson.databind.ObjectMapper;
import margo.glucose.DirtyGlucoseData;
import margo.glucose.GlucoseJsonReader;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SignafloAdapter {
    public static void main(String[] args) throws IOException {
        // читаем JSON
        List<DirtyGlucoseData> rawData =
                GlucoseJsonReader.read("src/main/resources/glucise.json");

        // конвертируем в список значений для AR
        List<Double> numericSeries =
                GlucoseDataConverter.toNumericSeries(rawData);

        // допустим, у нас есть прогноз
       List<Double> prediction = numericSeries.subList(0, 1); // простой пример

        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("series", numericSeries);
        jsonMap.put("prediction", prediction);

        ObjectMapper mapper = new ObjectMapper();
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File("result_1.json"), jsonMap);

        System.out.println("JSON создан, точек: " + numericSeries.size());
    }
}
