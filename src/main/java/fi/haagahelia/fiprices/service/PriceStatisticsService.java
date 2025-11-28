package fi.haagahelia.fiprices.service;

import fi.haagahelia.fiprices.model.HourlyPrice;
import fi.haagahelia.fiprices.repository.HourlyPriceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;

@Service
public class PriceStatisticsService {

    private final HourlyPriceRepository repository;

    public PriceStatisticsService(HourlyPriceRepository repository) {
        this.repository = repository;
    }

    // Average for one day (08–24 hours)
    public double averageForDay(LocalDate date) {
        List<HourlyPrice> list = repository.findByDate(date);

        return list.stream()
                .filter(p -> p.getHour() >= 8 && p.getHour() < 24)
                .mapToDouble(HourlyPrice::getPriceCentsPerKwh)
                .average()
                .orElse(Double.NaN);
    }

    // Average for a monthly period
    public double averageForMonth(YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        return averageForRange(start, end);
    }

    // Average for a full year
    public double averageForYear(Year year) {
        LocalDate start = year.atDay(1);
        LocalDate end = year.atMonth(12).atEndOfMonth();
        return averageForRange(start, end);
    }

    // Reusable method to calculate averages between any date range
    public double averageForRange(LocalDate start, LocalDate end) {
        List<HourlyPrice> list = repository.findByDateBetweenOrderByDateAscHourAsc(start, end);

        return list.stream()
                .filter(p -> p.getHour() >= 9 && p.getHour() <= 22)
                .mapToDouble(HourlyPrice::getPriceCentsPerKwh)
                .average()
                .orElse(Double.NaN);
    }
}