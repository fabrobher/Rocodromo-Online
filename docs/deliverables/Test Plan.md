# Test Plan

## 1. Introduction

This document describes how to verify the user stories of the **Rocódromo** web version, **Design and Testing I** Group 1 project. It records automated coverage and browser checks for the multiplayer flow and interface.

## 2. Scope

The scope of this test plan includes:

- Unit tests.
  - Unit backend tests including service or repository tests
  - Frontend unit tests: tests of the javascript functions created in the frontend.
  - Unit user interface tests. They use the user interface of our front components.
- Integration tests. In our case they are mainly controller tests.
- Functional tests in browser from the waiting room to the results screen, and access to the manual with and without session.

## 3. Test Strategy

### 3.1 Types of Tests

#### 3.1.1 Unit Tests
Unit tests will be carried out to verify the proper functioning of individual software components. Test automation tools such as **JUnit** in the backend and Jest will be used for front testing.

#### 3.1.2 Integration Tests
The integration tests will focus on assessing the interaction between the different modules or components of the system, we will perform them at API level, testing our Spring controllers.

## 4. Tools and Test Environment

### 4.1 Tools
- **Maven**: Dependency management and test execution.
- **JUnit**: Unit test framework.
- **JaCoCo**: Generation of code coverage reports.
- **Jest**: Framework for unit tests in javascript.
- **React Testing Library**: Tests React components from the user's perspective.

### 4.2 Test environment
The tests will be carried out in the development environment and, eventually, in the continuous integration server test environment.

## 5. Test planning

### 5.1 Test coverage

JaCoCo generates the backend report in `target/site/jacoco/index.html` during the `prepare-package` phase of Maven.

From the project root, run the tests and generate the coverage report.

**Windows (CMD):**

```cmd
mvnw.cmd clean verify
start "" "target\site\jacoco\index.html"
```

**Windows (PowerShell):**

```powershell
.\mvnw.cmd clean verify
Start-Process target/site/jacoco/index.html
```

**Linux and macOS:**

```bash
./mvnw clean verify
```

Open `target/site/jacoco/index.html` in a browser. The **Total** row shows overall backend coverage. The **Cov.** column next to **Missed Instructions** shows instruction coverage, which is used to assess the 70% target in this plan. The second **Cov.** column shows branch coverage. Line, method and class counters are also available. The file `target/site/jacoco/jacoco.xml` contains the complete report data.

To measure frontend coverage with Jest and React Testing Library, run the following from the project root:

```cmd
cd frontend
npm.cmd test -- --watchAll=false --runInBand --coverage
```

On Linux and macOS, use `npm` in place of `npm.cmd`. The **All files** row in the Jest summary shows overall statement, branch, function and line coverage. The HTML report is available at `frontend/coverage/lcov-report/index.html`. Open it in a browser or run `start "" "coverage\lcov-report\index.html"` from `frontend/` in CMD.

### 5.2 Traceability with automated tests

[MatchServiceTest](../../src/test/java/es/us/dp1/lx_xy_24_25/Rocodromo/match/MatchServiceTest.java) tests check game rules. [MatchControllerTest](../../src/test/java/es/us/dp1/lx_xy_24_25/Rocodromo/match/MatchControllerTest.java) tests check HTTP responses for match operations.

| Stories | Available tests | What is verified |
| --- | --- | --- |
| HU-02 and HU-06 | `setPlayerStateInMatch_ok_and_badRequest`, `movePlayer_ok_and_badRequest` | The API accepts valid actions and returns an error when they are rejected. |
| HU-03 | `deleteShortestRopeFromCurrentPlayer_returns_rope_and_updates_gameboard`, `assignLongerRopeBasedOnCarabiners_rejectsFullInventory` | The shortest rope of the chosen color is returned and it is refused to take another long one with the full inventory. |
| HU-04 and HU-05 | `assignShortestRopeToCurrentPlayer_assigns_rope_and_updates_entities`, `assignLongerRopeBasedOnCarabiners_selects_correct_longer_rope`, `addCarabinerToShortestRope_updates_counts_and_saves`, `changeTurn_advances_to_next_player_and_updates_states` | The inventory, the carabiners and the active player are updated. |
| HU-08 and HU-14 | `movePlayerToHold_countsFreeStartAndEndsTurnAfterThirdClimb`, `movePlayerToHold_allowsFreeStartWithoutRopesAndAutomaticallyEndsTurn`, `movePlayerToHold_firstMove_above15_throws` | The free start counts, the height limit is valid and the turn ends at the third valid movement or when the ropes are exhausted. |
| HU-10, HU-11 and HU-15 | `stick_success_activatesFinalRound_and_changesTurn_fixedStage`, `stick_triggers_finish_and_setsWinners_fixedStage`, `stick_throws_when_player_not_on_level3` | Sticking enables the final round from the required level and the winners are recorded when the turn target is reached. |
| HU-13 and HU-16 | `movePlayerToHold_withRope_fall_setsPreparing_and_returnsRopeToGameboard_fixedLength`, `movePlayerToHold_withRope_succeeds_removeRopeFromPlayer_and_addToGameboard` | The rope returns to the reserve both after a fall and after a valid movement. |
| HU-17 | `endTurn_passesTurnDuringPreparationWithoutTakingARope`, `endTurn_passesTurnAfterSuccessfulClimb`, `endTurn_rejectsWhenNoActionWasChosen`, `endTurn_rejectsClimbingWhenNoClimbHasSucceeded`, `endTurn_rejectsAnotherPlayer` | The turn can be given during preparation or after a successful climb. The other states and the access of another player are rejected. |
| HU-18 | `createMatch_returns_created`, `addPlayerToMatch_success`, `startMatch_sets_status_ok` | The endpoints support creating the game, incorporating a player and starting the game. |
| HU-19 | [AppNavbar.test.js](../../frontend/src/AppNavbar.test.js) | The link to the manual is public and appears next to **Matches** when you log in. |

