package uk.ac.mmu.game.domain.game;

// in play state: turns are taken until a player wins.

public final class InPlayState implements GameState {

  @Override
  public String label() {
    return "InPlay";
  }

  @Override
  public TurnOutcome playTurn(Game game, int roll) {
    TurnOutcome outcome = game.performTurn(roll);
    if (outcome.winning()) {
      game.changeState(new GameOverState());
    }
    return outcome;
  }
}
