package es.us.dp1.lx_xy_24_25.Rocodromo.match;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.test.util.ReflectionTestUtils;

import es.us.dp1.lx_xy_24_25.Rocodromo.enums.Color;
import es.us.dp1.lx_xy_24_25.Rocodromo.enums.PlayerActions;
import es.us.dp1.lx_xy_24_25.Rocodromo.enums.StatusGame;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_xy_24_25.Rocodromo.gameboard.Gameboard;
import es.us.dp1.lx_xy_24_25.Rocodromo.gameboard.GameboardRepository;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.Hold;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.HoldRepository;
import es.us.dp1.lx_xy_24_25.Rocodromo.matches.Match;
import es.us.dp1.lx_xy_24_25.Rocodromo.matches.MatchRepository;
import es.us.dp1.lx_xy_24_25.Rocodromo.matches.MatchService;
import es.us.dp1.lx_xy_24_25.Rocodromo.matches.builder.MatchBuilderDirector;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.Player;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.PlayerRepository;
import es.us.dp1.lx_xy_24_25.Rocodromo.ropes.Rope;
import es.us.dp1.lx_xy_24_25.Rocodromo.ropes.RopeRepository;
import es.us.dp1.lx_xy_24_25.Rocodromo.stages.Stage;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.User;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.UserRepository;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.UserService;

class MatchServiceUnitTest {

    private static final String CODE = "MATCH01";
    private MatchRepository matches;
    private GameboardRepository boards;
    private RopeRepository ropes;
    private PlayerRepository players;
    private UserService users;
    private HoldRepository holds;
    private MatchService service;
    private Match match;
    private Gameboard board;
    private Player active;
    private Player waiting;

