package com.org.software.reporting;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Normalizes, validates and optimizes read-only dashboard queries before they are
 * executed by PostgreSQL.
 *
 * <p>The optimizer removes comments outside string literals, collapses
 * unnecessary whitespace, rejects multi-statement or data-modifying input,
 * strips trailing statement terminators and can apply a row limit. Compact,
 * bounded read-only queries work predictably with the dashboard indexes defined
 * in {@code V4__dashboard_query_indexes.sql}.</p>
 */
@Service
public class DashboardQueryOptimizer {

    public static final int DEFAULT_MAX_ROWS = 1_000;

    private static final Set<String> FORBIDDEN_KEYWORDS = Set.of(
            "INSERT", "UPDATE", "DELETE", "MERGE", "UPSERT",
            "DROP", "ALTER", "CREATE", "TRUNCATE", "RENAME",
            "GRANT", "REVOKE", "CALL", "EXECUTE", "DO", "COPY",
            "VACUUM", "ANALYZE", "LOCK", "SET", "RESET", "INTO",
            "ATTACH", "DETACH", "PRAGMA"
    );

    private static final Pattern WORD_PATTERN = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final Pattern LIMIT_PATTERN = Pattern.compile("(?i)\\b(LIMIT|FETCH)\\b");

    /**
     * Optimizes a read-only query without adding an implicit row limit.
     */
    public String optimizeQuery(String originalQuery) {
        return optimizeQuery(originalQuery, 0);
    }

    /**
     * Optimizes a read-only query and appends {@code LIMIT maxRows} when the
     * query does not already limit its result set.
     *
     * @param originalQuery SQL query to optimize
     * @param maxRows       positive row limit, or {@code 0} to leave the result set unbounded
     * @return normalized and validated SQL query
     */
    public String optimizeQuery(String originalQuery, int maxRows) {
        if (originalQuery == null || originalQuery.isBlank()) {
            throw new IllegalArgumentException("Dashboard query must not be null or blank");
        }
        if (maxRows < 0) {
            throw new IllegalArgumentException("maxRows must not be negative");
        }

        String query = stripTrailingSemicolons(stripComments(originalQuery).trim());
        if (query.isEmpty()) {
            throw new IllegalArgumentException("Dashboard query must contain a SQL statement");
        }

        String masked = maskStringLiterals(query);
        if (masked.indexOf(';') >= 0) {
            throw new IllegalArgumentException("Dashboard query must contain a single SQL statement");
        }

        Matcher words = WORD_PATTERN.matcher(masked);
        if (!words.find()) {
            throw new IllegalArgumentException("Dashboard query must start with SELECT or WITH");
        }
        String firstKeyword = words.group().toUpperCase(Locale.ROOT);
        if (!"SELECT".equals(firstKeyword) && !"WITH".equals(firstKeyword)) {
            throw new IllegalArgumentException("Dashboard query must be read-only (SELECT or WITH)");
        }
        while (words.find()) {
            String keyword = words.group().toUpperCase(Locale.ROOT);
            if (FORBIDDEN_KEYWORDS.contains(keyword)) {
                throw new IllegalArgumentException(
                        "Dashboard query contains a forbidden write keyword: " + keyword);
            }
        }

        String optimized = collapseWhitespaceOutsideLiterals(query);
        if (maxRows > 0 && !LIMIT_PATTERN.matcher(masked).find()) {
            optimized = optimized + " LIMIT " + maxRows;
        }
        return optimized;
    }

