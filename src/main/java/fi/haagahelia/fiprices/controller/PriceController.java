package fi.haagahelia.fiprices.controller;

import fi.haagahelia.fiprices.dto.DailyAverageDto;
import fi.haagahelia.fiprices.dto.MonthlyAverageDto;
import fi.haagahelia.fiprices.model.HourlyPrice;
import fi.haagahelia.fiprices.repository.HourlyPriceRepository;
import fi.haagahelia.fiprices.service.PriceStatisticsService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/prices")
@CrossOrigin(origins = "*")
public class PriceController {

    private final HourlyPriceRepository repo;
    private final PriceStatisticsService statisticsService;

    public PriceController(HourlyPriceRepository repo,
                           PriceStatisticsService statisticsService) {
        this.repo = repo;
        this.statisticsService = statisticsService;
    }

    // GET all hourly prices (all months, all years)
    @GetMapping("/all")
    public List<HourlyPrice> getAllPrices() {
        return repo.findAll();
    }

    // GET hourly prices for a full month
    @GetMapping("/month/{year}/{month}")
    public List<HourlyPrice> getPricesForMonth(
            @PathVariable int year,
            @PathVariable int month
    ) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        return repo.findByDateBetweenOrderByDateAscHourAsc(start, end);
    }

    // Monthly average (uses PriceStatisticsService)
    @GetMapping("/month/{year}/{month}/average")
    public MonthlyAverageDto getAverageForMonth(
            @PathVariable int year,
            @PathVariable int month
    ) {
        YearMonth ym = YearMonth.of(year, month);
        double avg = statisticsService.averageForMonth(ym);
        return new MonthlyAverageDto(year, month, avg);
    }

    // Daily average (uses PriceStatisticsService)
    @GetMapping("/day/{year}/{month}/{day}/average")
    public DailyAverageDto getAverageForDay(
            @PathVariable int year,
            @PathVariable int month,
            @PathVariable int day
    ) {
        LocalDate date = LocalDate.of(year, month, day);
        double avg = statisticsService.averageForDay(date);
        return new DailyAverageDto(year, month, day, avg);
    }

    // GET hourly prices for an arbitrary date range, optional hour filter
    // Example:
    //   /api/prices/range?start=2020-11-01&end=2025-11-30&minHour=8&maxHour=23
    @GetMapping("/range")
    public List<HourlyPrice> getPricesForRange(
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(required = false) Integer minHour,
            @RequestParam(required = false) Integer maxHour
    ) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);

        List<HourlyPrice> all = repo.findByDateBetweenOrderByDateAscHourAsc(startDate, endDate);

        // If no hour filter specified, return everything
        if (minHour == null && maxHour == null) {
            return all;
        }

        int from = (minHour != null) ? minHour : 0;
        int to = (maxHour != null) ? maxHour : 23;

        return all.stream()
                .filter(p -> p.getHour() >= from && p.getHour() <= to)
                .toList();
    }
}