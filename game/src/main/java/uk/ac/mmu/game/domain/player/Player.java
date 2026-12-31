package uk.ac.mmu.game.domain.player;

// a player piece and its progress along its path.

import uk.ac.mmu.game.domain.board.BoardPath;
import uk.ac.mmu.game.domain.board.Position;

public final class Player {

  private final PlayerColour colour;
  private final BoardPath path;
  private int pathIndex = 0;
  private int turnsTaken = 0;

  public Player(PlayerColour colour, BoardPath path) {
    if (colour == null || path == null) {
      throw new IllegalArgumentException("a player needs a colour and a path");
    }
    this.colour = colour;
    this.path = path;
  }

  public PlayerColour colour() {
    return colour;
  }

  public BoardPath path() {
    return path;
  }

  public Position position() {
    return path.at(pathIndex);
  }

  public int pathIndex() {
    return pathIndex;
  }

  public boolean atHome() {
    return pathIndex == 0;
  }

  public int turnsTaken() {
    return turnsTaken;
  }

  public void moveTo(int pathIndex) {
    if (pathIndex < 0 || pathIndex > path.lastIndex()) {
      throw new IllegalArgumentException("cannot move to an index outside the path");
    }
    this.pathIndex = pathIndex;
  }

  public void completeTurn() {
    turnsTaken++;
  }
}
