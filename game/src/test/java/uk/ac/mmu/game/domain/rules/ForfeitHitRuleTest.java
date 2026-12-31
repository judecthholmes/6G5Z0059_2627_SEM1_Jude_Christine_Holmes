package uk.ac.mmu.game.domain.rules;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.mmu.game.domain.board.Position;

class ForfeitHitRuleTest {

  private final ForfeitHitRule rule = new ForfeitHitRule();

  @Test
  void moveIsForfeitedWhenTheTargetIsOccupied() {
    assertTrue(
        rule.isForfeited(new Position(19), List.of(new Position(13), new Position(19))));
  }

  @Test
  void moveIsAllowedWhenTheTargetIsFree() {
    assertFalse(rule.isForfeited(new Position(19), List.of(new Position(13))));
  }
}
