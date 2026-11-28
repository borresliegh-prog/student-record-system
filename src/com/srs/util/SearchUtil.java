package com.srs.util;

/**
 * YouTube / IDE-style fuzzy matcher supporting both substring and
 * non-contiguous character subsequence matching (e.g., "am" -> "Althea Marie", "261" -> "2026-1001").
 */
public final class SearchUtil {
    private SearchUtil() {
    }

    public static boolean matchesFuzzy(String rawQuery, String... candidates) {
        if (rawQuery == null || rawQuery.trim().isEmpty()) {
            return true;
        }
        String query = rawQuery.trim().toLowerCase().replaceAll("\\s+", "");
        if (query.isEmpty()) {
            return true;
        }
        for (String candidate : candidates) {
            if (candidate == null) continue;
            String text = candidate.toLowerCase();
            if (text.contains(rawQuery.trim().toLowerCase()) || isSubsequence(query, text.replaceAll("\\s+", ""))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSubsequence(String query, String target) {
        int qi = 0;
        for (int ti = 0; ti < target.length() && qi < query.length(); ti++) {
            if (query.charAt(qi) == target.charAt(ti)) {
                qi++;
            }
        }
        return qi == query.length();
    }
}
