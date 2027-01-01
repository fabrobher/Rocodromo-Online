# System Requirements Analysis

## Introduction

Rocodromo is a competitive board game that simulates a sport climbing race between players. Its main functionality is to offer a playful and strategic experience in which participants must manage resources (ropes and carabiners) to climb as high as possible on a modular wall built with interchangeable sections.

This game provides value as an entertainment tool for children and adults, promoting tactical planning, resource management and decision-making under pressure. In addition, its accessible mechanics allows for quick games, making it an excellent option for short game sessions.

## Objectives of implementation

- Simulate the experience of a climbing competition.
- Design a dynamic, accessible and replayable game system.
- Promote interaction between players and promote strategy.
- Implement a solid and synchronized starting flow for several players, ensuring the consistency of the game status.
- Integrate traceability, reliability and safety measures to ensure proper operation in multi-user environments.
- Apply design, layer separation and repository patterns.


## Number of players allowed

- **Minimum:** 2 players.  
- **Maximum:** 4 players.

## Typical match flow

1. **Start:** each player starts at the base of the climbing wall.
2. **Turns:** in turn, a player can:
   - Prepare (get ropes to climb).
   - Climb (use the ropes to ascend by sections of the climbing wall).
3. **Progress:** players climb a wall composed of three levels (easy, medium and difficult).
4. **Sticking.** During your turn, any player located in a third level hold can press **To stick** to start the final round.
5. **Final round.** The others complete the necessary turns to match the total of the player who chose to stick.

## Estimated match duration

- The average duration of a game is 10 minutes, although it can vary slightly depending on the number of players and their experience.

## End-of-game conditions

- The game ends when the others have reached the number of turns completed by the player who chose to stick, counting the turn in which it did.

## Victory criteria

- The winner is the player who finishes at the highest level and, within that level, on the highest hold.
- If two or more players end up on the same level and at the same height, they share the victory.



## Types of Users / Roles

**Player:** Registered User who can create games, join them, consult and edit their own profile and control a climber during the game.

**Administrator:** User with special permissions to manage users and games. From **Users** you can create player or administrator accounts, edit your data and passwords, modify roles and remove other accounts. The system must keep at least one administrator.

**Visitor:** Person who can consult public information and the manual, register as a player and log in.

## User Stories

The stories describe the requirements of the web version. The images of the mockups belong to the initial design.

 ### HU-01: View rope supply ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605609&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C342))
|As a player, I want to view the reserve of ropes ordered by color and length, to facilitate my choice.| 
|-----|
|![Action mockup](./images/mock-ups/hu-1.png)|
|The **Rope supply** reserve is displayed under the board, focused both with open and closed **Players**. Each family shows ropes of minor to longer length with name, length and carabiners. The title and name of each rope use the color of the group.|

### HU-02: Choose a turn action ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605636&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C343))
|As a player I want the system to allow me to choose between preparing a rope or climbing to adapt my strategy.|
|-----|
|![Action mockup](./images/mock-ups/hu-2.png)|
|In the turn **Preparing** and **Climbing** appear in the top notice. The player can walk the board while choosing.|

### HU-03: Manage rope inventory ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605808&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C344))
|As a player I want the system to allow me to manage the rope inventory to decide which ones to keep or return.|
|-----|
|![Inventory mockup](./images/mock-ups/hu-3.png)|
|![Inventory mockup](./images/mock-ups/hu-4-3.png)|

|The reserve counter shows the occupied space of the three possible ropes. During **Preparing**, **Return rope** returns the shortest rope of the chosen color to the common bank. With the full inventory, the options for taking another rope are deactivated and the buttons of the groups that the player carries are highlighted in its color.|

### HU-04: Get longer rope by paying for musketons ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605853&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C345))
|As a player I want the system to allow me to pay for muskets to get a longer rope and better plan my moves.|
|-----|
|![Mockup carabiners](./images/mock-ups/hu-4.png)|
|![Mockup carabiners](./images/mock-ups/hu-4-2.png)|
|**Add carabiner** places a player's musket in the shortest available rope of the chosen color. Each musket of that rope allows to jump a position in the group. The highlighted button to take a longer rope shows its name, length and how many are omitted by **Skip**. **Add carabiner** is disabled when the player has no musket or cannot add another to that rope. By taking a rope, its muskets pass on to the personal inventory and finish the turn.|

### HU-05: Automatic turn change ([ISSUE])
|As a player I want the system to automatically change the turn when the closing conditions are met to maintain the flow of the game.|
|-----|
|![Turn change mockup](./images/mock-ups/hu-5.png)|
|The system automatically changes the turn after taking a rope when preparing, completing the third valid climbing, running out of ropes after a valid climbing, reaching three failed attempts due to lack of color or sticking. The falls are resolved according to the HU-13. The outgoing player passes to `WAITING` and the next one goes to `ACTIVE`.|


