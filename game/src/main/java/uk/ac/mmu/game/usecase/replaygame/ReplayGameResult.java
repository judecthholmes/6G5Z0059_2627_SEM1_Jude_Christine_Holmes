package uk.ac.mmu.game.usecase.replaygame;

// the request used and the response produced when replaying a saved game.

import uk.ac.mmu.game.usecase.playgame.PlayGameRequest;
import uk.ac.mmu.game.usecase.playgame.PlayGameResponse;

public record ReplayGameResult(
    int gameId,
    PlayGameRequest request,
    PlayGameResponse response) {
}
