package com.sem3_5.elections.utils.xml;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NationalVotesParserTests extends AbstractParserTests {

    @Test
    void testTotal2023() throws IOException, XMLStreamException, ParserConfigurationException, SAXException {
        List<Map<String, String>> expectedDataList  = new LinkedList<>();
        createExpectedDataList(expectedDataList, "Totaaltelling_TK2023-Partial.eml.xml");

        electionProcessor.parseResults("TK2023-Partial", com.sem3_5.elections.utils.PathUtils.getResourcePath("/%s".formatted("TK2023-Partial/National")));

        compareMaps(expectedDataList, transformer.data);
        Set<Integer> usedResults = new HashSet<>();
        for (Map<String, String> data : transformer.data) {
            usedResults.add(expectedDataList.indexOf(data));
        }
        usedResults.remove(-1);
        assertEquals(expectedDataList.size(), usedResults.size(), "The number of results don't match!");
        assertEquals(0, transformer.regionCalls, "VotesTransformer.registerRegion should NOT have been called!");
        assertEquals(0, transformer.partyCalls, "VotesTransformer.registerParty should NOT have been called!");
        assertEquals(0, transformer.candidateCalls, "The calls to VotesTransformer.registerCandidate don't match!");
        assertEquals(4, transformer.partyVoteCalls, "The calls to VotesTransformer.registerPartyVote don't match!");
        assertEquals(8, transformer.candidateVoteCalls, "The calls to VotesTransformer.registerCandidateVote don't match!");
        assertEquals(2, transformer.metadataCalls, "The calls to VotesTransformer.registerMeta don't match!");
    }

    private static void createExpectedDataList(List<Map<String, String>> expectedDataList, String fileName) {
        Map<String, String> baseData = new HashMap<>();
        baseData.put("fileName", fileName);
        baseData.put(EML_ID, "510d");
        baseData.put(EML_SCHEMA_VERSION, "5");
        baseData.put(TRANSACTION_ID, "1");
        baseData.put(AUTHORITY_IDENTIFIER_ID, "CSB");
        baseData.put(AUTHORITY_IDENTIFIER, "De Kiesraad");
        baseData.put(CREATION_DATE_TIME, "2023-12-03T14:20:55.204");
        baseData.put(CANONICALIZATION_METHOD_ALGORITHM, "http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments");
        baseData.put(ELECTION_IDENTIFIER_ID, "TK2023-Partial");
        baseData.put(ELECTION_NAME, "Tweede Kamer der Staten-Generaal 2023");
        baseData.put(ELECTION_CATEGORY, "TK");
        baseData.put(ELECTION_SUBCATEGORY, "TK");
        baseData.put(ELECTION_DATE, "2023-11-22");
        baseData.put(CONTEST_IDENTIFIER_ID, "alle");
        baseData.put(AGGREGATED, "true");

        // 0
        Map<String, String> partyData = new HashMap<>(baseData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "1");
        partyData.put(REGISTERED_NAME, "VVD");
        partyData.put(VALID_VOTES, "1589519");
        expectedDataList.add(Map.copyOf(partyData));
        // 1
        Map<String, String> candidateData = new HashMap<>(baseData);
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "YeşilgözD");
        candidateData.put(VALID_VOTES, "1356883");
        expectedDataList.add(Map.copyOf(candidateData));
        // 2
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "HermansSTM");
        candidateData.put(VALID_VOTES, "62320");
        expectedDataList.add(Map.copyOf(candidateData));
        // 3
        partyData = new HashMap<>(baseData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(VALID_VOTES, "656292");
        expectedDataList.add(Map.copyOf(partyData));
        // 4
        candidateData = new HashMap<>(baseData);
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "JettenRAA");
        candidateData.put(VALID_VOTES, "437371");
        expectedDataList.add(Map.copyOf(candidateData));
        // 5
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "PaternotteJM");
        candidateData.put(VALID_VOTES, "19645");
        expectedDataList.add(Map.copyOf(candidateData));
        // 6
        Map<String, String> metadata = new HashMap<>(baseData);
        metadata.put(CAST, "13473750");
        metadata.put(TOTAL_COUNTED, "10432726");
        metadata.put(REJECTED_VOTES_INVALID, "22822");
        metadata.put(REJECTED_VOTES_BLANCO, "19655");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_CERTIFICATES, "996512");
        metadata.put(UNCOUNTED_VOTES_TOO_MUCH_COUNTED, "3038");
        metadata.put(UNCOUNTED_VOTES_TOO_FEW_COUNTED, "5647");
        metadata.put(UNCOUNTED_VOTES_TAKEN_AWAY, "636");
        metadata.put(UNCOUNTED_VOTES_TO_FEW, "167");
        metadata.put(UNCOUNTED_VOTES_TO_MUCH, "269");
        metadata.put(UNCOUNTED_VOTES_NO_EXPLANATION, "4971");
        metadata.put(UNCOUNTED_VOTES_OTHER_EXPLANATION, "2229");
        metadata.put(UNCOUNTED_VOTES_LOST_BALLOTS, "0");
        metadata.put(UNCOUNTED_VOTES_TOO_MUCH_LETTER_BALLOTS, "27");
        metadata.put(UNCOUNTED_VOTES_NO_LETTER_BALLOTS, "122");
        expectedDataList.add(Map.copyOf(metadata));

        baseData.put(AGGREGATED, "false");

        Map<String, String> constituencyData = new HashMap<>(baseData);
        constituencyData.put(REPORTING_UNIT_IDENTIFIER_ID, "HSB10");
        constituencyData.put(REPORTING_UNIT_IDENTIFIER, "Kieskring Haarlem");
        // 7
        partyData = new HashMap<>(constituencyData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "1");
        partyData.put(REGISTERED_NAME, "VVD");
        partyData.put(VALID_VOTES, "116494");
        expectedDataList.add(Map.copyOf(partyData));
        // 8
        candidateData = new HashMap<>(constituencyData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "YeşilgözD");
        candidateData.put(VALID_VOTES, "101086");
        expectedDataList.add(Map.copyOf(candidateData));
        // 9
        candidateData = new HashMap<>(constituencyData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "HermansSTM");
        candidateData.put(VALID_VOTES, "4557");
        expectedDataList.add(Map.copyOf(candidateData));
        // 10
        partyData = new HashMap<>(constituencyData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(VALID_VOTES, "48721");
        expectedDataList.add(Map.copyOf(partyData));
        // 11
        candidateData = new HashMap<>(constituencyData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "JettenRAA");
        candidateData.put(VALID_VOTES, "32733");
        expectedDataList.add(Map.copyOf(candidateData));
        // 12
        candidateData = new HashMap<>(constituencyData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "PaternotteJM");
        candidateData.put(VALID_VOTES, "1635");
        expectedDataList.add(Map.copyOf(candidateData));
        // 13
        metadata = new HashMap<>(constituencyData);
        metadata.put(CAST, "714664");
        metadata.put(TOTAL_COUNTED, "563110");
        metadata.put(REJECTED_VOTES_INVALID, "1379");
        metadata.put(REJECTED_VOTES_BLANCO, "967");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_CERTIFICATES, "51387");
        metadata.put(UNCOUNTED_VOTES_TOO_MUCH_COUNTED, "146");
        metadata.put(UNCOUNTED_VOTES_TOO_FEW_COUNTED, "385");
        metadata.put(UNCOUNTED_VOTES_TAKEN_AWAY, "16");
        metadata.put(UNCOUNTED_VOTES_TO_FEW, "0");
        metadata.put(UNCOUNTED_VOTES_TO_MUCH, "6");
        metadata.put(UNCOUNTED_VOTES_NO_EXPLANATION, "475");
        metadata.put(UNCOUNTED_VOTES_OTHER_EXPLANATION, "23");
        expectedDataList.add(Map.copyOf(metadata));
    }

}
