package uk.ac.mmu.game.usecase.playgame;

// input for the play game use case.

import java.util.HashSet;
import java.util.List;
import uk.ac.mmu.game.domain.player.PlayerColour;

public record PlayGameRequest(
    int rows,
    int columns,
    List<PlayerColour> players,
    int diceCount,
    List<Integer> fixedRolls) {

  public PlayGameRequest {
    if (rows < 2 || columns < 2) {
      throw new IllegalArgumentException("board must be at least 2 x 2");
    }
    if (players == null || (players.size() != 2 && players.size() != 4)) {
      throw new IllegalArgumentException("a game is played by two or four players");
    }
    if (new HashSet<>(players).size() != players.size()) {
      throw new IllegalArgumentException("every player needs a different colour");
    }
    if (diceCount < 1 || diceCount > 2) {
      throw new IllegalArgumentException("a turn uses one or two dice");
    }
    if (fixedRolls == null) {
      throw new IllegalArgumentException("fixed rolls must not be null");
    }
    players = List.copyOf(players);
    fixedRolls = List.copyOf(fixedRolls);
  }
}
