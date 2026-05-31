# Full System ERD - All Entities (May 25, 2026)

```mermaid
%%{init: { 'themeVariables' : { 'fontSize' : '24px'}, 'er': { 'useMaxWidth': false} } }%%
erDiagram 
 
  ACCOUNT { 
    uuid id PK
    string name
    string email
    string role
    string profileColor
    boolean emailReplies
    boolean emailLikes
    boolean emailNews
  }
  PARTY_FOLLOW {
    long id PK
    uuid accountId FK
    long partyId FK
    string electionId FK
    datetime followedAt
  }
  FORUM {
    long id PK
    string title
    string description
    string type
    string electionId FK
    long partyId FK
    uuid authorId FK
    datetime dateCreated
    datetime dateUpdated
    long viewCount
    boolean deleted
    int reported
  }
  REPLY {
    long id PK
    long forumId FK
    uuid authorId FK
    string content
    datetime dateCreated
    datetime dateUpdated
    boolean deleted
    int reported
  }
  ELECTION {
    string id PK
    string name
    string electionCategory
    date electionDate
    long numberOfSeats
    long preferenceThreshold
    long nationalCast
    long nationalTotalCounted
    long nationalBlankVotes
    long nationalInvalidVotes
  }
  PARTY {
    long id PK
    string electionId FK
    long affiliationId
    string name
    boolean elected
    long nationalVotes
  }
  CANDIDATE {
    long id PK
    string electionId FK
    long partyId FK
    long listPosition
    string shortCode
    string initials
    string firstName
    string lastName
    string gender
    string locality
    boolean elected
    long ranking
    long nationalVotes
  }
  VOTES {
    long id PK
    long constituencyId FK
    long municipalityId FK
    long pollingStationId FK
    long partyId FK
    long candidateId FK
    long validVotes
  }
  CONSTITUENCY {
    long id PK
    string electionId FK
    long contestId
    string name
    long cast
    long totalCounted
    long invalidVotes
    long blankVotes
  }
  MUNICIPALITY {
    long id PK
    string electionId FK
    long constituencyId FK
    string name
    long cast
    long totalCounted
    long invalidVotes
    long blankVotes
  }
  POLLING_STATION {
    long id PK
    string electionId FK
    long municipalityId FK
    string stationId
    string name
    long cast
    long totalCounted
    long invalidVotes
    long blankVotes
  }
  NOTIFICATION {
    long id PK
    uuid accountId FK
    string type
    string title
    string body
    long partyId FK
    long forumId FK
    boolean read
    datetime createdAt
  }
  QUESTION {
    long id PK
    string text
    string category
  }
  REPORT {
    long id PK
    long forumId FK
    long replyId FK
    string reporterName
    string reason
    boolean anonymous
    datetime createdAt
  }
  PARTY_POSITION {
    long id PK
    long partyId FK
    string position
    string description
  }
  WIKIDATA_CANDIDATE_CACHE {
    long candidateId PK 
    string description
    date birthDate
    string birthPlace
    string nationality
    string wikidataParty
    string partyStartYear
  }
  WIKIDATA_PARTY_CACHE {
    long partyId PK 
    string logoUrl
    string websiteUrl
    string description
    string politicalPosition
    long foundingYear
    string leader
    string headquarters
    string historyText
    string wikipediaUrl
  }
  ACCOUNT ||--o{ PARTY_FOLLOW : "follows"
  ACCOUNT ||--o{ FORUM : "creates"
  ACCOUNT ||--o{ REPLY : "creates"
  ACCOUNT ||--o{ NOTIFICATION : "receives"
  ELECTION ||--o{ PARTY : "contains"
  ELECTION ||--o{ CONSTITUENCY : "divided into"
  ELECTION ||--o{ MUNICIPALITY : "held in"
  ELECTION ||--o{ POLLING_STATION : "counted at"
  PARTY ||--o{ CANDIDATE : "nominates"
  PARTY ||--o{ VOTES : "receives"
  PARTY ||--o{ PARTY_FOLLOW : "followed by"
  PARTY ||--o{ FORUM : "discussed in"
  PARTY ||--o{ PARTY_POSITION : "has"
  PARTY ||--o| WIKIDATA_PARTY_CACHE : "enhanced by"
  CANDIDATE ||--o{ VOTES : "receives"
  CANDIDATE ||--o| WIKIDATA_CANDIDATE_CACHE : "enhanced by"
  CONSTITUENCY ||--o{ MUNICIPALITY : "contains"
  CONSTITUENCY ||--o{ VOTES : "recorded in"
  MUNICIPALITY ||--o{ POLLING_STATION : "contains"
  MUNICIPALITY ||--o{ VOTES : "recorded in"
  POLLING_STATION ||--o{ VOTES : "recorded at"
  FORUM ||--o{ REPLY : "has"
  FORUM ||--o{ REPORT : "subject of"
  FORUM ||--o{ NOTIFICATION : "triggers"
  REPLY ||--o{ REPORT : "subject of"
  REPLY ||--o{ NOTIFICATION : "triggers"
```

## Full System - All 18+ Entities

### Election Core (7 entities)

- Election, Party, Candidate, Votes, Constituency, Municipality, PollingStation

### User & Community (8 entities)

- Account, PartyFollow, Forum, Reply, Notification, Report, Question, PartyPosition

### Data Enrichment (2 entities)

- WikidataCandidateCache, WikidataPartyCache

### Key Relationships:

- Party ? Multiple Features: Followable, discussible, enriched
- Account ? Everything: Central hub for user interactions
- Candidate ? Enhanced with Wikidata biographical data
- Forum ? Reply: Multi-level discussion tracking

### Mermaid v9.1.7 Compatibility Fixes Applied:

? All relationship labels added (no trailing relationships)
? DateTime types corrected from string
? Wikidata cache PK/FK properly marked
? Syntax validated for v9.1.7
