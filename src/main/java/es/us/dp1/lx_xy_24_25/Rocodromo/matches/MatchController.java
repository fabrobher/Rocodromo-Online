package es.us.dp1.lx_xy_24_25.Rocodromo.matches;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.lx_xy_24_25.Rocodromo.enums.Color;
import es.us.dp1.lx_xy_24_25.Rocodromo.enums.LobbyActions;
import es.us.dp1.lx_xy_24_25.Rocodromo.enums.PlayerActions;
import es.us.dp1.lx_xy_24_25.Rocodromo.enums.StatusGame;
import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.response.MessageResponse;
import es.us.dp1.lx_xy_24_25.Rocodromo.configuration.jwt.AuthEntryPointJwt.UnauthorizedResponse;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.AccessDeniedException;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.ErrorMessage;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.TooManyPlayersInMatchException;
import es.us.dp1.lx_xy_24_25.Rocodromo.gameboard.Gameboard;
import es.us.dp1.lx_xy_24_25.Rocodromo.gameboard.GameboardDTO;
import es.us.dp1.lx_xy_24_25.Rocodromo.gameboard.GameboardService;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.Hold;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.HoldService;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.builder.ConcreteHoldBuilder;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.Player;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.PlayerMovedDTO;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.PlayerService;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.builder.ConcretePlayerBuilder;
import es.us.dp1.lx_xy_24_25.Rocodromo.ropes.Rope;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.User;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.UserService;
import es.us.dp1.lx_xy_24_25.Rocodromo.util.RestPreconditions;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/v1/matches")
public class MatchController {
    
    private final MatchService matchService;

    private final GameboardService gameboardService;

    private final UserService userService;

    private final PlayerService playerService;

    private final HoldService holdService;




    @Autowired
    public MatchController( MatchService matchService,
            GameboardService gameboardService,
            UserService userService,
            PlayerService playerService,
            HoldService holdService) {
        this.matchService = matchService;
        this.gameboardService = gameboardService;
        this.userService = userService;
        this.playerService = playerService;
        this.holdService = holdService; 
    }

