package uk.ac.mmu.game.domain.dice;

// replays a fixed sequence of dice roll totals.

import java.util.List;

public final class FixedDiceShaker implements DiceShaker {

  private final List<Integer> rolls;
  private int index = 0;

  public FixedDiceShaker(List<Integer> rolls) {
    if (rolls == null || rolls.isEmpty()) {
      throw new IllegalArgumentException("a fixed dice shaker needs at least one roll");
    }
    for (Integer roll : rolls) {
      if (roll == null || roll < 1) {
        throw new IllegalArgumentException("every fixed roll must be at least 1");
      }
    }
    this.rolls = List.copyOf(rolls);
  }

  @Override
  public int next() {
    if (index >= rolls.size()) {
      throw new IllegalStateException("the game needs more dice rolls than were supplied");
    }
    return rolls.get(index++);
  }
}
