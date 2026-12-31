package uk.ac.mmu.game.domain.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ExactEndRuleTest {

  private final ExactEndRule rule = new ExactEndRule();

  @Test
  void landingExactlyOnTheEndWins() {
    assertEquals(new EndResult(true, 24), rule.resolve(24, 24));
  }

  @Test
  void overshootBouncesBackFromTheEnd() {
    // red on position 20 rolls 12 and bounces to position 18 (index 17)
    assertEquals(new EndResult(false, 17), rule.resolve(19 + 12, 24));
    // blue on position 6 rolls 7 and bounces to position 3 (index 22)
    assertEquals(new EndResult(false, 22), rule.resolve(19 + 7, 24));
  }

  @Test
  void underTheEndMovesNormally() {
    assertEquals(new EndResult(false, 10), rule.resolve(10, 24));
  }
}
