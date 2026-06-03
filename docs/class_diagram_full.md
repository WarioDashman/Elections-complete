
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
        - parties : List~Party~
        - candidates : List~Candidate~
        - constituencies : List~Constituency~
        - municipalities : List~Municipality~
        - pollingStations : List~PollingStation~
        - forums : List~Forum~
    }

    class Party {
        - id : Long
        - name : String
        - affiliationId : Long
        - elected : boolean
        - nationalVotes : Long
        - candidates : List~Candidate~
        - forums : List~Forum~
        - votes : List~Votes~
    }

    class Candidate {
        - id : Long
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
        - votes : List~Votes~
    }

    class Votes {
        - id : Long
        - validVotes : Long
    }

    class Constituency {
        - id : Long
        - contestId : Long
        - name : String
        - cast : Long
        - totalCounted : Long
        - invalidVotes : Long
        - blankVotes : Long
        - municipalities : List~Municipality~
        - votes : List~Votes~
    }

    class Municipality {
        - id : Long
        - name : String
        - cast : Long
        - totalCounted : Long
        - invalidVotes : Long
        - blankVotes : Long
        - pollingStations : List~PollingStation~
        - votes : List~Votes~
    }

    class PollingStation {
        - id : Long
        - stationId : String
        - name : String
        - cast : Long
        - totalCounted : Long
        - invalidVotes : Long
        - blankVotes : Long
        - votes : List~Votes~
    }

    %% ===== USER COMMUNITY CLASSES =====
    class Account {
        - id : UUID
        - name : String
        - email : String
        - hashedPassword : String
        - role : Role
        - profileColor : String
        - avatarUrl : String
        - emailReplies : boolean
        - emailLikes : boolean
        - emailNews : boolean
        - dateCreated : LocalDateTime
        - bookmarkedForumIds : Set~Long~
        - bookmarkedNews : Set~SavedNews~
        - forums : List~Forum~
        - replies : List~Reply~
    }

    class RefreshToken {
        - id : UUID
        - token : String
        - expiresAt : LocalDateTime
        - createdAt : LocalDateTime
    }

    class PartyFollow {
        - id : Long
        - followedAt : LocalDateTime
    }

    class UserFollow {
        - id : Long
        - createdAt : LocalDateTime
    }

    class Forum {
        - id : Long
        - title : String
        - description : String
        - type : String
        - dateCreated : LocalDateTime
        - dateUpdated : LocalDateTime
        - viewCount : long
        - likeCount : int
        - deleted : boolean
        - reported : int
        - replies : List~Reply~
        - likedBy : Set~Account~
    }

    class Reply {
        - id : Long
        - content : String
        - dateCreated : LocalDateTime
        - dateUpdated : LocalDateTime
        - deleted : boolean
        - reported : int
        - likedBy : Set~Account~
    }

    class Notification {
        - id : Long
        - type : String
        - title : String
        - body : String
        - partyName : String
        - actorId : String
        - actorName : String
        - read : boolean
        - createdAt : LocalDateTime
    }

    class Report {
        - id : Long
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
        - position : String
        - partyName : String
        - description : String
    }

    class SavedNews {
        - url : String
        - title : String
        - imageUrl : String
        - source : String
        - publishedAt : String
    }

    %% ===== DATA ENRICHMENT =====
    class WikidataCandidateCache {
        - nameKey : String
        - description : String
        - birthDate : String
        - birthPlace : String
        - nationality : String
        - party : String
        - partyStartYear : String
        - imageUrl : String
        - wikipediaTitle : String
        - twitterHandle : String
        - spouse : String
        - religion : String
        - ethnicity : String
        - height : String
        - nickname : String
    }

    class WikidataPartyCache {
        - nameKey : String
        - logoUrl : String
        - websiteUrl : String
        - description : String
        - politicalPosition : String
        - foundingYear : Integer
        - leader : String
        - headquarters : String
        - wikipediaTitle : String
        - historyText : String
        - wikidataFetched : boolean
        - wikipediaFetched : boolean
    }

    %% ===== CORE ELECTION RELATIONSHIPS =====
    Election "1" o-- "0..*" Party           : has
    Election "1" o-- "0..*" Candidate       : has
    Election "1" o-- "0..*" Constituency    : divided into
    Election "1" o-- "0..*" Municipality    : has
    Election "1" o-- "0..*" PollingStation  : has
    Election "1" o-- "0..*" Forum           : discussed in

    Party "1" o-- "0..*" Candidate          : nominates
    Party "1" o-- "0..*" Votes              : receives
    Party "1" o-- "0..*" Forum              : discussed in

    Candidate "1" o-- "0..*" Votes          : receives

    Constituency "1" o-- "1..*" Municipality : contains
    Constituency "1" o-- "0..*" Votes        : recorded in

    Municipality "1" o-- "1..*" PollingStation : contains
    Municipality "1" o-- "0..*" Votes          : recorded in

    PollingStation "1" o-- "0..*" Votes : recorded at

    %% ===== USER COMMUNITY RELATIONSHIPS =====
    Account "1" o-- "0..*" Forum         : authors
    Account "1" o-- "0..*" Reply         : authors
    Account "1" o-- "0..*" RefreshToken  : has
    Account "1" o-- "0..*" Notification  : receives
    Account "1" o-- "0..*" PartyFollow   : creates
    Account "1" o-- "0..*" Report        : files

    Forum "1" o-- "0..*" Reply        : has
    Forum "1" o-- "0..*" Report       : subject of
    Forum "1" o-- "0..*" Notification : triggers
    Forum "0..*" -- "0..*" Account    : likedBy

    Reply "1" o-- "0..*" Report       : subject of
    Reply "0..*" -- "0..*" Account    : likedBy
    Reply "0..1" --> "0..1" Reply     : parentReply

    %% ===== JOIN / BRIDGE ENTITIES =====
    PartyFollow --> Account   : account
    PartyFollow --> Party     : party
    PartyFollow --> Election  : election

    UserFollow --> Account : follower
    UserFollow --> Account : following

    Notification --> Account : account
    Notification --> Party   : party
    Notification --> Forum   : forum

    Report --> Forum   : forum
    Report --> Reply   : reply
    Report --> Account : reporter

    RefreshToken --> Account : account

    %% ===== VOTING GUIDE =====
    PartyPosition --> Question : question
    PartyPosition --> Party    : party

    %% ===== DATA ENRICHMENT =====
    Candidate "1" --> "0..1" WikidataCandidateCache : enriched by
    Party "1" --> "0..1" WikidataPartyCache         : enriched by
```
