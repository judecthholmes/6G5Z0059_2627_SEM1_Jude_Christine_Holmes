package uk.ac.mmu.game.usecase.replaygame;

// driving port for listing saved games and replaying one.

import java.util.List;
import uk.ac.mmu.game.usecase.persistence.SavedGame;

public interface ReplayGame {

  List<SavedGame> savedGames();

  ReplayGameResult replay(int gameId);
}
