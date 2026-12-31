package es.us.dp1.lx_xy_24_25.Rocodromo.players;

import lombok.Getter;
import lombok.Setter;
import io.swagger.v3.oas.annotations.media.Schema;

@Getter
@Setter
public class PlayerMovedDTO {
    @Schema(description = "Username of the current authenticated player", example = "player1")
    private String username; // nombre del jugador que se mueve
    @Schema(description = "ID of the destination hold from the match board", example = "123")
    private Integer holdId;  // id del hold al que se mueve
}
