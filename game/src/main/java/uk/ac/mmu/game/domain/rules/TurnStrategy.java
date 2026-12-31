package uk.ac.mmu.game.domain.rules;

// decides which player plays next.

import java.util.List;
import uk.ac.mmu.game.domain.player.Player;

public interface TurnStrategy {

  Player nextPlayer(List<Player> players, Player currentPlayer);
}