### HU-06: Valid climbing before movement ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605970&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C347))
|As a player I want the system to value if a rope is valid for climbing before moving the character to avoid invalid movements.|
|-----|
|After the free start, the player chooses a free hold. The system selects the longest rope of the inventory that coincides with the color of the hold and checks its length. The board shows the color and distance when passing the cursor over the hold and highlights in green the holds that can be reached during the own climb, including the options valid for the free start.|

### HU-07: Show Climbing Fault Motion ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117605982&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C348))
|As a player I want the system to tell me why you have failed an climb to understand the applied rule.|
|-----|
|![Failure mockup](./images/mock-ups/hu-7.png)|
|If the climbing fails, an emerging message is shown explaining whether it was by length, color or occupied hold.|

### HU-08: Chain up to three valid steps per turn ([ISSUE])
|As a player I want to be able to chain up to three valid steps to take advantage of the ropes I have prepared and decide when to close the turn.|
|-----|
|Each valid movement, including the free exit of the HU-14, counts for the limit of three. The rope used returns to the reserve. As long as it remains its turn, the player can continue to climb or press **End turn**. The turn ends automatically after the third valid movement or when it runs out of ropes after a valid movement. Failed attempts for lack of color and falls follow the rules of the HU-12 and the HU-13.|

### HU-09: Preventing the occupation of a hold already occupied ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117606401&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C350))
|As a player I want the system to prevent moving my climber to a busy hold to respect the rules of space.|
|-----|
|![Occupied hold mockup](./images/mock-ups/hu-9.png)|
|When trying to select an already occupied hold, the system blocks it and shows a message indicating that it is occupied.|

### HU-10: Plant yourself at the top level ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117606464&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C351))
|As a player I want the system to allow me to decide when to stick once I reach the top level so I can trigger the end of the game strategically.|
|-----|
|![Mockup stick](./images/mock-ups/hu-10.png)|
|**To stick** activates the final round only during its own turn, from a third level hold and as long as the final round remains unstarted.|

### HU-11: Equal turns at the end of the match ([ISSUE](https://github.com/orgs/gii-is-DP1/projects/250/views/1?pane=issue&itemId=117606503&issue=gii-is-DP1%7CDP1-2024-2025--l5-03%7C352))
|As a player I want the system to ensure that all players play the same number of turns after the end so that the game is fair.|
|-----|
|![Final turns mockup](./images/mock-ups/hu-11.png)|
|When a player is stopped climbing, the system sets its number of turns as the target, including the one that just closed. The others play until they reach that total.|


### HU-12: Control consecutive climbing errors ([ISSUE])
|As a player I want you to tell me my attempts to climb without a rope of the color of the hold to know when I will lose my turn.|
|-----|
|![Consecutive errors mockup](./images/mock-ups/hu-12.png)|
|An attempt without a rope of the necessary color increases the counter. A valid climb reinitiates it. By accumulating three attempts of this type, the system shows the motive and gives way to the turn.|

---

### HU-13: Insufficient rope fall ([ISSUE])
|As a player I want the system to detect when my rope does not reach the target hold and automatically manage the fall according to my position on the wall.|
|-----|
|![Fall mockup](./images/mock-ups/hu-13.png)|
|![Mockup caída2](./images/mock-ups/hu-13F2.png)|
|If the rope is too short, the player remains in his hold and the rope returns to the reserve. If there is someone higher, he passes to `PREPARING` and can take a rope. If he goes in the head, also when he shares the highest height, he gives up the turn. The system shows the reason for the fall.|

---

### HU-14: Free movement on the first level ([ISSUE])
|As a player I want to be able to start climbing from the base without having to prepare a rope.|
|-----|
|By choosing Escalar for the first time, the player can move without rope to a free hold with height ≤ 15.0. This movement counts for the limit of the HU-08. When the output is completed, the system marks `isStartLineCrossed = true`. The following movements require rope.|

### HU-15: Determine the winner automatically at the end of the game ([ISSUE])
|As a player I want the system to automatically determine the winner when all the final turns have been completed to know the result without manual intervention.|
|-----|
|![Winner mockup](./images/mock-ups/hu-15.png)|
|When the number of turns in the final round is reached, the system compares the level and height of the final hold. The results screen shows a winner or several if they tie in both values.|

