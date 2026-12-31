package uk.ac.mmu.game.domain.rules;

// hit rule: a move is forfeit if it would land on another player.

import java.util.List;
import uk.ac.mmu.game.domain.board.Position;

public final class ForfeitHitRule implements HitRule {

  @Override
  public boolean isForfeited(Position targetPosition, List<Position> occupiedPositions) {
    return occupiedPositions.contains(targetPosition);
  }
}
