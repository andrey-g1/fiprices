package fi.haagahelia.fiprices.service;

import fi.haagahelia.fiprices.model.HourlyPrice;
import fi.haagahelia.fiprices.repository.HourlyPriceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Implementation of EntsoeImportService using Spring WebClient.
 *
 * - Reads API token from configuration
 * - Builds periodStart/periodEnd for a whole month
 * - Calls ENTSO-E API with required parameters
 * - Parses XML into HourlyPrice entities and saves them
 */
@Service
public class EntsoeImportServiceImpl implements EntsoeImportService {

    private static final String FINLAND_DOMAIN = "10YFI-1--------U";
    private static final DateTimeFormatter ENTSOE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
    private static final ZoneId HELSINKI_ZONE = ZoneId.of("Europe/Helsinki");

    private final WebClient webClient;
    private final HourlyPriceRepository repository;

    @Value("${entsoe.api-token:CHANGE_ME}")
    private String apiToken;

    public EntsoeImportServiceImpl(HourlyPriceRepository repository,
                                   WebClient.Builder webClientBuilder) {
        this.repository = repository;
        this.webClient = webClientBuilder
                .baseUrl("https://web-api.tp.entsoe.eu")
                .build();
    }

    @Override
    public void importMonth(YearMonth month) {
        if ("CHANGE_ME".equals(apiToken)) {
            System.out.println("EntsoeImportService: API token is not configured, aborting import.");
            return;
        }

        LocalDate firstDay = month.atDay(1);
        LocalDate lastDay = month.atEndOfMonth();

        String periodStart = firstDay.atTime(0, 0).format(ENTSOE_FORMAT); // yyyyMMdd0000
        String periodEnd = lastDay.atTime(23, 0).format(ENTSOE_FORMAT); // yyyyMMdd2300

        System.out.println("EntsoeImportService: importing month " + month +
                " with periodStart=" + periodStart + ", periodEnd=" + periodEnd);

        try {
            String xmlResponse = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api")
                            .queryParam("securityToken", apiToken)
                            .queryParam("documentType", "A44") // Day-ahead prices
                            .queryParam("in_Domain", FINLAND_DOMAIN)
                            .queryParam("out_Domain", FINLAND_DOMAIN)
                            .queryParam("periodStart", periodStart)
                            .queryParam("periodEnd", periodEnd)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (xmlResponse != null) {
                List<HourlyPrice> prices = parseAndMapPrices(xmlResponse);
                if (prices.isEmpty()) {
                    System.out.println("EntsoeImportService: no prices parsed for " + month);
                } else {
                    // Optional: clean old data for this month to avoid duplicates
                    // repository.deleteAll(...)

                    repository.saveAll(prices);
                    System.out.println("EntsoeImportService: saved " + prices.size()
                            + " hourly prices for " + month);
                }
            } else {
                System.out.println("EntsoeImportService: received null response for " + month);
            }

        } catch (Exception e) {
            System.out.println("EntsoeImportService: error calling ENTSO-E API for " + month +
                    ": " + e.getMessage());
        }
    }

    @Override
    public void importLastYears(int years) {
        if (years <= 0) {
            System.out.println("EntsoeImportService: years must be > 0");
            return;
        }

        YearMonth current = YearMonth.now();
        YearMonth start = current.minusYears(years);

        System.out.println("EntsoeImportService: importing last " + years +
                " years of data, from " + start + " to " + current);

        YearMonth ym = start;
        while (!ym.isAfter(current)) {
            importMonth(ym);
            ym = ym.plusMonths(1);
        }
    }

