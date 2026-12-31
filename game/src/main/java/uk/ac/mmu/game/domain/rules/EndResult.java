package uk.ac.mmu.game.domain.rules;

// the result of an end rule: whether the player won and where they ended up.

public record EndResult(boolean won, int pathIndex) {
}
