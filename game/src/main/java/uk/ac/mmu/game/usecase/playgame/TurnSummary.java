package uk.ac.mmu.game.usecase.playgame;

// one turn as reported by the use case.

import java.util.List;
import uk.ac.mmu.game.domain.player.PlayerColour;

public record TurnSummary(
    PlayerColour player,
    int turnNumber,
    int roll,
    int fromPosition,
    int toPosition,
    boolean fromHome,
    boolean forfeited,
    boolean teleported,
    boolean winning,
    String message,
    List<String> stateTransitions) {

  public TurnSummary {
    stateTransitions = List.copyOf(stateTransitions);
  }
}
