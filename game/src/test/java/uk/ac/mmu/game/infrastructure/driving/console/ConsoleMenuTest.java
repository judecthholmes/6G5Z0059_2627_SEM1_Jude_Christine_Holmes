package uk.ac.mmu.game.infrastructure.driving.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.mmu.game.domain.player.PlayerColour;
import uk.ac.mmu.game.usecase.persistence.SavedGame;
import uk.ac.mmu.game.usecase.playgame.PlayGameRequest;
import uk.ac.mmu.game.usecase.playgame.PlayGameResponse;
import uk.ac.mmu.game.usecase.replaygame.ReplayGame;
import uk.ac.mmu.game.usecase.replaygame.ReplayGameResult;

class ConsoleMenuTest {

  @Test
  void listsSavedGamesAndReplaysChosenGame() {
    PlayGameRequest request =
        new PlayGameRequest(5, 5, List.of(PlayerColour.RED, PlayerColour.BLUE), 2,
            List.of(12, 10, 12));
    SavedGame saved = new SavedGame(1, request, List.of(12, 10, 12), PlayerColour.RED, 3);
    PlayGameResponse response = new PlayGameResponse(
        5, 5, 2, List.of(), List.of(), PlayerColour.RED, 3, List.of(12, 10, 12), 0);
    List<Integer> replayed = new ArrayList<>();

    ReplayGame replayGame = new ReplayGame() {
      @Override
      public List<SavedGame> savedGames() {
        return List.of(saved);
      }

      @Override
      public ReplayGameResult replay(int gameId) {
        if (gameId != 1) {
          throw new IllegalArgumentException("no saved game with id " + gameId);
        }
        replayed.add(gameId);
        return new ReplayGameResult(gameId, request, response);
      }
    };

    ConsoleMenu menu = new ConsoleMenu(replayGame, new ConsoleGamePresenter());
    ByteArrayOutputStream menuOutput = new ByteArrayOutputStream();
    ByteArrayOutputStream gameOutput = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(gameOutput));
    try {
      menu.run(
          new BufferedReader(new StringReader("99\n1\n0\n")),
          new PrintStream(menuOutput));
    } finally {
      System.setOut(originalOut);
    }

    assertEquals(List.of(1), replayed);
    assertTrue(menuOutput.toString().contains("1: 5x5 board"));
    assertTrue(menuOutput.toString().contains("unknown game id: 99"));
    assertTrue(gameOutput.toString().contains("total turns: 3"));
  }
}