    /**
     * Parse ENTSO-E A44 XML into a list of HourlyPrice entities.
     * Based on the standard structure with TimeSeries/Period/Point.
     */
    private List<HourlyPrice> parseAndMapPrices(String xml) throws Exception {
        List<HourlyPrice> result = new ArrayList<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();

        Document doc = builder.parse(new InputSource(new StringReader(xml)));
        Element root = doc.getDocumentElement();

        // Loop over TimeSeries elements
        NodeList timeSeriesNodes = root.getChildNodes();
        for (int i = 0; i < timeSeriesNodes.getLength(); i++) {
            Node tsNode = timeSeriesNodes.item(i);
            if (!isElementNamed(tsNode, "TimeSeries"))
                continue;

            Element timeSeriesElem = (Element) tsNode;

            // Inside each TimeSeries, there are Period elements
            NodeList tsChildren = timeSeriesElem.getChildNodes();
            for (int j = 0; j < tsChildren.getLength(); j++) {
                Node periodNode = tsChildren.item(j);
                if (!isElementNamed(periodNode, "Period"))
                    continue;

                Element periodElem = (Element) periodNode;

                // Find the start time inside <timeInterval><start>...</start>
                ZonedDateTime startTimeUtc = null;

                NodeList periodChildren = periodElem.getChildNodes();
                for (int k = 0; k < periodChildren.getLength(); k++) {
                    Node child = periodChildren.item(k);
                    if (isElementNamed(child, "timeInterval")) {
                        Element timeIntervalElem = (Element) child;
                        NodeList tiChildren = timeIntervalElem.getChildNodes();
                        for (int t = 0; t < tiChildren.getLength(); t++) {
                            Node tiChild = tiChildren.item(t);
                            if (isElementNamed(tiChild, "start")) {
                                String text = tiChild.getTextContent().trim();
                                // Example: 2025-01-01T00:00Z or with offset
                                Instant instant = java.time.OffsetDateTime.parse(text).toInstant();
                                startTimeUtc = instant.atZone(ZoneOffset.UTC);
                            }

                        }
                    }
                }

                if (startTimeUtc == null) {
                    // No start time -> can't map points
                    continue;
                }

                // Now loop Points – each Point has <position> and <price.amount>
                for (int k = 0; k < periodChildren.getLength(); k++) {
                    Node child = periodChildren.item(k);
                    if (!isElementNamed(child, "Point"))
                        continue;

                    Element pointElem = (Element) child;
                    Integer position = null;
                    Double priceEurPerMWh = null;

                    NodeList pointChildren = pointElem.getChildNodes();
                    for (int p = 0; p < pointChildren.getLength(); p++) {
                        Node pc = pointChildren.item(p);

                        if (isElementNamed(pc, "position")) {
                            String text = pc.getTextContent().trim();
                            position = Integer.parseInt(text); // 1..24
                        } else if (isElementNamed(pc, "price.amount")) {
                            String text = pc.getTextContent().trim();
                            priceEurPerMWh = Double.parseDouble(text);
                        }
                    }

                    if (position == null || priceEurPerMWh == null) {
                        continue;
                    }

                    // position 1 => startTime, 2 => +1h, ...
                    ZonedDateTime utcTime = startTimeUtc.plusHours(position - 1L);
                    ZonedDateTime localTime = utcTime.withZoneSameInstant(HELSINKI_ZONE);

                    LocalDate date = localTime.toLocalDate();
                    int hourOfDay = localTime.getHour();

                    // Convert EUR/MWh -> cents/kWh: 1 EUR/MWh = 0.1 c/kWh, then apply 1.255 factor
                    double priceCentsPerKwh = priceEurPerMWh * 0.1 * 1.255;

                    HourlyPrice hp = new HourlyPrice(date, hourOfDay, priceCentsPerKwh);
                    result.add(hp);
                }
            }
        }

        return result;
    }

    /**
     * Helper: true if node is an Element and its local name or tag name ends with
     * the given name
     * (ignores XML namespaces like {urn:...}TimeSeries).
     */
    private boolean isElementNamed(Node node, String localName) {
        if (!(node instanceof Element))
            return false;
        Element e = (Element) node;

        String ln = e.getLocalName();
        if (ln != null) {
            return ln.equals(localName);
        }

        String tag = e.getTagName();
        return tag != null && tag.endsWith(localName);
    }
}