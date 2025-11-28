package fi.haagahelia.fiprices.data;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Random;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import fi.haagahelia.fiprices.model.HourlyPrice;
import fi.haagahelia.fiprices.repository.HourlyPriceRepository;
import fi.haagahelia.fiprices.service.PriceStatisticsService;

/**
 * Simple data loader that inserts some fake hourly prices into H2
 * on startup. This is ONLY for development/testing.
 */
@Component
@Profile("dev")
public class TestDataLoader implements CommandLineRunner {

    private final HourlyPriceRepository repository;
    private final PriceStatisticsService statisticsService;
    private final Random random = new Random();

    public TestDataLoader(HourlyPriceRepository repository,
                          PriceStatisticsService statisticsService) {
        this.repository = repository;
        this.statisticsService = statisticsService;
    }

    @Override
    public void run(String... args) {
        // 1. Remove any old data
        repository.deleteAll();

        LocalDate today = LocalDate.now();

        // 2. Insert data for the entire current month
        YearMonth month = YearMonth.from(today);
        int daysInMonth = month.lengthOfMonth();

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = month.atDay(day);

            // Insert 24 hours for this date
            for (int hour = 0; hour < 24; hour++) {
                double base = 10.0;
                double variation = random.nextDouble() * 6 - 3; // random -3..+3
                double price = base + variation;

                repository.save(new HourlyPrice(date, hour, price));
            }
        }

        System.out.println("TestDataLoader (dev): inserted fake hourly prices for month " + month);

        // 3. Calculate and print some statistics so we see that it works
        double todayAvg = statisticsService.averageForDay(today);
        System.out.println("Average for today (" + today + ") 8–24: " + todayAvg + " c/kWh");

        YearMonth currentMonth = YearMonth.from(today);
        double monthAvg = statisticsService.averageForMonth(currentMonth);
        System.out.println("Average for month " + currentMonth + " (8–24): " + monthAvg + " c/kWh");
    }
}