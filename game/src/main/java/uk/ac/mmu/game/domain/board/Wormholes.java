package uk.ac.mmu.game.domain.board;

// the wormholes configured for a board, checked against the board and players.

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import uk.ac.mmu.game.domain.player.PlayerColour;

public final class Wormholes {

  private final List<Wormhole> pairs;

  private Wormholes(List<Wormhole> pairs) {
    this.pairs = List.copyOf(pairs);
  }

  public static Wormholes forBoard(Board board, List<PlayerColour> players, List<Wormhole> pairs) {
    if (board == null || players == null || pairs == null) {
      throw new IllegalArgumentException("wormholes need a board, players and pairs");
    }

    Set<Position> reserved = new HashSet<>();
    for (PlayerColour colour : players) {
      if (colour == null) {
        throw new IllegalArgumentException("every player needs a colour");
      }
      BoardPath path = BoardPath.from(board, colour.homeCorner());
      reserved.add(path.at(0));
      reserved.add(path.at(path.lastIndex()));
    }

    Set<Position> used = new HashSet<>();
    for (Wormhole wormhole : pairs) {
      if (wormhole == null) {
        throw new IllegalArgumentException("a wormhole must not be null");
      }
      for (Position position : List.of(wormhole.first(), wormhole.second())) {
        if (position.number() > board.cellCount()) {
          throw new IllegalArgumentException(
              "wormhole position " + position + " is outside the board");
        }
        if (reserved.contains(position)) {
          throw new IllegalArgumentException(
              "wormhole cannot use home or end position " + position);
        }
        if (!used.add(position)) {
          throw new IllegalArgumentException(
              "position " + position + " is used by more than one wormhole");
        }
      }
    }
    return new Wormholes(pairs);
  }

  public static Wormholes none() {
    return new Wormholes(List.of());
  }

  public Optional<Position> otherEnd(Position position) {
    for (Wormhole wormhole : pairs) {
      if (wormhole.first().equals(position)) {
        return Optional.of(wormhole.second());
      }
      if (wormhole.second().equals(position)) {
        return Optional.of(wormhole.first());
      }
    }
    return Optional.empty();
  }

  public List<Wormhole> pairs() {
    return pairs;
  }
}
