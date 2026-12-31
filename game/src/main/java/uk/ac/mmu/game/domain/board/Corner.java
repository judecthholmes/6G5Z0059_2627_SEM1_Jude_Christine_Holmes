package uk.ac.mmu.game.domain.board;

// the four corners of the board.

public enum Corner {
  BOTTOM_LEFT(false, false),
  BOTTOM_RIGHT(false, true),
  TOP_LEFT(true, false),
  TOP_RIGHT(true, true);

  private final boolean top;
  private final boolean right;

  Corner(boolean top, boolean right) {
    this.top = top;
    this.right = right;
  }

  public boolean isTop() {
    return top;
  }

  public boolean isRight() {
    return right;
  }
}
