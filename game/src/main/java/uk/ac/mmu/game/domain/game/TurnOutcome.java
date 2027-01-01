package uk.ac.mmu.game.domain.game;

// what happened in one turn.

import java.util.List;
import uk.ac.mmu.game.domain.board.Position;
import uk.ac.mmu.game.domain.player.PlayerColour;

public record TurnOutcome(
    PlayerColour player,
    int turnNumber,
    int roll,
    Position fromPosition,
    Position toPosition,
    boolean fromHome,
    boolean forfeited,
    boolean teleported,
    boolean winning,
    String message,
    List<String> stateTransitions) {

  public TurnOutcome {
    stateTransitions = List.copyOf(stateTransitions);
  }

  public TurnOutcome withStateTransitions(List<String> transitions) {
    return new TurnOutcome(
        player,
        turnNumber,
        roll,
        fromPosition,
        toPosition,
        fromHome,
        forfeited,
        teleported,
        winning,
        message,
        transitions);
  }
}
