package uk.ac.mmu.game.domain.dice;

// rolls one or two six sided dice and returns the total.

import java.util.Random;

public final class RandomDiceShaker implements DiceShaker {

  private static final int SIDES = 6;

  private final int diceCount;
  private final Random random = new Random();

  public RandomDiceShaker(int diceCount) {
    if (diceCount < 1 || diceCount > 2) {
      throw new IllegalArgumentException("a turn uses one or two dice");
    }
    this.diceCount = diceCount;
  }

  @Override
  public int next() {
    int total = 0;
    for (int die = 0; die < diceCount; die++) {
      total += random.nextInt(SIDES) + 1;
    }
    return total;
  }
}
