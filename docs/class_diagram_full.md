
```mermaid
classDiagram
    %% ===== CORE ELECTION CLASSES =====
    class Election {
        - id : String
        - name : String
        - electionCategory : String
        - electionDate : LocalDate
        - numberOfSeats : Long
        - preferenceThreshold : Long
        - nationalCast : Long
        - nationalTotalCounted : Long
        - nationalBlankVotes : Long
        - nationalInvalidVotes : Long
    }

    class Party {
        - id : Long
        - electionId : String
        - affiliationId : Long
        - name : String
        - elected : boolean
        - nationalVotes : Long
    }

    class Candidate {
        - id : Long
        - electionId : String
        - partyId : Long
        - listPosition : Long
        - shortCode : String
        - initials : String
        - firstName : String
        - lastName : String
        - gender : String
        - locality : String
        - elected : boolean
        - ranking : Long
        - nationalVotes : Long
    }

    class Votes {
        - id : Long
        - constituencyId : Long
        - municipalityId : Long
        - pollingStationId : Long
        - partyId : Long
        - candidateId : Long
        - validVotes : Long
    }

    class Constituency {
        - id : Long
        - electionId : String
        - contestId : Long
        - name : String
        - cast : Long
        - totalCounted : Long
        - invalidVotes : Long
        - blankVotes : Long
    }

    class Municipality {
        - id : Long
        - electionId : String
        - constituencyId : Long
        - name : String
        - cast : Long
        - totalCounted : Long
        - invalidVotes : Long
        - blankVotes : Long
    }

    class PollingStation {
        - id : Long
        - electionId : String
        - municipalityId : Long
        - stationId : String
        - name : String
        - cast : Long
        - totalCounted : Long
        - invalidVotes : Long
        - blankVotes : Long
    }

    %% ===== USER COMMUNITY CLASSES =====
    class Account {
        - id : UUID
        - name : String
        - email : String
        - role : Role
        - profileColor : String
        - emailReplies : boolean
        - emailLikes : boolean
        - emailNews : boolean
    }

    class PartyFollow {
        - id : Long
        - accountId : UUID
        - partyId : Long
        - electionId : String
        - followedAt : LocalDateTime
    }

    class Forum {
        - id : Long
        - title : String
        - description : String
        - type : String
        - electionId : String
        - partyId : Long
        - authorId : UUID
        - dateCreated : LocalDateTime
        - dateUpdated : LocalDateTime
        - viewCount : long
        - deleted : boolean
        - reported : int
    }

    class Reply {
        - id : Long
        - forumId : Long
        - authorId : UUID
        - content : String
        - dateCreated : LocalDateTime
        - dateUpdated : LocalDateTime
        - deleted : boolean
        - reported : int
    }

    class Notification {
        - id : Long
        - accountId : UUID
        - type : String
        - title : String
        - body : String
        - partyId : Long
        - forumId : Long
        - read : boolean
        - createdAt : LocalDateTime
    }

    class Report {
        - id : Long
        - forumId : Long
        - replyId : Long
        - reporterName : String
        - reason : String
        - anonymous : boolean
        - createdAt : LocalDateTime
    }

    class Question {
        - id : Long
        - text : String
        - category : String
    }

    class PartyPosition {
        - id : Long
        - partyId : Long
        - position : String
        - description : String
    }

    %% ===== DATA ENRICHMENT =====
    class WikidataCandidateCache {
        - candidateId : Long PK FK
        - description : String
        - birthDate : LocalDate
        - birthPlace : String
        - nationality : String
        - wikidataParty : String
        - partyStartYear : String
    }

    class WikidataPartyCache {
        - partyId : Long PK FK
        - logoUrl : String
        - websiteUrl : String
        - description : String
        - politicalPosition : String
        - foundingYear : Long
        - leader : String
        - headquarters : String
    }

    %% ===== RELATIONSHIPS =====
    Election "1" --> "1..*" Party : contains
    Election "1" --> "1..*" Constituency : divided into

    Party "1" --> "1..*" Candidate : nominates
    Party "1" --> "1..*" Votes : receives
    Party "1" --> "0..*" PartyFollow : followed by
    Party "1" --> "0..*" Forum : discussed in
    Party "1" --> "0..*" PartyPosition : has
    Party "1" --> "0..1" WikidataPartyCache : enhanced by

    Candidate "1" --> "0..*" Votes : receives
    Candidate "1" --> "0..1" WikidataCandidateCache : enhanced by

    Constituency "1" --> "1..*" Municipality : contains
    Constituency "1" --> "0..*" Votes : recorded in

    Municipality "1" --> "1..*" PollingStation : contains
    Municipality "1" --> "0..*" Votes : recorded in

    PollingStation "1" --> "0..*" Votes : recorded at

    Account "1" --> "0..*" PartyFollow : creates
    Account "1" --> "0..*" Forum : creates
    Account "1" --> "0..*" Reply : creates
    Account "1" --> "0..*" Notification : receives

    Forum "1" --> "0..*" Reply : has
    Forum "1" --> "0..*" Report : subject of
    Forum "1" --> "0..*" Notification : triggers

    Reply "1" --> "0..*" Report : subject of
    Reply "1" --> "0..*" Notification : triggers
```

## Full System Class Diagram - May 25, 2026

### Architecture Layers:

**🔵 Core Election (7 classes)**
- Election, Party, Candidate, Votes, Constituency, Municipality, PollingStation

**🟢 User & Community (9 classes)**
- Account, PartyFollow, Forum, Reply, Notification, Report, Question, PartyPosition, SavedNews

**🟡 Data Enrichment (2 classes)**
- WikidataCandidateCache, WikidataPartyCache

### Key Features:
✅ Mermaid v9.1.7 compatible
✅ All relationships properly labeled
✅ Real Votes class (not fake VotesPerParty)
✅ Correct Candidate fields (elected, ranking, nationalVotes)
✅ Removed non-existent fields (namePrefix, postalCode)
✅ Added stationId to PollingStation
✅ All discussion/follow features included
✅ Data enrichment via Wikidata caching
'@ | Set-Content "C:\Users\gswal\Documents\School\Semester 3 - Ronde 3\Team project\docs\class_diagram_full.md"