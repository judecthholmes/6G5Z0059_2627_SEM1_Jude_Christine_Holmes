package uk.ac.mmu.game.usecase.playgame;

// how hits between players are handled.

import uk.ac.mmu.game.domain.rules.ForfeitHitRule;
import uk.ac.mmu.game.domain.rules.HitRule;
import uk.ac.mmu.game.domain.rules.IgnoreHitRule;

public enum HitRuleOption {
  IGNORE("ignored") {
    @Override
    public HitRule create() {
      return new IgnoreHitRule();
    }
  },
  FORFEIT("forfeit") {
    @Override
    public HitRule create() {
      return new ForfeitHitRule();
    }
  };

  private final String label;

  HitRuleOption(String label) {
    this.label = label;
  }

  public abstract HitRule create();

  public String label() {
    return label;
  }
}
