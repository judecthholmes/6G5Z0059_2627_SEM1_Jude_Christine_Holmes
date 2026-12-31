package uk.ac.mmu.game.usecase.playgame;

// how wormholes are handled.

import uk.ac.mmu.game.domain.board.Wormholes;
import uk.ac.mmu.game.domain.rules.IgnoreTeleportRule;
import uk.ac.mmu.game.domain.rules.TeleportRule;
import uk.ac.mmu.game.domain.rules.WormholeTeleportRule;

public enum TeleportRuleOption {
  IGNORE("ignored") {
    @Override
    public TeleportRule create(Wormholes wormholes) {
      return new IgnoreTeleportRule();
    }
  },
  TELEPORT("teleport") {
    @Override
    public TeleportRule create(Wormholes wormholes) {
      return new WormholeTeleportRule(wormholes);
    }
  };

  private final String label;

  TeleportRuleOption(String label) {
    this.label = label;
  }

  public abstract TeleportRule create(Wormholes wormholes);

  public String label() {
    return label;
  }
}