    // GETS--------------------------------------------------------------------------------
    @Operation(summary = "List matches", description = "Returns all available matches and their current status.", tags = "Matches")
    @ApiResponse(responseCode = "200", description = "Match list", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Match.class))))
    @GetMapping
    public List<Match> getAllMatches() {
        return matchService.getAllMatches();
    }

    @Operation(summary = "Get match by ID", description = "Returns a match identified by its database ID.", tags = "Matches")
    @ApiResponse(responseCode = "200", description = "Match found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Match.class)))
    @ApiResponse(responseCode = "400", description = "Invalid match ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @GetMapping("/{id}")
    public Match getMatch(@PathVariable("id") Integer matchdId ) {
        Optional<Match> match=matchService.getMatchById2(matchdId);
        if(!match.isPresent())
            throw new ResourceNotFoundException("Unable to find match with ID:"+matchdId);
        return match.get();
    }


    @Operation(summary = "Get match by code", description = "Returns the match, players and current turn using its join code.", tags = "Matches")
    @ApiResponse(responseCode = "200", description = "Match found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Match.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content)
    @GetMapping("/code/{code}")
    public ResponseEntity<Match> getMatchByCode(@PathVariable("code") String code) {
        Match match = matchService.getMatchByCode(code);
        if (match == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        // Forzar la carga de usuarios si es una relación LAZY
        match.getPlayers().size(); // Esto inicializa la relación si es LAZY
        return ResponseEntity.ok(match);
    }

    // Obtener el Gameboard con Holds (DTO completo para el frontend)
    @Operation(summary = "Get the climbing board", description = "Returns the sections, holds, occupancy and rope data used to display the board.", tags = "Matches")
    @ApiResponse(responseCode = "200", description = "Gameboard data", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GameboardDTO.class)))
    @ApiResponse(responseCode = "404", description = "Board or match not found", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @GetMapping("/code/{code}/gameboard")
    public ResponseEntity<?> getGameboardByMatchCode(@PathVariable String code) {
        try {
            GameboardDTO gameboard = gameboardService.getGameboardWithHoldsDTO(code);
            return ResponseEntity.ok(gameboard);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }




    @Operation(summary = "Get the rope supply", description = "Returns the available ropes of the match.", tags = "Matches")
    @ApiResponse(responseCode = "200", description = "Available ropes", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Rope.class))))
    @ApiResponse(responseCode = "404", description = "Board or match not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @GetMapping("/code/{code}/ropes")
    public ResponseEntity<List<Rope>> getRopesByMatchCode(@PathVariable("code") String code) {
        Gameboard gameboard = matchService.getGameboardByMatchCode(code);
        if (gameboard == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(gameboard.getRopes());
    }


    
    // DELETE -----------------------------------------------------------------------------

    // DELETE by numeric id
    @Operation(summary = "Delete match by ID", description = "Deletes the match. Only its creator or an administrator can perform this operation.", tags = "Matches", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "204", description = "Match deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "Invalid match ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "403", description = "Caller is not the creator or an administrator", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)), @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class))})
    @ApiResponse(responseCode = "409", description = "Match still has associated players", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @ApiResponse(responseCode = "500", description = "Unexpected deletion error", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMatchById(@PathVariable("id") Integer id) {
        Match match = matchService.getMatchById2(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with id " + id));
        requireMatchManager(match);
        try {
            matchService.deleteMatch(id);
            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            // El ID no existe
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Match not found with id " + id);

        } catch (DataIntegrityViolationException e) {
            // Hay jugadores asociados al match
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Cannot delete match because it still has players associated.");

        } catch (Exception e) {
            // Otros errores inesperados
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while deleting the match: " + e.getMessage());
        }
    }


    // DELETE by code (string)
    @Operation(summary = "Delete match by code", description = "Deletes a match by its join code. Only its creator or an administrator can perform this operation.", tags = "Matches", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "204", description = "Match deleted", content = @Content)
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "403", description = "Caller is not the creator or an administrator", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @ApiResponse(responseCode = "409", description = "Match still has associated players", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @ApiResponse(responseCode = "500", description = "Unexpected deletion error", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @DeleteMapping("/code/{code}")
    public ResponseEntity<?> deleteMatchByCode(@PathVariable("code") String code) {
        Match match = matchService.getMatchByCode(code);
        if (match == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Match not found");
        }
        requireMatchManager(match);

        try {
            matchService.deleteMatch(match.getId()); // ✅ pasa el ID en lugar del objeto
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException e) {
            // Por ejemplo, si hay jugadores asociados
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Cannot delete match because there are players linked to it.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while deleting the match: " + e.getMessage());
        }
    }


    // POST--------------------------------------------------------------------------------
    @Operation(summary = "Create a match", description = "Creates a public or private match and adds the authenticated user as its creator and first player.", tags = "Matches", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "201", description = "Match created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Match.class)))
    @ApiResponse(responseCode = "400", description = "Invalid match data", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflict with existing data", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Match> createMatch(@RequestBody @Valid CreateMatchRequest request) {
        
        User user=userService.findCurrentUser();
        if(user==null)
            throw new BadCredentialsException("We could not find the current user");
        
        Match match = matchService.initializeMatch(user, request.name(), request.code(), request.isPublic());

        return new ResponseEntity<>(match, HttpStatus.CREATED);
    }


    // PUT--------------------------------------------------------------------------------

    // EDITAR MATCH

    @Operation(summary = "Edit a match", description = "Updates the name, code or visibility. Only its creator or an administrator can edit these settings. The numeric ID identifies the match.", tags = "Matches", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Match updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Match.class)))
    @ApiResponse(responseCode = "400", description = "Invalid match data", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "403", description = "Caller is not the creator or an administrator", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Conflict with existing data", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @PutMapping("/code/{id}/edit")
    public ResponseEntity<Match> editMatch(@PathVariable Integer id, @RequestBody @Valid EditMatchRequest incoming) {
        Optional<Match> opt = matchService.getMatchById2(id);
        if (!opt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Match matchToBeUpdated = opt.get();
        requireMatchManager(matchToBeUpdated);

        if (incoming.name() != null) {
            matchToBeUpdated.setName(incoming.name());
        }
        if (incoming.code() != null) {
            matchToBeUpdated.setCode(incoming.code());
        }
        if (incoming.isPublic() != null) {
            matchToBeUpdated.setIsPublic(incoming.isPublic());
        }

        Match updatedMatch = matchService.saveMatch(matchToBeUpdated);
        return ResponseEntity.ok(updatedMatch);
    }


    @Operation(summary = "Start a match", description = "Sets the match status to IN_PROGRESS. Called from the lobby by a participant after the players are ready.", tags = "Lobby", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Match status updated", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "403", description = "Caller is not a participant", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @PutMapping("/start/{code}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<String> startMatch(@PathVariable("code") String code) {
        // Buscar el match por el código
        Match match = matchService.getMatchByCode(code);

        if (match == null) {
            throw new ResourceNotFoundException("Match not found with code: " + code);
        }
        requireMatchParticipant(match);

        // Cambiar el estado del match a In Progress
        match.setStatusGame(StatusGame.IN_PROGRESS);
        match.setStartDate(LocalDateTime.now()); // Establecer la hora de inicio
        matchService.saveMatch(match); // Guardar los cambios

        return ResponseEntity.ok("Match status updated to PLAYING");
    }
    
    // Añadir jugador a la partida
    @Operation(summary = "Join a match", description = "Adds the authenticated user to the match, with a maximum of four players.", tags = "Lobby", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Player added", content = @Content(mediaType = "application/json", schema = @Schema(implementation = JoinMatchResponse.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "403", description = "Match is full", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "404", description = "Match or user not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "409", description = "User is already in the match", content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class)))
    @PutMapping("/{code}/addPlayer")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> addPlayerToMatch(@PathVariable("code") String code) {
        Match match = matchService.getMatchByCode(code);
        if (match == null) {
            throw new ResourceNotFoundException("Match not found");
        }

        User user = userService.findCurrentUser();
        if (user == null || user.getId() == null) {
            throw new ResourceNotFoundException("User not found or invalid");
        }

        // Verificar si ya está unido
        boolean alreadyJoined = match.getPlayers().stream()
            .anyMatch(p -> p.getUser() != null && p.getUser().getId().equals(user.getId()));
        if (alreadyJoined) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new MessageResponse("User is already part of this match"));
        }

        if (match.getPlayers().size() >= 4) {
            throw new TooManyPlayersInMatchException("Too many players in the match");
        }
         
        // Crear y configurar el nuevo Player
        Player newPlayer = new ConcretePlayerBuilder()
                .withUsername(user.getUsername())
                .withMatch(match)
                .withRopesInventory(new ArrayList<>())
                .withNumberCarabiners(2)
                .withNumberTurns(0)
                .withTotalErrors(0)
                .withPlayerState(PlayerActions.WAITING)
                .withLobbyState(LobbyActions.NOT_READY)
                .withCurrentHold(null)
                .withIsStartLineCrossed(false)
                .withSticked(false)
                .withUser(user)
                .withHasTakenRopeThisTurn(false)
                .build();
        Hold holdInicio= new ConcreteHoldBuilder()
                                .withName("START")
                                .withHoldColor(Color.GRAY)
                                .withIsThereAPlayer(true)
                                .withPositionX(0.0)
                                .withPositionY(0.0)
                                .build();

        newPlayer.setCurrentHold(holdInicio);
        holdInicio.setOccupiedBy(newPlayer);
        
        playerService.savePlayer(newPlayer); // Guardar el nuevo jugador
        holdService.save(holdInicio); // Guardar el hold de inicio

        // Relacionar player con el match (ManyToMany)
        match.getPlayers().add(newPlayer);
        
        // Asociar usuario al match si no está ya
        if (!match.getUsers().contains(user)) {
            match.getUsers().add(user);
        }
        
        // Guardar el match (y en cascada el player, si está configurado)
        matchService.saveMatch(match);

        // Preparar respuesta
        List<String> usernames = match.getPlayers().stream()
                .map(Player::getUsername)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new JoinMatchResponse(true, "Player added to match successfully",
                usernames, match.getPlayers()));
    }

    public record JoinMatchResponse(boolean success, String message, List<String> usernames, List<Player> players) {
    }



    // Inicializar el turno actual
    @Operation(summary = "Initialize the first turn", description = "Assigns the first turn to the match creator. Only a participant can initialize it.", tags = "Lobby", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "First turn initialized", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Match.class)))
    @ApiResponse(responseCode = "400", description = "The first turn cannot be initialized", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "403", description = "Caller is not a participant", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @PutMapping("/{code}/initializeTurn")
    public ResponseEntity<?> initializeFirstTurn(@PathVariable("code") String code) {
        Match match = matchService.getMatchByCode(code);
        RestPreconditions.checkNotNull(match, "Match", "code", code);
        requireMatchParticipant(match);

        try {
            Match updatedMatch = matchService.initializeFirstTurn(match);
            return new ResponseEntity<>(updatedMatch, HttpStatus.OK);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    private void requireMatchManager(Match match) {
        User user = userService.findCurrentUser();
        boolean isCreator = match.getCreator() != null && user.getId().equals(match.getCreator().getId());
        if (!isCreator && (user.getAuthority() == null || !user.hasAuthority("ADMIN"))) {
            throw new AccessDeniedException("Only the match creator or an administrator can edit or delete this match.");
        }
    }

    private void requireMatchParticipant(Match match) {
        User user = userService.findCurrentUser();
        boolean participant = match.getPlayers() != null && match.getPlayers().stream()
                .anyMatch(player -> player.getUser() != null && user.getId().equals(player.getUser().getId()));
        if (!participant) {
            throw new AccessDeniedException("Only a participant can initialize or start this match.");
        }
    }

    // Cambio de turno
    @Operation(summary = "End the current turn", description = "Passes the turn to the next player. Available while preparing or after a valid climb during the current turn.", tags = "Gameplay", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Match after the turn change", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Match.class)))
    @ApiResponse(responseCode = "400", description = "The player cannot end the turn", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @PutMapping("/{code}/changeTurn")
    public ResponseEntity<?> changeTurn(@PathVariable("code") String code) {
        try {
            return ResponseEntity.ok(matchService.endTurn(code));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Cambio de estado jugador
    @Operation(summary = "Choose a turn action", description = "Selects PREPARING or CLIMBING for the current player before performing an action.", tags = "Gameplay", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Current player updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Player.class)))
    @ApiResponse(responseCode = "400", description = "Invalid state or action not permitted", content = {@Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)), @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class))})
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @PutMapping("/{code}/setState/{state}")
    public ResponseEntity<?> setPlayerStateInMatch(@PathVariable("code") String matchCode,
            @Parameter(description = "Action for the active turn", schema = @Schema(allowableValues = {"PREPARING", "CLIMBING"}))
            @PathVariable("state") PlayerActions state) {
        try {
            Player updatedPlayer = matchService.setPlayerStateInMatch(matchCode, state);
            return ResponseEntity.ok(updatedPlayer);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    // Asignar cuerda mas corta al jugador actual
    @Operation(summary = "Take the shortest rope", description = "Takes the shortest available rope of the selected colour, collects its carabiners and ends the preparing turn.", tags = "Gameplay", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Rope taken", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Rope.class)))
    @ApiResponse(responseCode = "400", description = "Invalid colour or rope cannot be taken", content = {@Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)), @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class))})
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @PutMapping("/{code}/assignRope/{color}")
    public ResponseEntity<?> assignShortestRopeToCurrentPlayer(@PathVariable("code") String code,
            @Parameter(description = "Rope colour", schema = @Schema(allowableValues = {"RED", "BLUE", "GREEN", "PURPLE", "ORANGE"}))
            @PathVariable("color") String color) {
        try {
            Rope rope = matchService.assignShortestRopeToCurrentPlayer(code, Color.valueOf(color.toUpperCase()));
            return ResponseEntity.ok(rope);
        } catch (IllegalStateException | ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid color: " + color);
        }
    }

    @Operation(summary = "Take a longer rope", description = "Takes the longer rope made available by the carabiners on the shortest rope of that colour and ends the turn.", tags = "Gameplay", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Longer rope taken", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Rope.class)))
    @ApiResponse(responseCode = "400", description = "Invalid colour or longer rope unavailable", content = {@Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)), @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class))})
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @PutMapping("/{code}/assignNextRope/{color}")
    public ResponseEntity<?> assignNextShortestRope(
            @PathVariable("code") String code,
            @Parameter(description = "Rope colour", schema = @Schema(allowableValues = {"RED", "BLUE", "GREEN", "PURPLE", "ORANGE"}))
            @PathVariable("color") String color) {
        try {
            Rope rope = matchService.assignLongerRopeBasedOnCarabiners(
                    code, Color.valueOf(color.toUpperCase()));
            return ResponseEntity.ok(rope);
        } catch (IllegalStateException | ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid color: " + color);
        }
    }

    // Añadir un mosquetón a la cuerda más corta
    @Operation(summary = "Add a carabiner", description = "Adds a carabiner to the shortest rope of the selected colour during preparation, within the supply limit.", tags = "Gameplay", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Updated rope", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Rope.class)))
    @ApiResponse(responseCode = "400", description = "No carabiners left, invalid colour or limit reached", content = {@Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)), @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class))})
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @PutMapping("/{code}/addCarabiner/{color}")
    public ResponseEntity<?> addCarabinerToShortestRope(@PathVariable("code") String code,
            @Parameter(description = "Rope colour", schema = @Schema(allowableValues = {"RED", "BLUE", "GREEN", "PURPLE", "ORANGE"}))
            @PathVariable("color") String color) {
        try {
            Rope updatedRope = matchService.addCarabinerToShortestRope(code, Color.valueOf(color.toUpperCase()));
            return ResponseEntity.ok(updatedRope);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Eliminar la cuerda más corta del inventario del jugador actual
    @Operation(summary = "Return a rope", description = "Returns the shortest rope of the selected colour from the current player's inventory to the common supply.", tags = "Gameplay", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Rope returned", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Rope.class)))
    @ApiResponse(responseCode = "400", description = "Invalid colour or rope cannot be returned", content = {@Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)), @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class))})
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @PutMapping("/{code}/deleteRope/{color}")
    public ResponseEntity<?> deleteShortestRopeFromCurrentPlayer(@PathVariable("code") String code,
            @Parameter(description = "Rope colour", schema = @Schema(allowableValues = {"RED", "BLUE", "GREEN", "PURPLE", "ORANGE"}))
            @PathVariable("color") String color) {
        try {
            // Convertimos el string a enum (asegurando mayúsculas)
            Color enumColor = Color.valueOf(color.toUpperCase());

            // Llamada al servicio
            Rope deleted = matchService.deleteShortestRopeFromCurrentPlayer(code, enumColor);
            return ResponseEntity.ok(deleted);

        } catch (IllegalStateException | ResourceNotFoundException e) {
            // Errores esperados: turno incorrecto, sin cuerdas en inventario, etc.
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());

        } catch (IllegalArgumentException e) {
            // Error de color inválido
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid color: " + color);
        }
    }

    // Movimiento del jugador a un hold específico
    @Operation(summary = "Move the climber", description = "Moves the authenticated current player to a hold if the colour, rope length and occupancy allow it. Invalid moves can affect the player or turn.", tags = "Gameplay", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Player after a successful climb", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Player.class)))
    @ApiResponse(responseCode = "400", description = "Invalid move or fall", content = {@Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)), @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class))})
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @PutMapping("/{code}/move")
    public ResponseEntity<?> movePlayer(@PathVariable("code") String code, @RequestBody PlayerMovedDTO dto) {
        try {
            Player updated = matchService.movePlayerToHold(code, dto.getUsername(), dto.getHoldId());
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    // Accion para que se plante el jugador y terminar la partida
    @Operation(summary = "Declare the final round", description = "Plants the current player at a third-level hold and starts the final round with equal turn counts.", tags = "Gameplay", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Updated match", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Match.class)))
    @ApiResponse(responseCode = "400", description = "Cannot stick at this time", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ActionError.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "404", description = "Match not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ActionError.class)))
    @ApiResponse(responseCode = "500", description = "Unexpected stick error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ActionError.class)))
    @PutMapping("/{matchCode}/stick")
    public ResponseEntity<?> stick(@PathVariable String matchCode) {
        try {
            Match updatedMatch = matchService.stick(matchCode);
            return ResponseEntity.ok(updatedMatch);

        } catch (IllegalStateException e) {
            // Errores esperables (turno incorrecto, ya plantado, etc.)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ActionError(e.getMessage()));

        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ActionError(e.getMessage()));
        } catch (Exception e) {
            // Errores inesperados del servidor
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ActionError("Internal server error while processing stick action."));
        }
    }

    public record ActionError(String error) {
    }


















}
