package com.org.software.reporting;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DashboardQueryOptimizerTest {

    private final DashboardQueryOptimizer optimizer = new DashboardQueryOptimizer();

    @Test
    void normalizesWhitespaceAndStripsCommentsOutsideLiterals() {
        String query = """
                -- dashboard metrics
                SELECT   COUNT(*)   AS total,
                         'در  حال' AS label
                /* trailing explanation */
                FROM software   WHERE is_active = TRUE;
                """;

        String optimized = optimizer.optimizeQuery(query);

        assertThat(optimized).isEqualTo(
                "SELECT COUNT(*) AS total, 'در  حال' AS label FROM software WHERE is_active = TRUE");
    }

    @Test
    void keepsCommentMarkersAndSemicolonsInsideStringLiterals() {
        String optimized = optimizer.optimizeQuery(
                "SELECT '-- not a comment' AS marker, 'a;b' AS value FROM software");

        assertThat(optimized).isEqualTo(
                "SELECT '-- not a comment' AS marker, 'a;b' AS value FROM software");
    }

    @Test
    void acceptsWithQueries() {
        String optimized = optimizer.optimizeQuery(
                "WITH active AS (SELECT id FROM software WHERE is_active = TRUE) SELECT COUNT(*) FROM active");

        assertThat(optimized).startsWith("WITH active AS")
                .endsWith("SELECT COUNT(*) FROM active");
    }

    @Test
    void appendsLimitWhenRequestedAndQueryHasNoLimit() {
        String optimized = optimizer.optimizeQuery(
                "SELECT id FROM software ORDER BY created_date DESC", 25);

        assertThat(optimized).endsWith(" LIMIT 25");
    }

    @Test
    void doesNotAppendSecondLimitWhenQueryAlreadyHasOne() {
        String optimized = optimizer.optimizeQuery(
                "SELECT id FROM software ORDER BY created_date DESC LIMIT 5", 25);

        assertThat(optimized).endsWith("LIMIT 5");
        assertThat(optimized).doesNotContain("LIMIT 25");
    }

    @Test
    void rejectsBlankNullAndNegativeInputs() {
        assertThatThrownBy(() -> optimizer.optimizeQuery(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be null or blank");
        assertThatThrownBy(() -> optimizer.optimizeQuery("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be null or blank");
        assertThatThrownBy(() -> optimizer.optimizeQuery("SELECT 1", -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maxRows must not be negative");
    }

    @Test
    void rejectsWriteStatementsAndMultipleStatements() {
        assertThatThrownBy(() -> optimizer.optimizeQuery("DELETE FROM software"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("read-only");
        assertThatThrownBy(() -> optimizer.optimizeQuery("SELECT * FROM software; DROP TABLE software"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("single SQL statement");
        assertThatThrownBy(() -> optimizer.optimizeQuery(
                "WITH doomed AS (DELETE FROM software RETURNING id) SELECT * FROM doomed"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("forbidden write keyword: DELETE");
        assertThatThrownBy(() -> optimizer.optimizeQuery(
                "SELECT * FROM software FOR UPDATE"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("forbidden write keyword: UPDATE");
    }

    @Test
    void rejectsUnterminatedCommentsAndStringLiterals() {
        assertThatThrownBy(() -> optimizer.optimizeQuery("SELECT 1 /* unclosed"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unterminated block comment");
        assertThatThrownBy(() -> optimizer.optimizeQuery("SELECT 'unclosed FROM software"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unterminated string literal");
    }
}
