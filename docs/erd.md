```mermaid
erDiagram
    ELECTION {
        string id PK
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
    REPORTING_UNIT {
        string id PK
        string election_id FK
        string dtype
        string name
        string constituency_id FK
        string municipality_id FK
        string postal_code
        int cast
        int total_counted
        int invalid_votes
        int blank_votes
    }
    VOTES {
        long id PK
        string reporting_unit_id FK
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
    ELECTION ||--o{ REPORTING_UNIT : "held in"
    ELECTION ||--o{ ELECTION_RESULT : "produces"
    PARTY ||--o{ CANDIDATE : "lists"
    PARTY ||--o{ VOTES : "receives"
    PARTY ||--o{ ELECTION_RESULT : "appears in"
    CANDIDATE ||--o{ VOTES : "receives"
    CANDIDATE ||--o{ ELECTION_RESULT : "appears in"
    REPORTING_UNIT ||--o{ VOTES : "records"
    REPORTING_UNIT ||--o{ REPORTING_UNIT : "contains"
```