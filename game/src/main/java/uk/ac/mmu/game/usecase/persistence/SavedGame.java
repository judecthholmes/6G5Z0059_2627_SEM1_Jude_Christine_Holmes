package uk.ac.mmu.game.usecase.persistence;

// a finished game stored for later replay: its configuration and the dice rolls used.

import java.util.List;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.usecase.playgame.PlayGameRequest;

public record SavedGame(
    int id,
    PlayGameRequest request,
    List<Integer> rolls,
    PlayerColour winner,
    int totalTurns) {

  public SavedGame {
    if (request == null || rolls == null || winner == null) {
      throw new IllegalArgumentException("a saved game needs a request, rolls and a winner");
    }
    rolls = List.copyOf(rolls);
  }

  public SavedGame withId(int newId) {
    return new SavedGame(newId, request, rolls, winner, totalTurns);
  }
}
