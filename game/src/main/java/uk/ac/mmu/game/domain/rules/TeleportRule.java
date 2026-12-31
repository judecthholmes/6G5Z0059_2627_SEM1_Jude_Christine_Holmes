package uk.ac.mmu.game.domain.rules;

// decides where a player ends up after landing on a position.

import uk.ac.mmu.game.domain.board.Position;

public interface TeleportRule {

  Position apply(Position position);
}
