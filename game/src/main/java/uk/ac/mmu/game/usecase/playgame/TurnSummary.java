package uk.ac.mmu.game.usecase.playgame;

// one turn as reported by the use case.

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
    boolean winning) {
}
