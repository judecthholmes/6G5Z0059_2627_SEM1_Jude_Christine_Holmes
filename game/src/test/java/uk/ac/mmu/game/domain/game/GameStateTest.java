package uk.ac.mmu.game.domain.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import uk.ac.mmu.game.domain.board.Board;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.domain.rules.CircularTurnStrategy;
import uk.ac.mmu.game.domain.rules.IgnoreHitRule;
import uk.ac.mmu.game.domain.rules.IgnoreTeleportRule;
import uk.ac.mmu.game.domain.rules.OvershootEndRule;

class GameStateTest {

  private Game newGame() {
    return new Game(
        new Board(5, 5),
        List.of(PlayerColour.RED, PlayerColour.BLUE),
        new OvershootEndRule(),
        new IgnoreHitRule(),
        new IgnoreTeleportRule(),
        new CircularTurnStrategy());
  }

  @Test
  void startsReadyAndMovesToInPlayOnFirstRoll() {
    Game game = newGame();

    assertEquals("Ready", game.stateLabel());
    assertFalse(game.isOver());

    TurnOutcome outcome = game.playTurn(12);

    assertEquals("InPlay", game.stateLabel());
    assertFalse(game.isOver());
    assertEquals(List.of("Ready -> InPlay"), outcome.stateTransitions());
  }

  @Test
  void winningMoveMovesGameToGameOver() {
    Game game = newGame();
    game.playTurn(12);
    game.playTurn(10);
    TurnOutcome winningOutcome = game.playTurn(12);

    assertTrue(winningOutcome.winning());
    assertEquals(List.of("InPlay -> GameOver"), winningOutcome.stateTransitions());
    assertEquals("GameOver", game.stateLabel());
    assertTrue(game.isOver());
  }

  @Test
  void rollAfterGameOverReportsGameOverWithoutMoving() {
    Game game = newGame();
    game.playTurn(12);
    game.playTurn(10);
    game.playTurn(12);
    int turnsBefore = game.totalTurns();

    TurnOutcome outcome = game.playTurn(5);

    assertEquals("Game Over", outcome.message());
    assertEquals("GameOver", game.stateLabel());
    assertEquals(25, outcome.fromPosition().number());
    assertEquals(25, outcome.toPosition().number());
    assertFalse(outcome.winning());
    assertTrue(outcome.stateTransitions().isEmpty());
    assertEquals(turnsBefore, game.totalTurns());
    assertEquals(Optional.of(PlayerColour.RED), game.winner());
  }
}
