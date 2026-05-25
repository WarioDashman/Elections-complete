# Diagram Update Report - May 25, 2026
## Executive Summary
The existing ERD and Class diagrams were **OUTDATED**. I've audited them and created corrected versions.
## 🔴 ISSUES FOUND & FIXED
### 1. **Non-existent ELECTION_RESULT Table**
- Was shown as separate entity - NOT in codebase
- Reality: Results stored directly in Candidate fields (elected, ranking, nationalVotes)
### 2. **Candidate Fields - Missing 6, Wrong 1**
Missing: shortCode, listPosition, elected, ranking, nationalVotes
Removed: name_prefix (never existed)
### 3. **PollingStation Fields**  
- Diagram showed: postal_code ❌
- Actual code: stationId ✅
### 4. **18+ Entities Not Documented**
Missing: Account, Forum, Reply, PartyFollow, Notification, Report, etc.
## ✅ FILES UPDATED
### Original Diagrams (Fixed)
- erd_improved.md - Candidate fields corrected
- class_diagram_improved.md - ELECTION_RESULT removed
### New Diagrams
- erd_core_elections.md - Clean election system only
- erd_full_system.md - All 18+ entities
## 🎯 USE erd_core_elections.md as primary diagram!