package uk.ac.mmu.game.usecase.playgame;

// the ordered positions a player travels through, from home to end.

import java.util.List;
import uk.ac.mmu.game.domain.player.PlayerColour;

public record PlayerTrack(PlayerColour colour, List<Integer> positions) {

  public PlayerTrack {
    positions = List.copyOf(positions);
  }
}
