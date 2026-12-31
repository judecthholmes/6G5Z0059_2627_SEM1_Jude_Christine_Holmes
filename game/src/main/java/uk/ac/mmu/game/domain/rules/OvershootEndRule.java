package uk.ac.mmu.game.domain.rules;

// basic end rule: landing on or overshooting the end wins.

public final class OvershootEndRule implements EndRule {

  @Override
  public EndResult resolve(int targetIndex, int endIndex) {
    if (targetIndex >= endIndex) {
      return new EndResult(true, endIndex);
    }
    return new EndResult(false, targetIndex);
  }
}
