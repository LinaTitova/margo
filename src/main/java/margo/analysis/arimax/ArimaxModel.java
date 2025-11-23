package margo.analysis.arimax;

import lombok.Builder;
import margo.glucose.GlucoseDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Builder
public class ArimaxModel {
    /* ToDo
     * Параметры: временной ряд - List<GlucoseDto> (время - уровень )
     * Доп компоненты: рассчитываем погрешность ( метод наименьших  квадратов)
     *  Нужно атк то 3 суммы, пока имеем 2 ибо без регрессионной модели
     * */
    private final List<GlucoseDto> glucoseSeries;

    private final List<Double> beta;  // экзогенные факторы

}
