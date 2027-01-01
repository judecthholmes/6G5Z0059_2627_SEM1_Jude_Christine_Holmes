package uk.ac.mmu.game.usecase.playgame;

// plays a game to completion, saves it and collects the turns for reporting.

import java.util.ArrayList;
import java.util.List;
import uk.ac.mmu.game.domain.board.Board;
import uk.ac.mmu.game.domain.board.BoardPath;
import uk.ac.mmu.game.domain.board.Position;
import uk.ac.mmu.game.domain.board.Wormholes;
import uk.ac.mmu.game.domain.dice.DiceShaker;
import uk.ac.mmu.game.domain.dice.FixedDiceShaker;
import uk.ac.mmu.game.domain.dice.RandomDiceShaker;
import uk.ac.mmu.game.domain.game.Game;
import uk.ac.mmu.game.domain.game.TurnOutcome;
import uk.ac.mmu.game.domain.player.Player;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.domain.rules.CircularTurnStrategy;
import uk.ac.mmu.game.usecase.persistence.GameRepository;
import uk.ac.mmu.game.usecase.persistence.SavedGame;

public final class PlayGameUseCase implements PlayGame {

  private final GameRepository repository;

  public PlayGameUseCase(GameRepository repository) {
    if (repository == null) {
      throw new IllegalArgumentException("the play use case needs a repository");
    }
    this.repository = repository;
  }

  @Override
  public PlayGameResponse play(PlayGameRequest request) {
    return play(request, true);
  }

  @Override
  public PlayGameResponse playWithoutSaving(PlayGameRequest request) {
    return play(request, false);
  }

  private PlayGameResponse play(PlayGameRequest request, boolean save) {
    Board board = new Board(request.rows(), request.columns());
    Wormholes wormholes = Wormholes.forBoard(board, request.players(), request.wormholes());
    Game game = new Game(
        board,
        request.players(),
        request.endRule().create(),
        request.hitRule().create(),
        request.teleportRule().create(wormholes),
        new CircularTurnStrategy());

    DiceShaker diceShaker = createDiceShaker(request);

    List<Integer> rolls = new ArrayList<>();
    List<TurnSummary> turns = new ArrayList<>();
    while (!game.isOver()) {
      int roll = diceShaker.next();
      rolls.add(roll);
      TurnOutcome outcome = game.playTurn(roll);
      turns.add(toSummary(outcome));
    }

    // any fixed rolls left over are attempts to play after game over
    while (request.fixedRolls().size() > turns.size()) {
      int roll = diceShaker.next();
      rolls.add(roll);
      TurnOutcome outcome = game.playTurn(roll);
      turns.add(toSummary(outcome));
    }

    List<PlayerTrack> tracks = game.players().stream()
        .map(PlayGameUseCase::toTrack)
        .toList();

    PlayerColour winner = game.winner().orElseThrow();
    int gameId = 0;
    if (save) {
      SavedGame saved = repository.save(
          new SavedGame(0, request, rolls, winner, game.totalTurns()));
      gameId = saved.id();
    }

    return new PlayGameResponse(
        board.rows(),
        board.columns(),
        request.diceCount(),
        tracks,
        turns,
        winner,
        game.totalTurns(),
        rolls,
        gameId);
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
        outcome.teleported(),
        outcome.winning(),
        outcome.message(),
        outcome.stateTransitions());
  }

  private static PlayerTrack toTrack(Player player) {
    BoardPath path = player.path();
    List<Integer> positions = path.positions().stream().map(Position::number).toList();
    return new PlayerTrack(player.colour(), positions);
  }
}
