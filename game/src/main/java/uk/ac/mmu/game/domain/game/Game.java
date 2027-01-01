package uk.ac.mmu.game.domain.game;

// the game entity: players take turns on a board until one wins.

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import uk.ac.mmu.game.domain.board.Board;
import uk.ac.mmu.game.domain.board.BoardPath;
import uk.ac.mmu.game.domain.board.Position;
import uk.ac.mmu.game.domain.player.Player;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.domain.rules.EndResult;
import uk.ac.mmu.game.domain.rules.EndRule;
import uk.ac.mmu.game.domain.rules.HitRule;
import uk.ac.mmu.game.domain.rules.TeleportRule;
import uk.ac.mmu.game.domain.rules.TurnStrategy;

public final class Game {

  private final Board board;
  private final List<Player> players;
  private final EndRule endRule;
  private final HitRule hitRule;
  private final TeleportRule teleportRule;
  private final TurnStrategy turnStrategy;

  private GameState currentState = new ReadyState();
  private final List<String> turnTransitions = new ArrayList<>();

  private Player currentPlayer;
  private Player winner;
  private int totalTurns = 0;

  public Game(
      Board board,
      List<PlayerColour> playerColours,
      EndRule endRule,
      HitRule hitRule,
      TeleportRule teleportRule,
      TurnStrategy turnStrategy) {
    if (board == null || playerColours == null || endRule == null
        || hitRule == null || teleportRule == null || turnStrategy == null) {
      throw new IllegalArgumentException("a game needs a board, players and rules");
    }
    if (playerColours.size() < 2 || playerColours.size() > 4) {
      throw new IllegalArgumentException("a game is played by between two and four players");
    }
    if (playerColours.stream().distinct().count() != playerColours.size()) {
      throw new IllegalArgumentException("every player needs a different colour");
    }

    this.board = board;
    this.players = playerColours.stream()
        .map(colour -> new Player(colour, BoardPath.from(board, colour.homeCorner())))
        .toList();
    this.endRule = endRule;
    this.hitRule = hitRule;
    this.teleportRule = teleportRule;
    this.turnStrategy = turnStrategy;
    this.currentPlayer = players.get(0);
  }

  // plays one turn for the current player with the given dice total.
  public TurnOutcome playTurn(int roll) {
    if (roll < 1) {
      throw new IllegalArgumentException("a turn needs a roll of at least 1");
    }
    turnTransitions.clear();
    TurnOutcome outcome = currentState.playTurn(this, roll);
    return outcome.withStateTransitions(List.copyOf(turnTransitions));
  }

  void changeState(GameState next) {
    turnTransitions.add(currentState.label() + " -> " + next.label());
    currentState = next;
  }

  GameState currentState() {
    return currentState;
  }

  public String stateLabel() {
    return currentState.label();
  }

  public boolean isOver() {
    return currentState.isOver();
  }

  TurnOutcome performTurn(int roll) {
    Player player = currentPlayer;
    player.completeTurn();

    Position fromPosition = player.position();
    boolean fromHome = player.atHome();
    int endIndex = player.path().lastIndex();
    EndResult endResult = endRule.resolve(player.pathIndex() + roll, endIndex);

    // apply the end rule first (including any bounce), then teleport, then the hit rule
    boolean forfeited = false;
    boolean teleported = false;
    if (endResult.won()) {
      player.moveTo(endResult.pathIndex());
    } else {
      Position landingPosition = player.path().at(endResult.pathIndex());
      Position destination = teleportRule.apply(landingPosition);
      if (hitRule.isForfeited(destination, occupiedPositionsExcept(player))) {
        forfeited = true;
      } else {
        player.moveTo(player.path().indexOf(destination));
        teleported = !destination.equals(landingPosition);
      }
    }

    boolean winning = endResult.won();
    if (winning) {
      winner = player;
    } else {
      currentPlayer = turnStrategy.nextPlayer(players, player);
    }
    totalTurns++;

    return new TurnOutcome(
        player.colour(),
        player.turnsTaken(),
        roll,
        fromPosition,
        player.position(),
        fromHome,
        forfeited,
        teleported,
        winning,
        "",
        List.of());
  }

  TurnOutcome gameOverOutcome(int roll) {
    Player player = currentPlayer;
    return new TurnOutcome(
        player.colour(),
        player.turnsTaken(),
        roll,
        player.position(),
        player.position(),
        player.atHome(),
        false,
        false,
        false,
        "Game Over",
        List.of());
  }

  public Optional<PlayerColour> winner() {
    return winner == null ? Optional.empty() : Optional.of(winner.colour());
  }

  public Board board() {
    return board;
  }

  public List<Player> players() {
    return players;
  }

  public Player currentPlayer() {
    return currentPlayer;
  }

  public int totalTurns() {
    return totalTurns;
  }

  private List<Position> occupiedPositionsExcept(Player excluded) {
    return players.stream()
        .filter(player -> player != excluded)
        .map(Player::position)
        .toList();
  }
}
