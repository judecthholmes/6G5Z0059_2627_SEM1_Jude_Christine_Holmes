package uk.ac.mmu.game.usecase.playgame;

// output of the play game use case.

import java.util.List;
import uk.ac.mmu.game.domain.player.PlayerColour;

public record PlayGameResponse(
    int rows,
    int columns,
    int diceCount,
    List<PlayerTrack> tracks,
    List<TurnSummary> turns,
    PlayerColour winner,
    int totalTurns,
    List<Integer> rolls,
    int gameId) {

  public PlayGameResponse {
    tracks = List.copyOf(tracks);
    turns = List.copyOf(turns);
    rolls = List.copyOf(rolls);
  }
}
