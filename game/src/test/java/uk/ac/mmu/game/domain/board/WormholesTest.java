package uk.ac.mmu.game.domain.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.mmu.game.domain.player.PlayerColour;

class WormholesTest {

  private static final List<PlayerColour> TWO_PLAYERS =
      List.of(PlayerColour.RED, PlayerColour.BLUE);
  private static final List<PlayerColour> FOUR_PLAYERS =
      List.of(
          PlayerColour.RED, PlayerColour.BLUE, PlayerColour.GREEN, PlayerColour.YELLOW);

  private final Board board = new Board(5, 5);

  @Test
  void otherEndReturnsTheConnectedPosition() {
    Wormholes wormholes = Wormholes.forBoard(board, TWO_PLAYERS, List.of(
        new Wormhole(new Position(4), new Position(9)),
        new Wormhole(new Position(19), new Position(23))));

    assertEquals(new Position(9), wormholes.otherEnd(new Position(4)).orElseThrow());
    assertEquals(new Position(4), wormholes.otherEnd(new Position(9)).orElseThrow());
    assertEquals(new Position(23), wormholes.otherEnd(new Position(19)).orElseThrow());
    assertTrue(wormholes.otherEnd(new Position(5)).isEmpty());
  }

  @Test
  void wormholeCannotConnectAPositionToItself() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Wormhole(new Position(4), new Position(4)));
  }

  @Test
  void wormholeCannotUseAHomeOrEndPosition() {
    assertThrows(
        IllegalArgumentException.class,
        () -> Wormholes.forBoard(
            board, TWO_PLAYERS, List.of(new Wormhole(new Position(1), new Position(9)))));
    assertThrows(
        IllegalArgumentException.class,
        () -> Wormholes.forBoard(
            board, TWO_PLAYERS, List.of(new Wormhole(new Position(4), new Position(25)))));
  }

  @Test
  void wormholePositionsMustBeOnTheBoard() {
    assertThrows(
        IllegalArgumentException.class,
        () -> Wormholes.forBoard(
            board, TWO_PLAYERS, List.of(new Wormhole(new Position(4), new Position(26)))));
  }

  @Test
  void aPositionCannotBeUsedByTwoWormholes() {
    assertThrows(
        IllegalArgumentException.class,
        () -> Wormholes.forBoard(
            board,
            TWO_PLAYERS,
            List.of(
                new Wormhole(new Position(4), new Position(9)),
                new Wormhole(new Position(9), new Position(19)))));
  }

  @Test
  void fourPlayerBoardReservesTheExtraHomeAndEndPositions() {
    Board largeBoard = new Board(6, 6);

    assertThrows(
        IllegalArgumentException.class,
        () -> Wormholes.forBoard(
            largeBoard, FOUR_PLAYERS, List.of(new Wormhole(new Position(6), new Position(20)))));
  }
}
