package uk.ac.mmu.game.domain.board;

// ordered list of positions a player travels through, from home to end.

import java.util.ArrayList;
import java.util.List;

public final class BoardPath {

  private final List<Position> positions;

  private BoardPath(List<Position> positions) {
    this.positions = List.copyOf(positions);
  }

  public static BoardPath from(Board board, Corner homeCorner) {
    int row = homeCorner.isTop() ? board.rows() - 1 : 0;
    int column = homeCorner.isRight() ? board.columns() - 1 : 0;
    int horizontalStep = homeCorner.isRight() ? -1 : 1;
    int verticalStep = homeCorner.isTop() ? -1 : 1;

    List<Position> positions = new ArrayList<>(board.cellCount());
    for (int cell = 0; cell < board.cellCount(); cell++) {
      positions.add(board.positionNumberAt(row, column));

      int nextColumn = column + horizontalStep;
      if (nextColumn < 0 || nextColumn >= board.columns()) {
        // hit the edge, so move up or down a row and reverse along the row
        row += verticalStep;
        horizontalStep = -horizontalStep;
      } else {
        column = nextColumn;
      }
    }
    return new BoardPath(positions);
  }

  public Position at(int index) {
    if (index < 0 || index >= positions.size()) {
      throw new IllegalArgumentException("path index is outside the path");
    }
    return positions.get(index);
  }

  public int indexOf(Position position) {
    int index = positions.indexOf(position);
    if (index < 0) {
      throw new IllegalArgumentException("position is not on this path");
    }
    return index;
  }

  public int lastIndex() {
    return positions.size() - 1;
  }

  public List<Position> positions() {
    return positions;
  }
}
