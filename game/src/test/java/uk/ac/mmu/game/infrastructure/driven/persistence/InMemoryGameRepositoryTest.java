package uk.ac.mmu.game.infrastructure.driven.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.usecase.persistence.SavedGame;
import uk.ac.mmu.game.usecase.playgame.PlayGameRequest;

class InMemoryGameRepositoryTest {

  private final InMemoryGameRepository repository = new InMemoryGameRepository();

  private SavedGame newGame() {
    PlayGameRequest request =
        new PlayGameRequest(5, 5, List.of(PlayerColour.RED, PlayerColour.BLUE), 2, List.of(12));
    return new SavedGame(0, request, List.of(12), PlayerColour.RED, 1);
  }

  @Test
  void savesAssignsIdsAndFindsAllGames() {
    SavedGame first = repository.save(newGame());
    SavedGame second = repository.save(newGame());

    assertEquals(1, first.id());
    assertEquals(2, second.id());
    assertEquals(first, repository.findById(1).orElseThrow());
    assertEquals(List.of(first, second), repository.findAll());
  }

  @Test
  void findByIdIsEmptyWhenMissing() {
    assertTrue(repository.findById(5).isEmpty());
  }
}
