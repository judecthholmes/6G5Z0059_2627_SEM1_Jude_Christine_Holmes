package uk.ac.mmu.game.domain.player;

// the player piece colours, each with its home corner.

import uk.ac.mmu.game.domain.board.Corner;

public enum PlayerColour {
  RED("Red", Corner.BOTTOM_LEFT),
  BLUE("Blue", Corner.TOP_RIGHT),
  GREEN("Green", Corner.BOTTOM_RIGHT),
  YELLOW("Yellow", Corner.TOP_LEFT);

  private final String label;
  private final Corner homeCorner;

  PlayerColour(String label, Corner homeCorner) {
    this.label = label;
    this.homeCorner = homeCorner;
  }

  public String label() {
    return label;
  }

  public Corner homeCorner() {
    return homeCorner;
  }
}
