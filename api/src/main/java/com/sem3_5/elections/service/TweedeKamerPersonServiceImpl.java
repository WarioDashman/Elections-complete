package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sem3_5.elections.dto.TkCommitteeResponse;
import com.sem3_5.elections.dto.TkNevenfunctieResponse;
import com.sem3_5.elections.dto.TkPersonProfileResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Looks up an MP's committee memberships and side positions (nevenfuncties)
 * from the Tweede Kamer OData API, cached for the lifetime of the session.
 */
@Service
public class TweedeKamerPersonServiceImpl extends AbstractTweedeKamerService implements TweedeKamerPersonService {

    private static final Logger log = LoggerFactory.getLogger(TweedeKamerPersonServiceImpl.class);

    private final Map<String, TkPersonProfileResponse> cache = new HashMap<>();

    @Override
    public TkPersonProfileResponse getProfile(String firstName, String lastName) {
        if (firstName == null || lastName == null) return null;
        String key = (firstName + " " + lastName).toLowerCase();
        if (cache.containsKey(key)) return cache.get(key);

        TkPersonProfileResponse profile = fetchProfile(firstName, lastName);
        cache.put(key, profile);
        return profile;
    }

    private TkPersonProfileResponse fetchProfile(String firstName, String lastName) {
        try {
            String filter = "Achternaam eq '" + lastName.replace("'", "''") + "' and Verwijderd eq false";
            String url = TK_BASE + "/Persoon?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$top=20&$format=json";

            JsonNode persons = fetchJson(url).path("value");
            if (!persons.isArray()) return null;

            JsonNode match = findPerson(persons, firstName);
            if (match == null) {
                log.debug("No TK person found for {} {}", firstName, lastName);
                return null;
            }

            String persoonId = textOf(match, "Id");
            return new TkPersonProfileResponse(
                    persoonId,
                    textOf(match, "Voornamen"),
                    textOf(match, "Achternaam"),
                    textOf(match, "Fractielabel"),
                    fetchCommittees(persoonId),
                    fetchNevenfuncties(persoonId)
            );
        } catch (Exception e) {
            log.debug("Failed to fetch TK profile for {} {}: {}", firstName, lastName, e.getMessage());
            return null;
        }
    }

    private JsonNode findPerson(JsonNode persons, String firstName) {
        String first = firstName.toLowerCase();
        for (JsonNode p : persons) {
            String roep = textOf(p, "Roepnaam");
            if (roep != null && roep.equalsIgnoreCase(first)) return p;
        }
        for (JsonNode p : persons) {
            String voor = textOf(p, "Voornamen");
            if (voor != null && voor.toLowerCase().contains(first)) return p;
        }
        return persons.size() == 1 ? persons.get(0) : null;
    }

    private List<TkNevenfunctieResponse> fetchNevenfuncties(String persoonId) {
        try {
            String filter = "Persoon_Id eq " + persoonId + " and Verwijderd eq false";
            String url = TK_BASE + "/PersoonNevenfunctie?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$orderby=Van desc&$top=20&$format=json";

            JsonNode items = fetchJson(url).path("value");
            List<TkNevenfunctieResponse> result = new ArrayList<>();
            if (!items.isArray()) return result;

            for (JsonNode item : items) {
                result.add(new TkNevenfunctieResponse(
                        textOf(item, "Functie"), textOf(item, "Werkgever"),
                        textOf(item, "VergoedingSoort"), textOf(item, "Van"), textOf(item, "TotEnMet")));
            }
            return result;
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<TkCommitteeResponse> fetchCommittees(String persoonId) {
        try {
            String filter = "Persoon_Id eq " + persoonId + " and Verwijderd eq false";
            String url = TK_BASE + "/CommissieZetelVastPersoon?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$expand=CommissieZetel($expand=Commissie)"
                    + "&$top=30&$format=json";

            JsonNode items = fetchJson(url).path("value");
            List<TkCommitteeResponse> result = new ArrayList<>();
            if (!items.isArray()) return result;

            for (JsonNode item : items) {
                JsonNode commissie = item.path("CommissieZetel").path("Commissie");
                String naam = textOf(commissie, "NaamNL");
                if (naam == null) naam = textOf(commissie, "NaamWebNL");
                if (naam != null) {
                    result.add(new TkCommitteeResponse(
                            naam, textOf(commissie, "Afkorting"), textOf(item, "Functie")));
                }
            }
            return result;
        } catch (Exception e) {
            return List.of();
        }
    }
}
