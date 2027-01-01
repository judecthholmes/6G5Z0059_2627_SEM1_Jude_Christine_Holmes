package uk.ac.mmu.game.infrastructure.driving.console;

// simple console menu to list saved games and replay one.

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import uk.ac.mmu.game.usecase.persistence.SavedGame;
import uk.ac.mmu.game.usecase.replaygame.ReplayGame;
import uk.ac.mmu.game.usecase.replaygame.ReplayGameResult;

@Component
@Order(2)
@ConditionalOnProperty(name = "game.menu.enabled", havingValue = "true", matchIfMissing = true)
public class ConsoleMenu implements CommandLineRunner {

  private final ReplayGame replayGame;
  private final ConsoleGamePresenter presenter;

  public ConsoleMenu(ReplayGame replayGame, ConsoleGamePresenter presenter) {
    this.replayGame = replayGame;
    this.presenter = presenter;
  }

  @Override
  public void run(String... args) {
    run(new BufferedReader(new InputStreamReader(System.in)), System.out);
  }

  void run(BufferedReader input, PrintStream output) {
    List<SavedGame> savedGames = replayGame.savedGames();
    output.println();
    output.println("saved games");
    if (savedGames.isEmpty()) {
      output.println("  none");
    } else {
      for (SavedGame game : savedGames) {
        output.printf("  %d: %s%n", game.id(), describe(game));
      }
    }
    output.println("enter a game id to replay or 0 to exit");

    while (true) {
      String line;
      try {
        line = input.readLine();
      } catch (IOException e) {
        return;
      }
      if (line == null) {
        return;
      }
      line = line.trim();
      if (line.isEmpty()) {
        continue;
      }
      if (line.equals("0")) {
        return;
      }
      try {
        int gameId = Integer.parseInt(line);
        ReplayGameResult result = replayGame.replay(gameId);
        presenter.show(result.gameId(), result.request(), result.response());
      } catch (IllegalArgumentException e) {
        output.printf("unknown game id: %s%n", line);
      }
      output.println("enter a game id to replay or 0 to exit");
    }
  }

  private String describe(SavedGame game) {
    return String.format(
        "%dx%d board, %d players, end = %s, hit = %s, teleport = %s, winner = %s, %d turns",
        game.request().rows(),
        game.request().columns(),
        game.request().players().size(),
        game.request().endRule().label(),
        game.request().hitRule().label(),
        game.request().teleportRule().label(),
        game.winner().label(),
        game.totalTurns());
  }
}
