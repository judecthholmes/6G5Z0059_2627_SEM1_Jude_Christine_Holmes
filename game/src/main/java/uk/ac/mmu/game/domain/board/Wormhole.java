package uk.ac.mmu.game.domain.board;

// a pair of positions connected by a wormhole.

public record Wormhole(Position first, Position second) {

  public Wormhole {
    if (first == null || second == null) {
      throw new IllegalArgumentException("a wormhole needs two positions");
    }
    if (first.equals(second)) {
      throw new IllegalArgumentException("a wormhole must connect two different positions");
    }
  }
}
