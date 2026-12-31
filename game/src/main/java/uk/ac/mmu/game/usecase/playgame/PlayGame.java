package uk.ac.mmu.game.usecase.playgame;

// driving port for playing a game.

public interface PlayGame {

  PlayGameResponse play(PlayGameRequest request);
}
