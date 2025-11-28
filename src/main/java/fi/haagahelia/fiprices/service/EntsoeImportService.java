package fi.haagahelia.fiprices.service;

import java.time.YearMonth;

/**
 * Service responsible for importing real hourly electricity prices
 * from the ENTSO-E Transparency Platform into our local database.
 */
public interface EntsoeImportService {

    /**
     * Imports prices for the given month (all days, all hours).
     */
    void importMonth(YearMonth month);

    /**
     * Imports prices for all months in the last given number of years.
     * For example, years=5 will loop from (now - 5 years) up to the current month.
     */
    void importLastYears(int years);
}