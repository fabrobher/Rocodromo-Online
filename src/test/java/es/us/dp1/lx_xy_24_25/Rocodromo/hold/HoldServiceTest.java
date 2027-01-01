package es.us.dp1.lx_xy_24_25.Rocodromo.hold;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.us.dp1.lx_xy_24_25.Rocodromo.enums.Color;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.Hold;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.HoldDTO;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.HoldRepository;
import es.us.dp1.lx_xy_24_25.Rocodromo.holds.HoldService;

class HoldServiceTest {

    private HoldRepository repository;
    private HoldService service;
    private Hold first;
    private Hold second;

    @BeforeEach
    void setUp() {
        repository = mock(HoldRepository.class);
        service = new HoldService(repository);
        first = hold(1, -2.0, 3.0);
        second = hold(2, 1.0, 7.0);
        when(repository.findByHoldId(1)).thenReturn(Optional.of(first));
        when(repository.findByHoldId(2)).thenReturn(Optional.of(second));
    }

    @Test
    void returnsAllHoldsAndMapsThemInRepositoryOrder() {
        when(repository.findAll()).thenReturn(List.of(first, second));
        assertThat(service.getAllHolds()).containsExactly(first, second);
        List<HoldDTO> result = service.findAllHoldsAsDTO();
        assertThat(result).extracting(HoldDTO::getId).containsExactly(1, 2);
        assertThat(result).extracting(HoldDTO::getPosition_x).containsExactly(-2.0, 1.0);
        assertThat(result).extracting(HoldDTO::getPosition_y).containsExactly(3.0, 7.0);
    }

    @Test
    void missingHoldReturnsNull() {
        assertThat(service.findHoldById(1)).isSameAs(first);
        assertThat(service.findHoldById(99)).isNull();
    }

    @Test
    void savingAndUpdatingOccupancyPersistTheSelectedHold() {
        assertThat(service.save(first)).isSameAs(first);
        assertThat(service.updateIsThereAPlayer(true, 1)).isSameAs(first);
        assertThat(first.getIsThereAPlayer()).isTrue();
        assertThat(service.updateIsThereAPlayer(false, 1)).isSameAs(first);
        assertThat(first.getIsThereAPlayer()).isFalse();
        assertThat(second.getIsThereAPlayer()).isFalse();
        verify(repository, times(3)).save(first);
        verify(repository, never()).save(second);
    }

    @Test
    void distanceUsesBothCoordinatesAndIsSymmetric() {
        assertThat(service.distanceBetweenHold(1, 2)).isEqualTo(5.0);
        assertThat(service.distanceBetweenHold(2, 1)).isEqualTo(5.0);
        assertThat(service.distanceBetweenHold(1, 1)).isZero();
    }

    @Test
    void distanceRejectsMissingFirstHold() {
        assertThatThrownBy(() -> service.distanceBetweenHold(99, 2))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("Hold not found with ID: '99'");
        verify(repository, never()).findByHoldId(2);
    }

    @Test
    void distanceRejectsMissingSecondHold() {
        assertThatThrownBy(() -> service.distanceBetweenHold(1, 99))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("Hold not found with ID: '99'");
        verify(repository).findByHoldId(1);
        verify(repository).findByHoldId(99);
    }

    private static Hold hold(int id, double x, double y) {
        Hold hold = new Hold();
        hold.setId(id);
        hold.setName("Hold " + id);
        hold.setHoldColor(Color.GREEN);
        hold.setPosition_x(x);
        hold.setPosition_y(y);
        hold.setIsThereAPlayer(false);
        return hold;
    }
}
