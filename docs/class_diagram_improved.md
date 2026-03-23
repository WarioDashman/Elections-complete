```mermaid
classDiagram
    class Election {
        - id : int
        - name : String
        - category : String
        - subCategory : String
        - electionDate : LocalDate
        - nominationDate : LocalDate
    }

    class Party {
        - id : int
        - name : String
    }

    class Candidate {
        - id : int
        - shortCode : String
        - initials : String
        - firstName : String
        - namePrefix : String
        - lastName : String
        - gender : String
        - locality : String
    }

    class Constituency {
        - id : int
        - name : String
    }

    class Municipality {
        - id : int
        - name : String
    }

    class PollingStation {
        - id : int
        - name : String
        - postalCode : String
    }

    class VotesPerParty {
        - validVotes : int
    }

    class VotesPerCandidate {
        - validVotes : int
    }

    class VotesSummary {
        - totalCast : int
        - totalCounted : int
        - invalidVotes : int
        - blankVotes : int
    }

    Election "1" --> "1..*" Party : has
    Election "1" --> "1..*" Constituency : divided into

    Party "1" --> "1..*" Candidate : has

    Constituency "1" --> "1..*" Municipality : contains
    Municipality "1" --> "1..*" PollingStation : contains

    VotesPerParty "1..*" --> "1" Party : for
    VotesPerParty "1..*" --> "1" PollingStation : at
    VotesPerParty "1..*" --> "1" Municipality : at
    VotesPerParty "1..*" --> "1" Constituency : at

    VotesPerCandidate "1..*" --> "1" Candidate : for
    VotesPerCandidate "1..*" --> "1" PollingStation : at
    VotesPerCandidate "1..*" --> "1" Municipality : at
    VotesPerCandidate "1..*" --> "1" Constituency : at

    VotesSummary "1" --> "1" PollingStation : summarises
    VotesSummary "1" --> "1" Municipality : summarises
    VotesSummary "1" --> "1" Constituency : summarises
```