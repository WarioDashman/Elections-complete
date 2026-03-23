```mermaid
erDiagram
  ELECTION {
    long id PK
    string name
    string category
    string sub_category
    date election_date
    date nomination_date
  }
  PARTY {
    long id PK
    string election_id FK
    string registered_name
  }
  CANDIDATE {
    long id PK
    long party_id FK
    string short_code
    string initials
    string first_name
    string name_prefix
    string last_name
    string gender
    string locality
  }
  CONSTITUENCY {
    long id PK
    string election_id FK
    string name
    int cast
    int total_counted
    int invalid_votes
    int blank_votes
  }
  MUNICIPALITY {
    long id PK
    string election_id FK
    string constituency_id FK
    string name
    int cast
    int total_counted
    int invalid_votes
    int blank_votes
  }
  POLLING_STATION {
    long id PK
    string election_id FK
    string municipality_id FK
    string name
    string postal_code
    int cast
    int total_counted
    int invalid_votes
    int blank_votes
  }
  VOTES {
    long id PK
    string constituency_id FK
    string municipality_id FK
    string polling_station_id FK
    long party_id FK
    long candidate_id FK
    int valid_votes
  }
  ELECTION_RESULT {
    long id PK
    string election_id FK
    long party_id FK
    long candidate_id FK
    int ranking
    boolean elected
  }

  ELECTION ||--o{ PARTY : "has"
  ELECTION ||--o{ CONSTITUENCY : "held in"
  ELECTION ||--o{ MUNICIPALITY : "held in"
  ELECTION ||--o{ POLLING_STATION : "held in"
  ELECTION ||--o{ ELECTION_RESULT : "produces"
  CONSTITUENCY ||--o{ MUNICIPALITY : "contains"
  MUNICIPALITY ||--o{ POLLING_STATION : "contains"
  PARTY ||--o{ CANDIDATE : "lists"
  PARTY ||--o{ VOTES : "receives"
  PARTY ||--o{ ELECTION_RESULT : "appears in"
  CANDIDATE ||--o{ VOTES : "receives"
  CANDIDATE ||--o{ ELECTION_RESULT : "appears in"
  CONSTITUENCY ||--o{ VOTES : "records"
  MUNICIPALITY ||--o{ VOTES : "records"
  POLLING_STATION ||--o{ VOTES : "records"
```