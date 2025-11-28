package fi.haagahelia.fiprices.controller;

import fi.haagahelia.fiprices.service.EntsoeImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

/**
 * Admin-only endpoints for managing and importing price data.
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final EntsoeImportService entsoeImportService;

    public AdminController(EntsoeImportService entsoeImportService) {
        this.entsoeImportService = entsoeImportService;
    }

    /**
     * Trigger import for a specific year and month.
     * Example: POST /api/admin/import/2025/11
     */
    @PostMapping("/import/{year}/{month}")
    public ResponseEntity<String> importMonth(
            @PathVariable int year,
            @PathVariable int month
    ) {
        YearMonth ym = YearMonth.of(year, month);
        entsoeImportService.importMonth(ym);
        return ResponseEntity.ok("Import triggered for " + ym);
    }

    /**
     * Trigger import for the last N years (month by month).
     * Example: POST /api/admin/import-last-years/5
     */
    @PostMapping("/import-last-years/{years}")
    public ResponseEntity<String> importLastYears(
            @PathVariable int years
    ) {
        entsoeImportService.importLastYears(years);
        return ResponseEntity.ok("Import for last " + years + " years has been triggered.");
    }
}