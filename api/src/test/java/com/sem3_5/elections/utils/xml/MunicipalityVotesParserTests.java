package com.sem3_5.elections.utils.xml;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MunicipalityVotesParserTests extends AbstractParserTests {

    @Test
    void testTotal2023() throws IOException, XMLStreamException, ParserConfigurationException, SAXException {
        List<Map<String, String>> expectedDataList  = new LinkedList<>();
        createExpectedDataList(expectedDataList, "Telling_TK2023_gemeente_Velsen-Partial-Copy.eml.xml");
        createExpectedDataList(expectedDataList, "Telling_TK2023_gemeente_Velsen-Partial.eml.xml");

        electionProcessor.parseResults("TK2023-Partial", com.sem3_5.elections.utils.PathUtils.getResourcePath("/%s".formatted("TK2023-Partial/Municipality")));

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
        assertEquals(22, transformer.candidateVoteCalls, "The calls to VotesTransformer.registerCandidateVote don't match!");
        assertEquals(6, transformer.metadataCalls, "The calls to VotesTransformer.registerMeta don't match!");
    }

    private void createExpectedDataList(List<Map<String, String>> expectedDataList, String fileName) throws IOException {
        Map<String, String> baseData = new HashMap<>();
        baseData.put("fileName", fileName);
        baseData.put(EML_ID, "510b");
        baseData.put(EML_SCHEMA_VERSION, "5");
        baseData.put(TRANSACTION_ID, "1");
        baseData.put(AUTHORITY_IDENTIFIER_ID, "0453");
        baseData.put(AUTHORITY_IDENTIFIER, "Velsen");
        baseData.put(CREATION_DATE_TIME, "2023-11-23T15:43:01.887");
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
        partyData.put(VALID_VOTES, "7097");
        expectedDataList.add(Map.copyOf(partyData));
        // 1
        Map<String, String> candidateData = new HashMap<>(baseData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "6261");
        expectedDataList.add(Map.copyOf(candidateData));
        // 2
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "267");
        expectedDataList.add(Map.copyOf(candidateData));
        // 3
        partyData = new HashMap<>(baseData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(VALID_VOTES, "2672");
        expectedDataList.add(Map.copyOf(partyData));
        // 4
        candidateData = new HashMap<>(baseData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "1811");
        expectedDataList.add(Map.copyOf(candidateData));
        // 5
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "81");
        expectedDataList.add(Map.copyOf(candidateData));
        // 6
        Map<String, String> metadata = new HashMap<>(baseData);
        metadata.put(CAST, "52889");
        metadata.put(TOTAL_COUNTED, "41214");
        metadata.put(REJECTED_VOTES_INVALID, "92");
        metadata.put(REJECTED_VOTES_BLANCO, "83");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTING_CARDS, "37378");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_CERTIFICATES, "3927");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_PASSES, "87");
        metadata.put(UNCOUNTED_VOTES_ALLOWED_VOTERS, "41392");
        metadata.put(UNCOUNTED_VOTES_TOO_MUCH_COUNTED, "10");
        metadata.put(UNCOUNTED_VOTES_TOO_FEW_COUNTED, "13");
        metadata.put(UNCOUNTED_VOTES_TAKEN_AWAY, "0");
        metadata.put(UNCOUNTED_VOTES_TO_FEW, "0");
        metadata.put(UNCOUNTED_VOTES_TO_MUCH, "0");
        metadata.put(UNCOUNTED_VOTES_NO_EXPLANATION, "17");
        metadata.put(UNCOUNTED_VOTES_OTHER_EXPLANATION, "2");
        expectedDataList.add(Map.copyOf(metadata));

        baseData.put(AGGREGATED, "false");

        Map<String, String> pollingStationData = new HashMap<>(baseData);
        pollingStationData.put(REPORTING_UNIT_IDENTIFIER_ID, "0453::SB1");
        pollingStationData.put(REPORTING_UNIT_IDENTIFIER, "Stembureau Gemeentehuis (postcode: 1971 EN)");
        // 7
        partyData = new HashMap<>(pollingStationData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "1");
        partyData.put(REGISTERED_NAME, "VVD");
        partyData.put(VALID_VOTES, "263");
        expectedDataList.add(Map.copyOf(partyData));
        // 8
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "231");
        expectedDataList.add(Map.copyOf(candidateData));
        // 9
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "7");
        expectedDataList.add(Map.copyOf(candidateData));
        // 10
        partyData = new HashMap<>(pollingStationData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(VALID_VOTES, "104");
        expectedDataList.add(Map.copyOf(partyData));
        // 11
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "68");
        expectedDataList.add(Map.copyOf(candidateData));
        // 12
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "0");
        expectedDataList.add(Map.copyOf(candidateData));
        // 13
        metadata = new HashMap<>(pollingStationData);
        metadata.put(CAST, "1758");
        metadata.put(TOTAL_COUNTED, "2315");
        metadata.put(REJECTED_VOTES_INVALID, "15");
        metadata.put(REJECTED_VOTES_BLANCO, "8");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTING_CARDS, "2077");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_CERTIFICATES, "250");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_PASSES, "11");
        metadata.put(UNCOUNTED_VOTES_ALLOWED_VOTERS, "2338");
        metadata.put(UNCOUNTED_VOTES_TOO_MUCH_COUNTED, "0");
        metadata.put(UNCOUNTED_VOTES_TOO_FEW_COUNTED, "0");
        metadata.put(UNCOUNTED_VOTES_TAKEN_AWAY, "0");
        metadata.put(UNCOUNTED_VOTES_TO_FEW, "0");
        metadata.put(UNCOUNTED_VOTES_TO_MUCH, "0");
        metadata.put(UNCOUNTED_VOTES_NO_EXPLANATION, "0");
        metadata.put(UNCOUNTED_VOTES_OTHER_EXPLANATION, "0");
        expectedDataList.add(Map.copyOf(metadata));

        pollingStationData = new HashMap<>(baseData);
        pollingStationData.put(REPORTING_UNIT_IDENTIFIER_ID, "0453::SB2");
        pollingStationData.put(REPORTING_UNIT_IDENTIFIER, "Stembureau Woon en zorgcentrum Huis ter Hagen (postcode: 1985 CV)");
        // 14
        partyData = new HashMap<>(pollingStationData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "1");
        partyData.put(REGISTERED_NAME, "VVD");
        partyData.put(VALID_VOTES, "328");
        expectedDataList.add(Map.copyOf(partyData));
        // 15
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "282");
        expectedDataList.add(Map.copyOf(candidateData));
        // 16
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(VALID_VOTES, "15");
        expectedDataList.add(Map.copyOf(candidateData));
        // 17
        partyData = new HashMap<>(pollingStationData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(VALID_VOTES, "165");
        expectedDataList.add(Map.copyOf(partyData));
        // 18
        candidateData = new HashMap<>(pollingStationData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(VALID_VOTES, "114");
        expectedDataList.add(Map.copyOf(candidateData));
        // 19
        metadata = new HashMap<>(pollingStationData);
        metadata.put(CAST, "1359");
        metadata.put(TOTAL_COUNTED, "1263");
        metadata.put(REJECTED_VOTES_INVALID, "4");
        metadata.put(REJECTED_VOTES_BLANCO, "1");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTING_CARDS, "1138");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_CERTIFICATES, "128");
        metadata.put(UNCOUNTED_VOTES_VALID_VOTER_PASSES, "2");
        metadata.put(UNCOUNTED_VOTES_ALLOWED_VOTERS, "1268");
        metadata.put(UNCOUNTED_VOTES_TOO_MUCH_COUNTED, "0");
        metadata.put(UNCOUNTED_VOTES_TOO_FEW_COUNTED, "0");
        metadata.put(UNCOUNTED_VOTES_TAKEN_AWAY, "0");
        metadata.put(UNCOUNTED_VOTES_TO_FEW, "0");
        metadata.put(UNCOUNTED_VOTES_TO_MUCH, "0");
        metadata.put(UNCOUNTED_VOTES_NO_EXPLANATION, "0");
        metadata.put(UNCOUNTED_VOTES_OTHER_EXPLANATION, "0");
        expectedDataList.add(Map.copyOf(metadata));
    }

}
