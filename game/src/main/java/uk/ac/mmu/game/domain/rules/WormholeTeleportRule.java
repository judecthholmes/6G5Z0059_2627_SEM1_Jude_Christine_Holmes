package uk.ac.mmu.game.domain.rules;

// teleport rule: landing on one end of a wormhole moves the player to the other end.

import uk.ac.mmu.game.domain.board.Position;
import uk.ac.mmu.game.domain.board.Wormholes;

public final class WormholeTeleportRule implements TeleportRule {

  private final Wormholes wormholes;

  public WormholeTeleportRule(Wormholes wormholes) {
    if (wormholes == null) {
      throw new IllegalArgumentException("a teleport rule needs wormholes");
    }
    this.wormholes = wormholes;
  }

  @Override
  public Position apply(Position position) {
    return wormholes.otherEnd(position).orElse(position);
  }
}
