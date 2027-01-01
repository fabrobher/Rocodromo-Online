package es.us.dp1.lx_xy_24_25.Rocodromo.player;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.Player;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.PlayerRepository;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.PlayerService;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.User;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.UserRepository;

class PlayerServiceTest {

    private PlayerRepository players;
    private UserRepository users;
    private PlayerService service;
    private User user;
    private Player player;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        players = mock(PlayerRepository.class);
        users = mock(UserRepository.class);
        service = new PlayerService(players, users);
        user = new User();
        user.setId(5);
        user.setUsername("alice");
        player = new Player();
        player.setId(10);
        player.setUsername("alice");
        player.setUser(user);
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void savesAndReturnsPlayer() {
        assertThat(service.savePlayer(player)).isSameAs(player);
        verify(players).save(player);
    }

    @Test
    void findsPlayerByUsernameOrRejectsUnknownName() {
        when(players.findByPlayerName("alice")).thenReturn(Optional.of(player));
        assertThat(service.findPlayer("alice")).isSameAs(player);
        assertThatThrownBy(() -> service.findPlayer("unknown"))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("Player not found with username: 'unknown'");
    }

    @Test
    void findsPlayerByIdOrRejectsUnknownId() {
        when(players.findById(10)).thenReturn(Optional.of(player));
        assertThat(service.findUser(10)).isSameAs(player);
        assertThatThrownBy(() -> service.findUser(99))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("Player not found with id: '99'");
    }

    @Test
    void currentPlayerRejectsMissingAuthentication() {
        assertThatThrownBy(service::findCurrentPlayer).isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Nobody authenticated!");
        verifyNoInteractions(users, players);
    }

    @Test
    void currentPlayerRejectsUnauthenticatedToken() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("alice", null));
        assertThatThrownBy(service::findCurrentPlayer).isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Nobody authenticated!");
        verifyNoInteractions(users, players);
    }

    @Test
    void currentPlayerRejectsAuthenticatedIdentityMissingFromDatabase() {
        authenticate();
        assertThatThrownBy(service::findCurrentPlayer).isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found with username: 'alice'");
        verifyNoInteractions(players);
    }

    @Test
    void currentPlayerRejectsUserWithoutPlayer() {
        authenticate();
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        assertThatThrownBy(service::findCurrentPlayer).isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Player not found with user: 'alice'");
    }

    @Test
    void currentPlayerReturnsAuthenticatedUsersPlayer() {
        authenticate();
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(players.findByUser(user)).thenReturn(Optional.of(player));
        assertThat(service.findCurrentPlayer()).isSameAs(player);
        verify(players).findByUser(user);
    }

    @Test
    void currentPlayerByMatchUsesBothIdentityAndMatchCode() {
        authenticate();
        Player otherMatchPlayer = new Player();
        otherMatchPlayer.setUser(user);
        when(players.findByUsernameAndMatchCode("alice", "FIRST")).thenReturn(Optional.of(player));
        when(players.findByUsernameAndMatchCode("alice", "SECOND")).thenReturn(Optional.of(otherMatchPlayer));
        assertThat(service.findCurrentPlayer("FIRST")).isSameAs(player);
        assertThat(service.findCurrentPlayer("SECOND")).isSameAs(otherMatchPlayer);
        assertThatThrownBy(() -> service.findCurrentPlayer("UNKNOWN"))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("Player not found in match UNKNOWN");
    }

    private void authenticate() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice", null, List.of()));
    }
}
