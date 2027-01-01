package uk.ac.mmu.game.usecase.persistence;

// driven port for storing and retrieving finished games.

import java.util.List;
import java.util.Optional;

public interface GameRepository {

  SavedGame save(SavedGame game);

  Optional<SavedGame> findById(int id);

  List<SavedGame> findAll();
}
