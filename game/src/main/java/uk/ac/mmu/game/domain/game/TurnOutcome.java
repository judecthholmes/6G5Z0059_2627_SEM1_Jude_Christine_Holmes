package uk.ac.mmu.game.domain.game;

// what happened in one turn.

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
    boolean winning) {
}
