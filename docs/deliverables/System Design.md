# System Design



## Introduction

The developed system allows you to manage games of a sports climbing game on a climbing wall, where players must advance through a vertical board made up of sections, sections and holds of different colors. This project aims to digitally simulate the experience of a strategic climbing game, bringing value from both the playpoint and the educational point of view.

Its implementation aims to provide a robust and automated system to create, customize and control games among multiple players, validating internal rules of the game and offering an interactive and competitive experience.

### System objectives
- Automatically generate a valid board according to specific rules (such as not repeating colors between levels).
- dynamically manage each player's turn and the game's progress.
- Evaluate and decide the end of the game automatically.
- Facilitate the tracking of each player's state: its position, its ropes, its climbing state, etc.

### Participants and development of the line
A game can be played between a minimum of **2 players** and a maximum of **4 players**, each represented by a `Player` object associated with a `User`.

The development of the game consists of alternate turns in which players climb the wall of the climbing wall using their available ropes and making decisions on whether to continue, rest or "plant" (`ToStick`). The wall is divided into three levels, and each level has two sections with sections (`Stages`) automatically configured when creating the game.

### Duration and completion
The duration of a game depends on the number of players and their strategic decisions, but it usually ends in approximately **10 to 15 minutes**.

A player located in a third level hold can be stopped climbing during his turn. His turn is closed and his total of completed turns sets the goal of the final round. The game ends when the rest reaches that total.

### Victory criterion
The service compares the level of the final hold and, within that level, its vertical coordinate. All players who match the best level and the best height appear as winners on the results screen.


## UML Diagram (s):

### Domain / Design Diagram




```mermaid
classDiagram
direction TB

%% ========== ENTIDADES PRINCIPALES ==========
class BaseEntity {
  <<MappedSuperclass>>
  #Integer id
}

class NamedEntity {
  <<MappedSuperclass>>
  -String name
}

class User {
  <<Entity>>
  ~String username
  ~String password
  ~String email
  ~Integer number
}

class Authorities {
  <<Entity>>
  ~String authority
}

class Match {
  <<Entity>>
  ~String code
  ~LocalDateTime startDate
  ~LocalDateTime endDate
  ~Boolean isPublic
  ~StatusGame statusGame
  ~boolean isFinalRound
  ~Integer turnsToEnd
  ~List~String~ winners
}

class Player {
  <<Entity>>
  ~String username
  ~Integer numberCarabiners
  ~PlayerActions playerState
  ~LobbyActions lobbyState
  ~Integer numberTurns
  -Integer climbsThisTurn
  ~Integer totalErrors
  ~boolean isStartLineCrossed
  ~boolean isSticked
  ~boolean hasTakenRopeThisTurn
}

class Gameboard {
  <<Entity>>
}

class Rope {
  <<Entity>>
  ~String name
  ~Color ropeColor
  ~Double length
  ~Integer numberCarabiners
}

class Section {
  <<Entity>>
  ~Integer level
}

class Stage {
  <<Entity>>
  ~String name
  ~Integer level
  ~List~Color~ bottomColors
  ~List~Color~ topColors
}

class Hold {
  <<Entity>>
  ~String name
  ~Color holdColor
  ~Boolean isThereAPlayer
  ~Boolean isTargetHold
  ~Double position_x
  ~Double position_y
}

%% ========== ENUMERACIONES ==========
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

%% ========== RELACIONES ==========
Match "0..*" --> "0..1" User : creator
Match "0..*" --> "0..4" User : users
User "0..*" --> "1" Authorities : authority
User "1" -- "0..*" Player : players / user

Match "1" -- "0..4" Player : players / match
Match "0..1" --> "0..1" Player : currentTurnPlayer
Match "1" --> "1" Gameboard : gameboard
Player "0..1" -- "0..1" Hold : currentHold / occupiedBy
Player "0..1" --> "0..3" Rope : ropesInventory

Gameboard "1" --> "3" Section : sections
Section "1" --> "2" Stage : stageLeft / stageRight
Stage "0..1" -- "7" Hold : holds / stage
Gameboard "0..1" -- "0..20" Rope : ropes / gameboard

%% ========== ENUMERACIONES UTILIZADAS ==========
Match ..> StatusGame
Player ..> PlayerActions
Player ..> LobbyActions
Rope ..> Color
Hold ..> Color
Stage ..> Color

%% ========== HERENCIAS ==========
NamedEntity --|> BaseEntity
Match --|> NamedEntity
Player --|> BaseEntity
Gameboard --|> BaseEntity
Rope --|> BaseEntity
Section --|> BaseEntity
Stage --|> BaseEntity
Hold --|> BaseEntity
User --|> BaseEntity
Authorities --|> BaseEntity
```

The diagram uses the attributes and types of the Java entities. The references between entities are represented by associations with the names of their fields. The multiplicity of the board and the inventories correspond to the game, while the optional references include the absence of turn when creating a game, the output holds without stretch and the possible absence of the creator or players after user removal. A waiting room begins with a player and supports up to four, and the reservation is initialized with 20 ropes.

### Capes Diagram (including Controllers, Services and Repositories)

The backend is divided into three layers. The controllers expose the REST API, the services coordinate the logic of the game and the repositories manage access to the data with Spring Data JPA.

[![Rocodromo UML layer diagram](../diagrams/LayersUMLPackageDiagram.svg)](../diagrams/LayersUMLPackageDiagram.svg)

Discontinuous arrows indicate direct dependencies. Repositories show the JPQL and query signatures derived from the name of the method. [PlantUML source](../diagrams/LayersUMLPackageDiagram.iuml).

## Interface components

### Initial Mockup

[![Initial Rocodromo mockup with rope supply on the left, board in the center, and player panels on the right](images/Mock-up%20Rocodromo.png)](images/Mock-up%20Rocodromo.png)

* Initial status of the game in the first interface proposal. Press the image to open it to full size. *

The initial proposal organizes the game screen in a top bar and three game areas. This is the hierarchy of mockup components.

