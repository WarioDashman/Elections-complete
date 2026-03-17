```mermaid
classDiagram

class Election {
  - id : String
  - name : String
  - label : String
  - category : String
  - issueDate : LocalDate
  - electionDate : LocalDate
  - nominationDate : LocalDate
  - totalVotes : int
  - rejectedVotes : int
  - blankVotes : int
  + Election()
  + Election(id : String, name : String, label : String, category : String, issueDate : LocalDate, electionDate : LocalDate, nominationDate : LocalDate, totalVotes : int, rejectedVotes : int, blankVotes : int)
  + getId() String
  + setId(id : String)
  + getName() String
  + setName(name : String)
  + getLabel() String
  + setLabel(label : String)
  + getCategory() String
  + setCategory(category : String)
  + getIssueDate() LocalDate
  + setIssueDate(issueDate : LocalDate)
  + getElectionDate() LocalDate
  + setElectionDate(electionDate : LocalDate)
  + getNominationDate() LocalDate
  + setNominationDate(nominationDate : LocalDate)
  + getTotalVotes() int
  + setTotalVotes(totalVotes : int)
  + getRejectedVotes() int
  + setRejectedVotes(rejectedVotes : int)
  + getBlankVotes() int
  + setBlankVotes(blankVotes : int)
}

class Party {
  - id : Long
  - election : Election
  - name : String
  + Party()
  + Party(id : Long, election : Election, name : String)
  + getId() Long
  + setId(id : Long)
  + getElection() Election
  + setElection(election : Election)
  + getName() String
  + setName(name : String)
}

class VotesLocation {
  - id : Long
  - election : Election
  - name : String
  - label : String
  - totalVotes : int
  - rejectedVotes : int
  - blankVotes : int
  + VotesLocation()
  + VotesLocation(id : Long, election : Election, name : String, label : String, totalVotes : int, rejectedVotes : int)
  + getId() Long
  + setId(id : Long)
  + getElection() Election
  + setElection(election : Election)
  + getName() String
  + setName(name : String)
  + getLabel() String
  + setLabel(label : String)
  + getTotalVotes() int
  + setTotalVotes(totalVotes : int)
  + getRejectedVotes() int
  + setRejectedVotes(rejectedVotes : int)
  + getBlankVotes() int
  + setBlankVotes(blankVotes : int)
}

class Constituency {
  + Constituency()
  + Constituency(id : Long, election : Election)
}

class Municipality {
  - constituency : Constituency
  + Municipality()
  + Municipality(id : Long, election : Election, constituency : Constituency)
  + getConstituency() Constituency
  + setConstituency(constituency : Constituency)
}

class PollingStation {
  - municipality : Municipality
  - postalCode : String
  - latitude : Double
  - longitude : Double
  + PollingStation()
  + PollingStation(id : Long, election : Election, municipality : Municipality, postalCode : String, latitude : Double, longitude : Double)
  + getMunicipality() Municipality
  + setMunicipality(municipality : Municipality)
}

%% Inheritance
Constituency --|> VotesLocation
Municipality --|> VotesLocation
PollingStation --|> VotesLocation
PollingStation ..> Municipality
Municipality ..> Constituency
VotesLocation ..> Election
Party ..> Election

```