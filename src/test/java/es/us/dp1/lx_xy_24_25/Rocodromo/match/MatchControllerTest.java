package es.us.dp1.lx_xy_24_25.Rocodromo.match;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import es.us.dp1.lx_xy_24_25.Rocodromo.enums.Color;
import es.us.dp1.lx_xy_24_25.Rocodromo.enums.PlayerActions;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_xy_24_25.Rocodromo.gameboard.Gameboard;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.HoldService;
import es.us.dp1.lx_xy_24_25.Rocodromo.matches.Match;
import es.us.dp1.lx_xy_24_25.Rocodromo.matches.MatchController;
import es.us.dp1.lx_xy_24_25.Rocodromo.matches.MatchService;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.Player;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.PlayerService;
import es.us.dp1.lx_xy_24_25.Rocodromo.ropes.Rope;
import es.us.dp1.lx_xy_24_25.Rocodromo.ropes.RopeRepository;
import es.us.dp1.lx_xy_24_25.Rocodromo.gameboard.GameboardService;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.PlayerMovedDTO;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.User;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.Authorities;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.UserService;

@WebMvcTest(controllers = MatchController.class)
@AutoConfigureMockMvc(addFilters = false)
class MatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MatchService matchService;

    @MockBean
    private GameboardService gameboardService;

    @MockBean
    private UserService userService;

    @MockBean
    private PlayerService playerService;

    @MockBean
    private HoldService holdService;

    private User administrator;

    @BeforeEach
    void setUp() {
        administrator = new User();
        administrator.setId(1);
        administrator.setUsername("admin1");
        Authorities authority = new Authorities();
        authority.setAuthority("ADMIN");
        administrator.setAuthority(authority);
        when(userService.findCurrentUser()).thenReturn(administrator);
    }

    private void addCurrentParticipant(Match match) {
        Player player = new Player();
        player.setUser(administrator);
        player.setUsername(administrator.getUsername());
        match.setPlayers(List.of(player));
    }

    @Test
    void stick_returns_ok_and_match_json() throws Exception {
        String code = "MATCH01";
        Match m = new Match();
        m.setId(42);
        m.setCode(code);
        when(matchService.stick(code)).thenReturn(m);

        mockMvc.perform(put("/api/v1/matches/{matchCode}/stick", code)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(42))
            .andExpect(jsonPath("$.code").value(code));
    }

    @Test
    void stick_returns_bad_request_when_illegalstate() throws Exception {
        String code = "MATCH02";
        when(matchService.stick(code)).thenThrow(new IllegalStateException("You can only stick during your turn."));

        mockMvc.perform(put("/api/v1/matches/{matchCode}/stick", code)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("You can only stick during your turn."));
    }

    @Test
    void getMatchByCode_returns_match_and_players() throws Exception {
        String code = "GET01";
        Match m = new Match();
        m.setId(7);
        m.setCode(code);
        m.setPlayers(new ArrayList<>());
        Player p = new Player();
        p.setUsername("playerX");
        m.getPlayers().add(p);

        when(matchService.getMatchByCode(code)).thenReturn(m);

        mockMvc.perform(get("/api/v1/matches/code/{code}", code))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(7))
            .andExpect(jsonPath("$.players[0].username").value("playerX"));
    }

    @Test
    void getGameboardByMatchCode_returns_404_when_not_found() throws Exception {
        String code = "GB01";
        when(gameboardService.getGameboardWithHoldsDTO(code)).thenThrow(new IllegalStateException("Not found"));
        mockMvc.perform(get("/api/v1/matches/code/{code}/gameboard", code))
            .andExpect(status().isNotFound())
            .andExpect(content().string("Not found"));
    }


    @Test
    void getAllMatches_returns_list() throws Exception {
        Match a = new Match(); a.setId(1); a.setName("A");
        Match b = new Match(); b.setId(2); b.setName("B");
        List<Match> list = new ArrayList<>();
        list.add(a); list.add(b);
        when(matchService.getAllMatches()).thenReturn(list);

        mockMvc.perform(get("/api/v1/matches"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void getMatchById_returns_match_or_404() throws Exception {
        Match m = new Match(); m.setId(5); m.setName("five");
        when(matchService.getMatchById2(5)).thenReturn(Optional.of(m));

        mockMvc.perform(get("/api/v1/matches/{id}", 5))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(5));

        when(matchService.getMatchById2(99)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/v1/matches/{id}", 99))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteMatchById_behaviour() throws Exception {
        // success
        Match match = new Match();
        match.setId(10);
        when(matchService.getMatchById2(10)).thenReturn(Optional.of(match));
        doNothing().when(matchService).deleteMatch(10);
        mockMvc.perform(delete("/api/v1/matches/{id}", 10))
            .andExpect(status().isNoContent());

        // not found -> IllegalArgumentException
        doNothing().when(matchService).deleteMatch(11);
        when(matchService.getMatchById2(11)).thenReturn(Optional.empty());
        // simulate delete throwing
        org.mockito.Mockito.doThrow(new IllegalArgumentException("no")).when(matchService).deleteMatch(11);
        mockMvc.perform(delete("/api/v1/matches/{id}", 11))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteMatchByCode_behaviour() throws Exception {
        Match m = new Match(); m.setId(20);
        when(matchService.getMatchByCode("CODEX")).thenReturn(m);
        doNothing().when(matchService).deleteMatch(20);

        mockMvc.perform(delete("/api/v1/matches/code/{code}", "CODEX"))
            .andExpect(status().isNoContent());

        when(matchService.getMatchByCode("NONE")).thenReturn(null);
        mockMvc.perform(delete("/api/v1/matches/code/{code}", "NONE"))
            .andExpect(status().isNotFound());
    }

    @Test
    void createMatch_returns_created() throws Exception {
        User u = new User(); u.setId(1); u.setUsername("creator");
        when(userService.findCurrentUser()).thenReturn(u);

        Match created = new Match(); created.setId(33); created.setName("new"); created.setCode("C1");
        when(matchService.initializeMatch(any(), any(), any(), any())).thenReturn(created);

        String body = "{\"name\":\"new\",\"code\":\"C1\",\"isPublic\":true}";
        mockMvc.perform(post("/api/v1/matches/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(33))
            .andExpect(jsonPath("$.name").value("new"));
    }



    @Test
    void startMatch_sets_status_ok() throws Exception {
        Match m = new Match(); m.setCode("START1");
        addCurrentParticipant(m);
        when(matchService.getMatchByCode("START1")).thenReturn(m);
        when(matchService.saveMatch(any())).thenReturn(m);

        mockMvc.perform(put("/api/v1/matches/start/{code}", "START1"))
            .andExpect(status().isOk())
            .andExpect(content().string("Match status updated to PLAYING"));
    }

    @Test
    void addPlayerToMatch_success() throws Exception {
        Match m = new Match();
        m.setPlayers(new ArrayList<>());
        m.setUsers(new ArrayList<>());
        when(matchService.getMatchByCode("MADD")).thenReturn(m);
        User u = new User(); u.setId(2); u.setUsername("player1");
        when(userService.findCurrentUser()).thenReturn(u);
        when(matchService.saveMatch(any())).thenReturn(m);

        mockMvc.perform(put("/api/v1/matches/{code}/addPlayer", "MADD"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.usernames[0]").value("player1"));
    }

    @Test
    void addPlayerToMatch_rejects_fifth_player() throws Exception {
        Match match = new Match();
        List<Player> players = new ArrayList<>();
        for (int index = 0; index < 4; index++) {
            Player player = new Player();
            player.setUsername("existing" + index);
            players.add(player);
        }
        match.setPlayers(players);
        when(matchService.getMatchByCode("FULL")).thenReturn(match);
        User joiningUser = new User();
        joiningUser.setId(99);
        joiningUser.setUsername("fifthPlayer");
        when(userService.findCurrentUser()).thenReturn(joiningUser);

        mockMvc.perform(put("/api/v1/matches/{code}/addPlayer", "FULL"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.message").value("Too many players in the match"));

        org.mockito.Mockito.verify(matchService, org.mockito.Mockito.never()).saveMatch(any());
    }


    @Test
    void initializeAndChangeTurn_endpoints() throws Exception {
        Match m = new Match(); m.setCode("T1");
        addCurrentParticipant(m);
        when(matchService.getMatchByCode("T1")).thenReturn(m);
        when(matchService.initializeFirstTurn(any())).thenReturn(m);
        when(matchService.endTurn("T1")).thenReturn(m);

        mockMvc.perform(put("/api/v1/matches/{code}/initializeTurn", "T1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("T1"));

        mockMvc.perform(put("/api/v1/matches/{code}/changeTurn", "T1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("T1"));
    }

    @Test
    void setPlayerStateInMatch_ok_and_badRequest() throws Exception {
        Player out = new Player(); out.setUsername("uX");
        when(matchService.setPlayerStateInMatch("MC", PlayerActions.PREPARING)).thenReturn(out);

        mockMvc.perform(put("/api/v1/matches/{code}/setState/{state}", "MC", "PREPARING"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("uX"));

        when(matchService.setPlayerStateInMatch("MC", PlayerActions.CLIMBING))
            .thenThrow(new IllegalStateException("You need a rope"));

        mockMvc.perform(put("/api/v1/matches/{code}/setState/{state}", "MC", "CLIMBING"))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("You need a rope"));
    }

    @Test
    void movePlayer_ok_and_badRequest() throws Exception {
        Player p = new Player(); p.setUsername("movedUser");
        when(matchService.movePlayerToHold("MC", "movedUser", 5)).thenReturn(p);

        String body = "{\"username\":\"movedUser\",\"holdId\":5}";
        mockMvc.perform(put("/api/v1/matches/{code}/move", "MC")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("movedUser"));

        when(matchService.movePlayerToHold("MC", "movedUser", 99))
            .thenThrow(new IllegalStateException("You fell"));
        String body2 = "{\"username\":\"movedUser\",\"holdId\":99}";
        mockMvc.perform(put("/api/v1/matches/{code}/move", "MC")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body2))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("You fell"));
    }

    @Test
    void ropeSupplyReturnsAvailableRopesOrNotFound() throws Exception {
        Rope rope = new Rope();
        rope.setNumberCarabiners(0);
        rope.setId(7);
        rope.setRopeColor(Color.GREEN);
        rope.setLength(28.65);
        Gameboard board = new Gameboard();
        board.setRopes(List.of(rope));
        when(matchService.getGameboardByMatchCode("SUPPLY")).thenReturn(board);
        mockMvc.perform(get("/api/v1/matches/code/SUPPLY/ropes"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].ropeColor").value("GREEN"))
                .andExpect(jsonPath("$[0].length").value(28.65));
        mockMvc.perform(get("/api/v1/matches/code/UNKNOWN/ropes"))
                .andExpect(status().isNotFound());
    }

    @Test
    void takingShortestRopeReturnsSelectedRopeOrBadRequest() throws Exception {
        Rope rope = new Rope();
        rope.setNumberCarabiners(0);
        rope.setId(9);
        rope.setRopeColor(Color.BLUE);
        when(matchService.assignShortestRopeToCurrentPlayer("MC", Color.BLUE)).thenReturn(rope);
        when(matchService.assignShortestRopeToCurrentPlayer("MC", Color.RED))
                .thenThrow(new IllegalStateException("No ropes available"));
        mockMvc.perform(put("/api/v1/matches/MC/assignRope/blue"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(9));
        mockMvc.perform(put("/api/v1/matches/MC/assignRope/red"))
                .andExpect(status().isBadRequest()).andExpect(content().string("No ropes available"));
        mockMvc.perform(put("/api/v1/matches/MC/assignRope/invalid"))
                .andExpect(status().isBadRequest()).andExpect(content().string("Invalid color: invalid"));
    }

    @Test
    void takingLongerRopeReturnsSelectedRopeOrBadRequest() throws Exception {
        Rope rope = new Rope();
        rope.setNumberCarabiners(0);
        rope.setId(10);
        rope.setLength(48.65);
        when(matchService.assignLongerRopeBasedOnCarabiners("MC", Color.GREEN)).thenReturn(rope);
        when(matchService.assignLongerRopeBasedOnCarabiners("MC", Color.RED))
                .thenThrow(new IllegalStateException("No longer rope available"));
        mockMvc.perform(put("/api/v1/matches/MC/assignNextRope/green"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.length").value(48.65));
        mockMvc.perform(put("/api/v1/matches/MC/assignNextRope/red"))
                .andExpect(status().isBadRequest()).andExpect(content().string("No longer rope available"));
        mockMvc.perform(put("/api/v1/matches/MC/assignNextRope/invalid"))
                .andExpect(status().isBadRequest()).andExpect(content().string("Invalid color: invalid"));
    }

    @Test
    void addingCarabinerReturnsUpdatedRopeOrBadRequest() throws Exception {
        Rope rope = new Rope();
        rope.setNumberCarabiners(0);
        rope.setId(11);
        rope.setNumberCarabiners(1);
        when(matchService.addCarabinerToShortestRope("MC", Color.PURPLE)).thenReturn(rope);
        when(matchService.addCarabinerToShortestRope("MC", Color.RED))
                .thenThrow(new IllegalStateException("Limit reached"));
        mockMvc.perform(put("/api/v1/matches/MC/addCarabiner/purple"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.numberCarabiners").value(1));
        mockMvc.perform(put("/api/v1/matches/MC/addCarabiner/red"))
                .andExpect(status().isBadRequest()).andExpect(content().string("Limit reached"));
    }

    @Test
    void returningRopeReturnsSelectedRopeOrBadRequest() throws Exception {
        Rope rope = new Rope();
        rope.setNumberCarabiners(0);
        rope.setId(12);
        when(matchService.deleteShortestRopeFromCurrentPlayer("MC", Color.ORANGE)).thenReturn(rope);
        when(matchService.deleteShortestRopeFromCurrentPlayer("MC", Color.RED))
                .thenThrow(new IllegalStateException("No rope in inventory"));
        mockMvc.perform(put("/api/v1/matches/MC/deleteRope/orange"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(12));
        mockMvc.perform(put("/api/v1/matches/MC/deleteRope/red"))
                .andExpect(status().isBadRequest()).andExpect(content().string("No rope in inventory"));
        mockMvc.perform(put("/api/v1/matches/MC/deleteRope/invalid"))
                .andExpect(status().isBadRequest()).andExpect(content().string("Invalid color: invalid"));
    }

    @Test
    void unknownMatchCodeIsRejectedByLookupJoinAndStart() throws Exception {
        mockMvc.perform(get("/api/v1/matches/code/UNKNOWN"))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/v1/matches/UNKNOWN/addPlayer"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.message").value("Match not found"));
        mockMvc.perform(put("/api/v1/matches/start/UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Match not found with code: UNKNOWN"));
        verify(matchService, never()).saveMatch(any());
    }

    @Test
    void deleteByIdHandlesMatchDisappearingDuringDeletion() throws Exception {
        Match existing = new Match();
        when(matchService.getMatchById2(10)).thenReturn(Optional.of(existing));
        doThrow(new IllegalArgumentException("Match not found")).when(matchService).deleteMatch(10);
        mockMvc.perform(delete("/api/v1/matches/10"))
                .andExpect(status().isNotFound()).andExpect(content().string("Match not found with id 10"));
    }

    @ParameterizedTest
    @CsvSource({
        "/api/v1/matches/10, Cannot delete match because it still has players associated.",
        "/api/v1/matches/code/MC, Cannot delete match because there are players linked to it."
    })
    void deleteReportsDataConflictAndUnexpectedError(String endpoint, String conflictMessage) throws Exception {
        Match existing = new Match();
        existing.setId(10);
        when(matchService.getMatchById2(10)).thenReturn(Optional.of(existing));
        when(matchService.getMatchByCode("MC")).thenReturn(existing);
        doThrow(new DataIntegrityViolationException("Foreign key conflict"))
                .doThrow(new IllegalStateException("Storage unavailable")).when(matchService).deleteMatch(10);
        mockMvc.perform(delete(endpoint)).andExpect(status().isConflict())
                .andExpect(content().string(conflictMessage));
        mockMvc.perform(delete(endpoint)).andExpect(status().isInternalServerError())
                .andExpect(content().string("Unexpected error while deleting the match: Storage unavailable"));
    }

    @Test
    void createRejectsMissingCurrentUser() throws Exception {
        when(userService.findCurrentUser()).thenReturn(null);
        mockMvc.perform(post("/api/v1/matches/create").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New match\",\"code\":\"NEW\",\"isPublic\":true}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("We could not find the current user"));
        verify(matchService, never()).initializeMatch(any(), any(), any(), any());
    }

    @Test
    void editMissingMatchReturnsNotFound() throws Exception {
        when(matchService.getMatchById2(99)).thenReturn(Optional.empty());
        mockMvc.perform(put("/api/v1/matches/code/99/edit").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New name\"}"))
                .andExpect(status().isNotFound());
        verify(matchService, never()).saveMatch(any());
    }

    @Test
    void creatorCanEditAllFieldsAndOmittedFieldsArePreserved() throws Exception {
        User creator = new User();
        creator.setId(15);
        creator.setUsername("creator");
        Match existing = new Match();
        existing.setId(10);
        existing.setCreator(creator);
        existing.setName("Original name");
        existing.setCode("ORIGINAL");
        existing.setIsPublic(true);
        when(userService.findCurrentUser()).thenReturn(creator);
        when(matchService.getMatchById2(10)).thenReturn(Optional.of(existing));
        when(matchService.saveMatch(existing)).thenReturn(existing);
        mockMvc.perform(put("/api/v1/matches/code/10/edit").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated name\",\"code\":\"UPDATED\",\"isPublic\":false}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated name"))
                .andExpect(jsonPath("$.code").value("UPDATED")).andExpect(jsonPath("$.isPublic").value(false));
        mockMvc.perform(put("/api/v1/matches/code/10/edit").contentType(MediaType.APPLICATION_JSON)
                .content("{\"isPublic\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated name"))
                .andExpect(jsonPath("$.code").value("UPDATED")).andExpect(jsonPath("$.isPublic").value(true));
        assertThat(existing.getId()).isEqualTo(10);
    }

    @Test
    void nonCreatorWithoutAuthorityCannotEditOrDelete() throws Exception {
        User outsider = new User();
        outsider.setId(99);
        Match existing = new Match();
        existing.setCreator(administrator);
        when(userService.findCurrentUser()).thenReturn(outsider);
        when(matchService.getMatchById2(10)).thenReturn(Optional.of(existing));
        mockMvc.perform(put("/api/v1/matches/code/10/edit").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Forbidden edit\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/matches/10")).andExpect(status().isForbidden());
        verify(matchService, never()).saveMatch(any());
        verify(matchService, never()).deleteMatch(10);
    }

    @Test
    void joiningRequiresExistingUserWithId() throws Exception {
        Match existing = new Match();
        existing.setPlayers(new ArrayList<>());
        when(matchService.getMatchByCode("MC")).thenReturn(existing);
        when(userService.findCurrentUser()).thenReturn(null, new User());
        for (int attempt = 0; attempt < 2; attempt++) {
            mockMvc.perform(put("/api/v1/matches/MC/addPlayer"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("User not found or invalid"));
        }
        verify(playerService, never()).savePlayer(any());
    }

    @Test
    void joiningAlreadyJoinedUserReturnsConflict() throws Exception {
        Match existing = new Match();
        addCurrentParticipant(existing);
        when(matchService.getMatchByCode("MC")).thenReturn(existing);
        mockMvc.perform(put("/api/v1/matches/MC/addPlayer"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User is already part of this match"));
        verify(playerService, never()).savePlayer(any());
        verify(matchService, never()).saveMatch(any());
        assertThat(existing.getPlayers()).hasSize(1);
    }

    @Test
    void joiningUserAlreadyInUsersListDoesNotDuplicateAssociation() throws Exception {
        Match existing = new Match();
        User other = new User();
        other.setId(11);
        other.setUsername("other");
        Player participant = new Player();
        participant.setUser(other);
        participant.setUsername(other.getUsername());
        existing.setPlayers(new ArrayList<>(List.of(participant)));
        existing.setUsers(new ArrayList<>(List.of(other, administrator)));
        when(matchService.getMatchByCode("MC")).thenReturn(existing);
        mockMvc.perform(put("/api/v1/matches/MC/addPlayer"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.usernames[1]").value("admin1"));
        assertThat(existing.getUsers()).containsExactly(other, administrator);
        assertThat(existing.getPlayers()).hasSize(2);
        assertThat(existing.getPlayers().get(1).getUser()).isSameAs(administrator);
    }

    @Test
    void startingAndInitializingRejectMissingParticipants() throws Exception {
        Match existing = new Match();
        when(matchService.getMatchByCode("MC")).thenReturn(existing);
        existing.setPlayers(null);
        mockMvc.perform(put("/api/v1/matches/start/MC")).andExpect(status().isForbidden());
        Player missingUser = new Player();
        existing.setPlayers(List.of(missingUser));
        mockMvc.perform(put("/api/v1/matches/MC/initializeTurn")).andExpect(status().isForbidden());
        verify(matchService, never()).saveMatch(any());
        verify(matchService, never()).initializeFirstTurn(any());
    }

    @Test
    void initializeAndEndTurnReturnServiceRejection() throws Exception {
        Match existing = new Match();
        addCurrentParticipant(existing);
        when(matchService.getMatchByCode("MC")).thenReturn(existing);
        when(matchService.initializeFirstTurn(existing)).thenThrow(new IllegalStateException("Cannot initialize turn"));
        when(matchService.endTurn("MC")).thenThrow(new IllegalStateException("Cannot end turn"));
        mockMvc.perform(put("/api/v1/matches/MC/initializeTurn"))
                .andExpect(status().isBadRequest()).andExpect(content().string("Cannot initialize turn"));
        mockMvc.perform(put("/api/v1/matches/MC/changeTurn"))
                .andExpect(status().isBadRequest()).andExpect(content().string("Cannot end turn"));
    }

    @Test
    void stickDistinguishesMissingMatchFromUnexpectedServerFailure() throws Exception {
        when(matchService.stick("MISSING")).thenThrow(new ResourceNotFoundException("Match not found"));
        when(matchService.stick("MC")).thenThrow(new RuntimeException("Storage unavailable"));
        mockMvc.perform(put("/api/v1/matches/MISSING/stick"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("Match not found"));
        mockMvc.perform(put("/api/v1/matches/MC/stick"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Internal server error while processing stick action."));
    }

    @Test
    void invalidJsonAndInvalidParameterAreReportedAsBadRequests() throws Exception {
        mockMvc.perform(post("/api/v1/matches/create").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body or parameter value."));
        mockMvc.perform(get("/api/v1/matches/not-an-id"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("Invalid request body or parameter value."));
        verify(matchService, never()).initializeMatch(any(), any(), any(), any());
    }

    @Test
    void invalidMatchFieldsReturnValidationErrors() throws Exception {
        mockMvc.perform(post("/api/v1/matches/create").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"x\",\"code\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("name="), org.hamcrest.Matchers.containsString("code="),
                        org.hamcrest.Matchers.containsString("isPublic="))));
        verify(matchService, never()).initializeMatch(any(), any(), any(), any());
    }

    @Test
    void dataConflictReturnsGenericConflictMessage() throws Exception {
        when(matchService.initializeMatch(any(), any(), any(), any()))
                .thenThrow(new DataIntegrityViolationException("duplicate database value"));
        mockMvc.perform(post("/api/v1/matches/create").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New match\",\"code\":\"NEW\",\"isPublic\":true}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.statusCode").value(409))
                .andExpect(jsonPath("$.message").value("The change conflicts with existing data. Check for duplicate values."));
    }
}
