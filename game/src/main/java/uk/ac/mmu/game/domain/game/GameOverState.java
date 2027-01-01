package uk.ac.mmu.game.domain.game;

// game over state: the game has a winner and further rolls are ignored.

public final class GameOverState implements GameState {

  @Override
  public String label() {
    return "GameOver";
  }

  @Override
  public boolean isOver() {
    return true;
  }

  @Override
  public TurnOutcome playTurn(Game game, int roll) {
    return game.gameOverOutcome(roll);
  }
}
