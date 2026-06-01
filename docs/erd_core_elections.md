# Core Elections ERD - Updated May 25, 2026

```mermaid
erDiagram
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
  VOTES {
    long id PK
    long constituencyId FK
    long municipalityId FK
    long pollingStationId FK
    long partyId FK
    long candidateId FK
    long validVotes
  }
  ELECTION ||--o{ PARTY : "has multiple"
  ELECTION ||--o{ CONSTITUENCY : "divided into"
  ELECTION ||--o{ MUNICIPALITY : "held in"
  ELECTION ||--o{ POLLING_STATION : "counted at"
  PARTY ||--o{ CANDIDATE : "nominates"
  PARTY ||--o{ VOTES : "receives"
  CANDIDATE ||--o{ VOTES : "receives"
  CONSTITUENCY ||--o{ MUNICIPALITY : "contains"
  CONSTITUENCY ||--o{ VOTES : "recorded in"
  MUNICIPALITY ||--o{ POLLING_STATION : "contains"
  MUNICIPALITY ||--o{ VOTES : "recorded in"
  POLLING_STATION ||--o{ VOTES : "recorded at"
```

## Updated Core Election Data Model

### Key Changes (May 25, 2026):

- Removed `ELECTION_RESULT` table (merged into `CANDIDATE`)
- Added to `CANDIDATE`: shortCode, listPosition, elected, ranking, nationalVotes
- Removed from `CANDIDATE`: name_prefix (field does not exist)
- Fixed `POLLING_STATION`: postal_code ? stationId
- All field names aligned with Java implementation

### Architecture:

- **Denormalized design**: Vote aggregation at 3 levels (Constituency ? Municipality ? PollingStation)
- **Election results**: Now stored directly in Candidate table (elected, ranking, nationalVotes)
- **Multi-election support**: All entities include electionId for historical tracking
