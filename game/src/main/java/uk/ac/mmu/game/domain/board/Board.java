package uk.ac.mmu.game.domain.board;

// rectangular board numbered in a boustrophedon pattern starting at 1 in the bottom left.

public final class Board {

  private static final int MIN_SIZE = 2;

  private final int rows;
  private final int columns;

  public Board(int rows, int columns) {
    if (rows < MIN_SIZE || columns < MIN_SIZE) {
      throw new IllegalArgumentException("board must be at least 2 x 2");
    }
    this.rows = rows;
    this.columns = columns;
  }

  public int rows() {
    return rows;
  }

  public int columns() {
    return columns;
  }

  public int cellCount() {
    return rows * columns;
  }

  // returns the position number at the given row and column (row 0 is the bottom row).
  public Position positionNumberAt(int row, int column) {
    if (row < 0 || row >= rows || column < 0 || column >= columns) {
      throw new IllegalArgumentException("row or column is outside the board");
    }
    int firstNumberInRow = row * columns;
    // odd rows run right to left, like the diagram in the brief
    int offsetInRow = row % 2 == 0 ? column : columns - 1 - column;
    return new Position(firstNumberInRow + offsetInRow + 1);
  }
}
