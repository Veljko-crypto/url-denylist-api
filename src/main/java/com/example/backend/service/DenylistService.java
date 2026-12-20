package com.example.backend.service;

import com.example.backend.repository.DenylistRepository;
import com.example.backend.repository.AllowlistRepository;
import com.example.backend.model.AllowlistEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for handling the denylist operations.
 * It fetches URLs from an external upstream source, caches them locally,
 * and filters out URLs that are present in the allowlist.
 */
@Service
public class DenylistService {

    private static final String URL_SOURCE = "https://urlhaus.abuse.ch/downloads/text/";

    @Autowired
    private DenylistRepository denylistRepository;

    @Autowired
    private AllowlistRepository allowlistRepository;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * Returns a filtered list of denylist URLs.
     * <p>
     * The method fetches data from the upstream source, checks the "Last updated"
     * timestamp, refreshes the local cache if necessary, and excludes any URLs that
     * are present in the allowlist.
     *
     * @return a list of URLs not present in the allowlist
     */
    public List<String> getFilteredDenylist() {
        // Fetch raw data from the upstream source
        String rawData = restTemplate.getForObject(URL_SOURCE, String.class);

        // Extract the upstream "Last updated" timestamp (in UTC)
        assert rawData != null;
        ZonedDateTime upstreamUpdated = extractUpstreamUpdated(rawData);

        // Retrieve the last refresh time from the local DB and convert to CET (Europe/Belgrade)
        LocalDateTime localRefreshTime = denylistRepository.getLastRefreshTime();
        ZonedDateTime localRefreshZoned = (localRefreshTime != null)
                ? localRefreshTime.atZone(ZoneId.of("Europe/Belgrade"))
                : null;

        List<String> fetchedUrls;

        // Use cached data if it's fresh; otherwise, refresh the local cache
        if (localRefreshZoned != null && upstreamUpdated != null &&
                localRefreshZoned.isAfter(upstreamUpdated)) {
            fetchedUrls = denylistRepository.getDenylist();
        } else {
            // Parse raw data and filter out header lines
            fetchedUrls = Arrays.stream(rawData.split("\n"))
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .collect(Collectors.toList());
            // Refresh the local denylist cache
            denylistRepository.refreshDenylist(fetchedUrls);
        }

        // Retrieve allowlisted URLs from the allowlist repository
        List<String> allowlistedUrls = allowlistRepository.findAll().stream()
                .map(AllowlistEntry::getUrl)
                .toList();

        // Return only the URLs that are not in the allowlist
        return fetchedUrls.stream()
                .filter(url -> !allowlistedUrls.contains(url))
                .collect(Collectors.toList());
    }

    /**
     * Helper method to extract the "Last updated" timestamp from the raw data.
     * Assumes the timestamp is in the format "yyyy-MM-dd HH:mm:ss" and in UTC.
     *
     * @param rawData the raw text data from the upstream source
     * @return a ZonedDateTime representing the upstream update time, or null if parsing fails
     */
    private ZonedDateTime extractUpstreamUpdated(String rawData) {
        // Find the header line containing "Last updated:"
        String lastUpdatedLine = Arrays.stream(rawData.split("\n"))
                .filter(line -> line.contains("Last updated:"))
                .findFirst()
                .orElse(null);

        if (lastUpdatedLine == null) {
            System.err.println("Unable to find a Last updated line in the header.");
            return null;
        }

        // Use regex to capture the date and time portion
        Pattern pattern = Pattern.compile("Last updated:\\s*(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2})");
        Matcher matcher = pattern.matcher(lastUpdatedLine);
        if (matcher.find()) {
            String dateString = matcher.group(1);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime localDateTime = LocalDateTime.parse(dateString, formatter);
            // Convert parsed time to ZonedDateTime in UTC
            return localDateTime.atZone(ZoneOffset.UTC);
        } else {
            System.err.println("Unable to extract Last updated timestamp from the header.");
            return null;
        }
    }
}
