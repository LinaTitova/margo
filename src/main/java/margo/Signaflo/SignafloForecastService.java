package margo.Signaflo;
import com.github.signaflo.timeseries.TimeSeries;
import com.github.signaflo.timeseries.model.arima.Arima;
import com.github.signaflo.timeseries.model.arima.ArimaOrder;

import java.util.List;

public class SignafloForecastService {

    /**
     * Конвертация в TimeSeries, Signaflo 0.4 НЕ УМЕЕТ в timestamp
     */
    private TimeSeries toTimeSeries(List<SignafloGlucoseData> list) {
        double[] values = list.stream()
                .mapToDouble(SignafloGlucoseData::getGlucoseLevel)
                .toArray();

        return TimeSeries.from(values);
    }

    /**
     * Прогноз ARIMA(p,d,q)
     */
    public double[] forecast(List<SignafloGlucoseData> data,
                             int p, int d, int q,
                             int horizon) {

        TimeSeries ts = toTimeSeries(data);
        ArimaOrder order = ArimaOrder.order(p, d, q);
        Arima model = Arima.model(ts, order);

        return model.forecast(horizon)
                .pointEstimates()
                .asArray();
    }

    /**
     * Прогноз AR(p)
     */
    public double[] forecastAR(List<SignafloGlucoseData> data,
                               int p,
                               int horizon) {
        return forecast(data, p, 0, 0, horizon);
    }
}
