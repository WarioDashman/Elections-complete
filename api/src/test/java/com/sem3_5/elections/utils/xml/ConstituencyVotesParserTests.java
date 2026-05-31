package com.sem3_5.elections.utils.xml;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConstituencyVotesParserTests extends AbstractParserTests {

    @Test
    void testTotal2023() throws IOException, XMLStreamException, ParserConfigurationException, SAXException {
        List<Map<String, String>> expectedDataList  = new LinkedList<>();
        createExpectedDataList(expectedDataList, "Telling_TK2023_kieskring_Haarlem-Partial-Copy.eml.xml");
        createExpectedDataList(expectedDataList, "Telling_TK2023_kieskring_Haarlem-Partial.eml.xml");

        electionProcessor.parseResults("TK2023-Partial", com.sem3_5.elections.utils.PathUtils.getResourcePath("/%s".formatted("TK2023-Partial/Constituency")));

        compareMaps(expectedDataList, transformer.data);
        Set<Integer> usedResults = new HashSet<>();
        for (Map<String, String> data : transformer.data) {
            usedResults.add(expectedDataList.indexOf(data));
        }
        usedResults.remove(-1);
        assertEquals(expectedDataList.size(), usedResults.size());
        assertEquals(0, transformer.regionCalls, "VotesTransformer.registerRegion should NOT have been called!");
        assertEquals(0, transformer.partyCalls, "VotesTransformer.registerParty should NOT have been called!");
        assertEquals(0, transformer.candidateCalls, "The calls to VotesTransformer.registerCandidate don't match!");
        assertEquals(12, transformer.partyVoteCalls, "The calls to VotesTransformer.registerPartyVote don't match!");
        assertEquals(24, transformer.candidateVoteCalls, "The calls to VotesTransformer.registerCandidateVote don't match!");
        assertEquals(6, transformer.metadataCalls, "The calls to VotesTransformer.registerMeta don't match!");
    }

    private static void createExpectedDataList(List<Map<String, String>> expectedDataList, String fileName) {
        Map<String, String> baseData = new HashMap<>();
        baseData.put("fileName", fileName);
        baseData.put(EML_ID, "510c");
        baseData.put(EML_SCHEMA_VERSION, "5");
        baseData.put(TRANSACTION_ID, "1");
        baseData.put(AUTHORITY_IDENTIFIER_ID, "HSB10");
        baseData.put(AUTHORITY_IDENTIFIER, "Haarlem");
        baseData.put(CREATION_DATE_TIME, "2023-11-30T16:47:36.336");
        baseData.put(CANONICALIZATION_METHOD_ALGORITHM, "http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments");
        baseData.put(ELECTION_IDENTIFIER_ID, "TK2023-Partial");
        baseData.put(ELECTION_NAME, "Tweede Kamer der Staten-Generaal 2023");
        baseData.put(ELECTION_CATEGORY, "TK");
        baseData.put(ELECTION_SUBCATEGORY, "TK");
        baseData.put(ELECTION_DATE, "2023-11-22");
        baseData.put(CONTEST_IDENTIFIER_ID, "10");
        baseData.put(CONTEST_NAME, "Haarlem");
        baseData.put(AGGREGATED, "true");

        // 0
        Map<String, String> partyData = new HashMap<>(baseData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "1");
        partyData.put(REGISTERED_NAME, "VVD");
        partyData.put(VALID_VOTES, "116494");
        expectedDataList.add(Map.copyOf(partyData));
        // 1
        Map<String, String> candidateData = new HashMap<>(baseData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "101086");
        expectedDataList.add(Map.copyOf(candidateData));
        // 2
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "4557");
        expectedDataList.add(Map.copyOf(candidateData));
        // 3
        partyData = new HashMap<>(baseData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(VALID_VOTES, "48721");
        expectedDataList.add(Map.copyOf(partyData));
        // 4
        candidateData = new HashMap<>(baseData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "32733");
        expectedDataList.add(Map.copyOf(candidateData));
        // 5
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "1635");
        expectedDataList.add(Map.copyOf(candidateData));
        // 6
        Map<String, String> metadata = new HashMap<>(baseData);
        metadata.put(CAST, "714664");
        metadata.put(TOTAL_COUNTED, "563110");
        metadata.put(REJECTED_VOTES_INVALID, "1379");
        metadata.put(REJECTED_VOTES_BLANCO, "967");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_CERTIFICATES, "51387");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_PASSES, "1979");
        metadata.put(UNCOUNTED_VOTES_TOO_MUCH_COUNTED, "146");
        metadata.put(UNCOUNTED_VOTES_TOO_FEW_COUNTED, "385");
        metadata.put(UNCOUNTED_VOTES_TAKEN_AWAY, "16");
        metadata.put(UNCOUNTED_VOTES_TO_FEW, "0");
        metadata.put(UNCOUNTED_VOTES_TO_MUCH, "6");
        metadata.put(UNCOUNTED_VOTES_NO_EXPLANATION, "475");
        metadata.put(UNCOUNTED_VOTES_OTHER_EXPLANATION, "23");
        expectedDataList.add(Map.copyOf(metadata));

        baseData.put(AGGREGATED, "false");

        Map<String, String> pollingStationData = new HashMap<>(baseData);
        pollingStationData.put(REPORTING_UNIT_IDENTIFIER_ID, "HSB10::0358");
        pollingStationData.put(REPORTING_UNIT_IDENTIFIER, "Aalsmeer");
        // 7
        partyData = new HashMap<>(pollingStationData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "1");
        partyData.put(REGISTERED_NAME, "VVD");
        partyData.put(VALID_VOTES, "4898");
        expectedDataList.add(Map.copyOf(partyData));
        // 8
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "4412");
        expectedDataList.add(Map.copyOf(candidateData));
        // 9
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "168");
        expectedDataList.add(Map.copyOf(candidateData));
        // 10
        partyData = new HashMap<>(pollingStationData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(VALID_VOTES, "1307");
        expectedDataList.add(Map.copyOf(partyData));
        // 11
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "870");
        expectedDataList.add(Map.copyOf(candidateData));
        // 12
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "55");
        expectedDataList.add(Map.copyOf(candidateData));
        // 13
        metadata = new HashMap<>(pollingStationData);
        metadata.put(CAST, "23647");
        metadata.put(TOTAL_COUNTED, "19537");
        metadata.put(REJECTED_VOTES_INVALID, "35");
        metadata.put(REJECTED_VOTES_BLANCO, "30");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_CERTIFICATES, "1790");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_PASSES, "52");
        metadata.put(UNCOUNTED_VOTES_TOO_MUCH_COUNTED, "2");
        metadata.put(UNCOUNTED_VOTES_TOO_FEW_COUNTED, "13");
        metadata.put(UNCOUNTED_VOTES_TAKEN_AWAY, "0");
        metadata.put(UNCOUNTED_VOTES_TO_FEW, "0");
        metadata.put(UNCOUNTED_VOTES_TO_MUCH, "0");
        metadata.put(UNCOUNTED_VOTES_NO_EXPLANATION, "15");
        metadata.put(UNCOUNTED_VOTES_OTHER_EXPLANATION, "0");
        expectedDataList.add(Map.copyOf(metadata));

        pollingStationData = new HashMap<>(baseData);
        pollingStationData.put(REPORTING_UNIT_IDENTIFIER_ID, "HSB10::0362");
        pollingStationData.put(REPORTING_UNIT_IDENTIFIER, "Amstelveen");
        // 14
        partyData = new HashMap<>(pollingStationData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "1");
        partyData.put(REGISTERED_NAME, "VVD");
        partyData.put(VALID_VOTES, "10338");
        expectedDataList.add(Map.copyOf(partyData));
        // 15
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "9015");
        expectedDataList.add(Map.copyOf(candidateData));
        // 16
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "338");
        expectedDataList.add(Map.copyOf(candidateData));
        // 17
        partyData = new HashMap<>(pollingStationData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(VALID_VOTES, "4391");
        expectedDataList.add(Map.copyOf(partyData));
        // 18
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "2905");
        expectedDataList.add(Map.copyOf(candidateData));
        // 19
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "178");
        expectedDataList.add(Map.copyOf(candidateData));
        // 20
        metadata = new HashMap<>(pollingStationData);
        metadata.put(CAST, "58073");
        metadata.put(TOTAL_COUNTED, "45305");
        metadata.put(REJECTED_VOTES_INVALID, "149");
        metadata.put(REJECTED_VOTES_BLANCO, "92");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_CERTIFICATES, "4191");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_PASSES, "148");
        metadata.put(UNCOUNTED_VOTES_TOO_MUCH_COUNTED, "24");
        metadata.put(UNCOUNTED_VOTES_TOO_FEW_COUNTED, "65");
        metadata.put(UNCOUNTED_VOTES_TAKEN_AWAY, "0");
        metadata.put(UNCOUNTED_VOTES_TO_FEW, "0");
        metadata.put(UNCOUNTED_VOTES_TO_MUCH, "0");
        metadata.put(UNCOUNTED_VOTES_NO_EXPLANATION, "86");
        metadata.put(UNCOUNTED_VOTES_OTHER_EXPLANATION, "0");
        expectedDataList.add(Map.copyOf(metadata));
    }

}
