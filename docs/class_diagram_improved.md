```mermaid
classDiagram

    %% ── Election domain ──────────────────────────────────────────────────────

    class Election {
        - id : String
        - name : String
        - electionDate : LocalDate
        - electionCategory : String
        - numberOfSeats : Long
        - preferenceThreshold : Long
        - nationalCast : Long
        - nationalTotalCounted : Long
        - nationalBlankVotes : Long
        - nationalInvalidVotes : Long
    }

    class Party {
        - id : Long
        - name : String
        - affiliationId : Long
        - elected : boolean
        - nationalVotes : Long
    }

    class Candidate {
        - id : Long
        - listPosition : Long
        - initials : String
        - firstName : String
        - lastName : String
        - gender : String
        - locality : String
        - elected : boolean
        - ranking : Long
        - shortCode : String
        - nationalVotes : Long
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
    }

    class Municipality {
        - id : Long
        - name : String
        - cast : Long
        - totalCounted : Long
        - invalidVotes : Long
        - blankVotes : Long
    }

    class PollingStation {
        - id : Long
        - stationId : String
        - name : String
        - cast : Long
        - totalCounted : Long
        - invalidVotes : Long
        - blankVotes : Long
    }

    %% ── Account / social domain ──────────────────────────────────────────────

    class Account {
        - id : UUID
        - name : String
        - email : String
        - hashedPassword : String
        - role : Role
        - profileColor : String
        - avatarUrl : String
        - memberSince : LocalDateTime
        - emailReplies : boolean
        - emailLikes : boolean
        - emailNews : boolean
    }

    class RefreshToken {
        - id : UUID
        - token : String
        - expiresAt : LocalDateTime
        - createdAt : LocalDateTime
    }

    class Forum {
        - id : Long
        - title : String
        - description : String
        - type : String
        - dateCreated : LocalDateTime
        - dateUpdated : LocalDateTime
        - deleted : boolean
        - reported : int
    }

    class Reply {
        - id : Long
        - content : String
        - dateCreated : LocalDateTime
        - dateUpdated : LocalDateTime
        - deleted : boolean
        - reported : int
    }

    class Report {
        - id : Long
        - reason : String
        - anonymous : boolean
        - createdAt : LocalDateTime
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

    class PartyFollow {
        - id : Long
        - followedAt : LocalDateTime
    }

    class UserFollow {
        - id : Long
        - createdAt : LocalDateTime
    }

    class SavedNews {
        - url : String
        - title : String
        - imageUrl : String
        - source : String
        - publishedAt : String
    }

    %% ── Stemwijzer domain ────────────────────────────────────────────────────

    class Question {
        - id : Long
        - text : String
        - category : String
    }

    class PartyPosition {
        - id : Long
        - partyName : String
        - position : Position
    }

    %% ── Wikidata cache ───────────────────────────────────────────────────────

    class WikidataCandidateCache {
        - nameKey : String
        - description : String
        - birthDate : String
        - birthPlace : String
        - imageUrl : String
        - twitterHandle : String
        - wikipediaTitle : String
    }

    class WikidataPartyCache {
        - nameKey : String
        - logoUrl : String
        - websiteUrl : String
        - description : String
        - politicalPosition : String
        - leader : String
        - wikipediaTitle : String
    }

    %% ── Election domain relations ────────────────────────────────────────────

    Election "1" --> "0..*" Party : has
    Election "1" --> "1..*" Constituency : divided into
    Election "1" --> "0..*" Candidate : has
    Election "1" --> "0..*" Municipality : has
    Election "1" --> "0..*" PollingStation : has

    Party "1" --> "0..*" Candidate : has
    Candidate "0..*" --> "1" Party : belongs to

    Constituency "1" --> "1..*" Municipality : contains
    Municipality "1" --> "1..*" PollingStation : contains

    Votes "0..*" --> "1" Party : for
    Votes "0..*" --> "0..1" Candidate : for

    %% ── Account / social relations ───────────────────────────────────────────

    Account "1" --> "0..*" RefreshToken : has
    Account "1" --> "0..*" Forum : authors
    Account "1" --> "0..*" Reply : authors
    Account "0..*" --> "0..*" Forum : likes
    Account "0..*" --> "0..*" Reply : likes
    Account "1" --> "0..*" SavedNews : bookmarks
    Account "1" --> "0..*" Notification : receives

    Forum "0..*" --> "0..1" Election : about
    Forum "0..*" --> "0..1" Party : about
    Forum "1" --> "0..*" Reply : has
    Reply "0..1" --> "0..*" Reply : parent of

    Notification "0..*" --> "0..1" Party : mentions
    Notification "0..*" --> "0..1" Forum : links to

    PartyFollow "0..*" --> "1" Account : follower
    PartyFollow "0..*" --> "1" Party : follows
    PartyFollow "0..*" --> "1" Election : in

    Report "0..*" --> "0..1" Forum : targets
    Report "0..*" --> "0..1" Reply : targets
    Report "0..*" --> "0..1" Account : filed by

    UserFollow "0..*" --> "1" Account : follower
    UserFollow "0..*" --> "1" Account : following

    %% ── Stemwijzer relations ─────────────────────────────────────────────────

    PartyPosition "0..*" --> "1" Question : answers
    PartyPosition "0..*" --> "0..1" Party : position of
```
