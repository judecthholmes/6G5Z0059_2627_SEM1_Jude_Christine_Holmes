package uk.ac.mmu.game.usecase.replaygame;

// retrieves a saved game and replays it through the play game use case.

import java.util.List;
import uk.ac.mmu.game.usecase.persistence.GameRepository;
import uk.ac.mmu.game.usecase.persistence.SavedGame;
import uk.ac.mmu.game.usecase.playgame.PlayGame;
import uk.ac.mmu.game.usecase.playgame.PlayGameRequest;
import uk.ac.mmu.game.usecase.playgame.PlayGameResponse;

public final class ReplayGameUseCase implements ReplayGame {

  private final GameRepository repository;
  private final PlayGame playGame;

  public ReplayGameUseCase(GameRepository repository, PlayGame playGame) {
    if (repository == null || playGame == null) {
      throw new IllegalArgumentException("replay needs a repository and the play use case");
    }
    this.repository = repository;
    this.playGame = playGame;
  }

  @Override
  public List<SavedGame> savedGames() {
    return repository.findAll();
  }

  @Override
  public ReplayGameResult replay(int gameId) {
    SavedGame saved = repository.findById(gameId)
        .orElseThrow(() -> new IllegalArgumentException("no saved game with id " + gameId));
    PlayGameRequest original = saved.request();
    PlayGameRequest replayRequest = new PlayGameRequest(
        original.rows(),
        original.columns(),
        original.players(),
        original.diceCount(),
        saved.rolls(),
        original.endRule(),
        original.hitRule(),
        original.teleportRule(),
        original.wormholes());
    PlayGameResponse response = playGame.playWithoutSaving(replayRequest);
    return new ReplayGameResult(gameId, replayRequest, response);
  }
}
