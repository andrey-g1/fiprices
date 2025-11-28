package fi.haagahelia.fiprices.repository;

import fi.haagahelia.fiprices.model.HourlyPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface HourlyPriceRepository extends JpaRepository<HourlyPrice, Long> {

    // All hours for a specific day
    List<HourlyPrice> findByDate(LocalDate date);

    // All hours between two dates, sorted by date then hour
    List<HourlyPrice> findByDateBetweenOrderByDateAscHourAsc(
            LocalDate start,
            LocalDate end
    );
}