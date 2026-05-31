package com.sem3_5.elections.utils.xml;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StructureParserTests extends AbstractParserTests {

    @Test
	void testStructure2023() throws XMLStreamException, IOException, ParserConfigurationException, SAXException {
        List<Map<String, String>> expectedDataList  = new LinkedList<>();
        createExpectedDataList(expectedDataList, "Verkiezingsdefinitie_TK2023-Partial.eml.xml");

        electionProcessor.parseResults("TK2023-Partial", com.sem3_5.elections.utils.PathUtils.getResourcePath("/%s".formatted("TK2023-Partial/Structure")));

        compareMaps(expectedDataList, transformer.data);
        Set<Integer> usedResults = new HashSet<>();
        for (Map<String, String> data : transformer.data) {
            usedResults.add(expectedDataList.indexOf(data));
        }
        usedResults.remove(-1);
        assertEquals(expectedDataList.size(), usedResults.size(), "The number of results don't match!");
        assertEquals(1, transformer.electionCalls, "The calls to StructureTransformer.registerElection don't match!");
        assertEquals(7, transformer.regionCalls, "The calls to StructureTransformer.registerRegion don't match!");
        assertEquals(2, transformer.partyCalls, "The calls to StructureTransformer.registerParty don't match!");
        assertEquals(0, transformer.candidateCalls, "StructureTransformer.registerCandidate should NOT have been called!");
        assertEquals(0, transformer.partyVoteCalls, "StructureTransformer.registerPartyVote should NOT have been called!");
        assertEquals(0, transformer.candidateVoteCalls, "StructureTransformer.registerCandidateVote should NOT have been called!");
        assertEquals(0, transformer.metadataCalls, "StructureTransformer.registerMeta should NOT have been called!");
    }

    private static void createExpectedDataList(List<Map<String, String>> expectedDataList, String fileName) {
        Map<String, String> baseData = new HashMap<>();
        baseData.put("fileName", fileName);
        baseData.put(EML_ID, "110a");
        baseData.put(EML_SCHEMA_VERSION, "5");
        baseData.put(TRANSACTION_ID, "1");
        baseData.put(ISSUE_DATE, "2023-10-13");
        baseData.put(CREATION_DATE_TIME, "2023-10-13T17:59:22.402");
        baseData.put(ELECTION_IDENTIFIER_ID, "TK2023-Partial");
        baseData.put(ELECTION_NAME, "Tweede Kamer der Staten-Generaal 2023");
        baseData.put(ELECTION_CATEGORY, "TK");
        baseData.put(ELECTION_SUBCATEGORY, "TK");
        baseData.put(ELECTION_DATE, "2023-11-22");
        baseData.put(NOMINATION_DATE, "2023-10-09");

        // 0
        expectedDataList.add(Map.copyOf(baseData));
        baseData.put(CONTEST_IDENTIFIER_ID, "alle");
        baseData.put(VOTING_METHOD, "SPV");
        baseData.put(NUMBER_OF_SEATS, "150");
        baseData.put(PREFERENCE_THRESHOLD, "25");

        // 1
        Map<String, String> committeeData = new HashMap<>(baseData);
        committeeData.put(REGION_REGION_CATEGORY, "STAAT");
        committeeData.put(REGION_NAME, "Nederland");
        expectedDataList.add(Map.copyOf(committeeData));
        // 2
        committeeData = new HashMap<>(baseData);
        committeeData.put(REGION_REGION_NUMBER, "10");
        committeeData.put(REGION_REGION_CATEGORY, "KIESKRING");
        committeeData.put(REGION_SUPERIOR_REGION_CATEGORY, "STAAT");
        committeeData.put(REGION_NAME, "Haarlem");
        committeeData.put(COMMITTEE_COMMITTEE_CATEGORY, "HSB");
        expectedDataList.add(Map.copyOf(committeeData));
        // 3
        committeeData.put(COMMITTEE_COMMITTEE_NAME, "De Kiesraad");
        committeeData.put(REGION_REGION_NUMBER, "12");
        committeeData.put(REGION_NAME, "'s-Gravenhage");
        committeeData.put(COMMITTEE_COMMITTEE_CATEGORY, "CSB");
        expectedDataList.add(Map.copyOf(committeeData));
        // 4
        committeeData.remove(COMMITTEE_COMMITTEE_NAME);
        committeeData.put(REGION_REGION_NUMBER, "12");
        committeeData.put(REGION_NAME, "'s-Gravenhage");
        committeeData.put(COMMITTEE_COMMITTEE_CATEGORY, "HSB");
        committeeData.put(COMMITTEE_ACCEPT_CENTRAL_SUBMISSIONS, "true");
        expectedDataList.add(Map.copyOf(committeeData));
        // 5
        committeeData = new HashMap<>(baseData);
        committeeData.put(REGION_REGION_NUMBER, "358");
        committeeData.put(REGION_REGION_CATEGORY, "GEMEENTE");
        committeeData.put(REGION_SUPERIOR_REGION_NUMBER, "10");
        committeeData.put(REGION_SUPERIOR_REGION_CATEGORY, "KIESKRING");
        committeeData.put(REGION_NAME, "Aalsmeer");
        expectedDataList.add(Map.copyOf(committeeData));
        // 6
        committeeData.put(REGION_REGION_NUMBER, "362");
        committeeData.put(REGION_NAME, "Amstelveen");
        expectedDataList.add(Map.copyOf(committeeData));
        // 7
        committeeData.put(REGION_SUPERIOR_REGION_NUMBER, "10");
        committeeData.put(REGION_REGION_NUMBER, "453");
        committeeData.put(REGION_NAME, "Velsen");
        expectedDataList.add(Map.copyOf(committeeData));
        // 8
        Map<String, String> affiliationData = new HashMap<>(baseData);
        affiliationData.put(REGISTERED_APPELLATION, "VVD");
        expectedDataList.add(Map.copyOf(affiliationData));
        // 9
        affiliationData.put(REGISTERED_APPELLATION, "D66");
        expectedDataList.add(Map.copyOf(affiliationData));
    }
}
