package uk.ac.mmu.game.domain.rules;

// players take turns in set-up order, wrapping back to the first.

import java.util.List;
import uk.ac.mmu.game.domain.player.Player;

public final class CircularTurnStrategy implements TurnStrategy {

  @Override
  public Player nextPlayer(List<Player> players, Player currentPlayer) {
    int currentIndex = players.indexOf(currentPlayer);
    int nextIndex = (currentIndex + 1) % players.size();
    return players.get(nextIndex);
  }
}