#### Additional regression coverage

| Stories | Automated tests | Expected outcome |
| --- | --- | --- |
| HU-01 | `initializeMatch_generates_sections_holds_and_full_rope_reserve` | Three levels, two sections per level, initialized holds and four ropes per color with required lengths. |
| HU-04 | `addCarabinerToShortestRope_rejects_empty_inventory`, `addCarabinerToShortestRope_rejects_rope_at_carabiner_limit`, `RopeBoard.test.js` | The carabiners are rejected without stocks or when they reach the limit. The interface deactivates these actions. |
| HU-06, HU-07, HU-09, HU-12 | `movePlayerToHold_rejects_occupied_hold_without_changing_position`, `movePlayerToHold_ends_turn_after_three_missing_rope_attempts`, `GameboardView.test.js` | The position is kept when attempting an occupied hold, the turn ends on the third attempt without a matching rope and only reachable holds are highlighted. |
| HU-13, HU-16 | `movePlayerToHold_fall_of_highest_player_automatically_ends_turn` | The leader retains his hold, returns the used rope and cedes the turn. |
| HU-17 | `PlayerArea.test.js`, `MatchPlay.test.js` | The active player, the board and the reserve are updated after an action. The server errors are shown and duplicate requests are avoided. |
| HU-18 | `addPlayerToMatch_rejects_fifth_player`, `MatchLobby.test.js`, `CreateMatch.test.js`, `MatchListing.test.js` | The fifth player is rejected, lobby readiness and navigation after the countdown are checked. |
| HU-20 to HU-22 | `AccountAccessTests`, `AuthControllerTests`, `AuthServiceTests`, `UserServiceTests`, `UserControllerTests`, `UserListAdmin.test.js` | Registration, authentication, profile ownership, user management, last administrator protection and password exclusion from responses. |
| Security and API contract | `OpenApiContractTests`, `MatchControllerTest` | The OpenAPI contract and API responses reflect the permissions and validations of operations. |
| HU-01, HU-18 | `generatedBoardAndReserveAreAvailableThroughPublicApi`, `lobbyReadinessChangesOnlyForTheAuthenticatedParticipant` (`AccountAccessTests`) | The actual board and rope supply are serialized correctly; authenticated participants can modify only their own readiness state. |
| HU-02, HU-03, HU-04 | `chosenActionCannotBeChangedDuringTheSameTurn`, `shortestRopeCannotBeTakenWithFullInventory`, `longerRopeRequiresCarabinersOnTheShortest`, `returningRopeRequiresMatchingColorInInventory` | Rejected operations preserve the inventory, turn and chosen action. |
| HU-03, HU-04 | `MatchControllerTest` | The endpoints for taking, returning and modifying ropes respond correctly to accepted and rejected operations. |
| HU-20, HU-22 | `InitialAdminTest`, `JwtUtilsTest`, `currentSessionReportsIdentityWithoutExposingPassword` (`AccountAccessTests`) | Initial administrator credential creation and recovery, rejection of invalid or expired JWTs, and session information without exposing passwords. |
| HU-01 to HU-18 | `MatchServiceUnitTest` together with `MatchServiceTest` | Match queries and deletion, participant and state validation, rope management, falls, turn changes and final ranking, including defensive cases involving incomplete data. |
| HU-10, HU-11, HU-15, HU-18 | `MatchTest`, `MatchControllerTest` | Match completion with a valid turn target, partial edits, joining without duplicate participants, access controls and match error responses. |
| Security and API contract | `ExceptionHandlerControllerTest`, `MatchControllerTest` | Consistent HTTP responses to invalid requests, data conflicts, missing resources, access denial and unexpected errors, as well as the legacy resource ownership response contract. |
| HU-06, HU-09, HU-18 | `HoldServiceTest`, `HoldMapperTest`, `PlayerServiceTest` | Hold queries, distance calculation, occupancy updates and DTO conversion, as well as identification of the authenticated player in a match and handling of missing players or identities. |

