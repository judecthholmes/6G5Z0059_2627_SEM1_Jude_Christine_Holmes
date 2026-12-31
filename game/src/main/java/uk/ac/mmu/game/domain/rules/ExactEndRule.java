package uk.ac.mmu.game.domain.rules;

// exact end rule: the player must land on the end to win, otherwise bounces back from it.

public final class ExactEndRule implements EndRule {

  @Override
  public EndResult resolve(int targetIndex, int endIndex) {
    int index = targetIndex;
    // bounce back and forth until the piece is back on the path
    while (index > endIndex || index < 0) {
      if (index > endIndex) {
        index = 2 * endIndex - index;
      }
      if (index < 0) {
        index = -index;
      }
    }
    return new EndResult(index == endIndex, index);
  }
}