### HU-16: Recover rope when falling ([ISSUE])
|As a player I want the system to automatically return my rope to the board reserve when I fall, so I can use it again later.|
|-----|
|If the rope does not reach the hold, the system returns it to the common reserve (`Gameboard`) and applies the consequence indicated in the HU-13. The rope also returns to the reserve after a valid climb.|

### HU-17. Check the turn and give it to you voluntarily

As a player, I want to know at all times who the turn is and have a control to give in mine.

- The notice remains visible when moving and displays **Your turn** to the active player, or its name to the rest.
- **Players** identifies the active player through its highlighted card and turn phase. The local player retains the **You** label and the color of his card during the waiting. **Preparing** and **Climbing** phases are distinguished with beige and soft green.
- **End turn** is shown in red above the board and below the **Players** list. It is available during **Preparing**, even without rope, and during **Climbing** after a valid climb if the turn is still active.

### HU-18. Enter a game from the waiting room

As a player, I want to see how many participants have entered and who are ready to start together.

- The room shows participants, their states and the capacity of four players. In private games offers a button to copy the code.
- By creating a public or private game, the application opens up its waiting room directly.
- **Ready** and **Not Ready** change their own state. With a minimum of two participants and all ready, start a five-second countdown. When you complete the boot, the application opens the board.

### HU-19. Check the manual of the web version

As a visitor or player, I want to learn the rules and recognize the controls I will see when playing.

- The navigation includes **Manual**, along with **Matches** when you log in. The `/manual` route is public.
- The manual allows you to choose between Spanish, English and French. The address retains the chosen language in order to open it again or share it.
- The manual explains the waiting room, the turn, the equipment, the climbing, the falls and the final round. It includes a section index and access to **Matches** for authenticated users or **Login** for visitors.

### HU-20. Register and log in

As a visitor, I want to create an account and log in to participate in games.

- The public record always assigns the role `PLAYER` and rejects duplicate user names.
- After a valid record, the application automatically log in and open the profile.
- The user can later log in with his / her credentials and close the session.

### HU-21. Manage your own profile

As an authenticated user, I want to consult and edit my personal data.

- The user can change his / her username, mail and phone.
- Each user can only access his or her own profile. Role changes and other accounts management are made from **Users** with administrator permissions.

### HU-22. Manage users as administrator

As an administrator, I want to create, edit and manage accounts to keep the system available and control your permissions.

- The first administrator is automatically created when starting a database without administrators.
- The administrator can create players and other administrators, change their data, roles and passwords, and remove other accounts.
- When editing an account, leaving the password empty keeps the current one.
- The system prevents the removal of its own account from **Users** and protects the last administrator from removal or role change.

### HU-23. Play from various computers

As a player, I want to connect from another computer on the same network to participate in a shared game.

- A team houses the frontend and the backend. The others access by the local address of that team that React shows when starting.
- Each participant log in with his or her own account and access the same starting status maintained by the server.
- Management depends on the host team and is not set on the project.

### Security and runtime requirements

- The passwords of the accounts created by the application are stored by BCrypt and are excluded from the API responses.
- Authentication uses signed JWT. The server checks the user's identity and restricts profile and management operations.
- Game modifications require authentication. Only the creator or an administrator can edit or delete a game. Initialization and startup require the user to be a participant, and the game actions respect the turn and rules of each operation.
- The API has interactive Swagger IU documentation and an exportable OpenAPI specification in JSON and YAML.
- The server retains at least one administrator account, even when a role is changed or an account is deleted.
- The development environment uses a H2 base in memory. The accounts and games created during a session are lost when the backend is restarted.
- Local network implementation is part of the current version. Public deployment remains as a future expansion.

### Interface requirements

- The waiting room brings together participants, preparation and invitation. The folding panel **Players** identifies the active player and shows his turns, muskets and ropes.
- The reserve remains focused when opening or closing **Players** and adapts its columns to the available width. The front React uses Rockwell as a common typography for its board game aesthetics and the legibility of its numbers.
- During climbing, the holds valid for the active player are distinguished with a green edge. When preparing, the button to get a longer rope indicates their name, length and positions, and uses the color of their family.
- The beige background of the waiting room is applied to the rest of the screens. The cover retains its image.
- **View matches** opens the list from the cover. Cards identify the state with a label and a color: amber for unstarted games, blue for ongoing games and violet for finished games.

## Conceptual diagram of the system

The conceptual class diagram of the project * Rocodromo *, which represents the main elements of the game domain and its relationships, is shown below.



