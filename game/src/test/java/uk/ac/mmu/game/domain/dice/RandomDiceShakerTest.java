package uk.ac.mmu.game.domain.dice;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RandomDiceShakerTest {

  @Test
  void singleDieRollsBetweenOneAndSix() {
    RandomDiceShaker shaker = new RandomDiceShaker(1);

    for (int i = 0; i < 1000; i++) {
      int roll = shaker.next();
      assertTrue(roll >= 1 && roll <= 6);
    }
  }

  @Test
  void twoDiceRollBetweenTwoAndTwelve() {
    RandomDiceShaker shaker = new RandomDiceShaker(2);

    for (int i = 0; i < 1000; i++) {
      int roll = shaker.next();
      assertTrue(roll >= 2 && roll <= 12);
    }
  }

  @Test
  void rejectsAnImpossibleDiceCount() {
    assertThrows(IllegalArgumentException.class, () -> new RandomDiceShaker(0));
    assertThrows(IllegalArgumentException.class, () -> new RandomDiceShaker(3));
  }
}
