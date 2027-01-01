package uk.ac.mmu.game.usecase.replaygame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.usecase.TestGameRepository;
import uk.ac.mmu.game.usecase.playgame.PlayGame;
import uk.ac.mmu.game.usecase.playgame.PlayGameRequest;
import uk.ac.mmu.game.usecase.playgame.PlayGameResponse;
import uk.ac.mmu.game.usecase.playgame.PlayGameUseCase;

class ReplayGameUseCaseTest {

  private static final List<PlayerColour> TWO_PLAYERS =
      List.of(PlayerColour.RED, PlayerColour.BLUE);

  private final TestGameRepository repository = new TestGameRepository();
  private final PlayGame playGame = new PlayGameUseCase(repository);
  private final ReplayGame replayGame = new ReplayGameUseCase(repository, playGame);

  @Test
  void replaysSavedGameWithTheSameResult() {
    PlayGameResponse original = playGame.play(
        new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(12, 10, 12)));

    ReplayGameResult result = replayGame.replay(original.gameId());

    assertEquals(original.gameId(), result.gameId());
    assertEquals(original.winner(), result.response().winner());
    assertEquals(original.totalTurns(), result.response().totalTurns());
    assertEquals(original.turns().size(), result.response().turns().size());
    assertEquals(original.rolls(), result.request().fixedRolls());
    assertEquals(1, repository.findAll().size());
  }

  @Test
  void listsEverySavedGameInTheSession() {
    playGame.play(new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(12, 10, 12)));
    playGame.play(new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(5, 12, 2, 12)));

    List<Integer> ids = replayGame.savedGames().stream().map(game -> game.id()).toList();

    assertEquals(List.of(1, 2), ids);
  }

  @Test
  void replayingAnUnknownIdFails() {
    assertThrows(IllegalArgumentException.class, () -> replayGame.replay(99));
  }
}