- `App` - The main component of the application.
    - `NavBar` - Top navigation bar.
        - `NavButton` - Link to the top bar. The mockup shows **Rocodromo**, **Dashboard** and **Matches** on the left, and **Docs**, the player's name and **Logout** on the right.
    - `RopeInventoryPanel` - Left side panel with ropes available by color.
        - `RopeColorGroup` - Group of ropes of the same color.
            - `AddCarabinerButton` - Button to add a fly to a rope, represented with the **+** symbol.
    - `GameBoard` - Central area containing the climbing wall.
        - `WallSection` - Section that represents one of the three levels of the wall.
            - `Stage` - left or right section of a section, with its own holds.
                - `Hold` - Climbing hold represented by a white circle. It may be available or occupied by a player.
    - `PlayersInfoPanel` - Right side panel with the status of each player.
        - `PlayerCard` - A card with the player's name, the number of carabiners and the rope inventory.

### Structure of the web version

| Component | Liability |
| --- | --- |
| `App` y `AppNavbar` | They define the routes and the main navigation. **Manual** is located next to **Matches** when you log in. |
| `Home` y `MatchListing` | The cover links to **Matches**. The list shows the starting cards with a color and a status label. |
| `GameManual` | Serves the public guide in `/manual` with an index in Spanish, English or French. It links to **Matches** or **Login** according to the session. |
| `MatchLobby` | It presents the participants, how many are ready, the capacity and the account back of five seconds. In private games includes the invitation card with the copy code. |
| `MatchPlay` y `TurnActionChoice` | Show persistent warning and **Preparing** and **Climbing** buttons when the active player can choose. Manage the game requests and update the view with the API status. |
| `GameboardView` | It presents the wall, holds and climbers. As the mouse passes, it shows the color, coordinates and distance to the hold from its own position. |
| `PlayerArea` | It offers a right-hand folding panel with status, turns, carabiners and inventory of each participant. It features the second location of **End turn**. |
| `RopeBoard` | It shows the reserve centered under the wall. It organises the ropes by color and length, shows the inventory space and enables the preparation actions according to the turn. |
| `VictoryPage` | It presents the result, the winners and the closing data of the game. |




## Documentation of APIs

