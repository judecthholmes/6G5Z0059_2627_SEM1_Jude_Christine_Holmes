package uk.ac.mmu.game.domain.game;

// a state of a game: ready, in play or game over.

public interface GameState {

  String label();

  TurnOutcome playTurn(Game game, int roll);

  default boolean isOver() {
    return false;
  }
}
