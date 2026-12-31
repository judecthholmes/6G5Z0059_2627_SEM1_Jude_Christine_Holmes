package uk.ac.mmu.game.usecase.playgame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.mmu.game.domain.board.Board;
import uk.ac.mmu.game.domain.board.BoardPath;
import uk.ac.mmu.game.domain.board.Corner;
import uk.ac.mmu.game.domain.board.Position;
import uk.ac.mmu.game.domain.board.Wormhole;
import uk.ac.mmu.game.domain.dice.FixedDiceShaker;
import uk.ac.mmu.game.domain.player.PlayerColour;

class PlayGameUseCaseTest {

  private static final List<PlayerColour> TWO_PLAYERS =
      List.of(PlayerColour.RED, PlayerColour.BLUE);

  private final PlayGame playGame = new PlayGameUseCase();

  @Test
  void redWinsTheFirstWorkedExample() {
    PlayGameResponse response = playGame.play(
        new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(12, 10, 12)));

    assertEquals(PlayerColour.RED, response.winner());
    assertEquals(3, response.totalTurns());
    assertEquals(3, response.turns().size());

    TurnSummary firstTurn = response.turns().get(0);
    assertTrue(firstTurn.fromHome());
    assertEquals(1, firstTurn.fromPosition());
    assertEquals(13, firstTurn.toPosition());

    TurnSummary winningTurn = response.turns().get(2);
    assertTrue(winningTurn.winning());
    assertEquals(2, winningTurn.turnNumber());
    assertEquals(25, winningTurn.toPosition());
  }

  @Test
  void blueWinsTheSecondWorkedExample() {
    PlayGameResponse response = playGame.play(
        new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(5, 12, 2, 12)));

    assertEquals(PlayerColour.BLUE, response.winner());
    assertEquals(4, response.totalTurns());
    assertEquals(1, response.turns().get(3).toPosition());
    assertTrue(response.turns().get(3).winning());
  }

  @Test
  void smallBoardPathsMatchTheBrief() {
    Board board = new Board(5, 5);
    BoardPath redPath = BoardPath.from(board, Corner.BOTTOM_LEFT);
    BoardPath bluePath = BoardPath.from(board, Corner.TOP_RIGHT);

    assertEquals(1, redPath.at(0).number());
    assertEquals(25, redPath.at(redPath.lastIndex()).number());
    assertEquals(25, bluePath.at(0).number());
    assertEquals(1, bluePath.at(bluePath.lastIndex()).number());
  }

  @Test
  void fourPlayerBoardStartsWithTheExpectedHomes() {
    Board board = new Board(6, 6);

    assertEquals(1, BoardPath.from(board, Corner.BOTTOM_LEFT).at(0).number());
    assertEquals(31, BoardPath.from(board, Corner.TOP_RIGHT).at(0).number());
    assertEquals(36, BoardPath.from(board, Corner.TOP_LEFT).at(0).number());
    assertEquals(6, BoardPath.from(board, Corner.BOTTOM_RIGHT).at(0).number());
  }

  @Test
  void fixedDiceShakerRefusesToRunOut() {
    FixedDiceShaker shaker = new FixedDiceShaker(List.of(12));

    assertEquals(12, shaker.next());
    assertThrows(IllegalStateException.class, shaker::next);
  }

  @Test
  void requestRejectsAnImpossibleBoard() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new PlayGameRequest(1, 5, TWO_PLAYERS, 2, List.of(1, 2)));
  }

  @Test
  void exactEndBouncesBackAndRedWins() {
    PlayGameResponse response = playGame.play(
        new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(12, 2, 2, 2, 12, 2, 2),
            EndRuleOption.EXACT, HitRuleOption.IGNORE, TeleportRuleOption.IGNORE, List.of()));

    assertEquals(PlayerColour.RED, response.winner());
    assertEquals(7, response.totalTurns());

    TurnSummary bouncedTurn = response.turns().get(4);
    assertEquals(15, bouncedTurn.fromPosition());
    assertEquals(23, bouncedTurn.toPosition());
    assertFalse(bouncedTurn.winning());

    TurnSummary winningTurn = response.turns().get(6);
    assertTrue(winningTurn.winning());
    assertEquals(25, winningTurn.toPosition());
  }

  @Test
  void hitRuleForfeitsTheMoveAndKeepsTheTurnCount() {
    PlayGameResponse response = playGame.play(
        new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(12, 6, 6, 12, 6, 12),
            EndRuleOption.OVERSHOOT, HitRuleOption.FORFEIT, TeleportRuleOption.IGNORE,
            List.of()));

    assertEquals(PlayerColour.BLUE, response.winner());
    assertEquals(6, response.totalTurns());

    TurnSummary forfeitedTurn = response.turns().get(2);
    assertEquals(PlayerColour.RED, forfeitedTurn.player());
    assertEquals(2, forfeitedTurn.turnNumber());
    assertTrue(forfeitedTurn.forfeited());
    assertEquals(13, forfeitedTurn.fromPosition());
    assertEquals(13, forfeitedTurn.toPosition());
  }

  @Test
  void teleportRuleMovesThePlayerThroughAWormhole() {
    List<Wormhole> wormholes = List.of(
        new Wormhole(new Position(4), new Position(9)),
        new Wormhole(new Position(19), new Position(23)));

    PlayGameResponse response = playGame.play(
        new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(3, 10, 12, 12, 4),
            EndRuleOption.OVERSHOOT, HitRuleOption.IGNORE, TeleportRuleOption.TELEPORT,
            wormholes));

    assertEquals(PlayerColour.RED, response.winner());
    assertEquals(5, response.totalTurns());

    TurnSummary teleportedTurn = response.turns().get(0);
    assertTrue(teleportedTurn.teleported());
    assertEquals(1, teleportedTurn.fromPosition());
    assertEquals(9, teleportedTurn.toPosition());
  }

  @Test
  void requestRejectsMissingRuleOptions() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(1, 2),
            null, HitRuleOption.IGNORE, TeleportRuleOption.IGNORE, List.of()));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(1, 2),
            EndRuleOption.OVERSHOOT, null, TeleportRuleOption.IGNORE, List.of()));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(1, 2),
            EndRuleOption.OVERSHOOT, HitRuleOption.IGNORE, null, List.of()));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(1, 2),
            EndRuleOption.OVERSHOOT, HitRuleOption.IGNORE, TeleportRuleOption.IGNORE, null));
  }
}
