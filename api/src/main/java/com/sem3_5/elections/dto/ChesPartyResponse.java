package com.sem3_5.elections.dto;

/**
 * Party-level data from the Chapel Hill Expert Survey (CHES) 2024.
 * All scores are the mean expert estimate unless otherwise noted.
 *
 * Scale conventions:
 *   lrgen / lrecon   : 0 (far left)  → 10 (far right)
 *   galtan           : 0 (libertarian/green/multicultural) → 10 (authoritarian/traditional/nationalist)
 *   euPosition       : 1 (strongly opposed) → 7 (strongly in favour)
 *   immigratePolicy  : 0 (strongly favour immigration) → 10 (strongly oppose)
 *   redistribution   : 0 (strongly oppose) → 10 (strongly favour)
 *   environment      : 0 (de-prioritise) → 10 (strongly prioritise)
 *   antieliteSalience: 0 (not salient) → 10 (very salient)
 *   peopleVsElite    : 0 (not salient) → 10 (very salient)
 *   corruptSalience  : 0 (not salient) → 10 (very salient)
 *   spendvtax        : 0 (raise taxes) → 10 (cut spending)
 *   deregulation     : 0 (oppose) → 10 (support)
 *   civlibLaworder   : 0 (civil liberties) → 10 (law and order)
 *   sociallifestyle  : 0 (conservative) → 10 (liberal)
 *   multiculturalism : 0 (assimilation) → 10 (multiculturalism)
 *   nationalism      : 0 (cosmopolitan) → 10 (nationalist)
 */
public record ChesPartyResponse(
        String partyAbbrev,
        String partyName,
        /** Derived position label from lrgen. */
        String position,

        // ── Left-right ────────────────────────────────────────────────────────
        Double lrgen,           // General left-right
        Double lrecon,          // Economic left-right

        // ── GAL-TAN ───────────────────────────────────────────────────────────
        Double galtan,

        // ── European integration ──────────────────────────────────────────────
        Double euPosition,

        // ── Policy dimensions ─────────────────────────────────────────────────
        Double immigratePolicy,
        Double redistribution,
        Double environment,
        Double spendvtax,
        Double deregulation,
        Double civlibLaworder,
        Double sociallifestyle,
        Double multiculturalism,
        Double nationalism,

        // ── Populism / anti-establishment ─────────────────────────────────────
        Double antieliteSalience,
        Double peopleVsElite,
        Double corruptSalience
) {}
