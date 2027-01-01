package uk.ac.mmu.game.infrastructure.driven.persistence;

// in-memory repository adapter for saved games.

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import uk.ac.mmu.game.usecase.persistence.GameRepository;
import uk.ac.mmu.game.usecase.persistence.SavedGame;

public final class InMemoryGameRepository implements GameRepository {

  private final Map<Integer, SavedGame> games = new LinkedHashMap<>();
  private int nextId = 1;

  @Override
  public SavedGame save(SavedGame game) {
    if (game == null) {
      throw new IllegalArgumentException("a game must not be null");
    }
    int id = nextId++;
    SavedGame stored = game.withId(id);
    games.put(id, stored);
    return stored;
  }

  @Override
  public Optional<SavedGame> findById(int id) {
    return Optional.ofNullable(games.get(id));
  }

  @Override
  public List<SavedGame> findAll() {
    return List.copyOf(games.values());
  }
}
