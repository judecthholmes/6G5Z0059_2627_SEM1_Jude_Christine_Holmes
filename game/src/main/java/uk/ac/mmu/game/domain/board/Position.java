package uk.ac.mmu.game.domain.board;

// a numbered square on the board.

public record Position(int number) {

  public Position {
    if (number < 1) {
      throw new IllegalArgumentException("position number must be at least 1");
    }
  }

  @Override
  public String toString() {
    return Integer.toString(number);
  }
}
