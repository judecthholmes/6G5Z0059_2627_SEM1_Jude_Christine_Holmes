package uk.ac.mmu.game.domain.game;

// ready state: the game has not started yet, the first roll moves it into play.

public final class ReadyState implements GameState {

  @Override
  public String label() {
    return "Ready";
  }

  @Override
  public TurnOutcome playTurn(Game game, int roll) {
    game.changeState(new InPlayState());
    return game.currentState().playTurn(game, roll);
  }
}
