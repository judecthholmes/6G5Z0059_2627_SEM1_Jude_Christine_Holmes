package uk.ac.mmu.game.application;

// wires the application together with spring.

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import uk.ac.mmu.game.usecase.playgame.PlayGame;
import uk.ac.mmu.game.usecase.playgame.PlayGameUseCase;

@Configuration
public class GameConfiguration {

  @Bean
  public PlayGame playGame() {
    return new PlayGameUseCase();
  }
}
