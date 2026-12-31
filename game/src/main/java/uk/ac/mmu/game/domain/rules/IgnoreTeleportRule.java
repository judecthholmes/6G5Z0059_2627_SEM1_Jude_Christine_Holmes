package uk.ac.mmu.game.domain.rules;

// basic teleport rule: wormholes have no effect.

import uk.ac.mmu.game.domain.board.Position;

public final class IgnoreTeleportRule implements TeleportRule {

  @Override
  public Position apply(Position position) {
    return position;
  }
}
