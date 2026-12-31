package uk.ac.mmu.game.domain.rules;

// basic hit rule: a hit has no effect, so pieces can share a position.

import java.util.List;
import uk.ac.mmu.game.domain.board.Position;

public final class IgnoreHitRule implements HitRule {

  @Override
  public boolean isForfeited(Position targetPosition, List<Position> occupiedPositions) {
    return false;
  }
}
