package uk.ac.mmu.game.infrastructure.driving.console;

// formats a finished game for the console.

import java.util.List;
import org.springframework.stereotype.Component;
import uk.ac.mmu.game.domain.board.Wormhole;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.usecase.playgame.PlayGameRequest;
import uk.ac.mmu.game.usecase.playgame.PlayGameResponse;
import uk.ac.mmu.game.usecase.playgame.PlayerTrack;
import uk.ac.mmu.game.usecase.playgame.TurnSummary;

@Component
public class ConsoleGamePresenter {

  private static final String SEPARATOR =
      "----------------------------------------------------------------";
  private static final String RESET = "\u001B[0m";

  public void show(int gameNumber, PlayGameRequest request, PlayGameResponse response) {
    System.out.println(SEPARATOR);
    System.out.printf("game %d%n", gameNumber);
    System.out.printf(
        "board: rows=%d, columns=%d, players=%d, dice=%d%n",
        response.rows(),
        response.columns(),
        request.players().size(),
        response.diceCount());
    System.out.printf(
        "rules: end = %s, hit = %s, teleport = %s%n",
        request.endRule().label(),
        request.hitRule().label(),
        request.teleportRule().label());
    System.out.printf("wormholes: %s%n", describeWormholes(request.wormholes()));
    if (request.fixedRolls().isEmpty()) {
      System.out.println("dice rolls: random");
    } else {
      System.out.printf("dice rolls: fixed %s%n", request.fixedRolls());
    }
    System.out.println();

    System.out.println("board");
    for (PlayerTrack track : response.tracks()) {
      System.out.println(describeTrack(track));
    }
    System.out.println();

    for (TurnSummary turn : response.turns()) {
      showTurn(turn);
    }

    int winningTurns = response.turns().stream()
        .filter(TurnSummary::winning)
        .findFirst()
        .map(TurnSummary::turnNumber)
        .orElse(0);

    System.out.printf("%s wins in %d turns.%n", playerName(response.winner()), winningTurns);
    System.out.printf("total turns: %d%n", response.totalTurns());
    if (response.gameId() > 0) {
      System.out.printf("Game Id: %d saved.%n", response.gameId());
    }
  }

  private String describeWormholes(List<Wormhole> wormholes) {
    if (wormholes.isEmpty()) {
      return "none";
    }
    StringBuilder description = new StringBuilder();
    for (Wormhole wormhole : wormholes) {
      if (description.length() > 0) {
        description.append(", ");
      }
      description.append(wormhole.first()).append("-").append(wormhole.second());
    }
    return description.toString();
  }

  private String describeTrack(PlayerTrack track) {
    List<Integer> positions = track.positions();
    int lastIndex = positions.size() - 1;

    StringBuilder description =
        new StringBuilder(playerName(track.colour()))
            .append(" Home (Position ")
            .append(positions.get(0))
            .append(")");

    for (int i = 1; i < lastIndex; i++) {
      description.append(", ").append(positions.get(i));
    }
    return description.append(", End (Position ").append(positions.get(lastIndex)).append(")")
        .toString();
  }

  private String playerName(PlayerColour colour) {
    String code = switch (colour) {
      case RED -> "\u001B[31m";
      case BLUE -> "\u001B[34m";
      case GREEN -> "\u001B[32m";
      case YELLOW -> "\u001B[33m";
    };
    return code + colour.label().toUpperCase() + RESET;
  }

  private void showTurn(TurnSummary turn) {
    for (String transition : turn.stateTransitions()) {
      if (!transition.endsWith("GameOver")) {
        System.out.printf("Game State: %s%n", transition);
      }
    }

    if (!turn.message().isEmpty()) {
      System.out.println(turn.message());
      showGameOverTransitions(turn);
      return;
    }

    PlayerColour player = turn.player();
    String name = playerName(player);
    System.out.printf("%s turn %d rolls %d%n", name, turn.turnNumber(), turn.roll());

    if (turn.forfeited()) {
      System.out.printf(
          "%s's move is forfeit, so %s stays at %d%n",
          name, name, turn.fromPosition());
    } else {
      String from = turn.fromHome()
          ? String.format("Home (Position %d)", turn.fromPosition())
          : Integer.toString(turn.fromPosition());

      String to = turn.winning()
          ? String.format("End (Position %d)", turn.toPosition())
          : Integer.toString(turn.toPosition());

      String teleport = turn.teleported() ? " (teleported)" : "";
      System.out.printf("%s moves from %s to %s%s%n", name, from, to, teleport);
    }
    showGameOverTransitions(turn);
  }

  private void showGameOverTransitions(TurnSummary turn) {
    for (String transition : turn.stateTransitions()) {
      if (transition.endsWith("GameOver")) {
        System.out.printf("Game State: %s%n", transition);
      }
    }
  }
}
