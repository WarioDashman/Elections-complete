package com.sem3_5.elections.utils.xml;

import com.sem3_5.elections.utils.PathUtils;
import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CandidateListsParserTests extends AbstractParserTests {

    @Test
    public void testCandidates2023() throws IOException, XMLStreamException, ParserConfigurationException, SAXException {
        List<Map<String, String>> expectedDataList  = new LinkedList<>();
        createExpectedDataList(expectedDataList, "Kandidatenlijsten_TK2023_Haarlem-Partial-Copy.eml.xml");
        createExpectedDataList(expectedDataList, "Kandidatenlijsten_TK2023_Haarlem-Partial.eml.xml");

        electionProcessor.parseResults("TK2023-Partial", PathUtils.getResourcePath("/%s".formatted("TK2023-Partial/CandidateLists")));

        compareMaps(expectedDataList, transformer.data);
        Set<Integer> usedResults = new HashSet<>();
        for (Map<String, String> data : transformer.data) {
            usedResults.add(expectedDataList.indexOf(data));
        }
        usedResults.remove(-1);
        assertEquals(expectedDataList.size(), usedResults.size());
        assertEquals(0, transformer.regionCalls, "CandidateTransformer.registerRegion should NOT have been called!");
        assertEquals(4, transformer.partyCalls, "CandidateTransformer.registerParty should NOT have been called!");
        assertEquals(8, transformer.candidateCalls, "The calls to CandidateTransformer.registerCandidate don't match!");
        assertEquals(0, transformer.partyVoteCalls, "CandidateTransformer.registerPartyVote should NOT have been called!");
        assertEquals(0, transformer.candidateVoteCalls, "CandidateTransformer.registerCandidateVote should NOT have been called!");
        assertEquals(0, transformer.metadataCalls, "CandidateTransformer.registerMeta should NOT have been called!");
    }

    private static void createExpectedDataList(List<Map<String, String>> expectedDataList, String fileName) {
        Map<String, String> baseData = new HashMap<>();
        baseData.put("fileName", fileName);
        baseData.put(EML_ID, "230b");
        baseData.put(EML_SCHEMA_VERSION, "5");
        baseData.put(TRANSACTION_ID, "1");
        baseData.put(AUTHORITY_IDENTIFIER_ID, "CSB");
        baseData.put(AUTHORITY_IDENTIFIER, "De Kiesraad");
        baseData.put(ISSUE_DATE, "2023-10-13");
        baseData.put(CREATION_DATE_TIME, "2023-10-13T17:59:22.402");
        baseData.put(CANONICALIZATION_METHOD_ALGORITHM, "http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments");
        baseData.put(ELECTION_IDENTIFIER_ID, "TK2023-Partial");
        baseData.put(ELECTION_NAME, "Tweede Kamer der Staten-Generaal 2023");
        baseData.put(ELECTION_CATEGORY, "TK");
        baseData.put(ELECTION_SUBCATEGORY, "TK");
        baseData.put(ELECTION_DATE, "2023-11-22");
        baseData.put(NOMINATION_DATE, "2023-10-09");
        baseData.put(CONTEST_IDENTIFIER_ID, "10");
        baseData.put(CONTEST_NAME, "Haarlem");

        // 0
        Map<String, String> partyData = new HashMap<>(baseData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "1");
        partyData.put(REGISTERED_NAME, "VVD");
        partyData.put(TYPE, "stel gelijkluidende lijsten");
        partyData.put(LIST_DATA_BELONGS_TO_SET, "1");
        partyData.put(LIST_DATA_PUBLICATION_LANGUAGE, "nl");
        partyData.put(LIST_DATA_PUBLISH_GENDER, "true");
        expectedDataList.add(partyData);
        // 1
        Map<String, String> candidateData = new HashMap<>(partyData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(NAME_LINE_NAME_TYPE, "Initials");
        candidateData.put(NAME_LINE, "D.");
        candidateData.put(FIRST_NAME, "Dilan");
        candidateData.put(LAST_NAME, "Yeşilgöz");
        candidateData.put(GENDER, "female");
        candidateData.put(LOCALITY_NAME, "Amsterdam");
        expectedDataList.add(Map.copyOf(candidateData));
        // 2
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(NAME_LINE, "S.T.M.");
        candidateData.put(FIRST_NAME, "Sophie");
        candidateData.put(LAST_NAME, "Hermans");
        candidateData.put(LOCALITY_NAME, "Vreeland");
        expectedDataList.add(Map.copyOf(candidateData));

        partyData = new HashMap<>(baseData);
        partyData.put(AFFILIATION_IDENTIFIER_ID, "2");
        partyData.put(REGISTERED_NAME, "D66");
        partyData.put(TYPE, "stel gelijkluidende lijsten");
        partyData.put(LIST_DATA_BELONGS_TO_SET, "1");
        partyData.put(LIST_DATA_PUBLICATION_LANGUAGE, "nl");
        partyData.put(LIST_DATA_PUBLISH_GENDER, "false");
        expectedDataList.add(partyData);
        // 3
        candidateData = new HashMap<>(partyData);
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "1");
        candidateData.put(NAME_LINE_NAME_TYPE, "Initials");
        candidateData.put(NAME_LINE, "R.A.A.");
        candidateData.put(FIRST_NAME, "Rob");
        candidateData.put(LAST_NAME, "Jetten");
        candidateData.put(LOCALITY_NAME, "Ubbergen");
        expectedDataList.add(Map.copyOf(candidateData));
        // 4
        candidateData.put(CANDIDATE_IDENTIFIER_ID, "2");
        candidateData.put(NAME_LINE, "J.M.");
        candidateData.put(FIRST_NAME, "Jan");
        candidateData.put(LAST_NAME, "Paternotte");
        candidateData.put(LOCALITY_NAME, "Leiderdorp");
        expectedDataList.add(Map.copyOf(candidateData));
    }

}