The REST API is documented by OpenAPI 3 and Swagger IU. Interactive documentation is available in the [backend Java](http://localhost:8080/swagger-ui/index.html) and [la aplicación React](http://localhost:3000/docs). The specification can be consulted or exported in [JSON](http://localhost:8080/v3/api-docs) and [YAML](http://localhost:8080/v3/api-docs.yaml), with the backend in operation.

`OpenApiConfiguration` declares the title, version, MIT license, project data, categories and security scheme `bearerAuth`. Each operation has a summary and a description using `@Operation`, its response codes and schemes using `@ApiResponse`, and the JWT requirement where appropriate.

To test an authenticated operation, run `POST /api/v1/auth/signin` with a test account, copy the `token` field of the response and use **Authorize** in Swagger UI. Requests are made from the current source of the documentation, including access through the React proxy.

| User operations | Controller | Access |
|---|---|---|
| `POST /api/v1/auth/signup`, `POST /api/v1/auth/signin`, `GET /api/v1/auth/validate` | `AuthController` | Public. The record creates players, the login delivers a JWT and the validation checks the received token. |
| `GET /api/v1/profile`, `GET /api/v1/profile/{id}`, `PUT /api/v1/profile/{id}` | `UserProfileController` | Authentic user. The query and editing by ID are limited to the owner. |
| `GET /api/v1/users`, `GET /api/v1/users/{id}`, `GET /api/v1/users/authorities` | `UserRestController` | Administrator. Account and role consultation available. |
| `POST /api/v1/users`, `PUT /api/v1/users/{id}`, `DELETE /api/v1/users/{id}` | `UserRestController` | Administrator. Creation, editing and removal with the restrictions of the last administrator and the account itself. |
| `GET /api/v1/currentuser` | `CurrentRestController` | Public route with session information when authenticated, no password. |

| Item operations | Access |
|---|---|
| `GET /api/v1/matches`, ID or code queries, board and booking queries | Public. |
| `POST /api/v1/matches/create`, `PUT /api/v1/matches/{code}/addPlayer` | User authenticated. |
| `PUT /api/v1/matches/code/{id}/edit`, ID or code removal | Creator of the game or administrator. |
| `PUT /api/v1/matches/{code}/initializeTurn`, `PUT /api/v1/matches/start/{code}` | authenticated participant of the game. |
| `PUT /api/v1/players/{code}/toggleReady`, `PUT /api/v1/players/{code}/notReady` | Authentic participant. |
| `PUT /api/v1/matches/{code}/changeTurn`, `setState`, `assignRope`, `assignNextRope`, `addCarabiner`, `deleteRope`, `move` y `stick` | Player authenticated during your turn, subject to the rules of action. |

`SecurityConfiguration` requires authentication for game and profile modifications, in addition to the role `ADMIN` in user management. Drivers and services check the property, participation and turn. `CreateMatchRequest` and `EditMatchRequest` objects define the fields accepted when creating and editing a game. The engine controls the evolution of the state, the winners and the turns.

## Applied design and architectural patterns
During the development of the climbing wall system, different **design patterns** have been applied with the aim of improving the **code organization, maintainability and extensibility**. These patterns have been selected according to the specific requirements of the domain, such as the construction of complex structures (board, sections, players), dynamic entity generation or the re-use of configurations.

This section describes the use of each applied pattern, including:
- Its type (design or architectural)
- The context in which it has been used
- The classes or packages involved
- The advantages it has brought to the project

### Pattern: Builder
* Type *: Design (documented with `jpatterns`)

* Implementation context *

The Builder pattern has been used to build in a controlled and flexible way complex entities of the domain of the application of the climbing wall, such as games (`Match`), boards (`GameBoard`), sections, sections, holds, ropes and players.

The logic of creation is separated in different hierarchies of specific builders, which allows to generate objects with multiple configurations (e.g. 12 different types of sections (`Stage`) with their respective holds (`Hold`) already assimilated). 
This pattern was essential to encapsulate the automatic generation logic of the board (`GameBoard`) when starting a game, allowing to build step-by-step objects with game rules validations, such as avoiding color coincidences between levels and assigning specific configurations to sections and players.

The pattern is mainly applied to the packages of each component under the `Builder` suffix and is documented with project `@BuilderPattern.Product` annotations.

* Classes or packages created *

- `MatchBuilder`, `StandardMatchBuilder`, `AbstractMatchBuilder`, `MatchBuilderDirector`
- `SectionBuilder`, `AbstractSectionBuilder`, `ConcreteSectionBuilder`
- `StageBuilder`, `AbstractStageBuilder`, and `Stage1Builder` implementations to `Stage12Builder`
- `HoldBuilder`, `AbstractHoldBuilder`, `ConcreteHoldBuilder`
- `RopeBuilder`, `AbstractRopeBuilder`, `ConcreteRopeBuilder`
- `PlayerBuilder`, `AbstractPlayerBuilder`, `ConcretePlayerBuilder`

* Advantages achieved when applying the pattern *

- It allows to build complex objects step by step in a decoupled way.

- It encapsulates the rules of game generation in reusable builders.
- It improves the system's sustainability by separating responsibilities.
- It facilitates future extensions (new types of `Stage`, color rules, etc.) without changing the base classes.
- It reduces errors by centralizing the logic of construction in dedicated classes.
- It improves the legibility of the code and respects the principle of single responsibility (SRP).


### Pattern: Architecture in El Salvador (Controller - Service - Repository)
* Type *: Architectonic

* Implementation context *

During the development of the climbing wall system, a classic layer architecture has been followed to organize the logic of the application. This approach makes it possible to clearly separate responsibilities in the management of requests, business logic and access to data, facilitating the maintenance, scalability and testing of the system.

It has been systematically applied to all major entities of the domain, including `Match`, `Player`, `User`, `GameBoard`, `Section`, `Stage`, `Hold` and `Rope`.

The typical structure per entity is:

- `XController`: handles incoming HTTP requests (presentation layer)
- `XService`: contains the business logic associated with the entity
- `XRepository`: exposes access to the database using JPA

* Classes or packages created (example with `Match`) *

- `MatchController.java`: receives the REST requests (GET, POST, PUT...), extracts parameters and delegates to the service.
- `MatchService.java`: implements logic to create games, validate players, initialize the GameBoard, etc.
- `MatchRepository.java`: extends `JpaRepository<Match, Integer>`, providing CRUD methods and personalized consultations.

* Advantages achieved when applying the pattern *

- It completely separates the responsibilities between presentation, business and persistence.
- It allows to reuse business logic from different interfaces (e.g., REST or test).
- It facilitates the writing of unit tests and integration thanks to the decoupling.
- It meets the SOLID principles, especially the one-off responsibility (SRP).
- It makes the system extendable and understandable for new developers.
- The package structure (`controller`, `service`, `repository`, `model`) strengthens architectural clarity.

This pattern, although classic, remains one of the best practices in modern Spring Boot applications like this one.


### Pattern: Structural simplification with Lombok
* Type *: Design (structural / support)

* Implementation context *

During the development of the application of the climbing wall, the [Project Lombok](https://projectlombok.org/) library has been widely used to reduce the repetitive code (boilerplate) in the classes of the domain model. This approach allows to focus on the logic of the system and prevents the overload of manually generated trivial methods.

It has been applied in entities such as `Hold`, `Player`, `Match`, `Stage`, `User`, among many others, allowing the code to be kept clean and easy to maintain.

* Most used notes *

- `@Getter` and `@Setter`: automatically generates the `getX()` and `setX()` methods for each field.

- `@NoArgsConstructor` and `@AllArgsConstructor`: it generates builders without arguments and with all arguments.
- `@Builder`: allows to apply the Builder pattern directly to the class, facilitating smooth construction.
- `@ToString`, `@EqualsAndHashCode`: improves textual representation and comparisons between objects.

* Example applied in the `Hold` class *

```java
@Getter
@Setter
@Entity
@Table(name = "holds")
@BuilderPattern.Product
public class Hold extends BaseEntity {
    private String name;
    private Color holdColor;
    private Boolean isThereAPlayer;
    private Boolean isTargetHold;
    private Double position_x;
    private Double position_y;
}
```

With only a few notes, they are automatically generated:
- All geters and setters
- `equals`, `hashCode`, `toString` methods (if included)
- An empty and / or complete builder (if `@NoArgsConstructor` and `@AllArgsConstructor` are added)
- Optional `builder()` if `@Builder` is added

* Advantages achieved when applying the pattern

- Eliminates the need to write repetitive code.
- Improves the legibility of the domain model.
- It facilitates maintenance and reduces the risk of human errors.
- It easily integrates with frameworks such as JPA, Spring, and jpatterns.
- It reinforces principles such as DRY (Don't Repeat Yourself) and SRP (Unique Responsibility).

Although not a classic design pattern such as Builder or Strategy, Lombok's use can be considered a modern structural pattern that improves development efficiency.

### Pattern: Mapping Object-Relational with Jakarta Persistence (JPA)
* Type *: Architectonic

* Implementation context *

To represent and manage the persistence of data, the application of the climbing wall uses Jakarta Persistence (JPA), formerly known as Java Persistence API. It has been applied to all entities of the domain model, such as `Match`, `Player`, `Hold`, `Stage`, `User`, etc.

JPA allows to map Java classes to tables in a relational database, declaring their relationships, primary keys, and restrictions directly through annotations. These annotations structure the database without the need to write SQL manual, keeping the persistence model synchronized with the object model.

* Example 1: `Match` Class *

```java
@OneToMany
@JoinTable(name = "matches_players")
private List<Player> players;

@OneToOne
@JoinColumn(name = "gameboard_id")
private GameBoard gameboard;
```

This is `Match`:
- It has a one-to-many relationship with `Player`, represented in the intermediate table `matches_players`
- It has a one-to-one relationship with `GameBoard`, where `gameboard_id` is a foreign key

* Example 2: `Hold` Class *

```java
@OneToOne(mappedBy = "currentHold")
private Player occupiedBy;

@Column(name = "is_target_hold")
private Boolean isTargetHold;
```

This is `Hold`:
- It is in a two-directional relationship one-to-one with `Player`
- `@Column` is used to specify an explicit name for the field in the database

* Advantages achieved when applying JPA *

- The domain model automatically becomes the database model.
- It avoids manually writing SQL sentences for basic operations (CRUD).
- The relationships between objects are directly reflected as relationships between tables (`@OneToOne`, `@ManyToOne`, etc.).
- Maintenance is improved by centralizing the logic of persistence with the entities.
- It facilitates navigation in the object model as if it were memory, while JPA manages synchronization with the database.
- It allows to integrate validations and restrictions directly into the model with additional annotations (`@NotNull`, `@Size`, etc.).

In addition, the use of Jakarta Persistence allows for a solid persistence pattern, decoupled from the database engine, and highly integrated with Spring Data JPA.

## Design decisions
_ In this section we will describe the design decisions that have been made throughout the application development that go beyond the mere application of design or architectural patterns. _


### Decision 1: Automatic generation of the board when starting the game

#### Problem description

It was necessary to implement a functionality that would allow, when starting a new game (`Match`), the game board is automatically generated (`GameBoard`) without manual user intervention or configuration from the frontend. This generation should include the creation of sections (`Section`), sections (`Stage`), holds (`Hold`) and ropes (`Rope`) in a way consistent with the rules of the game (for example, without matching colors between levels). The problem was to decide **where and how** fit that generation logic into the system initialization flow, ensuring encapsulation, maintenance and compatibility with the domain model.

#### Alternatives considered

**Alternative A**: Generate the board from the frontend or by a specific endpoint

* Advantages: *

• It gives the user flexibility to define custom parameters.

• The creation of the game and the board is decoupled.

* Disadvantages: *

• It requires more logic on the frontend and coordination with the API.

• Risk of errors if a game is created without a board or unsynchronized.

• Increases the complexity of the client.

---
**Alternative B**: Generate the `GameBoard` within the `MatchService` service, just when starting a game.

* Advantages: *

• High cohesion: the board is directly linked to the `Match` life cycle.

• It is guaranteed that every valid item has its `GameBoard`.

• The complexity of the frontend generation is hidden.

* Disadvantages: *

• Introduce a certain logic into the backend that can grow in complexity if it does not grow without proper encapsulation.

---

**Alternative C**: Create a `GameBoardBuilder` class or use the Builder pattern to encapsulate all the automatic generation logic and delegate it from `StandardMatchBuilder`.

* Advantages: *

• Separates construction responsibilities from the board.

• Facilitates testing, re-use and evolution of generation rules.

• Keep the `MatchService` clean.

* Disadvantages: *

• It requires creating and maintaining more classes.

• The learning curve is greater for new developers.

* Justification of the solution adopted *

We select the **Alternative C**, encapsulating the automatic generation logic of the board within the Builder pattern (`GameBoardBuilder`), invoked from `StandardMatchBuilder` when creating a `Match`. This solution allows each game to automatically have its board generated according to business rules (with no repeated colors between levels, with consistent ropes and sections), without the need for user intervention.

In addition, it allows us to keep the construction responsibility well separated from the business service and prepare the system for possible future rules (difficulty, scenarios, custom boards...). This option meets the separation of responsibilities, improves maintenance and makes the logic of generation testable and extensible.


### Decision 2: Modelling of the climbing wall by sections to differentiate levels

#### Problem description

When modeling the game board (climbing wall), it was necessary to represent the vertical structure so that the rules associated with the colors of the sections (`Stages`) could be properly managed on each level. The problem arises because the game states that there can be no match of colors between the top of a section and the bottom of the next level. Therefore, a clear and structured way of differentiating the different levels of the climbing wall was needed to validate these conditions.

#### Alternatives considered

* Alternative A: Direct modeling of `GameBoard` as a flat list of `Stages`. *

* Advantages: *
- Simpler model at data structure level.
- Lower number of classes.

* Disadvantages: *
- Difficult validation of rules by level.
- The logical grouping of `Stages` in game sections is lost.
- The automatic level-controlled generation is complicated.

---
* Alternative B: Enter an intermediate class `Section` that groups 2 `Stages` and contains level information. *

* Advantages: *
- The hierarchical structure of the climbing wall is explicitly modeled.
- It facilitates validation between levels (colors in top / bottom).
- It improves the maintenance and legibility of the code.
- It allows the logic to be extended by section if necessary (e.g. special areas).

* Disadvantages: *
- It requires an additional class and new relationships.
- Enter one more level into the data model.

#### Justification of the solution adopted:

The **Alternative B** was selected, implementing the `Section` class as part of the `GameBoard` model. Each section represents a vertical level and includes two sections (`StageLeft` and `StageRight`). This allows to organize the climbing wall on three clear levels and facilitates the validation of colors between the `Stages` in consecutive sections. It also improves the understanding of the board and allows it to be built or visualized as an orderly structure.

The solution adopted has been shown to be effective for both the automatic generation of the board and for the internal testing of the game, and prepares the system for possible amplifications of the model (e.g., validations by difficulty or type of area).

### Decision 3: Elimination of HU-05 user history "Declares destination hold"

#### Problem description

During the design phase, the **HU-05: Declare target hold** user history was included, the aim of which was to allow the player to select a hold (* hold *) on the board as a destination without the need to measure distances, thus maintaining the original experience of the game.  
The implementation of this story involved introducing new logic into the backend and front-end to manage the selection of the target hold, validating whether the distance was achievable depending on the stock ropes and maintaining an intermediate state of "selected hold" during the player's turn.

However, it was observed that this functionality generated unnecessary complexity in the flow of the game, duplicating part of the existing logic and adding redundant validations without contributing significant value to the player's experience.

#### Alternatives considered

* Alternative A: Maintain HU-05 user history and develop target hold selection functionality. *

* Advantages: *
- It allows the player to make an explicit statement of the target hold, which could increase the sense of control.
- It maintains greater fidelity to the initial idea of turn interaction.

* Disadvantages: *
- It doubles the logic of validation of existing movements.
- It adds complexity both in the management of the departure status and in the user interface.
- It requires additional validations of distance and rope length in each selection.
- It makes it difficult to maintain the code and test the functionality.

---

* Alternative B: Remove HU-05 user history and simplify player interaction. *

* Advantages: *
- It significantly simplifies the logic of the system, reducing redundant validation points.
- It keeps the play experience clear, as the player can view the distance and color of the * holds * directly on the board.
- It takes advantage of the information already available in the inventory (rope length), eliminating the need for a specific function of "declaring destination."
- It reduces the number of intermediate states and simplifies the turn flow.

* Disadvantages: *
- The player no longer makes an explicit decision-making action, although the information needed to make decisions remains visually available.

#### Justification of the solution adopted:

**Alternative B** was adopted, eliminating the **HU-05** user history.  
The player can always observe the **visual distance** towards the * holds * and the **color of each hold**, as well as consult the **rope lengths** in his inventory.  
In this way, the functionality of "declaring destination hold" is redundant and its elimination does not affect playability, but **simplifies system development and maintenance**.

This decision reduces the complexity of the code in both layers (front and backend), avoids the management of additional states and strengthens the **KISS (Keep It Simple, Stupid)** design principle, maintaining a smooth and clear experience for the player.  
In addition, it eliminates possible inconsistencies between the calculation of distances, the availability of ropes and the validation of movements, contributing to a more stable and easily expansible system in future iterations.


### Decision 4: Simplification of player interaction with rope inventory

#### Problem description

The **HU-03: Manage rope inventory** user story was intended to allow the player to decide which ropes to keep or return.  
Initially, the design provided for more detailed management: the player had to manually select a specific rope to remove it before being able to collect a new one. This approach involved adding individual selection logic in the frontend, validations in the backend and more complex inventory status management.

During the implementation it was identified that this system generated a low-flow user experience, as well as increasing the complexity of the code by maintaining several separate removal and validation operations by color and rope length.

#### Alternatives considered

* Alternative A: Maintain manual removal of ropes selected by the player. *

* Advantages: *
- It offers total control over which rope to remove.
- It simulates a more realistic inventory management.

* Disadvantages: *
- It increases the complexity of the interface (selection, confirmation and validation).
- It requires handling multiple limit cases (empty inventory, already used rope, etc.).
- It generates a slower and less intuitive game flow.

---

* Alternative B: Simplify interaction by automatically removing the shortest rope from the corresponding color. *

* Advantages: *
- More direct and simple interaction for the player.
- It reduces the complexity of the frontend and the validation of the backend.
- It maintains the balance of the game, as the shortest rope is usually the least valuable.
- It facilitates inventory reading and decision-making.

* Disadvantages: *
- The player loses the possibility of choosing which specific rope to remove.
- Automatic removal may not be ideal in very specific strategic situations.

#### Justification of the solution adopted:

The **Alternative B** was adopted. By pressing **Return rope** in the reserve during **Preparing**, the system returns to the common bank the shortest rope of the selected color that the player carries. With three ropes in the inventory, the buttons of the groups that the player can return are highlighted in its color. This action releases space and allows the team to continue preparing.

The decision optimizes both the usability and maintenance of the code, eliminating the need for intermediate states and reducing the logic of validation.  
Following the principles of **KISS (Keep It Simple, Stupid)** and **YAGNI (You Aren’t Gonna Need It)** design, a clear, rapid and consistent interaction with the other mechanics of the game is prioritized.

### Decision 5: Unified game error handling through the backend and frontend alerts

#### Problem description

During the first versions of the system, the errors that occurred during the game - such as invalid movements, off-turn attempts or unallowed actions - were not managed in a uniform way. In some cases, the control was partially performed on the frontend, while in others there were no clear feedback for the player.  
This generated inconsistencies in user experience and made code maintenance difficult, as the logic of validation and error management was distributed between different layers.

#### Alternatives considered

* Alternative A: Manage validations and errors from front. *

* Advantages: *
- Immediate response without communication with the server.
- It allows more flexible visual control in the interface.

* Disadvantages: *
- It doubles the logic of validation (both in the frontend and back end).
- Risk of inconsistencies between client and server.
- More maintenance effort when updating the rules of the game.

---

* Alternative B: Centralize the error management in the backend and display the messages using a `getErrorModal` on the frontend. *

* Advantages: *
- Unifies the logic of validation and avoids duplication of rules.
- It ensures consistency between the actual state of the game and the information shown to the player.
- It facilitates the maintenance of the system and the removal of errors.
- It improves the user's experience by receiving clear and controlled messages directly from the backend.

* Disadvantages: *
- It requires constant communication with the server.
- It increases the dependency between backend and front for feedback management.

#### Justification of the solution adopted:

The **Alternative B** was selected, centralizing all the error management in the backend.  
Each game operation (for example, player movements, hold selection or sticking action) launches controlled exceptions (`IllegalStateException`) that are captured by the frontend by a **`getErrorModal`**, which shows descriptive messages such as:

> * "First climb is limited to holds at or below 15 meters. Choose a lower hold." *  
> * "You don't have any rope of BLUE color (2 / 3 failed attempts)." *  
> * "You failed 3 times in a row. Your turn ends!" *

This architecture allows errors to be managed in a predictable and uniform way, maintaining the integrity of the game and providing the player with clear information about the causes of each unallowed action.

In the resolution of an climb, `@Transactional(noRollbackFor = IllegalStateException.class)` retains valid effects associated with some failures, such as increasing the counter, returning the rope or changing the turn. The front-set updates the status of the game, the board and the reserve after solving the attempt.

The decision is aligned with the **Single Source of Truth** and **Separation of Concerns** principles, by concentrating the validation logic on the backend and booking the frontend for the presentation and visual communication of the errors by means of alert manners.

### Decision 6: Centralization of game logic in the `MatchService` class

#### Problem description

In the early stages of development, the logic associated with game management (`Match`) was distributed among different layers and components of the backend, mainly in the `MatchController`, `MatchRepository` and other service classes such as `PlayerService`.  
This caused duplication of code, maintenance difficulties and greater complexity by purifying or modifying functions related to the game flow, such as the movement of players, turns, the completion of the game or the handling of errors during the game.

#### Alternatives considered

* Alternative A: Maintain the logic distributed between various services and controllers. *

* Advantages: *
- It allows to modularize logic in smaller functions.
- It reduces the individual responsibility of each class.

* Disadvantages: *
- It increases the dependency between classes.
- It makes it difficult to track a game's flow.
- Generates duplicity in validations and consultations to the repository.
- It complicates the maintenance and refactorization of the code.

---

* Alternative B: Centralize all game management logic in a single service (`MatchService`). *

* Advantages: *
- It facilitates the traceability and maintenance of the code.
- Avoid duplication in validations and operations with items.
- Group in one point the whole logic of the `Match` life cycle: creation, editing, elimination, movements, turns and completion.
- It improves system legibility and coherence by applying the **Single Responsibility** principle.
- It simplifies communication with the `MatchController`, which is reduced to an orchestration role (only receives and sends answers).

* Disadvantages: *
- `MatchService` concentrates a greater amount of logic, increasing its size.
- It requires a clear internal organization to maintain cohesion and avoid overburden of responsibilities.

#### Justification of the solution adopted:

The **Alternative B** was selected, consolidating all the logic related to the games within the **`MatchService`** class.  
This service now acts as the **single point of control** for all `Match` entity operations, including:

- Creation, updating and removal of items.  
- Management of the players' turn and state flow.  
- Validation of movements and conditions of victory or defeat.  
- Control of exceptional errors and conditions within the heading.  

Thanks to this unification, the `MatchController` is simplified, limiting itself to receiving HTTP requests and delegating them directly to the `MatchService`. This improves the organization of the code, facilitates unit tests and significantly reduces the possibility of errors by duplication or inconsistencies.

This decision follows the **SRP (Single Responsibility Principle)** and **SoC (Separation of Concerns)** design principles, improving system maintenance and scalability.

### Decision 7: `isStartLineCrossed` attribute incorporated into `Player` entity

#### Problem description

In the web adaptation, the player can move for the first time from the exit to a free hold of a height of 15 meters or less without using rope. In the initial model, all movements required rope.

In addition, there was no clear mechanism to distinguish whether a player was still in the initial phase (before crossing the output line) or had already started to climb normally.

#### Alternatives considered

* Alternative A: Determine the free start of the climbing depending on the height of the target hold. *

* Advantages: *
- No new attributes to the `Player` model are required.
- Avoid changes in the data structure.

* Disadvantages: *
- It complicates the logic of movement by relying on constant comparisons with the height of the `Hold`.
- It does not allow to know easily whether the player has already made his first free climb.
- It makes it difficult to validate and trace the player's status.

---

* Alternative B: Incorporate a Boolean attribute `isStartLineCrossed` into the `Player` entity. *

* Advantages: *
- It explicitly represents whether the player has already passed the initial climbing phase.
- Simplifies the validations in the `movePlayerToHold` method within `MatchService`.
- It improves the legibility of the code and the clarity of the rules.
- It facilitates the expansion of logic in the future (e.g. for achievements or level restrictions).

* Disadvantages: *
- It requires updating the `Player` entity and related tables.
- Add an additional attribute that should be kept synchronized with the turn flow.

#### Justification of the solution adopted:

The **Alternative B** was adopted, adding the Boolean attribute **`isStartLineCrossed`** to the `Player` entity.  
This attribute allows to distinguish between the initial stage of climbing (free movement) and the subsequent movements that require rope.

If `isStartLineCrossed = false`, the player can choose Escalar with the empty inventory. Its first valid movement is intended for a free hold of height ≤ 15.0, counts for the limit of Decision 10 and sets `isStartLineCrossed = true`. Subsequent movements require rope.

A single Boolean attribute records if the player has already made the free exit.

The decision follows the **KISS (Keep It Simple, Stupid)** and **SRP (Single Responsibility Principle)** design principles by clearly separating the management of the starting state from the general climbing logic and ensuring a simple, consistent and sustainable implementation.

### Decision 8: Creation of a two-way relationship between `Hold` and `Stage` to manage the completion of the game

#### Problem description

In the initial version of the data model, the relationship between the `Hold` and `Stage` entities was **unidirectional**, from `Stage` to `Hold`.  
This allowed a `Stage` to know the holds (`Holds`) that belonged to it, but not that a `Hold` knew to which `Stage` was associated.  
This limitation created difficulties during the execution of the end-of-game logic, especially when processing the action of **“stick”** (`stick`) within the `MatchService`.

The system needed to determine precisely whether the player was in a **level 3** hold, an essential condition to allow the game to be stopped climbing and finished according to the rules of the game.  
Without an inverse reference from `Hold` to `Stage`, it was necessary to carry out additional searches or to go through complete hierarchical structures, affecting the performance and clarity of the code.

#### Alternatives considered

* Alternative A: Maintain one-way relationship (`Stage` → `Hold`) and solve hold level by search. *

* Advantages: *
- It keeps the simplest model.  
- It avoids cyclical references between entities.  

* Disadvantages: *
- It is difficult to determine the level of a hold from the `Hold` itself.  
- It leads to additional consultations with the database or to iterating on nested structures.  
- Complicates the logic of the `stick()` method and reduces efficiency.  

---

* Alternative B: Establish a two-way relationship between `Hold` and `Stage`. *

* Advantages: *
- It allows direct access to the `Stage` from a `Hold`.  
- It simplifies the validation of the level during the sticking action.  
- Improves the legibility and performance of the code by removing unnecessary searches.  
- It facilitates future functionality extensions (e.g. level validation or scores).  

* Disadvantages: *
- It introduces a cyclical reference between entities, which requires care in the serialization and use of DTOs.  
- The complexity of the data model is slightly increased.  

#### Justification of the solution adopted:

The **Alternative B** was adopted, implementing a **bidirectional relationship between `Hold` y `Stage`**.  
In this way, each `Hold` knows the `Stage` to which it belongs, and each `Stage` keeps the list of its `Holds`.  
This modification allows the system, during the execution of the `stick()` method in `MatchService`, to determine directly whether the player is in a **level 3** hold, thus validating whether the game's completion logic can be stopped climbing and activated.

The relationship was defined as follows:
- In `Stage.java`:  
  ```java
  @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL)
  private List<Hold> holds;
  ```
- In `Hold.java`:  
  ```java
  @ManyToOne
  @JoinColumn(name = "stage_id")
  private Stage stage;
  ```

This decision improves the clarity of the model, eliminates unnecessary searches in the `MatchService` and aligns implementation with the design principles **SRP (Single Responsibility Principle)** and **KISS**, facilitating the understanding and maintenance of the end-of-game flow.


### Decision 9: Implementation of automatic turn change during the match

#### Problem description

In the initial versions of the system, the turn change between players should be managed manually or through explicit checks in different parts of the code.  
This caused situations in which a player could continue to act even after having failed three times in a row, fallen or completed his turn, which generated inconsistencies in the flow of the game and in the synchronization among the players.  
In addition, the controller (`MatchController`) contained partial logic to update the turn, breaking the principle of single responsibility and making it difficult to trace the flow of the game.

#### Alternatives considered

* Alternative A: Keep turn change managed manually from front or from different backend points. *

* Advantages: *
- It allows explicit control by the developer.
- It does not require changing the current structure of the service.

* Disadvantages: *
- Increases the risk of errors and code duplication.
- It makes it difficult to maintain and debug the system.
- It allows a player to make out-of-turn actions if it is not properly validated.

---

* Alternative B: Implement a controlled automatic turn change from the `MatchService`. *

* Advantages: *
- It ensures that the turn flow remains consistent and synchronized.
- It centralizes the management of the turn at a single point of control.
- It reduces errors when automating change after specific conditions (falls, plants, failures, etc.).
- It improves playability by making the game flow without manual intervention.

* Disadvantages: *
- It increases the complexity of `MatchService`.
- It requires coordination with the frontend to correctly update the active player.

#### Justification of the solution adopted:

**Alternative B** was adopted, implementing the **automatic turn change** within the `MatchService` service.  
The `changeTurn(Match match)` method internally manages the transition from turn to the next active player, updating the players' and game states.  
The turn changes automatically by taking a rope during preparation, by reaching three failed attempts due to lack of color, by completing the third valid climbing or by running out of ropes after a valid movement. If the leader falls due to lack of length, he loses his turn. If a player who goes behind falls, he then moves to Prepare to get the compensation rope and close his turn.

The player can also close his turn with **End turn** during **Preparing**, or during **Climbing** after at least one valid climb. He can be stopped climbing in his turn from a third level hold if the final round is still pending.

With this approach, the system ensures that **only one player can act at a time**, and that turns progress consistently without external intervention.  
The `MatchController` is simplified as it delegates all the turn management logic to the service, following the **SRP (Single Responsibility Principle)** and **SoC (Separation of Concerns)** principles.

This decision improves the stability of the starting flow, reduces the amount of logical errors and provides a more fluid, coherent and automated playing experience for all participants.


### Decision 10: Up to three valid climbs per turn

#### Description of the problem

The previous rule closed the turn after the first valid movement. Allowing several movements in the same turn makes preparing several ropes have a direct effect on the advance and gives the player the option to finish before exhausting his equipment.

#### Alternative solutions evaluated

- **Alternative A.** Maintain a valid climb per turn. Simplifies the relay and distributes the advances between more turns.
- **Alternative B.** Allow up to three valid movements and a voluntary closure. Available ropes limit how much one player can advance and the limit of three keeps a fixed duration for each turn.

#### Justification for the solution adopted

The **Alternative B** is adopted to give more rhythm to the game. The backend takes account of the valid movements of the turn. The free start counts as the first and, in subsequent movements, the rope used returns to the reserve.

The turn continues as long as the player has at least one rope and has completed less than three valid movements. After each valid movement, the player can close the turn with **End turn** if the relay has not yet occurred. When it reaches three or runs out of ropes, the relay is automatic. Failed attempts for lack of color and falls keep their own treatment.

### Decision 11. Persistent notice and voluntary end of turn

The fixed bar during the move shows **Your turn** to the active player and the name of the active player to the rest. **Preparing** and **Climbing** buttons are integrated into it to be able to examine the wall before choosing. The state is synchronized by regular API consultations and an immediate update when solving an action.

**End turn** is highlighted in red above the board and below the **Players** list to be able to finish the turn from the two game areas. It can be used in preparation without taking rope and, when climbing, when there is already at least one valid movement and the turn is still active. The valid server who can act and block the game row during the game mutations.

The top warning keeps its dark background. **Preparing** and **Climbing** buttons use beige and soft green respectively, with text labels without emojis. The right panel status tags use the same colors to distinguish both phases. The panel highlights the active card in green and identifies the local player by the **You** label. When you wait, your card retains a soft edge and background of its own color to distinguish it from the others. If the panel is closed during its turn, the opening button also announces it.

The turn information and the identity of each player is concentrated on the top notice and on the right panel's own cards. **Your turn**, **On turn** and **You** tags allow you to distinguish the role of each participant. **Waiting** and the choice of action are presented with a neutral tone. Thus, you can avoid repeating the information in independent boxes and use the panel space to show the resources.

### Decision 12 - Climbing assistance and automatic resolution

The web version shows the distance when passing the cursor over a hold to be able to compare the path with the lengths of the inventory. The player selects the destination hold and `MatchService` uses the longest rope of its inventory that matches its color. Check the distance between holds and return the rope to the reserve after a valid movement or a fall in length.

During **Climbing**, `GameboardView` highlights with a green edge the free holds that can be reached by the active player. The calculation uses the unrounded distance and the corresponding color ropes in its inventory. For the free start, it highlights the free holds at 15 meters or less in height. The indication is emphasized when changing position, inventory or turn. The other holds remain selectable during the climb to preserve the consequences of failed attempts and falls.

The highlight of the holds works as a direct visual help on the board. The **Climbs** counter remains above the wall to show the progress of the turn. An additional legend on the attainable holds has been dispensed with to keep this area clear.

### Decision 13. Centered, color-coded rope supply

The reserve is located under the wall with symmetrical margins, so that opening or closing the side panel does not move the ropes. Families use an adaptable grid. Within each family, the length and the carabiners are aligned in columns and the names are highlighted with a soft background and text of the group color. With the full inventory, the available **Return rope** buttons recover the color of their family.

The preparation operations are distinguished in the reserve. **Take shortest** selects the shortest rope. **Add carabiner** leaves a fly on that rope. The option to take a longer one is highlighted by a button of the color of your family that shows the full name, length and number of positions that are jumped. By adding the fly, the content of the button and the counter of the rope are updated according to the available reserve. The table retains the usual style of your rows and the change is communicated through the controls themselves. Take any of the two ropes that are closed and the turn.

The **Add carabiner** button is deactivated if the player does not have a fly, a single rope is left in the group or the shortest rope has reached the limit allowed by the remaining ropes of that color. The grey look matches that of the other actions not available and the server maintains its validation of the rules.

The reserve uses a common typography with legible digits and a size of 13 pixels for the rows of the table, facilitating the reading of lengths, identifiers and counters.

### Decision 14. Lobby visual hierarchy and shared typography

The waiting room groups in different areas the participants, the progress of preparation and the private invitation. Each participant has a visible state and the start is announced with the countdown. The panel of players on the board uses cards with the state of turn, the resources and the ropes of each participant.

The pallet of the waiting room is reused in the rest of the interface. The `--app-page-background` variable centralizes the beige background (`#f4f3ed`) of the screens, with the cover as an exception to preserve their image. The `--app-font-family` variable sets Rockwell as the common type of the React interface, with Roboto Slab, Bookman Old Style and Georgia as system alternatives. Its right screen style reminds of the rotations of the table games and allows to distinguish the digits in small sizes. The amber, blue and finished state for the beginning of the color, the bar and the color.

### Decision 15. Integrated manual in navigation

The `/manual` public route allows you to know the rules before you have an account. Your link appears next to **Matches** for users who have entered. The guide translates the content into Spanish, English and French and retains the names of the game buttons. The `lang` parameter saves the selection in the direction. The links to each section keep the same identifier in all three languages.

### Decision 16. Final round with equal turns and shared victory

Sticking on the third level sets the number of turns to be achieved by others. When that condition is met, the service records those who equal the best level and the highest height within that level. The results screen shows a winner or several as appropriate.

### Decision 17. Registration, profiles and authentication

The public form **Register** creates exclusively players. `AuthService` assigns the role `PLAYER` on the server, while `UserService` centralizes password storage via BCrypt. `User` excludes the password from its JSON serialization. The form and the management API allow you to enter a new password without returning the stored password.

`JwtUtils` signs the tokens with a configurable or generated key when boot. Each token includes the user's name and database identifier. `AuthTokenFilter` checks both data and recovers the user's current permissions. When a key generated when boot is used, the previous sessions are no longer valid after Java restart.

`UserProfileController` gets the user authenticated using `@AuthenticationPrincipal` and checks the profile ownership. `ProfileUpdate` object limits the request to name, mail and phone. Account management operations use `AdminUserRequest` in `UserRestController`.

### Decision 18. Administrator initialization and continuity of the role

The local environment initiates ten players and one test manager using `data.sql`. If the base does not contain administrators, the `InitialAdmin` component creates one with the name `admin1` or the next free name and gets the password from the local configuration or from a file generated in `target/`.

The **Users** panel allows you to create accounts with the `PLAYER` and `ADMIN` roles. When editing, an empty password retains the existing one. `UserService` checks that another administrator remains before removing that role or removing an account. `AuthoritiesRepository` blocks the row of the role during these operations so that simultaneous requests respect the restriction, and `UserRepository` counts the other administrators.

### Decision 19. Local multiplayer execution

A computer runs React on the `3000` port and Spring Boot on the `8080`. The other players access React via the host's local IP. The interface uses relative `/api/v1` routes and the `frontend/package.json` development proxy sends requests to `http://127.0.0.1:8080` in the host itself.

This organization allows all customers to share the backend and H2 base in memory without setting up a specific IP in the code. The start-up and connection instructions appear in the README. Public deployment and persistence of data between restarts remain as future work.

### Decision 20. Direct access to the lobby when creating a game

When the server confirms the creation of a game, `CreateMatch` uses the code received in the response to navigate directly to `/matches/{code}/lobby`. The flow is equal for public and private games and allows the creator to immediately access the participants, the invitation and the preparation status from the waiting room.

The game list uses a three-column CSS grid and shows up to nine games per page. On narrower screens it adapts to two columns and, on mobile, to one. Each card occupies the available width of its column.

### Decision 21. OpenAPI contract and match authorization

Authentication operations, profiles, users, games, waiting room, game and session diagnosis are documented by their notes on the controllers. Schemes specify the objects that the API uses, including the login JWT, the board, the ropes and the player after a move. The answers distinguish, among other cases, the creation (`201`), non-content disposal (`204`), the invalid data (`400`), the absence of authentication (`401`), the lack of permits (`403`), non-existing resources (`404`) and conflicts (`409`).

The server URL is declared relative to the origin of Swagger UI. This allows testing operations from Java or React using the configured proxy, also in local network. JSON and YAML are generated from the notes, and integration tests compare the contract generated with the permission and backend responses.


## Refactorations applied

### Refactorization 1: Simplification of the model by removing the `Carabiner` class

In this refactorization the `Carabiner` class as an independent entity has been removed and replaced by an entire attribute (`numberCarabiners`) in the `Player` and `Rope` classes.

#### Initial status of the code

```java
@Entity
public class Rope {
    ...
    @OneToMany
    private List<Carabiner> carabiners;
}
```

```java
@Entity
public class Player {
    ...
    @OneToMany
    private List<Carabiner> ownedCarabiners;
}
```

#### Status of the refactorized code

```java
@Entity
public class Rope {
    ...
    private Integer numberCarabiners;
}
```

```java
@Entity
public class Player {
    ...
    private Integer numberCarabiners;
}
```

#### Problem that made us perform refactorization

The `Carabiner` class did not provide its own behavior or contain relevant additional attributes. Its presence only complicated the domain model and relationship management without justifying a separate entity. Furthermore, for the logic of the game it was enough to know the number of carabiners that each player has or that includes a rope.

#### Advantages of the new version of the code with respect to the original version

- Simplifies the data model by removing an unnecessary entity.
- It reduces the number of relationships and consultations to the database.
- It makes the inventory management of ropes and players more efficient and direct.
- It facilitates the development of logic related to the availability of carabiners.
- It improves the clarity of the domain by eliminating conceptual noise.

This refactorization favours the KISS principle (* Keep It Simple, Stupid *) by avoiding unnecessary complexity and keeping the model aligned with the real logic of the game.