#### Implementation and recording of results

- Backend (from the root): `./mvnw test` or `./mvnw.cmd test` on Windows. Surefire reports are found in `target/surefire-reports/`.
- Frontend (from `frontend/`): `npm test -- --watchAll=false --runInBand`.
- Record the number of tests executed, failures and errors, and consult the JaCoCo report after generating the package. The 70% target requires checking the coverage report.
- The browser checks are recorded separately, with date, environment, observed result and incidences. Passing automated tests alone does not establish that multiplayer works between two physical computers.

| Latest automated run (2027-01-01) | Executed | Passed | Failures and errors |
| --- | ---: | ---: | ---: |
| Backend (JUnit 5, Maven) | 213 | 213 | 0 |
| Frontend (Jest, React Testing Library) | 21 | 21 | 0 |

The JaCoCo report regenerated after expanding the tests records 92.68% instruction coverage, 93.57% line coverage and 81.32% branch coverage. Instruction coverage exceeds the 70% target. `MatchService`, `MatchController`, `Match`, `HoldService`, `HoldMapper` and `PlayerService` reach 100% instruction, line, branch and method coverage through unit and integration tests. `ExceptionHandlerController` reaches 100% instruction, line and method coverage; JaCoCo reports no branches in this class. The `InitialAdmin` and `JwtUtils` classes reach 100% line coverage. Frontend coverage and the complete manual test run remain to be recorded.

### 5.3 Browser checks

For multiplayer cases, start the backend and front end according to the [README](../../README.en.md) and use two independent sessions. Repeat interface checks with a desktop width and one mobile.

| Case | Stories | Steps and expected result |
| --- | --- | --- |
| PF-01. Check the manual | HU-19 | Open `/manual` without session, change between the three languages and open a direct link in French. Check the index and link to **Login**. With session, open **Manual** next to **Matches** and return to the list from the guide. |
| PF-02. Start from the waiting room | HU-18 | Create a private game, copy the code and join from another session. Check the individual states and allow the screen width to use the controls. Mark **Ready** to both and check the five-second countdown and the opening of the board. |
| PF-03. Choose and give the turn | HU-02, HU-05 and HU-17 | Move through the board before choosing and verifying that the notice is still visible in both sessions. Choose **Preparing** and try **End turn** on the board or under **Players** without rope. Repeat after a valid climb leaving the active turn. The active player's name should be updated in both sessions. |
| PF-04. Read the reservation | HU-01 | Open and fold **Players** and compare the horizontal position of the reserve. Check the ascending order of length, the color of the names and the common typography in departure, lobby and manual. |
| PF-05. Manage equipment | HU-03 and HU-04 | Fill the inventory with three ropes. The actions of taking are disabled and **Return rope** is highlighted for the colors of the inventory. Return one, add a carabiner to the shortest rope of a group and check the length of the **Skip** option. Taking that rope ends the turn. |
| PF-06. Climb and solve errors | HU-06 to HU-09, HU-12 to HU-14 and HU-16 | Check the distance shown when passing the cursor through a hold. Try a busy hold, three attempts without the required color and an insufficient rope both while leading and while behind another player. Check the messages, the turn change or compensation and return of the rope. With sufficient equipment, chain three valid movements and check the turn change. |
| PF-07. Review the final round | HU-10, HU-11 and HU-15 | Stick on the third level and check that the result appears when the rest equals the completed turns. Check with a game or test data that, at equal level and height, several winners are shown. |
| PF-08. Open the list and recognize the status | Interface | Press **View matches** from the cover. Check the list for an unstarted game, an ongoing game and a finished one. All three states show different text and colors. |
| PF-09. Registration and profile | HU-20, HU-21 | Register a player, try a duplicate username, log out, log in and edit your own profile. Check that you refuse access to the other profile. |
| PF-10. Administration | HU-22 | Login as an administrator, create a player and another administrator, edit a password, modify a role and check the protection of the last administrator. |
| PF-11. Local network | HU-23 | Open the frontend from two computers on the same network, enter with different users, join the same game and check the synchronization of turns, holds and the rope supply. |
| PF-12. API contract | Security | Open Swagger UI, check the JSON and YAML specification, authenticate an account and test the operations allowed and rejected according to their role and participation. |

## 6. Acceptance criteria

- All unit tests must be successfully carried out before the final delivery of the project.
- The code coverage should be at least 70%.
- There should be no critical failure in integration tests and functionality.

## 7. Conclusion

This test plan sets the structure and criteria to ensure the quality of the developed software. It is the responsibility of the development and testing team to follow this plan to ensure the delivery of a functional and error-free product.
