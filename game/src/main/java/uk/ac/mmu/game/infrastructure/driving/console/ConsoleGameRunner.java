package uk.ac.mmu.game.infrastructure.driving.console;

// drives the game from the command line with fixed rolling examples.

import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import uk.ac.mmu.game.domain.board.Position;
import uk.ac.mmu.game.domain.board.Wormhole;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.usecase.playgame.EndRuleOption;
import uk.ac.mmu.game.usecase.playgame.HitRuleOption;
import uk.ac.mmu.game.usecase.playgame.PlayGame;
import uk.ac.mmu.game.usecase.playgame.PlayGameRequest;
import uk.ac.mmu.game.usecase.playgame.TeleportRuleOption;

@Component
public class ConsoleGameRunner implements CommandLineRunner {

  private static final List<PlayerColour> TWO_PLAYERS =
      List.of(PlayerColour.RED, PlayerColour.BLUE);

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
        new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(12, 10, 12)));

    runDemo(
        2,
        new PlayGameRequest(5, 5, TWO_PLAYERS, 2, List.of(5, 12, 2, 12)));

    runDemo(
        3,
        new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(12, 2, 2, 2, 12, 2, 2),
            EndRuleOption.EXACT, HitRuleOption.IGNORE, TeleportRuleOption.IGNORE, List.of()));

    runDemo(
        4,
        new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(12, 6, 6, 12, 6, 12),
            EndRuleOption.OVERSHOOT, HitRuleOption.FORFEIT, TeleportRuleOption.IGNORE, List.of()));

    runDemo(
        5,
        new PlayGameRequest(
            5, 5, TWO_PLAYERS, 2, List.of(3, 10, 12, 12, 4),
            EndRuleOption.OVERSHOOT, HitRuleOption.IGNORE, TeleportRuleOption.TELEPORT,
            List.of(
                new Wormhole(new Position(4), new Position(9)),
                new Wormhole(new Position(19), new Position(23)))));
  }

  private void runDemo(int gameNumber, PlayGameRequest request) {
    presenter.show(gameNumber, request, playGame.play(request));
  }
}
