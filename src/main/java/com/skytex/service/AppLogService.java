package com.skytex.service;

import com.skytex.controller.AppLogsPageResponse;
import com.skytex.logging.AppLogEntry;
import com.skytex.logging.InMemoryAppLogStore;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class AppLogService {

    private final InMemoryAppLogStore store;

    public AppLogService(InMemoryAppLogStore store) {
        this.store = store;
    }

    public AppLogsPageResponse search(
            String level,
            LocalDate dateFrom,
            LocalDate dateTo,
            String search,
            int page,
            int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        List<AppLogEntry> filtered = store.snapshot().stream()
                .filter(entry -> matchesLevel(entry, level))
                .filter(entry -> matchesDateFrom(entry, dateFrom))
                .filter(entry -> matchesDateTo(entry, dateTo))
                .filter(entry -> matchesSearch(entry, search))
                .sorted(Comparator.comparing(AppLogEntry::getTimestamp).reversed())
                .toList();

        int totalElements = filtered.size();
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / safeSize);
        int fromIndex = Math.min(safePage * safeSize, totalElements);
        int toIndex = Math.min(fromIndex + safeSize, totalElements);

        List<AppLogEntry> pageContent = filtered.subList(fromIndex, toIndex);

        return new AppLogsPageResponse(pageContent, safePage, safeSize, totalElements, totalPages);
    }

    private boolean matchesLevel(AppLogEntry entry, String level) {
        if (!StringUtils.hasText(level)) {
            return true;
        }
        return entry.getLevel().equalsIgnoreCase(level.trim());
    }

    private boolean matchesDateFrom(AppLogEntry entry, LocalDate dateFrom) {
        if (dateFrom == null) {
            return true;
        }
        Instant from = dateFrom.atStartOfDay().toInstant(ZoneOffset.UTC);
        return !entry.getTimestamp().isBefore(from);
    }

    private boolean matchesDateTo(AppLogEntry entry, LocalDate dateTo) {
        if (dateTo == null) {
            return true;
        }
        Instant to = dateTo.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return entry.getTimestamp().isBefore(to);
    }

    private boolean matchesSearch(AppLogEntry entry, String search) {
        if (!StringUtils.hasText(search)) {
            return true;
        }
        String needle = search.trim().toLowerCase(Locale.ROOT);
        return containsIgnoreCase(entry.getMessage(), needle)
                || containsIgnoreCase(entry.getLogger(), needle);
    }

    private boolean containsIgnoreCase(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }
}
