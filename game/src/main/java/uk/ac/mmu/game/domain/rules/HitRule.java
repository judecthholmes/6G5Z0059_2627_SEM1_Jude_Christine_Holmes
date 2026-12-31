package uk.ac.mmu.game.domain.rules;

// decides whether a move is forfeit because the player would hit another piece.

import java.util.List;
import uk.ac.mmu.game.domain.board.Position;

public interface HitRule {

  boolean isForfeited(Position targetPosition, List<Position> occupiedPositions);
}
