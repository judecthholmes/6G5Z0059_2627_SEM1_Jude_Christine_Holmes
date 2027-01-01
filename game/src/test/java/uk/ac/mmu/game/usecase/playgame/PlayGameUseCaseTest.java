package uk.ac.mmu.game.usecase.playgame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import uk.ac.mmu.game.domain.board.Board;
import uk.ac.mmu.game.domain.board.BoardPath;
import uk.ac.mmu.game.domain.board.Corner;
import uk.ac.mmu.game.domain.board.Position;
import uk.ac.mmu.game.domain.board.Wormhole;
import uk.ac.mmu.game.domain.dice.FixedDiceShaker;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.usecase.TestGameRepository;
import uk.ac.mmu.game.usecase.persistence.SavedGame;

class PlayGameUseCaseTest {

  private static final List<PlayerColour> TWO_PLAYERS =
      List.of(PlayerColour.RED, PlayerColour.BLUE);

  private final TestGameRepository repository = new TestGameRepository();
  private final PlayGame playGame = new PlayGameUseCase(repository);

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
  void singleDieGameUsesRollsFromOneToSix() {
    PlayGameResponse response =
        playGame.play(new PlayGameRequest(5, 5, TWO_PLAYERS, 1, List.of()));

    assertEquals(1, response.diceCount());
    assertTrue(response.turns().stream().allMatch(turn -> turn.roll() >= 1 && turn.roll() <= 6));
  }

  @Test
  void largeBoardPathsMatchTheBrief() {
    Board board = new Board(6, 6);

    assertEquals(
        IntStream.rangeClosed(1, 36).boxed().toList(),
        numbers(BoardPath.from(board, PlayerColour.RED.homeCorner())));
    assertEquals(
        List.of(
            31, 32, 33, 34, 35, 36, 25, 26, 27, 28, 29, 30,
            19, 20, 21, 22, 23, 24, 13, 14, 15, 16, 17, 18,
            7, 8, 9, 10, 11, 12, 1, 2, 3, 4, 5, 6),
        numbers(BoardPath.from(board, PlayerColour.BLUE.homeCorner())));
    assertEquals(
        List.of(
            6, 5, 4, 3, 2, 1, 12, 11, 10, 9, 8, 7,
            18, 17, 16, 15, 14, 13, 24, 23, 22, 21, 20, 19,
            30, 29, 28, 27, 26, 25, 36, 35, 34, 33, 32, 31),
        numbers(BoardPath.from(board, PlayerColour.GREEN.homeCorner())));
    assertEquals(
        List.of(
            36, 35, 34, 33, 32, 31, 30, 29, 28, 27, 26, 25,
            24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13,
            12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1),
        numbers(BoardPath.from(board, PlayerColour.YELLOW.homeCorner())));
  }

  @Test
  void largeFourPlayerBoardGameRunsToAWin() {
    List<PlayerColour> fourPlayers = List.of(
        PlayerColour.RED, PlayerColour.BLUE, PlayerColour.GREEN, PlayerColour.YELLOW);

    PlayGameResponse response = playGame.play(
        new PlayGameRequest(6, 6, fourPlayers, 2, List.of(12, 6, 6, 6, 12, 6, 6, 6, 11)));

    assertEquals(PlayerColour.RED, response.winner());
    assertEquals(9, response.totalTurns());
    assertEquals(4, response.tracks().size());
    assertTrue(response.turns().get(8).winning());
    assertEquals(36, response.turns().get(8).toPosition());
  }

  @Test
  void gameStatesAreReportedOnTurns() {
    PlayGameResponse response = playGame.play(
        new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(12, 10, 12)));

    assertEquals(List.of("Ready -> InPlay"), response.turns().get(0).stateTransitions());
    assertTrue(response.turns().get(2).stateTransitions().contains("InPlay -> GameOver"));
  }

  @Test
  void extraRollAfterGameOverIsReportedAsGameOver() {
    PlayGameResponse response = playGame.play(
        new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(12, 10, 12, 5)));

    assertEquals(4, response.turns().size());
    assertEquals("Game Over", response.turns().get(3).message());
    assertEquals(3, response.totalTurns());
    assertEquals(PlayerColour.RED, response.winner());
    assertEquals(25, response.turns().get(3).toPosition());
  }

  @Test
  void savesFinishedGameForReplay() {
    PlayGameResponse response = playGame.play(
        new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(12, 10, 12)));

    assertTrue(response.gameId() > 0);
    SavedGame saved = repository.findById(response.gameId()).orElseThrow();
    assertEquals(List.of(12, 10, 12), saved.rolls());
    assertEquals(PlayerColour.RED, saved.winner());
    assertEquals(3, saved.totalTurns());
    assertEquals(5, saved.request().rows());
    assertEquals(5, saved.request().columns());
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

  private static List<Integer> numbers(BoardPath path) {
    return path.positions().stream().map(Position::number).toList();
  }
}
