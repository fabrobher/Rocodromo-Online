package es.us.dp1.lx_xy_24_25.Rocodromo.hold;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.us.dp1.lx_xy_24_25.Rocodromo.enums.Color;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.Hold;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.HoldDTO;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.HoldMapper;
import es.us.dp1.lx_xy_24_25.Rocodromo.players.Player;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.User;

class HoldMapperTest {

    @Test
    void mapsEveryFieldOfAnUnoccupiedHold() {
        Hold hold = hold(1);
        HoldDTO dto = HoldMapper.toDTO(hold);
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getName()).isEqualTo("Hold 1");
        assertThat(dto.getHoldColor()).isEqualTo(Color.PURPLE);
        assertThat(dto.getPosition_x()).isEqualTo(12.5);
        assertThat(dto.getPosition_y()).isEqualTo(45.75);
        assertThat(dto.getIsThereAPlayer()).isFalse();
        assertThat(dto.getIsTargetHold()).isTrue();
        assertThat(dto.getOccupiedByUsername()).isNull();
    }

    @Test
    void occupiedHoldExposesOnlyTheOccupyingUsersName() {
        User user = new User();
        user.setUsername("alice");
        Player player = new Player();
        player.setUser(user);
        player.setUsername("different display name");
        Hold hold = hold(2);
        hold.setOccupiedBy(player);
        hold.setIsThereAPlayer(true);
        HoldDTO dto = HoldMapper.toDTO(hold);
        assertThat(dto.getIsThereAPlayer()).isTrue();
        assertThat(dto.getOccupiedByUsername()).isEqualTo("alice");
    }

    @Test
    void occupiedHoldWithoutAssociatedUserDoesNotInventUsername() {
        Hold hold = hold(3);
        Player player = new Player();
        player.setUsername("orphaned player");
        hold.setOccupiedBy(player);
        hold.setIsThereAPlayer(true);
        HoldDTO dto = HoldMapper.toDTO(hold);
        assertThat(dto.getIsThereAPlayer()).isTrue();
        assertThat(dto.getOccupiedByUsername()).isNull();
    }

    @Test
    void listMappingPreservesOrderAndAcceptsEmptyList() {
        assertThat(HoldMapper.toDTOList(List.of(hold(2), hold(1))))
                .extracting(HoldDTO::getId).containsExactly(2, 1);
        assertThat(HoldMapper.toDTOList(List.of())).isEmpty();
    }

    @Test
    void publicDefaultConstructorRemainsAvailable() {
        assertThat(new HoldMapper()).isNotNull();
    }

    private static Hold hold(int id) {
        Hold hold = new Hold();
        hold.setId(id);
        hold.setName("Hold " + id);
        hold.setHoldColor(Color.PURPLE);
        hold.setPosition_x(12.5);
        hold.setPosition_y(45.75);
        hold.setIsThereAPlayer(false);
        hold.setIsTargetHold(true);
        return hold;
    }
}