    private static String stripComments(String sql) {
        StringBuilder result = new StringBuilder(sql.length());
        int index = 0;
        int length = sql.length();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;

        while (index < length) {
            char current = sql.charAt(index);

            if (inSingleQuote) {
                result.append(current);
                if (current == '\'') {
                    if (index + 1 < length && sql.charAt(index + 1) == '\'') {
                        result.append('\'');
                        index += 2;
                        continue;
                    }
                    inSingleQuote = false;
                }
                index++;
                continue;
            }

            if (inDoubleQuote) {
                result.append(current);
                if (current == '"') {
                    if (index + 1 < length && sql.charAt(index + 1) == '"') {
                        result.append('"');
                        index += 2;
                        continue;
                    }
                    inDoubleQuote = false;
                }
                index++;
                continue;
            }

            if (current == '\'') {
                inSingleQuote = true;
                result.append(current);
                index++;
                continue;
            }
            if (current == '"') {
                inDoubleQuote = true;
                result.append(current);
                index++;
                continue;
            }

            if (current == '-' && index + 1 < length && sql.charAt(index + 1) == '-') {
                index += 2;
                while (index < length && sql.charAt(index) != '\n' && sql.charAt(index) != '\r') {
                    index++;
                }
                result.append(' ');
                continue;
            }

            if (current == '/' && index + 1 < length && sql.charAt(index + 1) == '*') {
                int depth = 1;
                index += 2;
                while (index < length && depth > 0) {
                    if (sql.charAt(index) == '/' && index + 1 < length
                            && sql.charAt(index + 1) == '*') {
                        depth++;
                        index += 2;
                    } else if (sql.charAt(index) == '*' && index + 1 < length
                            && sql.charAt(index + 1) == '/') {
                        depth--;
                        index += 2;
                    } else {
                        index++;
                    }
                }
                if (depth != 0) {
                    throw new IllegalArgumentException("Unterminated block comment in dashboard query");
                }
                result.append(' ');
                continue;
            }

            result.append(current);
            index++;
        }

        if (inSingleQuote || inDoubleQuote) {
            throw new IllegalArgumentException("Unterminated string literal in dashboard query");
        }
        return result.toString();
    }

    private static String stripTrailingSemicolons(String query) {
        int end = query.length();
        while (end > 0 && (Character.isWhitespace(query.charAt(end - 1))
                || query.charAt(end - 1) == ';')) {
            end--;
        }
        return query.substring(0, end);
    }

    private static String maskStringLiterals(String sql) {
        StringBuilder masked = new StringBuilder(sql.length());
        int index = 0;
        int length = sql.length();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;

        while (index < length) {
            char current = sql.charAt(index);
            if (inSingleQuote) {
                if (current == '\'') {
                    if (index + 1 < length && sql.charAt(index + 1) == '\'') {
                        masked.append("  ");
                        index += 2;
                        continue;
                    }
                    inSingleQuote = false;
                    masked.append(current);
                    index++;
                    continue;
                }
                masked.append(' ');
                index++;
                continue;
            }
            if (inDoubleQuote) {
                if (current == '"') {
                    if (index + 1 < length && sql.charAt(index + 1) == '"') {
                        masked.append("  ");
                        index += 2;
                        continue;
                    }
                    inDoubleQuote = false;
                    masked.append(current);
                    index++;
                    continue;
                }
                masked.append(' ');
                index++;
                continue;
            }
            if (current == '\'') {
                inSingleQuote = true;
                masked.append(current);
                index++;
                continue;
            }
            if (current == '"') {
                inDoubleQuote = true;
                masked.append(current);
                index++;
                continue;
            }
            masked.append(current);
            index++;
        }
        return masked.toString();
    }

    private static String collapseWhitespaceOutsideLiterals(String sql) {
        StringBuilder result = new StringBuilder(sql.length());
        int index = 0;
        int length = sql.length();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean pendingSpace = false;

        while (index < length) {
            char current = sql.charAt(index);

            if (inSingleQuote) {
                result.append(current);
                if (current == '\'') {
                    if (index + 1 < length && sql.charAt(index + 1) == '\'') {
                        result.append('\'');
                        index += 2;
                        continue;
                    }
                    inSingleQuote = false;
                }
                index++;
                continue;
            }

            if (inDoubleQuote) {
                result.append(current);
                if (current == '"') {
                    if (index + 1 < length && sql.charAt(index + 1) == '"') {
                        result.append('"');
                        index += 2;
                        continue;
                    }
                    inDoubleQuote = false;
                }
                index++;
                continue;
            }

            if (Character.isWhitespace(current)) {
                if (result.length() > 0) {
                    pendingSpace = true;
                }
                index++;
                continue;
            }

            if (pendingSpace) {
                result.append(' ');
                pendingSpace = false;
            }
            if (current == '\'') {
                inSingleQuote = true;
            } else if (current == '"') {
                inDoubleQuote = true;
            }
            result.append(current);
            index++;
        }
        return result.toString();
    }
}
