package com.sem3_5.elections.utils.csv;

import com.sem3_5.elections.dto.ChesPartyResponse;
import org.apache.commons.csv.CSVRecord;

/**
 * Transforms a single CSV row from the CHES 2024 dataset into a {@link ChesPartyResponse}.
 *
 * <p>CHES column names can vary slightly between dataset waves. This transformer
 * tries the documented 2024 column name first, then common legacy alternatives,
 * and returns {@code null} for any field that is absent or not a valid number.
 *
 * <p>Column reference (CHES 2024 codebook):
 * <ul>
 *   <li>party       — party abbreviation (e.g. "VVD")</li>
 *   <li>party_name  — full party name</li>
 *   <li>cname       — lowercase country name (e.g. "netherlands")</li>
 *   <li>lrgen       — general left-right (0–10)</li>
 *   <li>lrecon      — economic left-right (0–10)</li>
 *   <li>galtan      — GAL-TAN (0–10)</li>
 *   <li>eu_position — EU integration (1–7)</li>
 *   <li>immigrate_policy — immigration restrictiveness (0–10)</li>
 *   <li>redistribution  — redistribution (0–10)</li>
 *   <li>environment     — environmental policy priority (0–10)</li>
 *   <li>antielite_salience — anti-elite salience (0–10)</li>
 *   <li>people_vs_elite   — people vs. elite framing (0–10)</li>
 *   <li>corrupt_salience  — anti-corruption salience (0–10)</li>
 *   <li>spendvtax         — spending vs. taxes (0–10)</li>
 *   <li>deregulation      — deregulation stance (0–10)</li>
 *   <li>civlib_laworder   — civil liberties vs. law & order (0–10)</li>
 *   <li>sociallifestyle   — social lifestyle (0–10)</li>
 *   <li>multiculturalism  — multiculturalism (0–10)</li>
 *   <li>nationalism       — nationalism (0–10)</li>
 * </ul>
 */
/**
 * Utility class providing ChesTransformer helper functionality.
 */
public final class ChesTransformer {

    private ChesTransformer() {}

    /**
     * Converts one CSV row into a {@link ChesPartyResponse}.
     *
     * @param record a single row produced by Apache Commons CSV
     * @return the populated response object
     */
    public static ChesPartyResponse transform(CSVRecord record) {
        String abbrev = str(record, "party", "abbrev");
        // CHES 2024 has no separate party_name column — use abbreviation for both
        String name   = str(record, "party_name", "partyname", "party", "abbrev");
        Double lrgen  = dbl(record, "lrgen", "lr");
        String position = derivePosition(lrgen);

        // social lifestyle: CHES 2024 uses lgbtq_rights as the closest proxy
        Double sociallifestyle = dbl(record, "sociallifestyle", "social_lifestyle",
                                             "lgbtq_rights",    "lifestyle");

        return new ChesPartyResponse(
                abbrev,
                name,
                position,
                lrgen,
                dbl(record, "lrecon"),
                dbl(record, "galtan",           "gal_tan"),
                dbl(record, "eu_position",      "eu_integ",  "eu"),
                dbl(record, "immigrate_policy", "immigration"),
                dbl(record, "redistribution",   "redist"),
                dbl(record, "environment",      "environ"),
                dbl(record, "spendvtax",        "spend_tax"),
                dbl(record, "deregulation",     "deregul"),
                dbl(record, "civlib_laworder",  "civlib_law", "civlib"),
                sociallifestyle,
                dbl(record, "multiculturalism", "multicult"),
                dbl(record, "nationalism",      "national"),
                // CHES 2024 actual column names (older waves used different names)
                dbl(record, "anti_elite_salience", "antielite_salience", "antielite"),
                dbl(record, "people_v_elite",      "people_vs_elite",    "people_elite"),
                dbl(record, "corrupt_salience",    "corruption")
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Tries each candidate column name in order and returns the first non-blank value,
     * or {@code null} if none is found.
     */
    private static String str(CSVRecord r, String... candidates) {
        for (String col : candidates) {
            if (r.isMapped(col)) {
                String v = r.get(col).trim();
                if (!v.isEmpty()) return v;
            }
        }
        return null;
    }

    /**
     * Tries each candidate column name and returns the parsed double, or {@code null}.
     * Values of "NA", "na", "" or any non-numeric string map to {@code null}.
     */
    private static Double dbl(CSVRecord r, String... candidates) {
        for (String col : candidates) {
            if (r.isMapped(col)) {
                String v = r.get(col).trim();
                if (!v.isEmpty() && !v.equalsIgnoreCase("NA")) {
                    try { return Double.parseDouble(v); } catch (NumberFormatException ignored) {}
                }
            }
        }
        return null;
    }

    /**
     * Maps a CHES lrgen score (0–10) to a position label.
     *
     * <pre>
     *   0.0 – 3.0  → left
     *   3.0 – 4.5  → centre-left
     *   4.5 – 5.5  → centre
     *   5.5 – 7.0  → centre-right
     *   7.0 – 10.0 → right
     * </pre>
     */
    static String derivePosition(Double lrgen) {
        if (lrgen == null) return "centre";
        if (lrgen < 3.0)  return "left";
        if (lrgen < 4.5)  return "centre-left";
        if (lrgen < 5.5)  return "centre";
        if (lrgen < 7.0)  return "centre-right";
        return "right";
    }
}
