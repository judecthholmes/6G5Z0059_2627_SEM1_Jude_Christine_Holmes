package uk.ac.mmu.game.infrastructure.driving.console;

// drives the game from the command line with the two worked examples.

import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.usecase.playgame.PlayGame;
import uk.ac.mmu.game.usecase.playgame.PlayGameRequest;

@Component
public class ConsoleGameRunner implements CommandLineRunner {

  private final PlayGame playGame;
  private final ConsoleGamePresenter presenter;

  public ConsoleGameRunner(PlayGame playGame, ConsoleGamePresenter presenter) {
    this.playGame = playGame;
    this.presenter = presenter;
  }

  @Override
  public void run(String... args) {
    runDemo(
        1,
        new PlayGameRequest(
            5, 5, List.of(PlayerColour.RED, PlayerColour.BLUE), 2, List.of(12, 10, 12)));

    runDemo(
        2,
        new PlayGameRequest(
            5, 5, List.of(PlayerColour.RED, PlayerColour.BLUE), 2, List.of(5, 12, 2, 12)));
  }

  private void runDemo(int gameNumber, PlayGameRequest request) {
    presenter.show(gameNumber, request, playGame.play(request));
  }
}