```mermaid
classDiagram
direction TB

class Match {
    code
    name
    startDate
    endDate
    isPublic
    statusGame
    winners
    isFinalRound
    turnsToEnd
}
class User {
    username
    password
    email
    number
}
class Authorities {
    authority
}
class Stage {
    name
    bottomColors
    topColors
    level
}
class Hold {
    name
    holdColor
    isThereAPlayer
    isTargetHold
    position_x
    position_y
}
class Rope {
    name
    ropeColor
    length
    numberCarabiners
}
class Section {
    level
}
class Gameboard
class Player {
    username
    numberCarabiners
    lobbyState
    playerState
    numberTurns
    climbsThisTurn
    totalErrors
    isStartLineCrossed
    isSticked
    hasTakenRopeThisTurn
}
class Color {
    <<enumeration>>
    PURPLE
    RED
    ORANGE
    GREEN
    BLUE
    GRAY
}
class PlayerActions {
    <<enumeration>>
    PREPARING
    CLIMBING
    WAITING
    ACTIVE
}
class LobbyActions {
    <<enumeration>>
    NOT_READY
    READY
}
class StatusGame {
    <<enumeration>>
    IN_PROGRESS
    FINISHED
    NOT_STARTED
}

%% Relaciones principales
Match "0..*" --> "1" User : creador
Match "0..*" --> "1..4" User : participantes
User "0..*" --> "1" Authorities : rol
User "1" -- "0..*" Player : representa

Match "1" *-- "1..4" Player : jugadores
Match "0..1" --> "0..1" Player : turno actual
Match "1" *-- "1" Gameboard : tablero
Player "0..1" -- "0..1" Hold : ocupa
Player "0..1" -- "0..3" Rope : inventario

Gameboard "1" *-- "3" Section : niveles
Section "1" *-- "2" Stage : tramos
Stage "0..1" *-- "7" Hold : presas
Gameboard "0..1" -- "0..20" Rope : reserva

%% Enumeraciones utilizadas
Match ..> StatusGame
Player ..> PlayerActions
Player ..> LobbyActions
Rope ..> Color
Hold ..> Color
Stage ..> Color
```

When creating a game, the waiting room contains the creative player and supports up to four participants. To play, at least two are required. The board has 3 sections, 6 sections and 42 climbing holds. Each player starts in an own `START` output hold, with no associated section. The reserve starts with 20 ropes, which circulate between the board and the inventories of up to 3 ropes per player.




## Business rules

### R-01 Rocodromo preparation
_ The wall of the climbing wall must be built with 6 sections placed on 3 levels. _

### R-02 Level distribution
_ Each level consists of exactly 2 sections. _

### R-03 Rope organization
_ The initial reserve contains four ropes for each of the five colors. The ropes are grouped by color and ordered from smaller to longer. _

### R-04 Actions per turn
_ The player chooses to prepare or climb at the start of his turn. A fall from a player who goes from behind can change his or her state of climbing to preparing. _

### R-05 Climb limit per turn
_ A player can make up to three valid movements per turn, including free start. Each subsequent movement requires rope. After a valid movement, he can finish the turn voluntarily. The turn is closed to the third valid movement or if it runs out of ropes. _

### R-06 Preparation limit
_ During preparation you can take a rope as much as possible. Take it automatically cede the turn. You can also give the turn with **End turn**. _

### R-07 Inventory Limit
_ A player can only store a maximum of 3 ropes. _

### R-08 Full inventory management
_ If a player tries to take a new rope with the full inventory, he must return one previously. _

### R-09 Shortest rope available
_ The **Take shortest** option takes the shortest available rope of the chosen color. To get a longer one the R-10 is applied. _

### R-10 Longer rope payment
_ Each Musketone placed on the shortest rope available allows you to jump a position. When you take a rope, the player receives the musketons you carry. _

### R-11 Color matching
_ After the free start, the system uses the longest rope of the inventory whose color matches that of the destination hold. _

### R-12 Sufficient rope length
_ The rope must be long enough to reach the destination hold from the source hold. _

### R-13 Climbing Validation
_ The free start requires a free hold at 15 m or less. The subsequent steps require a free hold and a rope of the same color with sufficient length. _

### R-14 Fault compensation
_ If you fail by insufficient length and there is someone higher, you go on to prepare and you can take a compensation rope. If you share the first position or go in the head, give up the turn. _

### R-15 Hold occupancy
_ You cannot move to a hold already occupied by another player. _

### R-16 Pass through occupied holds
_ It is allowed to draw ropes for occupied hold, but not to end in them. _

### R-17 Sticking
_ A player can stand on his turn from a third level hold, provided the final round remains unstarted. _

### R-18 Equal turns after sticking
_ The total number of turns completed by the player who sticks, including the turn in which they stick, sets the target for the others. _

### R-19 Determine the winner
_ Win who ends up at the highest and highest level within that level. If several equal both values, they share victory. _