    @BeforeEach
    void setUp() {
        matches = mock(MatchRepository.class);
        boards = mock(GameboardRepository.class);
        ropes = mock(RopeRepository.class);
        players = mock(PlayerRepository.class);
        users = mock(UserService.class);
        holds = mock(HoldRepository.class);
        service = new MatchService(matches, mock(MatchBuilderDirector.class), boards,
                mock(UserRepository.class), ropes, players, users, holds);

        active = player("alice");
        active.setPlayerState(PlayerActions.PREPARING);
        waiting = player("bob");
        board = new Gameboard();
        board.setId(5);
        board.setRopes(new ArrayList<>());
        match = new Match();
        match.setId(10);
        match.setCode(CODE);
        match.setName("Original match");
        match.setStatusGame(StatusGame.IN_PROGRESS);
        match.setCreator(active.getUser());
        match.setPlayers(new ArrayList<>(List.of(active, waiting)));
        match.setCurrentTurnPlayer(active);
        match.setGameboard(board);
        when(matches.findByCodeForUpdate(CODE)).thenReturn(match);
        when(matches.findByCode(CODE)).thenReturn(match);
        when(matches.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(players.save(any(Player.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(users.findCurrentUser()).thenReturn(active.getUser());
        when(ropes.findAllByColorAndGameboardIdOrdered(Color.GREEN, board.getId())).thenReturn(board.getRopes());
    }

    @Test
    void queriesReturnMatchesAndMissingIdReturnsNull() {
        when(matches.findAll()).thenReturn(List.of(match));
        when(matches.findMatchById(10)).thenReturn(Optional.of(match));
        when(matches.findById(10)).thenReturn(Optional.of(match));
        when(matches.findByCreator(active.getUser())).thenReturn(List.of(match));
        assertThat(service.getAllMatches()).containsExactly(match);
        assertThat(service.getMatchById1(10)).isSameAs(match);
        assertThat(service.getMatchById1(99)).isNull();
        assertThat(service.getMatchById2(10)).contains(match);
        assertThat(service.getMatchById2(99)).isEmpty();
        assertThat(service.getMatchByCode(CODE)).isSameAs(match);
        assertThat(service.getMatchByCode("UNKNOWN")).isNull();
        assertThat(service.getMatchesByCreator(active.getUser())).containsExactly(match);
        assertThat(service.getGameboardByMatchCode(CODE)).isSameAs(board);
    }

    @Test
    void boardQueryRejectsMatchWithoutBoard() {
        assertThatThrownBy(() -> service.getGameboardByMatchCode("UNKNOWN"))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("Match with code UNKNOWN");
        match.setGameboard(null);
        assertThatThrownBy(() -> service.getGameboardByMatchCode(CODE))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("Gameboard for match");
    }

    @Test
    void updatingMatchPreservesStoredIdAndSavesChanges() {
        when(matches.findMatchById(10)).thenReturn(Optional.of(match));
        Match edited = new Match();
        edited.setId(99);
        edited.setName("Updated match");
        edited.setCode("EDITED");
        edited.setIsPublic(false);
        assertThat(service.updateMatch(edited, 10)).isSameAs(match);
        assertThat(match.getId()).isEqualTo(10);
        assertThat(match.getName()).isEqualTo("Updated match");
        assertThat(match.getCode()).isEqualTo("EDITED");
        assertThat(match.getIsPublic()).isFalse();
        verify(matches).save(match);
    }

    @Test
    void deletingMissingMatchDoesNothingOrRejectsAccordingToOperation() {
        service.delete(99);
        verify(matches, never()).delete(any());
        assertThatThrownBy(() -> service.deleteMatch(99)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Match not found");
    }

    @Test
    void deletingMatchWithPlayersRemovesPlayersBeforeMatch() {
        when(matches.findById(10)).thenReturn(Optional.of(match));
        service.deleteMatch(10);
        var ordered = inOrder(players, matches);
        ordered.verify(players).deleteAllByMatchId(10);
        ordered.verify(matches).delete(match);
    }

    @Test
    void deletingEmptyMatchDoesNotDeletePlayers() {
        match.setPlayers(List.of());
        when(matches.findById(10)).thenReturn(Optional.of(match));
        service.deleteMatch(10);
        verify(players, never()).deleteAllByMatchId(anyInt());
        verify(matches).delete(match);
    }

    @Test
    void initialTurnRejectsMissingMatch() {
        assertThatThrownBy(() -> service.initializeFirstTurn(null)).isInstanceOf(IllegalStateException.class);
        verify(matches, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void turnOperationsRejectMissingPlayers(List<Player> participants) {
        match.setPlayers(participants);
        assertThatThrownBy(() -> service.initializeFirstTurn(match)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> service.changeTurn(match)).isInstanceOf(IllegalStateException.class);
        verify(players, never()).save(any());
        verify(matches, never()).save(any());
    }

    @Test
    void initializingExistingTurnIsIdempotent() {
        assertThat(service.initializeFirstTurn(match)).isSameAs(match);
        assertThat(match.getCurrentTurnPlayer()).isSameAs(active);
        assertThat(active.getPlayerState()).isEqualTo(PlayerActions.PREPARING);
        verify(players, never()).save(any());
    }

    @Test
    void initialTurnRejectsMissingCreator() {
        match.setCurrentTurnPlayer(null);
        match.setCreator(null);
        assertThatThrownBy(() -> service.initializeFirstTurn(match)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("creador");
        verify(players, never()).save(any());
    }

    @Test
    void initialTurnRejectsCreatorWhoIsNotParticipant() {
        match.setCurrentTurnPlayer(null);
        match.setCreator(player("outsider").getUser());
        assertThatThrownBy(() -> service.initializeFirstTurn(match)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("creador");
        assertThat(match.getCurrentTurnPlayer()).isNull();
    }

    @Test
    void changeTurnWithoutCurrentPlayerActivatesFirstPlayer() {
        match.setCurrentTurnPlayer(null);
        active.setHasTakenRopeThisTurn(true);
        active.setClimbsThisTurn(2);
        assertThat(service.changeTurn(match)).isSameAs(match);
        assertThat(match.getCurrentTurnPlayer()).isSameAs(active);
        assertThat(active.getPlayerState()).isEqualTo(PlayerActions.ACTIVE);
        assertThat(active.isHasTakenRopeThisTurn()).isFalse();
        assertThat(active.getClimbsThisTurn()).isZero();
        assertThat(active.getNumberTurns()).isZero();
        verify(players).save(active);
    }

    @Test
    void actionSelectionRejectsNonActionState() {
        active.setPlayerState(PlayerActions.ACTIVE);
        assertThatThrownBy(() -> service.setPlayerStateInMatch(CODE, PlayerActions.WAITING))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("Choose either");
        assertThat(active.getPlayerState()).isEqualTo(PlayerActions.ACTIVE);
    }

    @Test
    void gameActionsRejectMissingOrInactiveMatch() {
        assertThatThrownBy(() -> service.endTurn("UNKNOWN")).isInstanceOf(ResourceNotFoundException.class);
        match.setStatusGame(StatusGame.FINISHED);
        assertThatThrownBy(() -> service.endTurn(CODE)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not in progress");
        verify(matches, never()).save(any());
    }

    @Test
    void gameActionsRejectMissingCurrentPlayerOrAuthenticatedUser() {
        match.setCurrentTurnPlayer(null);
        assertThatThrownBy(() -> service.endTurn(CODE)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not your turn");
        match.setCurrentTurnPlayer(active);
        when(users.findCurrentUser()).thenReturn(null);
        assertThatThrownBy(() -> service.endTurn(CODE)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not your turn");
        verify(players, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(RopeAction.class)
    void ropeActionsRejectMissingCurrentPlayer(RopeAction action) {
        board.getRopes().add(rope(20, 0));
        match.setCurrentTurnPlayer(null);
        assertThatThrownBy(() -> action.execute(service)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("current");
        assertNoRopeChanges();
    }

    @ParameterizedTest
    @EnumSource(RopeAction.class)
    void ropeActionsRejectAnotherPlayer(RopeAction action) {
        board.getRopes().add(rope(20, 0));
        when(users.findCurrentUser()).thenReturn(waiting.getUser());
        assertThatThrownBy(() -> action.execute(service)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not your turn");
        assertNoRopeChanges();
    }

    @ParameterizedTest
    @EnumSource(RopeAction.class)
    void ropeActionsRequirePreparingState(RopeAction action) {
        board.getRopes().add(rope(20, 0));
        active.setPlayerState(PlayerActions.CLIMBING);
        assertThatThrownBy(() -> action.execute(service)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PREPARING");
        assertNoRopeChanges();
    }

    @Test
    void ropeActionsRejectEmptySupply() {
        assertThatThrownBy(() -> service.assignShortestRopeToCurrentPlayer(CODE, Color.GREEN))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("No ropes found");
        assertThatThrownBy(() -> service.addCarabinerToShortestRope(CODE, Color.GREEN))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("No ropes of this color");
        assertThatThrownBy(() -> service.assignLongerRopeBasedOnCarabiners(CODE, Color.GREEN))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("Not enough ropes");
        assertThat(active.getRopesInventory()).isEmpty();
        assertThat(board.getRopes()).isEmpty();
    }

    @Test
    void takingSecondRopeInSameTurnIsRejected() {
        Rope available = rope(20, 0);
        board.getRopes().add(available);
        active.setHasTakenRopeThisTurn(true);
        assertThatThrownBy(() -> service.assignShortestRopeToCurrentPlayer(CODE, Color.GREEN))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("only pick one rope");
        assertNoRopeChanges();
    }

    @Test
    void takingRopeWithoutCarabinersDoesNotIncreasePlayerCarabiners() {
        Rope available = rope(20, 0);
        board.getRopes().add(available);
        assertThat(service.assignShortestRopeToCurrentPlayer(CODE, Color.GREEN)).isSameAs(available);
        assertThat(active.getNumberCarabiners()).isEqualTo(2);
        assertThat(active.getRopesInventory()).containsExactly(available);
        assertThat(board.getRopes()).isEmpty();
        assertThat(match.getCurrentTurnPlayer()).isSameAs(waiting);
    }

    @Test
    void takingLongerRopeCollectsItsCarabiners() {
        Rope shortest = rope(20, 1);
        Rope longer = rope(30, 2);
        board.getRopes().addAll(List.of(shortest, longer));
        assertThat(service.assignLongerRopeBasedOnCarabiners(CODE, Color.GREEN)).isSameAs(longer);
        assertThat(active.getNumberCarabiners()).isEqualTo(4);
        assertThat(longer.getNumberCarabiners()).isZero();
        assertThat(active.getRopesInventory()).containsExactly(longer);
        assertThat(board.getRopes()).containsExactly(shortest);
        assertThat(match.getCurrentTurnPlayer()).isSameAs(waiting);
    }

    @Test
    void takingLongerRopeWithoutCarabinersPreservesPlayerCarabiners() {
        Rope shortest = rope(20, 1);
        Rope longer = rope(30, 0);
        board.getRopes().addAll(List.of(shortest, longer));
        assertThat(service.assignLongerRopeBasedOnCarabiners(CODE, Color.GREEN)).isSameAs(longer);
        assertThat(active.getNumberCarabiners()).isEqualTo(2);
        assertThat(active.getRopesInventory()).containsExactly(longer);
        assertThat(board.getRopes()).containsExactly(shortest);
        assertThat(shortest.getNumberCarabiners()).isEqualTo(1);
        assertThat(match.getCurrentTurnPlayer()).isSameAs(waiting);
    }

    @Test
    void moveRejectsWrongClimberMissingBoardWrongPhaseAndMissingHold() {
        assertThatThrownBy(() -> service.movePlayerToHold(CODE, "bob", 1))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("own climber");
        match.setGameboard(null);
        assertThatThrownBy(() -> service.movePlayerToHold(CODE, "alice", 1))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("No gameboard");
        match.setGameboard(board);
        assertThatThrownBy(() -> service.movePlayerToHold(CODE, "alice", 1))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("CLIMBING state");
        active.setPlayerState(PlayerActions.CLIMBING);
        assertThatThrownBy(() -> service.movePlayerToHold(CODE, "alice", 1))
                .isInstanceOf(IllegalStateException.class).hasMessage("Hold not found");
        assertThat(active.getCurrentHold()).isNull();
        verify(holds, never()).save(any());
    }

    @Test
    void noFallBeforeCrossingStartLineEvenWithShortRope() {
        Rope carried = rope(20, 0);
        active.getRopesInventory().add(carried);
        assertThat(service.checkFallAndHandle(active, board, match, carried, 50)).isNull();
        assertThat(active.getRopesInventory()).containsExactly(carried);
        assertThat(board.getRopes()).isEmpty();
        assertThat(match.getCurrentTurnPlayer()).isSameAs(active);
    }

    @Test
    void fallWithoutCurrentHoldUsesGroundHeightAndAllowsPreparation() {
        Rope carried = rope(20, 0);
        active.setStartLineCrossed(true);
        active.setPlayerState(PlayerActions.CLIMBING);
        active.getRopesInventory().add(carried);
        waiting.setCurrentHold(hold(1, 25));
        assertThat(service.checkFallAndHandle(active, board, match, carried, 30))
                .contains("PREPARING state");
        assertThat(active.getRopesInventory()).isEmpty();
        assertThat(board.getRopes()).containsExactly(carried);
        assertThat(match.getCurrentTurnPlayer()).isSameAs(active);
        assertThat(active.getPlayerState()).isEqualTo(PlayerActions.PREPARING);
    }

    @Test
    void stickingRejectsMissingTurnIdentityOrRepeatedStick() {
        match.setCurrentTurnPlayer(null);
        assertThatThrownBy(() -> service.stick(CODE)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No player");
        match.setCurrentTurnPlayer(active);
        when(users.findCurrentUser()).thenReturn(null);
        assertThatThrownBy(() -> service.stick(CODE)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No authenticated user");
        when(users.findCurrentUser()).thenReturn(active.getUser());
        active.setSticked(true);
        assertThatThrownBy(() -> service.stick(CODE)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already stuck");
        active.setSticked(false);
        match.setFinalRound(true);
        assertThatThrownBy(() -> service.stick(CODE)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("final turn");
        verify(matches, never()).save(any());
    }

    @Test
    void finalRankingPrefersLevelThenHeightAndExcludesPlayersWithoutHold() {
        Player higherLevel = player("higher-level");
        Player lowerSameLevel = player("lower-same-level");
        Player noHold = player("no-hold");
        active.setCurrentHold(hold(2, 200));
        higherLevel.setCurrentHold(hold(3, 150));
        lowerSameLevel.setCurrentHold(hold(3, 140));
        match.setPlayers(List.of(active, higherLevel, lowerSameLevel, noHold));
        finishAfterNextTurn();
        assertThat(match.getWinners()).containsExactly("higher-level");
    }

    @Test
    void finalRankingUsesHeightWhenNoPlayersReachedAStage() {
        Hold start = new Hold();
        start.setPosition_y(0.0);
        active.setCurrentHold(start);
        waiting.setCurrentHold(null);
        finishAfterNextTurn();
        assertThat(match.getWinners()).containsExactly("alice");
    }

    @Test
    void finalRankingFallsBackToPlayerNameWhenUserIsMissing() {
        active.setUser(null);
        waiting.setUser(null);
        waiting.setUsername(null);
        finishAfterNextTurn();
        assertThat(match.getWinners()).containsExactly("alice", "unknown");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void finalRankingRejectsMissingParticipants(List<Player> participants) {
        // changeTurn already validates this condition, so exercise the independent defensive guard directly.
        assertThatThrownBy(() -> ReflectionTestUtils.invokeMethod(service, "finishMatchByHeight", match, participants))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("ganador");
        assertThat(match.getStatusGame()).isEqualTo(StatusGame.IN_PROGRESS);
        verify(matches, never()).save(any());
    }

    private void finishAfterNextTurn() {
        match.setFinalRound(true);
        match.setTurnsToEnd(1);
        match.getPlayers().forEach(player -> player.setNumberTurns(1));
        service.changeTurn(match);
        assertThat(match.getStatusGame()).isEqualTo(StatusGame.FINISHED);
        assertThat(match.getEndDate()).isNotNull();
    }

    private void assertNoRopeChanges() {
        assertThat(active.getRopesInventory()).isEmpty();
        assertThat(active.getNumberCarabiners()).isEqualTo(2);
        assertThat(board.getRopes()).hasSize(1);
        assertThat(board.getRopes().get(0).getNumberCarabiners()).isZero();
        verify(players, never()).save(any());
        verify(boards, never()).save(any());
        verify(ropes, never()).save(any());
    }

    private static Player player(String name) {
        User user = new User();
        user.setUsername(name);
        Player player = new Player();
        player.setUser(user);
        player.setUsername(name);
        player.setPlayerState(PlayerActions.WAITING);
        player.setNumberTurns(0);
        player.setTotalErrors(0);
        player.setNumberCarabiners(2);
        player.setRopesInventory(new ArrayList<>());
        return player;
    }

    private static Rope rope(double length, int carabiners) {
        Rope rope = new Rope();
        rope.setRopeColor(Color.GREEN);
        rope.setLength(length);
        rope.setNumberCarabiners(carabiners);
        return rope;
    }

    private static Hold hold(int level, double height) {
        Stage stage = new Stage();
        stage.setLevel(level);
        Hold hold = new Hold();
        hold.setStage(stage);
        hold.setPosition_y(height);
        return hold;
    }

    private enum RopeAction {
        SHORTEST(service -> service.assignShortestRopeToCurrentPlayer(CODE, Color.GREEN)),
        LONGER(service -> service.assignLongerRopeBasedOnCarabiners(CODE, Color.GREEN)),
        ADD_CARABINER(service -> service.addCarabinerToShortestRope(CODE, Color.GREEN)),
        RETURN(service -> service.deleteShortestRopeFromCurrentPlayer(CODE, Color.GREEN));

        private final Function<MatchService, Rope> operation;

        RopeAction(Function<MatchService, Rope> operation) {
            this.operation = operation;
        }

        Rope execute(MatchService service) {
            return operation.apply(service);
        }
    }
}
