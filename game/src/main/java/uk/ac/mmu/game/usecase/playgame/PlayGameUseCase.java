package uk.ac.mmu.game.usecase.playgame;

// plays a game to completion and collects the turns for reporting.

import java.util.ArrayList;
import java.util.List;
import uk.ac.mmu.game.domain.board.Board;
import uk.ac.mmu.game.domain.board.BoardPath;
import uk.ac.mmu.game.domain.board.Position;
import uk.ac.mmu.game.domain.dice.DiceShaker;
import uk.ac.mmu.game.domain.dice.FixedDiceShaker;
import uk.ac.mmu.game.domain.dice.RandomDiceShaker;
import uk.ac.mmu.game.domain.game.Game;
import uk.ac.mmu.game.domain.game.TurnOutcome;
import uk.ac.mmu.game.domain.player.Player;
import uk.ac.mmu.game.domain.rules.CircularTurnStrategy;
import uk.ac.mmu.game.domain.rules.IgnoreHitRule;
import uk.ac.mmu.game.domain.rules.OvershootEndRule;

public final class PlayGameUseCase implements PlayGame {

  @Override
  public PlayGameResponse play(PlayGameRequest request) {
    Board board = new Board(request.rows(), request.columns());
    Game game = new Game(
        board,
        request.players(),
        new OvershootEndRule(),
        new IgnoreHitRule(),
        new CircularTurnStrategy());

    DiceShaker diceShaker = createDiceShaker(request);

    List<TurnSummary> turns = new ArrayList<>();
    while (!game.isOver()) {
      TurnOutcome outcome = game.playTurn(diceShaker.next());
      turns.add(toSummary(outcome));
    }

    List<PlayerTrack> tracks = game.players().stream()
        .map(PlayGameUseCase::toTrack)
        .toList();

    return new PlayGameResponse(
        board.rows(),
        board.columns(),
        request.diceCount(),
        tracks,
        turns,
        game.winner().orElseThrow(),
        game.totalTurns());
  }

  private DiceShaker createDiceShaker(PlayGameRequest request) {
    if (request.fixedRolls().isEmpty()) {
      return new RandomDiceShaker(request.diceCount());
    }
    return new FixedDiceShaker(request.fixedRolls());
  }

  private static TurnSummary toSummary(TurnOutcome outcome) {
    return new TurnSummary(
        outcome.player(),
        outcome.turnNumber(),
        outcome.roll(),
        outcome.fromPosition().number(),
        outcome.toPosition().number(),
        outcome.fromHome(),
        outcome.forfeited(),
        outcome.winning());
  }

  private static PlayerTrack toTrack(Player player) {
    BoardPath path = player.path();
    List<Integer> positions = path.positions().stream().map(Position::number).toList();
    return new PlayerTrack(player.colour(), positions);
  }
}
