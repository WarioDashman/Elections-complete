package com.sem3_5.elections.utils.xml;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResultParserTests extends AbstractParserTests {

    @Test
    void testResult2023() throws IOException, XMLStreamException, ParserConfigurationException, SAXException {
        List<Map<String, String>> expectedDataList  = new LinkedList<>();
        createExpectedDataList(expectedDataList, "Resultaat_TK2023-Partial.eml.xml");

        electionProcessor.parseResults("TK2023-Partial", com.sem3_5.elections.utils.PathUtils.getResourcePath("/%s".formatted("TK2023-Partial/Result")));

        compareMaps(expectedDataList, transformer.data);
        Set<Integer> usedResults = new HashSet<>();
        for (Map<String, String> data : transformer.data) {
            usedResults.add(expectedDataList.indexOf(data));
        }
        usedResults.remove(-1);
        assertEquals(expectedDataList.size(), usedResults.size());
        assertEquals(0, transformer.regionCalls, "VotesTransformer.registerRegion should NOT have been called!");
        assertEquals(0, transformer.partyCalls, "VotesTransformer.registerParty should NOT have been called!");
        assertEquals(0, transformer.candidateCalls, "VotesTransformer.registerCandidate should NOT have been called!");
        assertEquals(2, transformer.partyVoteCalls, "The calls to VotesTransformer.registerPartyVote don't match!");
        assertEquals(3, transformer.candidateVoteCalls, "The calls to VotesTransformer.registerCandidateVote don't match!");
        assertEquals(0, transformer.metadataCalls, "VotesTransformer.registerMeta should NOT have been called!");
    }

    private static void createExpectedDataList(List<Map<String, String>> expectedDataList, String fileName) {
        Map<String, String> baseData = new HashMap<>();
        baseData.put("fileName", fileName);
        baseData.put(EML_ID, "520");
        baseData.put(EML_SCHEMA_VERSION, "5");
        baseData.put(TRANSACTION_ID, "1");
        baseData.put(AUTHORITY_IDENTIFIER_ID, "CSB");
        baseData.put(AUTHORITY_IDENTIFIER, "De Kiesraad");
        baseData.put(CREATION_DATE_TIME, "2023-12-03T14:22:26.741");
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
        partyData.put(ELECTED, "yes");
        expectedDataList.add(Map.copyOf(partyData));
        // 1
        Map<String, String> candidateData = new HashMap<>(baseData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "YeşilgözD");
        candidateData.put(NAME_LINE_NAME_TYPE, "Initials");
        candidateData.put(NAME_LINE, "D.");
        candidateData.put(FIRST_NAME, "Dilan");
        candidateData.put(LAST_NAME, "Yeşilgöz");
        candidateData.put(GENDER, "female");
        candidateData.put(LOCALITY_NAME, "Amsterdam");
        candidateData.put(RANKING, "1");
        candidateData.put(ELECTED, "yes");
        expectedDataList.add(Map.copyOf(candidateData));
        // 2
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "HermansSTM");
        candidateData.put(NAME_LINE, "S.T.M.");
        candidateData.put(FIRST_NAME, "Sophie");
        candidateData.put(LAST_NAME, "Hermans");
        candidateData.put(LOCALITY_NAME, "Vreeland");
        expectedDataList.add(Map.copyOf(candidateData));
        // 3
        partyData = new HashMap<>(baseData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(ELECTED, "yes");
        expectedDataList.add(Map.copyOf(partyData));
        // 4
        candidateData = new HashMap<>(baseData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(CANDIDATE_IDENTIFIER_SHORT_CODE, "JettenRAA");
        candidateData.put(NAME_LINE_NAME_TYPE, "Initials");
        candidateData.put(NAME_LINE, "R.A.A.");
        candidateData.put(FIRST_NAME, "Rob");
        candidateData.put(LAST_NAME, "Jetten");
        candidateData.put(LOCALITY_NAME, "Ubbergen");
        candidateData.put(RANKING, "1");
        candidateData.put(ELECTED, "yes");
        expectedDataList.add(Map.copyOf(candidateData));
    }

}
