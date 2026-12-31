package uk.ac.mmu.game.domain.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.mmu.game.domain.board.Board;
import uk.ac.mmu.game.domain.board.Position;
import uk.ac.mmu.game.domain.board.Wormhole;
import uk.ac.mmu.game.domain.board.Wormholes;
import uk.ac.mmu.game.domain.player.PlayerColour;

class TeleportRuleTest {

  private final Wormholes wormholes = Wormholes.forBoard(
      new Board(5, 5),
      List.of(PlayerColour.RED, PlayerColour.BLUE),
      List.of(new Wormhole(new Position(4), new Position(9))));

  @Test
  void ignoreRuleLeavesThePositionAlone() {
    TeleportRule rule = new IgnoreTeleportRule();

    assertEquals(new Position(4), rule.apply(new Position(4)));
  }

  @Test
  void wormholeRuleMovesToTheOtherEnd() {
    TeleportRule rule = new WormholeTeleportRule(wormholes);

    assertEquals(new Position(9), rule.apply(new Position(4)));
    assertEquals(new Position(4), rule.apply(new Position(9)));
    assertEquals(new Position(5), rule.apply(new Position(5)));
  }
}
