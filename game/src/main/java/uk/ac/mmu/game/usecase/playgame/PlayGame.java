package uk.ac.mmu.game.usecase.playgame;

// driving port for playing a game.

public interface PlayGame {

  PlayGameResponse play(PlayGameRequest request);

  // plays without saving, used when replaying a game that is already stored
  PlayGameResponse playWithoutSaving(PlayGameRequest request);
}
