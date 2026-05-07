package com.sem3_5.elections.service;

public record WikidataPartyInfo(String logoUrl, String websiteUrl, String description) {
    public static WikidataPartyInfo empty() {
        return new WikidataPartyInfo(null, null, null);
    }
}
