package uk.ac.mmu.game.domain.rules;

// decides what happens when a player reaches or passes the end of the path.

public interface EndRule {

  EndResult resolve(int targetIndex, int endIndex);
}
