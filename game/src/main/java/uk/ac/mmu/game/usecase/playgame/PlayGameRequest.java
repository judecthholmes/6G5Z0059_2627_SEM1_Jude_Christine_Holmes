package uk.ac.mmu.game.usecase.playgame;

// input for the play game use case.

import java.util.HashSet;
import java.util.List;
import uk.ac.mmu.game.domain.board.Wormhole;
import uk.ac.mmu.game.domain.player.PlayerColour;

public record PlayGameRequest(
    int rows,
    int columns,
    List<PlayerColour> players,
    int diceCount,
    List<Integer> fixedRolls,
    EndRuleOption endRule,
    HitRuleOption hitRule,
    TeleportRuleOption teleportRule,
    List<Wormhole> wormholes) {

  public PlayGameRequest {
    if (rows < 2 || columns < 2) {
      throw new IllegalArgumentException("board must be at least 2 x 2");
    }
    if (players == null || (players.size() != 2 && players.size() != 4)) {
      throw new IllegalArgumentException("a game is played by two or four players");
    }
    if (new HashSet<>(players).size() != players.size()) {
      throw new IllegalArgumentException("every player needs a different colour");
    }
    if (diceCount < 1 || diceCount > 2) {
      throw new IllegalArgumentException("a turn uses one or two dice");
    }
    if (fixedRolls == null) {
      throw new IllegalArgumentException("fixed rolls must not be null");
    }
    if (endRule == null || hitRule == null || teleportRule == null) {
      throw new IllegalArgumentException("a rule must be chosen for end, hit and teleport");
    }
    if (wormholes == null) {
      throw new IllegalArgumentException("wormholes must not be null");
    }
    players = List.copyOf(players);
    fixedRolls = List.copyOf(fixedRolls);
    wormholes = List.copyOf(wormholes);
  }

  // basic game with overshoot end, hits ignored and wormholes ignored
  public PlayGameRequest(
      int rows,
      int columns,
      List<PlayerColour> players,
      int diceCount,
      List<Integer> fixedRolls) {
    this(rows, columns, players, diceCount, fixedRolls,
        EndRuleOption.OVERSHOOT,
        HitRuleOption.IGNORE,
        TeleportRuleOption.IGNORE,
        List.of());
  }
}
