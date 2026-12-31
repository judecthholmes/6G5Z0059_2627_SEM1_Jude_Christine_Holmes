package uk.ac.mmu.game.usecase.playgame;

// how the end of the board is handled.

import uk.ac.mmu.game.domain.rules.EndRule;
import uk.ac.mmu.game.domain.rules.ExactEndRule;
import uk.ac.mmu.game.domain.rules.OvershootEndRule;

public enum EndRuleOption {
  OVERSHOOT("overshoot") {
    @Override
    public EndRule create() {
      return new OvershootEndRule();
    }
  },
  EXACT("exact end") {
    @Override
    public EndRule create() {
      return new ExactEndRule();
    }
  };

  private final String label;

  EndRuleOption(String label) {
    this.label = label;
  }

  public abstract EndRule create();

  public String label() {
    return label;
  }
}
