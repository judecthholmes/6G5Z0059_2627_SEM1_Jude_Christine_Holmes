package uk.ac.mmu.game.application;

// wires the application together with spring.

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import uk.ac.mmu.game.infrastructure.driven.persistence.InMemoryGameRepository;
import uk.ac.mmu.game.usecase.persistence.GameRepository;
import uk.ac.mmu.game.usecase.playgame.PlayGame;
import uk.ac.mmu.game.usecase.playgame.PlayGameUseCase;
import uk.ac.mmu.game.usecase.replaygame.ReplayGame;
import uk.ac.mmu.game.usecase.replaygame.ReplayGameUseCase;

@Configuration
public class GameConfiguration {

  @Bean
  public GameRepository gameRepository() {
    return new InMemoryGameRepository();
  }

  @Bean
  public PlayGame playGame(GameRepository repository) {
    return new PlayGameUseCase(repository);
  }

  @Bean
  public ReplayGame replayGame(GameRepository repository, PlayGame playGame) {
    return new ReplayGameUseCase(repository, playGame);
  }
}
